package com.picmorrow.feature.camera.data

import android.content.Context
import android.content.SharedPreferences
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class CameraPermissionRequestTrackerTest {
    private val context = Mockito.mock(Context::class.java)
    private val applicationContext = Mockito.mock(Context::class.java)
    private val preferences = Mockito.mock(SharedPreferences::class.java)
    private val editor = Mockito.mock(SharedPreferences.Editor::class.java)

    init {
        Mockito.`when`(context.applicationContext).thenReturn(applicationContext)
        Mockito.`when`(applicationContext.getSharedPreferences("camera_permission", Context.MODE_PRIVATE))
            .thenReturn(preferences)
        Mockito.`when`(preferences.edit()).thenReturn(editor)
        Mockito.`when`(editor.putBoolean(Mockito.anyString(), Mockito.anyBoolean())).thenReturn(editor)
    }

    @Test
    fun reportsNotRequestedUntilStored() {
        Mockito.`when`(preferences.getBoolean("has_requested", false)).thenReturn(false)

        assertFalse(CameraPermissionRequestTracker(context).hasRequestedPermission())
    }

    @Test
    fun reportsRequestedWhenStored() {
        Mockito.`when`(preferences.getBoolean("has_requested", false)).thenReturn(true)

        assertTrue(CameraPermissionRequestTracker(context).hasRequestedPermission())
    }

    @Test
    fun markPermissionRequestedPersistsFlagAsynchronously() {
        CameraPermissionRequestTracker(context).markPermissionRequested()

        Mockito.verify(editor).putBoolean("has_requested", true)
        Mockito.verify(editor).apply()
        Mockito.verify(editor, Mockito.never()).commit()
    }

    @Test
    fun usesApplicationContextPreferences() {
        CameraPermissionRequestTracker(context)

        Mockito.verify(applicationContext).getSharedPreferences("camera_permission", Context.MODE_PRIVATE)
        Mockito.verify(context, Mockito.never()).getSharedPreferences(Mockito.anyString(), Mockito.anyInt())
    }
}
