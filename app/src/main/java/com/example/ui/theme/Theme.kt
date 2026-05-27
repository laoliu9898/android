package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val CinematicDarkColorScheme = darkColorScheme(
  primary = PrimaryNoir,
  onPrimary = OnPrimaryNoir,
  primaryContainer = PrimaryContainerNoir,
  onPrimaryContainer = OnPrimaryContainerNoir,
  secondary = SecondaryNoir,
  onSecondary = OnSecondaryNoir,
  background = BackgroundNoir,
  onBackground = OnBackgroundNoir,
  surface = SurfaceNoir,
  onSurface = OnSurfaceNoir,
  surfaceVariant = SurfaceVariantNoir,
  onSurfaceVariant = OnBackgroundNoir,
  outline = OutlineNoir,
  outlineVariant = OutlineVariantNoir,
  surfaceTint = SurfaceTintNoir
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark Mode for Cinematic Noir first experience
  dynamicColor: Boolean = false, // Pin our custom cinematic color scheme
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) CinematicDarkColorScheme else CinematicDarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
