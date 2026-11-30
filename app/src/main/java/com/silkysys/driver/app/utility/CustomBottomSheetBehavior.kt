import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior

class CustomBottomSheetBehavior<V : View>(context: Context, attrs: AttributeSet?) :
    BottomSheetBehavior<V>(context, attrs) {

    private val collapseHeight = 100 // Height for collapse state

    override fun onInterceptTouchEvent(parent: CoordinatorLayout, child: V, event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN && state == STATE_EXPANDED) {
            // Check if the touch event is outside the bottom sheet
            val outsideTouchable = event.isTouchEventOutsideView(child)
            if (outsideTouchable) {
                // Collapse the bottom sheet to a specified height
                peekHeight = collapseHeight
                state = STATE_COLLAPSED
                return true // Consume the touch event
            }
        }
        return super.onInterceptTouchEvent(parent, child, event)
    }

    private fun MotionEvent.isTouchEventOutsideView(view: View): Boolean {
        val x = x.toInt()
        val y = y.toInt()
        return x < view.left || x > view.right || y < view.top || y > view.bottom
    }
}