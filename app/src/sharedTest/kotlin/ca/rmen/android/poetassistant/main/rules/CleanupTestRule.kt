package ca.rmen.android.poetassistant.main.rules

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class CleanupTestRule : TestRule {
    override fun apply(
        base: Statement?,
        description: Description?
    ): Statement {

        return object : Statement() {
            override fun evaluate() {
                try {
                    ActivityTestRules.beforeActivityLaunched(ApplicationProvider.getApplicationContext<Application>())
                    base?.evaluate()
                } finally {
                    ActivityTestRules.afterActivityFinished(ApplicationProvider.getApplicationContext<Application>())
                }
            }
        }
    }
}