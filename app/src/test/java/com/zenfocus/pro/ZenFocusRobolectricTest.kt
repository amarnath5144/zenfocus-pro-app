package com.zenfocus.pro

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.service.GuardStatusHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ZenFocusRobolectricTest {

    @Test
    fun `app name and package match ZenFocus Pro`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ZenFocus Pro", context.getString(R.string.app_name))
        assertEquals("com.zenfocus.pro", context.packageName)
    }

    @Test
    fun `om chanting is first and default ambient sound`() {
        assertEquals(AmbientSound.OM_CHANTING, AmbientSound.entries.first())
        assertEquals(AmbientSound.OM_CHANTING, AmbientSound.fromId(null))
        assertTrue(AmbientSound.OM_CHANTING.title.contains("Om Chanting"))
    }

    @Test
    fun `protected system and own packages are never blocked`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(GuardStatusHelper.isProtectedSystemOrLauncherPackage(context, "com.zenfocus.pro"))
        assertTrue(GuardStatusHelper.isProtectedSystemOrLauncherPackage(context, "com.android.systemui"))
        assertTrue(GuardStatusHelper.isProtectedSystemOrLauncherPackage(context, "com.android.settings"))
        assertFalse(GuardStatusHelper.isProtectedSystemOrLauncherPackage(context, "com.social.distraction"))
    }
}
