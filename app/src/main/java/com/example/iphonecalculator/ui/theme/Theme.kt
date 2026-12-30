package com.example.iphonecalculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val IPhoneCalculatorColorScheme = darkColorScheme(
    primary = IosOperatorOrange,
    onPrimary = IosWhite,
    secondary = IosFunctionLightGray,
    onSecondary = IosBlack,
    background = IosBlack,
    onBackground = IosWhite,
    surface = IosSurfaceDark,
    onSurface = IosWhite,
    surfaceVariant = IosDigitGray,
    onSurfaceVariant = IosWhite
)

@Composable
fun IPhoneCalculatorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IPhoneCalculatorColorScheme,
        typography = CalculatorTypography,
        content = content
    )
}
