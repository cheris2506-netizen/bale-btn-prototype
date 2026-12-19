package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BaleLightColorScheme = lightColorScheme(
  primary = BtnBlue,
  onPrimary = Color.White,
  primaryContainer = BtnLightBlue,
  onPrimaryContainer = BtnDeepNavy,
  secondary = BtnSecondaryBlue,
  onSecondary = Color.White,
  secondaryContainer = BtnIceBlue,
  onSecondaryContainer = BtnDeepNavy,
  tertiary = BtnRed,
  onTertiary = Color.White,
  tertiaryContainer = BtnRedSoft,
  onTertiaryContainer = BtnRed,
  background = BaleBackground,
  onBackground = BaleTextPrimary,
  surface = BaleSurface,
  onSurface = BaleTextPrimary,
  surfaceVariant = BaleSurfaceVariant,
  onSurfaceVariant = BaleTextSecondary,
  outline = BaleBorder,
  outlineVariant = BaleDivider,
  error = BaleDanger,
  onError = Color.White,
  errorContainer = BaleDangerSoft,
  onErrorContainer = BaleDanger,
)

val BaleShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun BaleTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = BaleLightColorScheme,
    typography = BaleTypography,
    shapes = BaleShapes,
    content = content,
  )
}
