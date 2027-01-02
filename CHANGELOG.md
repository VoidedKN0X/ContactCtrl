# Changelog

What changed in each ContactCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/ContactCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.14.8 (2027-01-02)

Checked before this release was published, with builds shrunk like the released one, without internet, and without a crash. **On a Samsung Galaxy S9:** updated from 0.14.7 with the app lock on, where a wrong PIN was refused and the right one opened the app; a new PIN, with Back tapped twice while it was being saved; the lock off and on again, with restarts; a private contact with a number and notes, and 11 settings changed, which were kept after a restart; and a panel that fills the screen on its side, the time of the birthday reminders, in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. **On an Android emulator:** a label with a name of 56 characters, changed, which kept its 56 characters, also after a restart. **Not tried:** contacts of an online account, and a real fingerprint; nothing in them changed.

### Fixed
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. ContactCtrl has the same kind of panel; a narrow strip above it stays free now.
- A label with a name longer than 40 characters is no longer cut to 40 when you change it. It can't get longer than it was: what you add pushes out the end.

## v0.14.7 (2026-12-31)

Checked before this release was published, with test copies that can't use the network, made-up contacts and without a crash of ContactCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one and without access to contacts: updated from 0.14.6 with the app lock on, where the PIN was kept and a wrong one was refused; Back pressed twice while a new PIN was being saved; the app lock turned off and on again, each with a restart; the PIN page on its side in German at the largest text. **On an Android emulator,** with copies that measure every page: a new contact with all fifteen fields and a birthday filled in, saved, and read again after a restart; settings changed and read again after a restart; something typed in the lowest field of the pages and questions that have one, with the keyboard open, on its side in English at the normal text and in German at the largest, and upright in English; searching while choosing a number, and the notes of a new contact, compared with 0.14.6. **Not tried:** contacts of an online account, and a real finger.

### Fixed
- **The notes of a contact can be read while you type them.** They were hidden by the keyboard: the page scrolled to its end before the keyboard took its room.
- **Searching on a phone on its side.** The search field stood behind the keyboard, so that you couldn't see what you typed. The page's title makes way now while the keyboard is open.
- With the keyboard open on a phone on its side, the buttons of a question come right after its field, one swipe away. They stood behind the keyboard.

## v0.14.6 (2026-12-30)

Checked before this release was published, with test copies that can't use the network, made-up contacts and without a crash of ContactCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one and without access to contacts: updated from 0.14.5 with the app lock on, where the PIN was kept; the app lock turned off and on again, each with a restart; the settings at the largest text upright, and on its side at the largest and at the normal text. **On an Android emulator,** with copies that measure every page: German and French at the largest text upright, German on its side at the largest and at the normal text, with questions, menus, a QR code and the date question open; and a wrong PIN with the phone on its side and upright. **Not tried:** scanning the QR code with another phone, contacts of an online account, and a real finger.

### Fixed
- **With large text or the phone on its side, menus and lists at the bottom of the screen scroll to their last row.** Before, "Delete" in a contact's menu and the last labels could be out of reach.
- **When you add a birthday or another date, "Year unknown" stands below the calendar.** It lay over the title of the question.
- With the phone on its side, a contact's QR code is shown whole. Its lower half was below the edge.
- With large text, names, labels, settings and buttons get more lines instead of ending in dots.
- With the phone on its side, or with large text, a question uses more of the screen and scrolls as a whole, so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- The bars at the top and bottom of the screen keep readable icons while a list or menu is open.

## v0.14.5 (2026-12-27)

Checked before this release was published, with test builds shrunk like the released ones that can't use the network, made-up contacts and made-up private contacts, and without a crash. **On a Samsung Galaxy S9:** updating from 0.14.4 with the app lock on, where the PIN, the private contacts and the backup password stayed. **With ContactCtrl ended by Android while the file page was open:** the settings were saved whole after the PIN; and when they couldn't be read, no new file was left and an earlier one stayed as it was. **On an Android emulator:** exporting all contacts over an earlier file: with one of five contacts unreadable, that file stayed as it was and ContactCtrl said so; with all five readable, and ContactCtrl ended by Android behind the file page, the new one took its place whole. Into a new file, the four readable contacts were written. A scheduled backup that was stopped halfway was gone after the next one, and the three newest whole ones stayed. **Only in automatic tests:** too little space on the phone, and a folder that doesn't answer. **Not tried again,** because nothing in them changed: turning the lock off and on, the fingerprint, languages, large text and the light theme.

### Fixed
- **An earlier export you replace stays as it is until the new one is whole.** Before, it was emptied first: when Android stopped the export halfway, or not every contact could be read, the good file was gone. Found by reading the code.
- A scheduled backup that Android stopped halfway is removed at the next backup. Before, it counted as one of the backups you keep. Found by reading the code.
- A settings file that couldn't be written to its end is deleted, not left half.

