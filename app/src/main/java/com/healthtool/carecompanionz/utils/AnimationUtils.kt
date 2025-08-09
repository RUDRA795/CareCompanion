package com.healthtool.carecompanionz.utils

import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.healthtool.carecompanionz.R

object AnimationUtils {
    
    /**
     * Start a pulse animation on the given view
     * @param view The view to animate
     * @param repeatCount Number of times to repeat the animation (default: infinite)
     * @param duration Duration of each pulse in milliseconds (default: 600ms)
     */
    fun startPulseAnimation(view: View, repeatCount: Int = Animation.INFINITE, duration: Long = 600) {
        val animation = AnimationUtils.loadAnimation(view.context, R.anim.pulse_animation)
        animation.duration = duration
        animation.repeatCount = repeatCount
        view.startAnimation(animation)
    }
    
    /**
     * Stop any ongoing animation on the view
     * @param view The view to stop animation on
     */
    fun stopAnimation(view: View) {
        view.clearAnimation()
    }
}
