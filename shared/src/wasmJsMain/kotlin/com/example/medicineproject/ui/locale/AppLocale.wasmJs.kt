package com.example.medicineproject.ui.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale

actual object LocalAppLocale {
    private val locale = staticCompositionLocalOf { Locale.current }

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        setLanguage(value)
        return locale.provides(Locale.current)
    }
}

private fun setLanguage(value: String?): Unit =
    js("(() => { if (window.__medicineLocale !== value) { window.__medicineLocale = value; window.dispatchEvent(new Event('languagechange')); } })()")
