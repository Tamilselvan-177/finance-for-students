package com.hackandslash.financeforstudent.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Design System Colors - Light
val BackgroundLight = Color(0xFFF5EDE0)
val CardBackgroundLight = Color(0xFFFDF8F2)
val Surface2Light = Color(0xFFEDE3D4)
val Surface3Light = Color(0xFFE4D6C4)
val BorderLight = Color(0xFFDFD0BC)
val Border2Light = Color(0xFFC9B89F)

// Design System Colors - Dark
val BackgroundDark = Color(0xFF0F0E17)
val CardBackgroundDark = Color(0xFF1A1828)
val Surface2Dark = Color(0xFF221F35)
val Surface3Dark = Color(0xFF2A2740)
val BorderDark = Color(0x338B5CF6) // rgba(139,92,246,.2)
val Border2Dark = Color(0x668B5CF6) // rgba(139,92,246,.4)

// Zone 1: Rose
val RosePrimary = Color(0xFFA05060)
val Rose2 = Color(0xFFC4788A)
val Rose3 = Color(0xFFF2D4DA)
val Rose4 = Color(0xFFFDF0F2)

// Zone 2: Gold
val GoldPrimary = Color(0xFF8A6420)
val Gold2 = Color(0xFFB88A3A)
val Gold3 = Color(0xFFF0D898)
val Gold4 = Color(0xFFFDF6E0)

// Zone 3: Teal
val TealPrimary = Color(0xFF3D7D78)
val Teal2 = Color(0xFF5A9E98)
val Teal3 = Color(0xFFC6E8E5)
val Teal4 = Color(0xFFEEF8F7)

// Zone 4: Plum
val PlumPrimary = Color(0xFF5E4A7A)
val Plum2 = Color(0xFF806AA0)
val Plum3 = Color(0xFFDDD4EE)
val Plum4 = Color(0xFFF4F0FA)

// Dark Theme Specific Purple
val PurpleDark = Color(0xFF8B5CF6)
val Purple2Dark = Color(0xFFA78BFA)
val Purple3Dark = Color(0xFFC4B5FD)

// Feedback Colors
val GreenSuccess = Color(0xFF10B981)
val RedError = Color(0xFFEF4444)
val BlueInfo = Color(0xFF3B82F6)
val PinkAccent = Color(0xFFEC4899)

// Text Colors
val InkPrimary = Color(0xFF2C1F14)
val InkSecondary = Color(0xFF6B5344)
val InkHint = Color(0xFFA8907C)

val TextWhite = Color(0xFFF0EEF8)
val TextGray = Color(0xFFA8A4C0)
val TextDarkGray = Color(0xFF6B6882)

data class FinanceColors(
    val bg: Color,
    val bg2: Color,
    val bg3: Color,
    val bg4: Color,
    val border: Color,
    val border2: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val rose: Color,
    val rose2: Color,
    val rose3: Color,
    val rose4: Color,
    val gold: Color,
    val gold2: Color,
    val gold3: Color,
    val gold4: Color,
    val teal: Color,
    val teal2: Color,
    val teal3: Color,
    val teal4: Color,
    val plum: Color,
    val plum2: Color,
    val plum3: Color,
    val plum4: Color,
)

val LightFinanceColors = FinanceColors(
    bg = BackgroundLight,
    bg2 = CardBackgroundLight,
    bg3 = Surface2Light,
    bg4 = Surface3Light,
    border = BorderLight,
    border2 = Border2Light,
    ink = InkPrimary,
    ink2 = InkSecondary,
    ink3 = InkHint,
    rose = RosePrimary,
    rose2 = Rose2,
    rose3 = Rose3,
    rose4 = Rose4,
    gold = GoldPrimary,
    gold2 = Gold2,
    gold3 = Gold3,
    gold4 = Gold4,
    teal = TealPrimary,
    teal2 = Teal2,
    teal3 = Teal3,
    teal4 = Teal4,
    plum = PlumPrimary,
    plum2 = Plum2,
    plum3 = Plum3,
    plum4 = Plum4,
)

val DarkFinanceColors = FinanceColors(
    bg = BackgroundDark,
    bg2 = CardBackgroundDark,
    bg3 = Surface2Dark,
    bg4 = Surface3Dark,
    border = BorderDark,
    border2 = Border2Dark,
    ink = TextWhite,
    ink2 = TextGray,
    ink3 = TextDarkGray,
    rose = RosePrimary,
    rose2 = Rose2,
    rose3 = Rose3,
    rose4 = Rose4,
    gold = GoldPrimary,
    gold2 = Gold2,
    gold3 = Gold3,
    gold4 = Gold4,
    teal = TealPrimary,
    teal2 = Teal2,
    teal3 = Teal3,
    teal4 = Teal4,
    plum = PlumPrimary,
    plum2 = Plum2,
    plum3 = Plum3,
    plum4 = Plum4,
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }
