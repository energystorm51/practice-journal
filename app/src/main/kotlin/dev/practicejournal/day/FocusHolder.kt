package dev.practicejournal.day

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Lets the day screen take focus back from a number box, which removes the cursor and closes
 * the keyboard. The screen holds the focus itself rather than clearing it: a cleared focus can
 * be handed straight back to the first box (Android does this outside touch mode).
 */
class FocusHolder internal constructor(internal val requester: FocusRequester) {
    fun release() {
        requester.requestFocus()
    }
}

@Composable
fun rememberFocusHolder(): FocusHolder = remember { FocusHolder(FocusRequester()) }

/** The screen takes focus when you tap anywhere that isn't a control, then calls [onTap]. */
fun Modifier.holdsFocus(holder: FocusHolder, onTap: () -> Unit = {}): Modifier =
    focusRequester(holder.requester)
        .focusTarget()
        .pointerInput(holder, onTap) {
            detectTapGestures {
                holder.release()
                onTap()
            }
        }
