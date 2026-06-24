package com.mindsyncai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MindSyncTypography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 32.sp, color = TextPrimary),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 26.sp, color = TextPrimary),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = TextPrimary),
    headlineMedium= TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = TextPrimary),
    titleLarge    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, color = TextPrimary),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextSecondary),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, color = TextPrimary),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = TextSecondary),
    bodySmall     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, color = TextMuted),
    labelLarge    = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TealPrimary),
    labelMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, color = TextSecondary),
    labelSmall    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 10.sp, color = TextMuted),
)
