package dev.practicejournal.theme

import androidx.compose.ui.graphics.Color

// Primitives (spec §4.7, layer 1). This is the only file with hex values, and they
// are private: everything else uses the role tokens below through AppTheme.colors.
// A lower step is lighter.

private val NeutralWhite = Color(0xFFFFFFFF)

private val Cream50 = Color(0xFFFFFBF0)
private val Cream100 = Color(0xFFFBF3E3)

private val Sand200 = Color(0xFFF0E4C8)
private val Sand300 = Color(0xFFC2B69E)

private val Stone500 = Color(0xFF857A66)
private val Stone700 = Color(0xFF6B5D45)

private val Umber800 = Color(0xFF44382A)
private val Umber900 = Color(0xFF2A2113)
private val Umber950 = Color(0xFF1C1710)

private val Gold100 = Color(0xFFFCEFC9)
private val Gold300 = Color(0xFFF5CD72)
private val Gold400 = Color(0xFFF2BE4A)
private val Gold500 = Color(0xFFE0A526)
private val Gold700 = Color(0xFFB57C0C)
private val Gold800 = Color(0xFF8A5A00)
private val Gold900 = Color(0xFF4A3A18)

private val Lotus100 = Color(0xFFFBC4D1)
private val Lotus200 = Color(0xFFF8AEC0)
private val Lotus300 = Color(0xFFF59AB0)
private val Lotus400 = Color(0xFFEC7F99)
private val Lotus500 = Color(0xFFE36D8A)

private val Leaf300 = Color(0xFF7CC48A)
private val Leaf600 = Color(0xFF4E9A5B)

private val Red100 = Color(0xFFFDE8E1)
private val Red300 = Color(0xFFF08C76)
private val Red700 = Color(0xFFB8361F)
private val Red900 = Color(0xFF45261F)

// Role tokens → primitives, one column of the spec's §4.7 table each.

internal val LightAppColors = AppColors(
    background = Cream50,
    surface = NeutralWhite,
    border = Sand200,
    textPrimary = Umber900,
    textSecondary = Stone700,
    accent = Gold500,
    onAccent = Umber900,
    accentText = Gold800,
    accentContainer = Gold100,
    lotusPetal = Lotus500,
    lotusPetalMid = Lotus400,
    lotusPetalFront = Lotus300,
    goldLotusBase = Gold700,
    goldLotusTip = Gold400,
    lotusLeaf = Leaf600,
    statusRecorded = Stone500,
    statusMissing = Red700,
    specialDate = Red700,
    specialDateContainer = Red100,
    warning = Red700,
    warningContainer = Red100,
    isDark = false,
)

internal val DarkAppColors = AppColors(
    background = Umber950,
    surface = Umber900,
    border = Umber800,
    textPrimary = Cream100,
    textSecondary = Sand300,
    accent = Gold400,
    onAccent = Umber950,
    accentText = Gold300,
    accentContainer = Gold900,
    lotusPetal = Lotus300,
    lotusPetalMid = Lotus200,
    lotusPetalFront = Lotus100,
    goldLotusBase = Gold500,
    goldLotusTip = Gold300,
    lotusLeaf = Leaf300,
    statusRecorded = Stone500,
    statusMissing = Red300,
    specialDate = Red300,
    specialDateContainer = Red900,
    warning = Red300,
    warningContainer = Red900,
    isDark = true,
)
