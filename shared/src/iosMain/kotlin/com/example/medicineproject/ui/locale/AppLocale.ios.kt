package com.example.medicineproject.ui.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

actual object LocalAppLocale {
    private val systemLanguage = NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"
    private val locale = staticCompositionLocalOf { systemLanguage }

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        if (value == null) NSUserDefaults.standardUserDefaults.removeObjectForKey("AppleLanguages")
        else NSUserDefaults.standardUserDefaults.setObject(listOf(value), forKey = "AppleLanguages")
        return locale.provides(value ?: systemLanguage)
    }
}
