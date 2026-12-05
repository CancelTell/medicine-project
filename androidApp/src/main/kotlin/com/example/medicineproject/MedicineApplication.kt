package com.example.medicineproject

import android.app.Application
import com.example.medicineproject.data.store.AndroidStoreContext

class MedicineApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidStoreContext.value = applicationContext
    }
}
