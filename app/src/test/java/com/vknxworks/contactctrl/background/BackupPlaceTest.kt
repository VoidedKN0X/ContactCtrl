package com.vknxworks.contactctrl.background

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** An older backup may be the only copy of the contacts: it only goes for one that has them too. */
class BackupPlaceTest {
    @Test fun anEmptyBackupReplacesNothing() {
        assertFalse(BackupScheduler.mayPrune(0, 0))
        assertFalse(BackupScheduler.mayPrune(0, 300))
    }

    @Test fun oneThatMissesManyReplacesNothing() {
        assertFalse(BackupScheduler.mayPrune(89, 100))
        assertTrue(BackupScheduler.mayPrune(90, 100))
        assertTrue(BackupScheduler.mayPrune(1, 1))
    }
}
