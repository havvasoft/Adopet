package com.example.adopet

import android.app.Activity
import android.content.Intent

fun Activity.startActivityWithAnimation(targetActivity: Class<*>) {
    val intent = Intent(this, targetActivity)
    startActivity(intent)
    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
}

fun Activity.finishWithAnimation() {
    finish()
    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
}