package com.vknxworks.contactctrl.data.contacts

import com.vknxworks.contactctrl.data.crypto.DataKeyStore
import com.vknxworks.contactctrl.data.crypto.KeptFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class PrivateField(val kind: String, val value: String, val type: Int = 0, val label: String? = null)

/** A private contact: kept only inside ContactCtrl, encrypted, never in Android's shared contacts storage. */
@Serializable
data class PrivateContact(
    val id: String,
    val prefix: String = "",
    val given: String = "",
    val middle: String = "",
    val family: String = "",
    val suffix: String = "",
    val nickname: String = "",
    val company: String = "",
    val title: String = "",
    val note: String = "",
    val fields: List<PrivateField> = emptyList(),
    val starred: Boolean = false,
    val changedAt: Long = 0L,
) {
    val name: NameParts get() = NameParts(prefix, given, middle, family, suffix)

    /** The name to show: the full name, else the company, a number or an email. */
    val displayName: String
        get() = name.display.ifBlank { company.ifBlank { fields.firstOrNull { it.kind == Kind.PHONE.name || it.kind == Kind.EMAIL.name }?.value.orEmpty() } }

    fun toDraft(): ContactDraft {
        fun of(k: Kind) = fields.filter { it.kind == k.name }.map { Field(k, it.value, it.type, it.label) }
        return ContactDraft(
            name = name, nickname = nickname, company = company, title = title, note = note,
            phones = of(Kind.PHONE), emails = of(Kind.EMAIL), addresses = of(Kind.ADDRESS), websites = of(Kind.WEBSITE),
            events = of(Kind.EVENT), relations = of(Kind.RELATION), ims = of(Kind.IM),
        )
    }

    /** Same shape as a phone contact's details, for the screens that show one (read-only, no accounts). */
    fun toDetail(): ContactDetail {
        val d = toDraft()
        return ContactDetail(
            id = -1, lookupKey = id, displayName = displayName, name = name, nameDataId = null, nameRawId = null,
            nickname = nickname, nicknameDataId = null, nicknameRawId = null, company = company, title = title,
            orgDataId = null, orgRawId = null, note = note, noteDataId = null, noteRawId = null,
            phones = d.phones, emails = d.emails, addresses = d.addresses, websites = d.websites, events = d.events,
            relations = d.relations, ims = d.ims, photoUri = null, starred = starred, ringtone = null, raws = emptyList(),
        )
    }

    fun summary(): ContactSummary = ContactSummary(
        id = id.hashCode().toLong(), lookupKey = id, name = displayName,
        altName = listOf(family, listOf(prefix, given, middle).filter { it.isNotBlank() }.joinToString(" ")).filter { it.isNotBlank() }.joinToString(", ").ifBlank { displayName },
        sortKey = displayName, altSortKey = family.ifBlank { displayName }, photoUri = null, starred = starred,
        phones = fields.filter { it.kind == Kind.PHONE.name }.map { it.value },
        emails = fields.filter { it.kind == Kind.EMAIL.name }.map { it.value },
    )

    companion object {
        fun from(draft: ContactDraft, id: String = UUID.randomUUID().toString(), starred: Boolean = false): PrivateContact {
            val all = draft.phones + draft.emails + draft.addresses + draft.websites + draft.events + draft.relations + draft.ims
            return PrivateContact(
                id = id,
                prefix = draft.name.prefix.trim(), given = draft.name.given.trim(), middle = draft.name.middle.trim(),
                family = draft.name.family.trim(), suffix = draft.name.suffix.trim(),
                nickname = draft.nickname.trim(), company = draft.company.trim(), title = draft.title.trim(), note = draft.note.trim(),
                fields = all.filter { it.value.isNotBlank() }.map { PrivateField(it.kind.name, it.value.trim(), it.type, it.label) },
                starred = starred,
                changedAt = System.currentTimeMillis(),
            )
        }
    }
}

@Serializable
private data class PrivateFileV1(val version: Int = 1, val contacts: List<PrivateContact> = emptyList())

private val privateJson = Json { ignoreUnknownKeys = true; encodeDefaults = false }

/** The file with the private contacts. One that opens again later joins what was saved since; what is there now wins. */
internal fun privateFile(dir: File, keys: DataKeyStore) = KeptFile(
    dir, PrivateContactsStore.FILE, keys, emptyList(),
    decode = { privateJson.decodeFromString(PrivateFileV1.serializer(), it).contacts },
    encode = { privateJson.encodeToString(PrivateFileV1.serializer(), PrivateFileV1(contacts = it)) },
    merge = { now, older -> (now + older).distinctBy { it.id } },
)