## v0.14.4 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, without network permission, with two made-up contacts and made-up private contacts, and without a crash. Updating from 0.14.3 with the app lock on kept the PIN, the private contacts and the backup password; a wrong PIN was refused. **Backups and exports:** with "Keep: the newest backup", a scheduled backup that came due while ContactCtrl wasn't allowed to read the contacts made no file and left the earlier one; once allowed again, a new one took its place. An export of all contacts into an existing file, with the permission taken away while Android's file page was open, said "Couldn't export the contacts" and left the file as it was. Two contacts were merged and separated again after a restart. **App lock:** turned off and on again with a restart after each, also with Cancel and Back tapped while it was being saved; typing four digits, turning the phone and finishing the PIN, in Dutch and German with large text; and "Forgot PIN?" to its end, after which a new private contact was kept after a restart. With a stand-in for the finger, turning on the fingerprint asked for the PIN first; it stayed off after a wrong PIN, Back and Cancel, and went on after the right one. With damaged settings, exporting them said so and left no file, and an existing file stayed as it was. **Looks:** the list, a contact, the edit page and the settings in the light theme and with large and the largest text, where nothing was cut off or overlapped, and the first page in Dutch, German and French. It opened in 0.33 seconds instead of 0.45 (average of three starts). **Only in an automatic test:** that an empty or incomplete backup never takes the place of an older one. **Only read in the code:** a backup while Android gives no contacts although it is allowed, a merge that can't be written down, and the text of "Start over" for merged contacts. **Not tried:** a real finger, and contacts of a real account.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **Exporting your contacts always reads them from the phone.** Before, an export right after opening the app could hold fewer contacts than you have, as it took the list from the page. When they can't be read, nothing is written, and a file you chose to replace stays as it is. If some contacts couldn't be written, the message says how many are in the file.
- **A backup made while the contacts can't be read no longer counts as one.** It would have been empty and could have taken the place of an older one. An empty backup, or one that misses more than one contact in ten, never replaces an older one now. Found by reading the code, never seen.
- When a backup failed because ContactCtrl may not read your contacts, it says that instead of asking you to check the folder.
- **Merging is written down before the contacts are joined.** Before, contacts could stay merged without a way to separate them again when saving that failed. Found by reading the code, never seen.
- **"Start over" with settings that can't be read now says what it means for merged contacts:** they stay merged, but ContactCtrl can't separate them again, and pairs you marked as not duplicates are suggested again.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- With the phone on its side, the PIN keys are beside the title. Before, some or all of them were below the edge of the screen.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- After a wrong PIN, some of the keys you had pressed lost their background.
- When your settings can't be read, saving them to a file says so and leaves no empty file behind.

## v0.14.3 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with made-up contacts and test builds shrunk like the released ones, without internet and without a crash: updating from 0.14.2 with the app lock on; turning the lock off and on again; damaged settings, which 0.14.2 silently replaced by the standard ones and this version says and keeps, with "Try again" and "Start over"; a damaged lock file, where the PIN still worked; "Forgot PIN?" both ways, where a merge made in 0.14.2 stayed after the first and could be undone, and nothing was left after "Erase everything"; and the notification about birthday reminders, when Android had dropped the alarm and told ContactCtrl that the phone had started. The phone itself wasn't restarted, and a stand-in answered for its screen lock. **Only in automatic tests:** a full storage, a lock that can't be turned off or reset because nothing can be saved, both lock files damaged, and choosing another backup folder. **Not tried:** a real fingerprint.

### Fixed
- **Settings that can't be read are no longer taken for the standard ones.** ContactCtrl says so and lets you try again or start over. Until then ContactCtrl hides itself in screenshots and recent apps, opens the phone app instead of calling at once, gives CallCtrl no names, makes and removes no backups, and merges no contacts, because it couldn't undo that, and nothing is written over the damaged file. Birthday reminders go on; after a restart of the phone, when Android has forgotten them, ContactCtrl tells you in a notification that they wait until you open it.
- **A damaged lock file no longer turns the app lock off.** ContactCtrl keeps a second copy, and your PIN is checked with that. If both can't be read, the app stays locked.
- **"Forgot PIN?" keeps your merged contacts and your "not duplicates" answers,** as long as the settings file can be read, also when the storage is full just then.
- Choosing another backup folder only lets go of the old one once the new one is saved.
- An editor that you closed leaves nothing in memory.
- "Forgot PIN?" only turns the app lock off once everything it deletes is gone from the phone. When something can't be deleted, the lock stays on and ContactCtrl says so.
- Turning the app lock off only counts once that is saved. When it can't be, the lock stays on, your PIN keeps working and ContactCtrl says so.

