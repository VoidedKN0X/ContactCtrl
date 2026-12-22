package com.vknxworks.contactctrl.data.contacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrivateNamesTest {
    private fun contact(id: String, given: String, vararg phones: String) =
        PrivateContact(id = id, given = given, fields = phones.map { PrivateField(Kind.PHONE.name, it) } + PrivateField(Kind.EMAIL.name, "$id@example.org"))

    private val list = listOf(contact("a", "Alice", "0470 12 34 56"), contact("s", "Sam", "+32 (0)2 555 01 00", "+1 415 555 0123"))

    @Test
    fun `finds a number however it is written`() {
        assertEquals("Alice", PrivateNamesProvider.match(list, "+32470123456", "BE"))
        assertEquals("Alice", PrivateNamesProvider.match(list, "0032 470 12 34 56", "BE"))
        assertEquals("Sam", PrivateNamesProvider.match(list, "025550100", "BE"))
        assertEquals("Sam", PrivateNamesProvider.match(list, "+14155550123", "BE"))
    }

    @Test
    fun `answers nothing for anything but a full known number`() {
        listOf("", "*21#", "112", "470123456789", "0470 12 34 57", "alice", "a@example.org").forEach { assertNull(it, PrivateNamesProvider.match(list, it, "BE")) }
    }
}
