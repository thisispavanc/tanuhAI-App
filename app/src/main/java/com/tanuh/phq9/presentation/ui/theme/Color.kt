package com.tanuh.phq9.presentation.ui.theme

import androidx.compose.ui.graphics.Color

// 🎨 Calming Blue + Soft Yellow Wellness Theme

// Primary Colors
val DeepCalmBlue = Color(0xFF3A6EA5)      // Primary Brand Color
val SoothingYellow = Color(0xFFF2C94C)     // Secondary / CTA

// Background & Surface
val OffWhite = Color(0xFFFAFAFA)           // Background Light
val CloudGray = Color(0xFFF2F4F7)          // Surface / Card Background
val BackgroundGradientStart = Color(0xFF3A6EA5)  // Deep Calm Blue
val BackgroundGradientEnd = Color(0xFF4F8BCB)    // Lighter blue for gradient

// Text Colors
val Charcoal = Color(0xFF1A1A1A)           // Text Primary
val SlateGray = Color(0xFF4A4A4A)          // Text Secondary

// Semantic Colors
val SuccessGreen = Color(0xFF2ECC71)       // Success
val SoftRed = Color(0xFFE57373)            // Error
val LightGray = Color(0xFFE0E0E0)          // Border/Subtle Lines

// PHQ-9 Result Category Colors
val ScoreMinimal = Color(0xFF2ECC71)       // Green - Minimal/None (0-4)
val ScoreMild = Color(0xFFF2C94C)          // Soft Yellow - Mild (5-9)  
val ScoreModerate = Color(0xFFFFA629)      // Orange - Moderate (10-14)
val ScoreModeratelySevere = Color(0xFFFF7043) // Deep Orange - Moderately Severe (15-19)
val ScoreSevere = Color(0xFFE84A5F)        // Soft Red - Severe (20-27)

// Additional UI Colors
val AccentBlue = Color(0xFF5B8DC6)         // For active states
val DisabledGray = Color(0xFFBDBDBD)       // Disabled elements

// Gradient colors for login/welcome screens
val GradientStart = DeepCalmBlue
val GradientEnd = Color(0xFF4F8BCB)

// Legacy compatibility - map old names to new theme
val VibrantPurple80 = CloudGray
val VibrantBlue80 = Color(0xFFB3D4E5)
val VibrantPink80 = Color(0xFFF5E6CC)

val VibrantPurple40 = DeepCalmBlue
val VibrantBlue40 = AccentBlue
val VibrantPink40 = SoothingYellow

val Purple80 = VibrantPurple80
val PurpleGrey80 = VibrantBlue80
val Pink80 = VibrantPink80

val Purple40 = VibrantPurple40
val PurpleGrey40 = VibrantBlue40
val Pink40 = VibrantPink40
