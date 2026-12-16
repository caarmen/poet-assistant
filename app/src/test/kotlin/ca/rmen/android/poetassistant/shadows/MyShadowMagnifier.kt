package ca.rmen.android.poetassistant.shadows

import android.widget.Magnifier
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

@Implements(Magnifier::class)
class MyShadowMagnifier {
    @Implementation fun show(sourceCenterX: Float, sourceCenterY: Float) {}

    @Implementation
    fun show(
        sourceCenterX: Float,
        sourceCenterY: Float,
        magnifierCenterX: Float,
        magnifierCenterY: Float,
    ) {}

    @Implementation fun update() {}

    @Implementation fun dismiss() {}
}
