package com.example.adopet

import android.app.Activity
import android.content.Intent

// Bu fonksiyon sayesinde artık uzun uzun kod yazmayacağız
fun Activity.startActivityWithAnimation(targetActivity: Class<*>) {
    val intent = Intent(this, targetActivity)
    startActivity(intent)
    // İleri gitme animasyonu (Sağdan gir, Sola çık)
    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
}

// Geri tuşuna basıldığında çalışacak animasyon fonksiyonu
fun Activity.finishWithAnimation() {
    finish()
    // Geri dönme animasyonu (Soldan gir, Sağa çık)
    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
}