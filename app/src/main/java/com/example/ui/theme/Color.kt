package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.NoteColorKey

// Brand & Editorial Wax-Tablet Palette (Light)
val ParchmentBackground = Color(0xFFFBF6EE)
val ParchmentSurface = Color(0xFFF5EEE2)
val ParchmentSurfaceHigh = Color(0xFFEEE4D3)
val ParchmentCard = Color(0xFFFFFCF7)
val InkPrimary = Color(0xFF231C16)
val InkSecondary = Color(0xFF5D5045)
val OutlineWarm = Color(0xFFD9CBB8)
val OutlineSubtle = Color(0xFFE7DDD0)

val TerracottaPrimary = Color(0xFFA84A28)
val TerracottaOnPrimary = Color(0xFFFFF8F5)
val TerracottaContainer = Color(0xFFFFDFD1)
val TerracottaOnContainer = Color(0xFF421605)

val BeeswaxSecondary = Color(0xFFB8862D)
val BeeswaxOnSecondary = Color(0xFFFFFFFF)
val BeeswaxContainer = Color(0xFFFCE9BC)
val BeeswaxOnContainer = Color(0xFF3A2802)

val SageTertiary = Color(0xFF4F6F52)
val SageOnTertiary = Color(0xFFFFFFFF)
val SageContainer = Color(0xFFD7E8D6)
val SageOnContainer = Color(0xFF142B17)

val ErrorClay = Color(0xFFB3261E)
val ErrorContainerLight = Color(0xFFF9DEDC)

// Brand & Editorial Wax-Tablet Palette (Dark - Slate Wax)
val SlateWaxBackground = Color(0xFF191612)
val SlateWaxSurface = Color(0xFF221D18)
val SlateWaxSurfaceHigh = Color(0xFF2D2720)
val SlateWaxCard = Color(0xFF25201A)
val IvoryInk = Color(0xFFF3EAE0)
val IvoryInkSecondary = Color(0xFFC5B6A6)
val OutlineDark = Color(0xFF4C4136)
val OutlineDarkSubtle = Color(0xFF383027)

val TerracottaDarkPrimary = Color(0xFFFFB59A)
val TerracottaDarkOnPrimary = Color(0xFF5A210B)
val TerracottaDarkContainer = Color(0xFF7D3418)
val TerracottaDarkOnContainer = Color(0xFFFFDFD1)

val BeeswaxDarkSecondary = Color(0xFFE9C36B)
val BeeswaxDarkOnSecondary = Color(0xFF3F2E00)
val BeeswaxDarkContainer = Color(0xFF5A4309)
val BeeswaxDarkOnContainer = Color(0xFFFCE9BC)

val SageDarkTertiary = Color(0xFFA6CBA8)
val SageDarkOnTertiary = Color(0xFF1C351F)
val SageDarkContainer = Color(0xFF314D34)
val SageDarkOnContainer = Color(0xFFD7E8D6)

data class NotePigmentPalette(
    val lightBg: Color,
    val lightBorder: Color,
    val darkBg: Color,
    val darkBorder: Color,
    val swatchLight: Color
)

fun NoteColorKey.palette(): NotePigmentPalette = when (this) {
    NoteColorKey.PARCHMENT -> NotePigmentPalette(
        lightBg = ParchmentCard,
        lightBorder = OutlineWarm,
        darkBg = SlateWaxCard,
        darkBorder = OutlineDark,
        swatchLight = Color(0xFFFFFCF7)
    )
    NoteColorKey.HONEY -> NotePigmentPalette(
        lightBg = Color(0xFFFAF0CE),
        lightBorder = Color(0xFFE2CE8E),
        darkBg = Color(0xFF3C321A),
        darkBorder = Color(0xFF6B5929),
        swatchLight = Color(0xFFEED589)
    )
    NoteColorKey.TERRACOTTA -> NotePigmentPalette(
        lightBg = Color(0xFFFBE1D3),
        lightBorder = Color(0xFFE5B49C),
        darkBg = Color(0xFF42271D),
        darkBorder = Color(0xFF734433),
        swatchLight = Color(0xFFE8B093)
    )
    NoteColorKey.SAGE -> NotePigmentPalette(
        lightBg = Color(0xFFE2ECDF),
        lightBorder = Color(0xFFBBD0B7),
        darkBg = Color(0xFF233226),
        darkBorder = Color(0xFF425D46),
        swatchLight = Color(0xFFB5CFAF)
    )
    NoteColorKey.SLATE -> NotePigmentPalette(
        lightBg = Color(0xFFDCE6EE),
        lightBorder = Color(0xFFB2C7D6),
        darkBg = Color(0xFF202D38),
        darkBorder = Color(0xFF3D556A),
        swatchLight = Color(0xFFAEC5D8)
    )
    NoteColorKey.LAVENDER -> NotePigmentPalette(
        lightBg = Color(0xFFE8E0EE),
        lightBorder = Color(0xFFCBBAD6),
        darkBg = Color(0xFF2E2438),
        darkBorder = Color(0xFF534167),
        swatchLight = Color(0xFFCBB5DC)
    )
    NoteColorKey.SAND -> NotePigmentPalette(
        lightBg = Color(0xFFEDE2D4),
        lightBorder = Color(0xFFD3C0AA),
        darkBg = Color(0xFF332B23),
        darkBorder = Color(0xFF5A4C3E),
        swatchLight = Color(0xFFD6BFA3)
    )
    NoteColorKey.ROSE -> NotePigmentPalette(
        lightBg = Color(0xFFF4DFE3),
        lightBorder = Color(0xFFDFBAC1),
        darkBg = Color(0xFF3B242A),
        darkBorder = Color(0xFF693F4A),
        swatchLight = Color(0xFFE2B5BF)
    )
}