/**
 * The private contacts, in one file in ContactCtrl's private folder, always encrypted with the app's data key
 * ([DataKeyStore] + [KeptFile], AES-256-GCM, key wrapped by the Android Keystore). Other apps can't read the
 * folder, and Android's contacts storage never sees these contacts.
 *
 * Safety rules: nothing is ever written unencrypted (no key, no save); a change only counts, and only shows, once it is
 * on the disk (the phone's own copy of a contact is deleted after that); a file that exists but can't be opened (the
 * Keystore key is gone, the file is damaged) is never overwritten or deleted. It is tried again by itself, and
 * [startEmpty] keeps it aside.
 */
class PrivateContactsStore(
    dir: File,
    private val scope: CoroutineScope,
    private val keys: DataKeyStore,
    private val retries: List<Long> = listOf(300L, 1_000L, 4_000L, 15_000L, 60_000L, 300_000L),
    /** Told after every change. */
    private val onChanged: () -> Unit = {},
) {
    sealed interface State {
        data object Loading : State
        data class Ready(val contacts: List<PrivateContact>) : State
        /** The file is there but can't be opened; nothing is changed. [mayStartEmpty]: not only because the phone is busy. */
        data class Unreadable(val mayStartEmpty: Boolean) : State
    }

    private val file = privateFile(dir, keys)
    private val mutex = Mutex()
    private var trying: Job? = null

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state

    /** Reads the file, and tries again by itself, further and further apart, while it can't be opened. */
    @Synchronized
    fun load() {
        if (_state.value is State.Ready || trying?.isActive == true) return
        trying = scope.launch {
            open()
            for (pause in retries) {
                if (_state.value is State.Ready) break
                delay(pause)
                keys.reset()
                open()
            }
        }
    }

    /** "Try again". */
    suspend fun retry() {
        keys.reset()
        if (open() == null) mutex.withLock { if (_state.value !is State.Ready) _state.value = State.Unreadable(mayStartEmpty = true) }
    }

    /** The contacts, or null when they can't be opened. */
    private suspend fun open(): List<PrivateContact>? = mutex.withLock { opened() }

    /** Call it with [mutex] held. */
    private suspend fun opened(): List<PrivateContact>? {
        val now = _state.value
        if (now is State.Ready) return now.contacts
        val read = withContext(Dispatchers.IO) { file.load() }
        val may = (now as? State.Unreadable)?.mayStartEmpty == true || keys.state != DataKeyStore.State.BUSY
        _state.value = if (read != null) State.Ready(read) else State.Unreadable(may)
        if (read != null && now is State.Unreadable) onChanged()
        return read
    }

    /** The user's choice: what can't be opened is kept aside, and the list starts empty. False: nothing changed. */
    suspend fun startEmpty(): Boolean = withContext(NonCancellable) {
        mutex.withLock {
            if (_state.value !is State.Unreadable) return@withLock true
            withContext(Dispatchers.IO) { file.startEmpty() }.also { if (it) _state.value = State.Ready(emptyList()) }
        }
    }

    /** Replaces the list with [transform]'s result. False when nothing could be saved (no key, unreadable file, disk). */
    private suspend fun change(transform: (List<PrivateContact>) -> List<PrivateContact>): Boolean = withContext(NonCancellable) {
        mutex.withLock {
            val current = opened() ?: return@withLock false
            val next = transform(current)
            withContext(Dispatchers.IO) { file.save(next) }.also {
                if (it) {
                    _state.value = State.Ready(next)
                    onChanged()
                }
            }
        }
    }

    /** The name of the private contact with [number]; null when there is none or the file can't be opened. */
    suspend fun nameFor(number: String, region: String?): String? {
        val all = (state.value as? State.Ready)?.contacts ?: open() ?: return null
        return PrivateNamesProvider.match(all, number, region)
    }

    fun get(id: String): PrivateContact? = (state.value as? State.Ready)?.contacts?.firstOrNull { it.id == id }

    /** Saves a new contact (or replaces the one with the same id). Returns its id, or null when it couldn't be saved. */
    suspend fun save(contact: PrivateContact): String? =
        if (change { list -> if (list.any { it.id == contact.id }) list.map { if (it.id == contact.id) contact else it } else list + contact }) contact.id else null

    suspend fun delete(id: String): Boolean = change { list -> list.filterNot { it.id == id } }

    suspend fun setStarred(id: String, starred: Boolean): Boolean = change { list -> list.map { if (it.id == id) it.copy(starred = starred) else it } }

    companion object {
        const val FILE = "private_contacts.bin"
    }
}