## v0.14.2 (2026-12-24)

Some phones no longer give apps the keys they keep in the phone's separate security chip after a system update. ContactCtrl then called a right PIN wrong, and couldn't open your private contacts.

Checked before this release was published, on a Samsung Galaxy S9 with made-up contacts and test builds shrunk like the released ones: updating from 0.14.1 with the app lock on, cut off at three moments, and opened again after that; with stand-ins for a busy, a lost and a returning key: the Private tab, "Start empty", both lists together again, and the way back in with a fingerprint (a stand-in too). A half filled contact stayed while turning the phone. Protecting backups with a password, a lost password file, and opening such a backup were done by hand. Not tried: a phone that really lost its keys, a real fingerprint, a reset with the phone's own screen lock, and contacts opened from another app (automatic tests only).

### Fixed
- **Private contacts that can't be opened are kept, and tried again by themselves.** ContactCtrl says so on the Private tab. "Start empty" is your own choice, not offered while the phone's secure storage is only busy unless trying again didn't help; it keeps the old ones on the phone, and they join the new ones if the key ever works again. Before, you couldn't add a private contact any more.
- **Your PIN is no longer called wrong when the phone's key is the problem.** The lock screen says what is going on, such a try doesn't count, and after your fingerprint you choose a PIN again. Your private contacts stay.
- **A scheduled backup says when its password can't be opened,** and you can set a password again. Protected backups also stay protected when the file with the saved password is gone: then no backup is made until you set a password again.
- **A save that can't be put in its place no longer removes the copy that was there.**
- **Contacts opened from other apps open again,** a number to add isn't lost, and a contact you are writing stays while another page lies on top.

### Changed
- Keys that still work move by themselves to new ones that aren't in the separate security chip, one step per start, and your PIN's the next time you enter it, so another system update can't lock them the same way.

### Good to know
- What was encrypted with a key the phone really lost can't be opened by any version of ContactCtrl. It is kept on the phone in case the key comes back. Your ordinary contacts were never affected.

## v0.14.1 (2026-12-23)

Checked before this release was published: on a Samsung Galaxy S9 without a screen lock, with a made-up private contact: both questions, Cancel, the largest text, erasing everything and starting again. The link with a phone's screen lock only has automatic tests; it was not tried on a phone.

### Fixed
- **"Forgot PIN?" can no longer be passed with a screen lock somebody else just set.** Whoever held a phone without a screen lock could set one and then use it to turn the app lock off, with your private contacts still there. The app lock is now linked to the screen lock the phone has while you enter the app PIN. Removing that screen lock breaks the link; changing it doesn't.
- **Without such a link, the app lock can only go together with everything it protects.** ContactCtrl first says exactly what is erased and what stays, asks twice, and then lets Android clear its storage, so nothing can stay behind halfway. Nothing is ever erased by itself.

Already using the app lock? The link is made the next time you unlock with your PIN. Resetting asks for the phone's PIN, pattern or password; a fingerprint isn't enough.

## v0.14.0 (2026-12-22)

Checked on a phone before this release was published: with test builds of both apps: a private contact was made, its number showed the name in CallCtrl's Recents only with the setting on, also with ContactCtrl closed, and another app that asked got nothing; the settings page in four languages, light and dark, with large text and in landscape. Not checked: a real incoming call, and the two released apps together (they recognise each other by the certificates of their releases, which test builds don't have).

### Added
- **Show private names in CallCtrl** (Settings, off until you turn it on): CallCtrl can ask whose number is calling and shows the private contact's name, also on the lock screen during a call. It can only ask about one number at a time, never for a list, and ContactCtrl answers no other app. Needs CallCtrl 0.15.0 or newer.

### Changed
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glowing ring** no longer needs a blur in every frame, and stays round in landscape.
- **Switches in Settings** have the same icon tile as the other rows.

## v0.13.0 (2026-12-22)

Checked on a spare test phone with made-up contacts before this release was published.

### Added
- **Password-protected scheduled backups.** Turning on the scheduled backup now asks for a backup password first. Each backup is then an encrypted `.vcf.enc` file that nobody can open without that password; **Import from a .vcf file** opens it again and asks for the password. You can still choose an ordinary .vcf file instead: ContactCtrl then tells you first that anyone who gets the file can read it. A backup you set up in an earlier version keeps writing ordinary .vcf files until you set a password; Settings shows that it isn't protected.
- **Import contacts that another app shares.** Share one or several .vcf files from a messenger or a file manager to ContactCtrl: it shows what is in them and imports nothing until you tap Import.
- **Tapping the tab you are already on goes back to the top** of that list (Contacts, Favourites and Private).

