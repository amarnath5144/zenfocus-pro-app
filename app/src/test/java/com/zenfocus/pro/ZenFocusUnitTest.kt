package com.zenfocus.pro

import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.ui.screens.formatTimer
import org.junit.Assert.assertEquals
import org.junit.Test

class ZenFocusUnitTest {

    @Test
    fun `formatTimer formats minutes and seconds cleanly`() {
        assertEquals("25:00", formatTimer(1500))
        assertEquals("00:59", formatTimer(59))
        assertEquals("00:00", formatTimer(-5))
    }

    @Test
    fun `theme and sound fallbacks resolve cleanly`() {
        assertEquals(SanataniThemeMode.SACRED_OM, SanataniThemeMode.fromId("unknown"))
        assertEquals(AmbientSound.OM_CHANTING, AmbientSound.fromId("unknown"))
    }
}
