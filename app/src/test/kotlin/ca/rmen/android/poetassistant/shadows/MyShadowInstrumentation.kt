/*
 * Copyright (c) 2016-present Carmen Alvarez
 *
 * This file is part of Poet Assistant.
 *
 * Poet Assistant is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Poet Assistant is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Poet Assistant.  If not, see <http://www.gnu.org/licenses/>.
 */

package ca.rmen.android.poetassistant.shadows

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.IBinder
import androidx.test.core.app.ActivityScenario
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowInstrumentation

@Implements(value = Instrumentation::class)
class MyShadowInstrumentation : ShadowInstrumentation() {
    @Implementation
    override fun execStartActivity(
        who: Context?,
        contextThread: IBinder?,
        token: IBinder?,
        target: Activity?,
        intent: Intent?,
        requestCode: Int,
        options: Bundle?,
    ): Instrumentation.ActivityResult? {
        val result =
            super.execStartActivity(who, contextThread, token, target, intent, requestCode, options)
        if (intent != null) {
            try {
                // Actually start the next activity.
                val nextActivityScenario =
                    if (requestCode >= 0) ActivityScenario.launchActivityForResult(intent)
                    else
                        ActivityScenario.launch<Activity>(
                            intent,
                        )
                // Prepare cleanup for when this next activity will finish.
                // Set its reference to its scenario and previousActivity, so
                // it can clean them up in its finish() method.
                nextActivityScenario.onActivity {
                    val shadow: MyShadowActivity = Shadow.extract(it)
                    shadow.scenario = nextActivityScenario
                    shadow.previousActivity = Shadow.extract(target)
                }
            } catch (t: Throwable) {
                println("Error launching activity ${t.message}")
            }
        }
        return result
    }
}