### Changed
- **Private contacts are never in screenshots, screen recordings or casts,** whatever "Hide in screenshots" is set to: their list, a private contact's page and editing one.
- **The keyboard is asked not to learn** what you type in the app (names, numbers, notes and passwords).
- **Turning the phone keeps the page you were on.** On wide screens the app used to go back to the first page when it changed between the tab bar and the side rail.

### Security
- The birthday reminder only reacts to the system messages it is registered for (restart, app update, clock change) and to its own daily alarm; anything else is ignored.
- Releases are now signed with APK Signature Scheme v3 as well as v2, with the same key, so they install over earlier versions as before. Every build also checks the app's permissions against a fixed list, checks its libraries for known vulnerabilities and checks that the app writes nothing to the system log.

## v0.12.2 (2026-12-16)

Checked on a spare test phone with a debug build and made-up contacts before this release was published: the contact list, a contact's page and editing, favourites, private contacts, Back, the app being closed by Android in the background, large text and display size, landscape, light theme and every language.

### Fixed
- **Back tapped twice quickly** (for example on Settings or the profile page) no longer closes the main screen too: it used to leave an empty screen with only the tab bar until you switched tabs.
- **Switch explanations in Settings are never cut short.** With larger text or a longer translation they ended in "…" after three lines; they now show in full.

### Changed
- **Large text and display size:** every tab in the tab bar keeps its full size, and the selected tab shows its name only when it fits whole (otherwise just its icon). Empty and error messages keep clear of the tab bar and scroll when they don't fit.
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.

## v0.12.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.12.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Search for "me" (or "ik", "moi", "ich"), or for your own name from your profile card, and the app reminds you that it's you.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.11.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.10.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn person on yellow on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own yellow, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.9.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.9.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.9.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The contact list opens with how many contacts you have inside a glowing ring, with your number of favourites under it. It's hidden while you search.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.8.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "ContactCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.7.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in ContactCtrl's own colour.

## v0.7.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets ContactCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "ContactCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v0.6.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** ContactCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** ContactCtrl's accent is now yellow instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint yellow glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.5.1 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: nothing here has been run on a phone yet.

### Fixed

- **No screenshot of ContactCtrl in the first moment after it starts.** With **Hide in screenshots** on and the app lock off, the first frames after a cold start could be drawn before ContactCtrl had read that setting, so they weren't hidden from screenshots, screen recordings and the Recents preview. ContactCtrl now stays hidden until your settings are read (a few milliseconds), then follows the setting as before.

### Security

- **Opening a .vcf file can only go through the checked route.** ContactCtrl has a separate entry for .vcf files where Android 15 and later refuse a file that the sending app can't read itself. Another app could skip that check on Android 15 by sending the file straight to ContactCtrl's main screen. The main screen now only imports the file that the checked entry has just handed to it, as DateCtrl already does. Opening a .vcf file from Files, a mail app or a share works as before.
- **A settings file can no longer make the app lock weaker.** Importing a settings file could set **Lock again** to a later choice (for example from "Immediately" to "Only when the app restarts"). An import now only keeps the sooner of the two, like **Hide in screenshots** and **Hide in recent apps**, which it can only turn on. If the file asks for a later choice, your current one stays and isn't listed as a change.

## v0.5.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **ContactCtrl in French and German, following the phone's language.** When your phone is set to French, ContactCtrl now shows in French (polite "vous"); set to German, it shows in German (informal "du"). Every screen, notification and message is translated, including the app lock and the You page. Product, account and file names (DAVx⁵, .vcf, SIM, ...) stay as they are. Android's per-app language setting (Settings > Apps > ContactCtrl > Language) now lists English, Dutch, French and German, so you can also pick a language for ContactCtrl alone. Not yet tried on a phone.

### Fixed

- **Dutch: one name for "Hide in screenshots".** Two Dutch texts on the Settings page (the settings-file and backup notes) called the switch "Verbergen in screenshots" while the switch itself is called "Verbergen in schermafbeeldingen". They now use the same name.

