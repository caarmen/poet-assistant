package ca.rmen.android.poetassistant.main.rules

import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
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
                    ActivityTestRules.beforeActivityLaunched(getInstrumentation().targetContext)
                    base?.evaluate()
                } finally {
                    ActivityTestRules.afterActivityFinished(getInstrumentation().targetContext)
                }
            }
        }
    }
}