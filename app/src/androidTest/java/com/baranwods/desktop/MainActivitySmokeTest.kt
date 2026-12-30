package com.baranwods.desktop

import android.content.Intent
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {
    @Test
    fun launcherActivityStartsAndCreatesContent() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertNotNull(content)
                assertTrue(content.childCount > 0)
            }
        }
    }

    @Test
    fun mainActivityIsRegisteredAsHomeLauncher() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val activities = context.packageManager.queryIntentActivities(
            homeIntent,
            PackageManager.MATCH_ALL
        )

        assertTrue(
            "MainActivity must be discoverable as an Android HOME activity",
            activities.any {
                it.activityInfo.packageName == context.packageName &&
                    it.activityInfo.name.endsWith("MainActivity")
            }
        )
    }
}
