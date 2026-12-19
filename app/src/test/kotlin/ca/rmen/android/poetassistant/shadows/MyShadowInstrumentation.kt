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
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowInstrumentation
import org.robolectric.util.ReflectionHelpers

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
        // If this is an activity launching an intent to the same activity, pass the intent to
        // the activity in onNewIntent.
        if (who != null && intent != null && target != null && requestCode < 0) {
            getIntentActivityClassName(who, intent)?.let { intentActivityClassName ->
                if (intentActivityClassName == target.javaClass.name) {
                    ReflectionHelpers.callInstanceMethod<Activity>(
                        target,
                        "onNewIntent",
                        ReflectionHelpers.ClassParameter(Intent::class.java, intent),
                    )
                }
            }
        }
        return result
    }

    private fun getIntentActivityClassName(context: Context, intent: Intent): String? {
        val activityInfo = context.packageManager?.resolveActivity(intent, 0)?.activityInfo
        return activityInfo?.targetActivity ?: activityInfo?.name
    }
}
