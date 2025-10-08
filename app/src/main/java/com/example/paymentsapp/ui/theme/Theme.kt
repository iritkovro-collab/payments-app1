package com.example.paymentsapp.ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable

private val LightColors = lightColors()

@Composable
fun PaymentsAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors = LightColors, content = content)
}