## v0.4.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **ContactCtrl in Dutch.** When your phone is set to Dutch, ContactCtrl now shows in Dutch (Belgian Dutch, informal "je"), everything including the new features above; otherwise it stays in English. There is no language setting in the app: it follows the phone. Product and account names (DAVx⁵, Signal, WhatsApp, ...) stay as they are. The phone's own contacts are now called "This phone only" in the account line of a contact's page and in the duplicates list too, instead of a fixed English "Phone".
- **Export and import settings.** Settings → Settings file → *Export settings* saves ContactCtrl's settings in a small JSON file you choose the place of; *Import settings* reads one back, lists the settings that would change, and changes nothing until you tap Replace. The file holds the list settings (name order, sorting, numbers in the list, tap to call), where new contacts go, the app lock's "lock again" time, Hide in screenshots / Hide in recent apps, birthday reminders and their time, and how often the scheduled backup runs and how many it keeps. It never holds your contacts, private contacts, the app lock's PIN or keys, or the backup folder (access to a folder belongs to one phone). An import can turn Hide in screenshots and Hide in recent apps on but never off, never changes whether the app lock is on, and only turns birthday reminders on when ContactCtrl may already show notifications. Not yet tried on a phone.
- **Private contacts.** A new *Private* tab holds contacts that are kept only inside ContactCtrl, encrypted, where no other app can read them: not your dialler, not messengers, not apps that pick contacts, not sync accounts. Add one with +, or open a contact and choose *Make private* in its menu: the contact is copied into the private store first, and only after that worked is it deleted from your phone contacts (and its accounts). *Move to phone contacts* in a private contact's menu does the opposite. Private contacts have names, numbers, emails, addresses, work, dates, websites, messaging handles, relations, a note and a favourite star (no photo, ringtone or labels), and can be searched, called, texted and shown as a QR code. Because other apps can't see them, incoming calls and messages from those numbers won't show the name. They are stored in one file in ContactCtrl's private folder, always encrypted with AES-256-GCM under a data key that is itself encrypted by a key in Android's Keystore (the same at-rest encryption the other Ctrl apps use); nothing is ever written unencrypted, and if the file can't be opened (for example after restoring the phone from another one, where the Keystore key doesn't exist) ContactCtrl says so and leaves the file untouched instead of overwriting it. They are not in exports or the scheduled backup. Not yet tried on a phone.
- **Birthday reminders.** Settings → Birthdays → *Birthday reminders* sends a notification on the day of a contact's birthday ("Turns 36 today" when the year is known), at the hour you pick (9:00 by default). Tapping it opens the contact. Someone born on 29 February is reminded on 28 February in other years. ContactCtrl asks for permission to show notifications when you turn this on. It is checked on the phone once a day with an ordinary (inexact) alarm, so Android may send it up to about an hour late to save battery; it is set again when the phone restarts, after an app update and when the clock or time zone changes. On the lock screen the notification only says "A birthday today"; the name shows once the phone is unlocked. Not yet tried on a phone.
- **Scheduled backup.** Settings → Scheduled backup → *Back up automatically* saves every contact in one .vcf file (the same as Export) in a folder you pick, every day or every week, and keeps the newest 1, 3, 5, 10 or 20 backups. *Back up now* makes one straight away and the row shows when the last backup was made, or that it failed. Android's job scheduler runs it when the battery isn't low, and keeps it through restarts. Only ContactCtrl's own backup files (named `contactctrl-backup-<date>-<time>.vcf`) are ever deleted; nothing else in the folder is touched. The file isn't encrypted, like an export. Not yet tried on a phone.

### Permissions

- **Show notifications** (`POST_NOTIFICATIONS`), only asked for when you turn on birthday reminders.
- **Run at startup** (`RECEIVE_BOOT_COMPLETED`), so the birthday check and the scheduled backup are set again after the phone restarts. Granted at install, no prompt. ContactCtrl still has no internet permission.
- **Import from the SIM card.** Settings → Import and export has *Import from the SIM card*. It reads the contacts saved on your SIM (name, number, and extra numbers and emails where the SIM has them), shows how many there are and the first few, and imports them to this phone or the account you pick, skipping contacts you already have if you leave that switch on, exactly like importing a .vcf file. It uses Android's own SIM phone book, which the contacts permission ContactCtrl already has allows, so no new permission. On a dual-SIM phone it reads the SIM your phone uses by default (choosing the other SIM would need the phone-state permission). Nothing on the SIM is changed. Not yet tried on a phone.
- **Show a contact as a QR code.** On a contact's page, the menu has *Show as QR code*. Another phone can scan it with its camera to add the contact: name, company and job title, numbers, emails, addresses, websites, birthday, nickname and note (vCard 3.0). The photo is never included, and when the note makes it too big for a QR code it is left out (the dialog says so); a contact that is still too big gets a message to share it as a file instead. The code is drawn black on white in every theme so all scanners read it. ContactCtrl makes the code itself, without a new library and without going online. The encoder was checked on a computer by reading back codes of every QR size at both error-correction levels with a separate QR reader; not yet tried on a phone.
- **Show one account or one label.** The new filter button next to + on the Contacts tab lets you show all contacts, only the contacts of one account (this phone, a DAVx⁵ or Exchange account, WhatsApp, Signal, ...) or only the contacts with one label. A line under the search box says what is shown and how many; its × shows everything again. Search works inside the filter. The choice lasts while the app runs.
- **Labels.** Labels group contacts (Family, Work, ...). They are Android's own contact groups, so labels from your sync accounts show up and changes sync back where the account supports it. On a contact's page, *Labels* shows which labels it has; tap it to switch labels on or off. *Manage labels* (from there or from the filter) adds a label (in the account you pick), renames it or deletes it after you confirm. Deleting a label never deletes the contacts in it. A label belongs to one account and can only hold contacts saved in that account; labels an account made itself (such as "My Contacts") are shown but can't be renamed or deleted. Not yet tried on a phone.
- **Messaging handles and relations on a contact.** When you add or edit a contact there are two new sections. *Messaging* holds handles such as a Signal number, a Matrix ID or a Telegram username, each with its service: Signal, WhatsApp, Telegram, Matrix, Threema, XMPP, SIP, or a name you type. *Relations* holds the people a contact is related to (spouse, partner, child, mother, father, sister, brother, friend, manager, assistant, "referred by" and more, or your own label). Both show on the contact's page under About; long-press one to copy it. They are saved in Android's own contacts storage the standard way (a messaging handle with the service name in Android's "custom protocol" field, as Android has asked since version 12), so other contacts apps and sync accounts that support these fields see them too. Handles saved by older apps with one of Android's retired service numbers (AIM, Skype, Jabber, ...) show with that name and are only rewritten if you change them. Not yet tried on a phone.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 378 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## v0.3.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Privacy

- **A shared contact no longer stays in the app's cache until the next share.** Sharing a contact writes a plain `.vcf` file to ContactCtrl's private cache so the app you picked can read it. That file used to stay there until you shared something else, which could be months. Files left from an earlier run are now deleted in the background every time ContactCtrl starts, and again whenever the app lock locks. Only files written before the app last started are removed, so a share that is in progress, or one the other app is still reading, is never touched: a file shared since the app started stays exactly as long as before (until the next share or the next start). Sharing itself works the same.

### Faster

- **Searching a big address book does less work per letter.** For every contact, on every letter typed, the app prepared the search text again (accents removed, split into words, digits picked out) and split the contact's name into words again. The search text is now prepared once per letter for the whole list, and each contact's name is split once when the contacts load. This applies to the Contacts tab and to "Add to a contact". The results are exactly the same (checked on a computer by comparing the old and new matching over 46,800 name, number, email and search-text combinations).
- **Reloading contacts is a little lighter.** While reading phone numbers, the digits of every number already kept for a contact were worked out again for each further number of that contact, to skip repeats. They are now remembered. The same numbers are kept, in the same order.
- **Scrolling the contact list reuses rows better.** Rows and letter headings are now marked as two different kinds of list item, so a row scrolled off the screen is reused for another row instead of being rebuilt as a heading (and the other way round). Nothing looks different.

### Changed

- **Newer build tools and libraries; nothing changes in how ContactCtrl looks or works.** ContactCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines-android 1.10.2 → 1.11.0. No library was added, and the app is still Google-free (CI checks it).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions ContactCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. The release APK is about 3.1% larger (3.50 MB → 3.61 MB). The newer R8 shrinks more strictly than the old one, so the release build needs a check on a phone before the next version is published. ContactCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Project

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Same key and same signature scheme (v2) as before, so updates will install as usual. This changes how ContactCtrl is built and signed, not the app itself. Seen working on CI for builds that don't publish; the publishing step runs with it for the first time at the next release.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.
- **Builds no longer use a saved Gradle cache, and the Gradle plugin portal is no longer a plugin source.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (found on DateCtrl): when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the code scan start from a clean Gradle home, and `settings.gradle.kts` lists only Maven Central and Google's Maven for plugins. Dependency verification itself is unchanged and as strict as before. Builds take a minute or two longer.

## v0.2.1 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Faster

- **Searching no longer stutters with a big address book.** For every contact, on every letter you typed, the app rebuilt the small text pattern it uses to ignore accents ("zoe" finds "Zoë"). It is now built once and reused. Search results are exactly the same as before.
- **Scrolling past contacts without a picture is lighter.** The pattern used to work out a contact's initials was rebuilt for every such row each time it was drawn; it is now built once. The initials are the same.
- **Ticking contacts in a long list is smoother.** Favourites and the A-Z sections were worked out again every time the list was rebuilt, for example on each contact you ticked while selecting. They are now worked out only when the contacts, the search text or the sort order change.
- **Looking for duplicates is a little quicker.** The three text patterns used to compare names (accents, punctuation, extra spaces) were rebuilt for every contact; they are now built once. The duplicate groups found are the same.

### Privacy

- **The app is hidden from screenshots from its very first frame when it opens locked.** The "not in screenshots or screen recordings" protection was switched on a moment after the first frame was drawn, so the very first frame of the lock screen was not covered. It is now set before anything is drawn when the app lock is on (and when "Hide in screenshots" is already known to be on), in the main window and in the windows other apps open to pick, add or edit a contact. Nothing changes while the app is open.

### Not changed

- ContactCtrl has no home-screen widgets and no Quick Settings tiles, so there was nothing to remove.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.2.0 (2026-11-13)

Find duplicate contacts and merge them, without deleting anything.

### New

- **Find duplicates.** The new button next to + on the Contacts tab lists contacts that are probably the same person, in groups, with the reason: the same phone number (also when it's written differently, such as "0470 12 34 56" and "+32 470 12 34 56", or with an extension), the same email address (upper or lower case doesn't matter), or the same name (case, accents, punctuation, extra spaces and the order of first and last name don't matter, so "Smith, John" matches "john smith"). A number or email shared by many contacts, like an office switchboard, doesn't count. Tap a contact in a group to check it first.
- **Merge.** Merge joins a group into one contact the way Android itself links contacts: every account keeps its own copy of its details (this phone, DAVx⁵, Exchange, messengers like WhatsApp), nothing is deleted or rewritten, and the merged contact shows everything together. Contacts from accounts ContactCtrl can't change, such as messengers, can be merged too: they stay exactly as they are.
- **Undo.** Right after a merge, Undo splits the contacts again. Later, a merged contact's page has "Separate merged contacts" under More, which splits it back into the contacts it was made from.
- **Not duplicates.** Tell ContactCtrl a group isn't the same person and it won't suggest those contacts together again. The answer is kept on this phone, in ContactCtrl's own settings.

## v0.1.8 (2026-11-13)

### Security

- **Contact photos from .vcf files are checked before they're used.** A photo in a file that isn't really a picture is now left out, and a picture with enormous dimensions (a small file can claim tens of thousands of pixels, enough to run the phone out of memory and crash ContactCtrl) is scaled down while it's read. Normal photos are imported exactly as before.
- **The build tool download is checked.** The exact Gradle version used to build ContactCtrl is now verified against its published checksum before it's used.

### Fixed

- **Big or oddly made .vcf files import quickly.** A file with many folded lines (some apps split long values, such as photos, over thousands of short lines) took far longer to read than its size warranted. Files are now read in one quick pass, however they're laid out.
- **The photo on the edit screen is read at the size it's shown at**, so a large photo no longer takes extra memory or time there.

## v0.1.7 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters ContactCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v0.1.6 (2026-11-05)

ContactCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so ContactCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.1.5 (2026-11-05)

Confirmations are readable by accessibility apps again.

### Fixed

- "Can't be undone" confirmations (such as deleting a contact) can be read again by apps that use accessibility, such as password managers and automation apps. 0.1.4 hid them from those apps; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off these confirmations, and screen readers such as TalkBack keep working everywhere.

## v0.1.4 (2026-11-05)

A security update for the app lock and for requests from other apps. Nothing changes in how you use ContactCtrl.

### Security

- **No floating windows over the app lock.** While the lock screen, a PIN screen (turning the lock on or off, changing the PIN), "Forgot PIN?" or a delete or reset confirmation is showing, other apps' floating windows (chat heads, bubbles, overlays) are hidden on top of ContactCtrl (Android 12 and newer), so no app can draw over the PIN pad or trick you into tapping a button. They come back as soon as that screen closes, and everywhere else in the app they keep working. This uses a new permission, "Hide other apps' floating windows", which Android grants at install without asking.
- **Lock and PIN screens are hidden from apps that misuse accessibility.** On Android 14 and newer, the same screens are marked sensitive, so only real accessibility tools such as screen readers (TalkBack) can read them, not other apps that use the accessibility API to watch the screen.
- **Stricter requests from other apps.** On Android 16 and newer, other apps can only open ContactCtrl in the ways it offers (the launcher, opening or adding a contact, picking a contact, opening a .vcf file and "show contact for this number"). A request aimed directly at a part of ContactCtrl that doesn't accept it is now refused by Android.
- **.vcf files must really belong to the app that sends them.** On Android 15 and newer, when another app opens or shares a .vcf file with ContactCtrl, Android first checks that the sending app can read that file itself, and refuses the request if it can't. So no app can use ContactCtrl to read a file it has no access to. Opening .vcf files from your file manager, email or messaging app works as before.

### Project

- **Check a download:** the release notes now list the APK's SHA-256 checksum, and the APK has a signed build provenance attestation: `gh attestation verify ContactCtrl-v0.1.4.apk -R VoidedKN0X/ContactCtrl` proves it was built by this repo's build workflow from the tagged commit. The signing certificate fingerprint in the README still applies.
- **Checked dependencies:** the build now checks every library and Gradle plugin it downloads against the SHA-256 checksums in `gradle/verification-metadata.xml`, and stops if one doesn't match.
- README: the new permission is in the permissions table, with a "Check a download" note and how dependency verification works.

## Project updates (2026-11-05)

### Project

- **Release checks:** from the next release, the release notes list the APK's SHA-256 checksum, and every release APK gets a signed build provenance attestation, so anyone can check with `gh attestation verify` that it was built by this repo's workflow from the tagged commit.
- **Workflow security:** a new zizmor check scans the GitHub Actions workflows on every change to them, and every workflow now starts with no permissions, giving each job only what it needs.
- **Code scanning:** CodeQL scans the code every week and on every app change; results go to the repo's Security tab.
- **Dependency checksums:** a new manual workflow writes the SHA-256 checksums of every library and Gradle plugin the build downloads, ready for the build to check them in the next release.

## v0.1.3 (2026-11-05)

A small security update for the app lock. Contacts and settings are unchanged.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on the lock screen and turn ContactCtrl's app lock off without knowing the PIN. Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is reset. If your phone has no screen lock at all, the reset works as before.

## v0.1.2 (2026-11-05)

A small security update. Contacts, settings and the app lock are unchanged.

### Security

- **.vcf files from other apps only as shared links.** Opening a .vcf file from another app still imports it, but ContactCtrl now only accepts the file as a `content://` link the other app shares with it (which is how file managers, mail and chat apps send files). Plain `file://` paths are refused: ContactCtrl has no storage permission, so such a path could only have pointed into ContactCtrl's own private files.

### Privacy

- **No debug logging in release builds.** Debug, verbose and info messages from the libraries ContactCtrl uses are now stripped from the app, so nothing can end up in the phone's system log. ContactCtrl's own code already logged nothing.

### Project

- The build now also checks that the Gradle wrapper is an official Gradle release before building.
- `.gitignore` also covers `google-services.json`, so it can't be committed by accident.
- README: every permission in the app is listed with its Android name and what it's for, including the "dynamic receiver" permission AndroidX adds, and the Ctrl series list now has all 28 apps.

## v0.1.1 (2026-11-05)

### Fixed

- Opening a contact, a phone number link or a .vcf file from another app while ContactCtrl was fully closed could close the app instead of showing it. It now waits until it's ready and then opens what was asked for.

## v0.1.0 (2026-11-05)

The first release of ContactCtrl: a private, offline contacts app in the Ctrl series, made to replace your phone's contacts app on any Android 13+ phone.

### New

- **Contact list** with letter headers, your favourites on top, and each contact's photo or initials and first phone number. Choose first-name or last-name order and sorting in Settings.
- **Search** across names, nicknames, phone numbers (any part, with or without country code) and email addresses, ignoring accents.
- **Contact page** with big Call, Message and Email buttons; every phone number (tap to call, bubble to text), email, address (opens your maps app), website, birthday and other dates, company, job title, nickname and notes. Long-press any of them to copy it; copied details are hidden from the clipboard preview.
- **Add and edit contacts:** name with prefix, middle name, suffix and nickname; phone numbers, emails and addresses with labels such as mobile and work or your own; company and job title; dates with or without a year; websites; notes; and a photo chosen with Android's photo picker, cropped square and resized on the phone.
- **Careful saving:** only the details you changed are written. Contacts that also exist in messengers like WhatsApp or Signal keep those parts untouched, and contacts only from such apps are shown as read-only.
- **Choose where new contacts are saved:** this phone only, or a sync account such as DAVx⁵ that already holds contacts.
- **Favourites:** star a contact on its page, or several at once; the Favourites tab lists them.
- **Ringtone per contact**, using your phone's ringtone picker.
- **Select several contacts** with a long-press to share, favourite or delete them together.
- **Share a contact** as a .vcf file with the app you pick.
- **Import .vcf files** (vCard 2.1, 3.0 and 4.0, with photos) from Settings or by opening the file from your file manager. Shows what's in the file first, and skips contacts you already have.
- **Export all contacts** to one .vcf file wherever you choose.
- **Works with your other apps:** "Add to contacts" (into a new or an existing contact), "Edit contact" and "Show contact" from other apps, returning to the app that asked when you're done; and the contact, phone number, email and address pickers that messengers and other apps open.
- **App lock** with its own PIN (at least 6 digits) and optional fingerprint unlock, also covering the pickers; **Hide in screenshots** and **Hide in recent apps**, both off by default.
- **Ctrl / Signal look** in dark and light, following your phone's theme, with layouts for phones, tablets and foldables.
