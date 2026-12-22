package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.data.model.NoteColorKey
import com.example.data.model.NotePalettePreset

data class NotePigmentPalette(
    val lightBg: Color,
    val lightBorder: Color,
    val darkBg: Color,
    val darkBorder: Color,
    val swatchLight: Color
)

/**
 * Neutral frosted-glass tokens calibrated per palette so floating chrome stays calm,
 * high-contrast, and never creates muddy color bleeding over pastel note cards underneath.
 */
data class GlassTokens(
    val lightFill: Color,
    val lightSolidFill: Color,
    val lightRimTop: Color,
    val lightRimBottom: Color,
    val darkFill: Color,
    val darkSolidFill: Color,
    val darkRimTop: Color,
    val darkRimBottom: Color
)

data class CuratedPaletteTheme(
    val preset: NotePalettePreset,
    val lightScheme: ColorScheme,
    val darkScheme: ColorScheme,
    val glass: GlassTokens,
    val previewSwatchesLight: List<Color>,
    val previewSwatchesDark: List<Color>,
    private val pigments: Map<NoteColorKey, NotePigmentPalette>
) {
    fun pigmentFor(key: NoteColorKey): NotePigmentPalette =
        pigments[key] ?: pigments.getValue(NoteColorKey.PARCHMENT)
}

private fun pigment(
    lightBg: Long,
    lightBorder: Long,
    darkBg: Long,
    darkBorder: Long,
    swatchLight: Long = lightBg
) = NotePigmentPalette(
    lightBg = Color(lightBg),
    lightBorder = Color(lightBorder),
    darkBg = Color(darkBg),
    darkBorder = Color(darkBorder),
    swatchLight = Color(swatchLight)
)

private val ClassicPalette = CuratedPaletteTheme(
    preset = NotePalettePreset.CLASSIC,
    lightScheme = lightColorScheme(
        primary = Color(0xFF0B57D0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD3E3FD),
        onPrimaryContainer = Color(0xFF041E49),
        secondary = Color(0xFF4A6278),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD6E4F0),
        onSecondaryContainer = Color(0xFF0B1F30),
        tertiary = Color(0xFF146C2E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFC4EED0),
        onTertiaryContainer = Color(0xFF072711),
        background = Color(0xFFEFF3F7),
        onBackground = Color(0xFF1F1F1F),
        surface = Color(0xFFEFF3F7),
        onSurface = Color(0xFF1F1F1F),
        surfaceVariant = Color(0xFFE8EDF3),
        onSurfaceVariant = Color(0xFF444746),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8FAFC),
        surfaceContainer = Color(0xFFF3F6FC),
        surfaceContainerHigh = Color(0xFFE8EDF3),
        surfaceContainerHighest = Color(0xFFDCE3EC),
        outline = Color(0xFFD3D8DF),
        outlineVariant = Color(0xFFE1E5EB),
        error = Color(0xFFB3261E),
        errorContainer = Color(0xFFF9DEDC)
    ),
    darkScheme = darkColorScheme(
        primary = Color(0xFFA8C7FA),
        onPrimary = Color(0xFF062E6F),
        primaryContainer = Color(0xFF0842A0),
        onPrimaryContainer = Color(0xFFD3E3FD),
        secondary = Color(0xFFBAC8DC),
        onSecondary = Color(0xFF243242),
        secondaryContainer = Color(0xFF344355),
        onSecondaryContainer = Color(0xFFD6E4F0),
        tertiary = Color(0xFF81C995),
        onTertiary = Color(0xFF0A3818),
        tertiaryContainer = Color(0xFF0F5223),
        onTertiaryContainer = Color(0xFFC4EED0),
        background = Color(0xFF131314),
        onBackground = Color(0xFFE3E3E3),
        surface = Color(0xFF131314),
        onSurface = Color(0xFFE3E3E3),
        surfaceVariant = Color(0xFF282A2C),
        onSurfaceVariant = Color(0xFFC4C7C5),
        surfaceContainerLowest = Color(0xFF1B1C1E),
        surfaceContainerLow = Color(0xFF1E1F21),
        surfaceContainer = Color(0xFF282A2C),
        surfaceContainerHigh = Color(0xFF333537),
        surfaceContainerHighest = Color(0xFF3F4245),
        outline = Color(0xFF444746),
        outlineVariant = Color(0xFF2F3133)
    ),
    glass = GlassTokens(
        lightFill = Color(0xD9FFFFFF),
        lightSolidFill = Color(0xFFFFFFFF),
        lightRimTop = Color(0xCCFFFFFF),
        lightRimBottom = Color(0x55C5CDD8),
        darkFill = Color(0xCC1E2024),
        darkSolidFill = Color(0xFF1E2024),
        darkRimTop = Color(0x30FFFFFF),
        darkRimBottom = Color(0x0DFFFFFF)
    ),
    previewSwatchesLight = listOf(Color(0xFFFBF2D5), Color(0xFFD0E7DF), Color(0xFFCAE0EE), Color(0xFFF5D4D0)),
    previewSwatchesDark = listOf(Color(0xFF3E3824), Color(0xFF203832), Color(0xFF1F354A), Color(0xFF452A2C)),
    pigments = mapOf(
        NoteColorKey.PARCHMENT to pigment(0xFFFFFFFF, 0xFFD9DEE5, 0xFF1E1F21, 0xFF3B3E42, 0xFFFFFFFF),
        NoteColorKey.HONEY to pigment(0xFFFBF2D5, 0xFFE8DCB6, 0xFF3E3824, 0xFF595032, 0xFFF2E3AE),
        NoteColorKey.TERRACOTTA to pigment(0xFFF6CFC2, 0xFFE5B9AA, 0xFF4A2D28, 0xFF673F38, 0xFFEBBBA9),
        NoteColorKey.SAGE to pigment(0xFFD0E7DF, 0xFFB7D5CA, 0xFF203832, 0xFF305048, 0xFFB6D9CD),
        NoteColorKey.SLATE to pigment(0xFFCAE0EE, 0xFFB0CCDE, 0xFF1F354A, 0xFF314D69, 0xFFB0CFE3),
        NoteColorKey.LAVENDER to pigment(0xFFDFCFE4, 0xFFCAB7D0, 0xFF382840, 0xFF513B5C, 0xFFCDB8D4),
        NoteColorKey.SAND to pigment(0xFFEAE3D4, 0xFFD8CEBC, 0xFF36322A, 0xFF4E483C, 0xFFDCD3BF),
        NoteColorKey.ROSE to pigment(0xFFF5D4D0, 0xFFE4BEB9, 0xFF452A2C, 0xFF613B3E, 0xFFECBFBA)
    )
)

private val BotanicalPalette = CuratedPaletteTheme(
    preset = NotePalettePreset.BOTANICAL,
    lightScheme = lightColorScheme(
        primary = Color(0xFF2E6248),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCDE5D6),
        onPrimaryContainer = Color(0xFF0B2B1C),
        secondary = Color(0xFF4E6354),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD3E3D6),
        onSecondaryContainer = Color(0xFF122618),
        tertiary = Color(0xFF4F626E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD3E3EC),
        onTertiaryContainer = Color(0xFF0E222D),
        background = Color(0xFFEEF2ED),
        onBackground = Color(0xFF1C211D),
        surface = Color(0xFFEEF2ED),
        onSurface = Color(0xFF1C211D),
        surfaceVariant = Color(0xFFE3E9E2),
        onSurfaceVariant = Color(0xFF424B44),
        surfaceContainerLowest = Color(0xFFFBFCFA),
        surfaceContainerLow = Color(0xFFF4F7F3),
        surfaceContainer = Color(0xFFEBF0EA),
        surfaceContainerHigh = Color(0xFFE2E8E1),
        surfaceContainerHighest = Color(0xFFD7DFD5),
        outline = Color(0xFFC9D2C8),
        outlineVariant = Color(0xFFDCE3DA),
        error = Color(0xFFA83832),
        errorContainer = Color(0xFFF5DCD9)
    ),
    darkScheme = darkColorScheme(
        primary = Color(0xFF93CBA9),
        onPrimary = Color(0xFF0C3622),
        primaryContainer = Color(0xFF1E4C35),
        onPrimaryContainer = Color(0xFFCDE5D6),
        secondary = Color(0xFFB4C8B8),
        onSecondary = Color(0xFF203326),
        secondaryContainer = Color(0xFF334739),
        onSecondaryContainer = Color(0xFFD3E3D6),
        tertiary = Color(0xFFB2CAD6),
        onTertiary = Color(0xFF1C323C),
        tertiaryContainer = Color(0xFF324A55),
        onTertiaryContainer = Color(0xFFD3E3EC),
        background = Color(0xFF111512),
        onBackground = Color(0xFFE1E6E1),
        surface = Color(0xFF111512),
        onSurface = Color(0xFFE1E6E1),
        surfaceVariant = Color(0xFF232924),
        onSurfaceVariant = Color(0xFFB8C2B9),
        surfaceContainerLowest = Color(0xFF171C18),
        surfaceContainerLow = Color(0xFF1B201C),
        surfaceContainer = Color(0xFF232924),
        surfaceContainerHigh = Color(0xFF2D342E),
        surfaceContainerHighest = Color(0xFF384039),
        outline = Color(0xFF424B43),
        outlineVariant = Color(0xFF2B322C)
    ),
    glass = GlassTokens(
        lightFill = Color(0xDCF7FAF6),
        lightSolidFill = Color(0xFFFBFCFA),
        lightRimTop = Color(0xCCFFFFFF),
        lightRimBottom = Color(0x55B8C6B8),
        darkFill = Color(0xCC19201A),
        darkSolidFill = Color(0xFF19201A),
        darkRimTop = Color(0x2AEBF5EB),
        darkRimBottom = Color(0x0DFFFFFF)
    ),
    previewSwatchesLight = listOf(Color(0xFFCFE3D1), Color(0xFFEFE9C9), Color(0xFFC9DCE0), Color(0xFFE6CDB5)),
    previewSwatchesDark = listOf(Color(0xFF213627), Color(0xFF363320), Color(0xFF1F3238), Color(0xFF3D2E22)),
    pigments = mapOf(
        NoteColorKey.PARCHMENT to pigment(0xFFFCFDFA, 0xFFD4DDD2, 0xFF191F1A, 0xFF344036, 0xFFFCFDFA),
        NoteColorKey.HONEY to pigment(0xFFEFE9C9, 0xFFDDD5B0, 0xFF363320, 0xFF4F4B30, 0xFFE5DDB3),
        NoteColorKey.TERRACOTTA to pigment(0xFFE6CDB5, 0xFFD3B69B, 0xFF3D2E22, 0xFF574231, 0xFFDABBA0),
        NoteColorKey.SAGE to pigment(0xFFCFE3D1, 0xFFB5CFB8, 0xFF213627, 0xFF324F3A, 0xFFB8D6BB),
        NoteColorKey.SLATE to pigment(0xFFC9DCE0, 0xFFB0C8CE, 0xFF1F3238, 0xFF304B53, 0xFFB2CDD3),
        NoteColorKey.LAVENDER to pigment(0xFFD6D4E3, 0xFFC0BED1, 0xFF2D2B3B, 0xFF434057, 0xFFC1BED4),
        NoteColorKey.SAND to pigment(0xFFE3DFCE, 0xFFD1CCB7, 0xFF323026, 0xFF4A4738, 0xFFD5D0BA),
        NoteColorKey.ROSE to pigment(0xFFE8CFCE, 0xFFD5B7B6, 0xFF3C292A, 0xFF573B3C, 0xFFDABAB8)
    )
)

private val WarmPaperPalette = CuratedPaletteTheme(
    preset = NotePalettePreset.WARM_PAPER,
    lightScheme = lightColorScheme(
        primary = Color(0xFF8A4E2F),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF0D8C8),
        onPrimaryContainer = Color(0xFF341608),
        secondary = Color(0xFF6B5B4E),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEBE0D5),
        onSecondaryContainer = Color(0xFF251A12),
        tertiary = Color(0xFF536354),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD9E3D7),
        onTertiaryContainer = Color(0xFF122014),
        background = Color(0xFFF5F1EB),
        onBackground = Color(0xFF231F1B),
        surface = Color(0xFFF5F1EB),
        onSurface = Color(0xFF231F1B),
        surfaceVariant = Color(0xFFECE6DD),
        onSurfaceVariant = Color(0xFF524A42),
        surfaceContainerLowest = Color(0xFFFFFDF9),
        surfaceContainerLow = Color(0xFFFAF6F0),
        surfaceContainer = Color(0xFFF1EBE2),
        surfaceContainerHigh = Color(0xFFE8E0D6),
        surfaceContainerHighest = Color(0xFFDDD4C8),
        outline = Color(0xFFD5CBBF),
        outlineVariant = Color(0xFFE3DACF),
        error = Color(0xFFAA312A),
        errorContainer = Color(0xFFF6DCD9)
    ),
    darkScheme = darkColorScheme(
        primary = Color(0xFFE5B79A),
        onPrimary = Color(0xFF47200D),
        primaryContainer = Color(0xFF64351C),
        onPrimaryContainer = Color(0xFFF0D8C8),
        secondary = Color(0xFFCFC0B2),
        onSecondary = Color(0xFF34281E),
        secondaryContainer = Color(0xFF493B2F),
        onSecondaryContainer = Color(0xFFEBE0D5),
        tertiary = Color(0xFFB5C7B4),
        onTertiary = Color(0xFF1F3020),
        tertiaryContainer = Color(0xFF344735),
        onTertiaryContainer = Color(0xFFD9E3D7),
        background = Color(0xFF161412),
        onBackground = Color(0xFFEBE5DE),
        surface = Color(0xFF161412),
        onSurface = Color(0xFFEBE5DE),
        surfaceVariant = Color(0xFF292521),
        onSurfaceVariant = Color(0xFFC8BFB6),
        surfaceContainerLowest = Color(0xFF1E1B18),
        surfaceContainerLow = Color(0xFF221F1B),
        surfaceContainer = Color(0xFF2A2622),
        surfaceContainerHigh = Color(0xFF342F2A),
        surfaceContainerHighest = Color(0xFF3F3933),
        outline = Color(0xFF4E4740),
        outlineVariant = Color(0xFF332E29)
    ),
    glass = GlassTokens(
        lightFill = Color(0xDCFFFBF5),
        lightSolidFill = Color(0xFFFFFDF9),
        lightRimTop = Color(0xD6FFFFFF),
        lightRimBottom = Color(0x55CFC2B3),
        darkFill = Color(0xCC211D19),
        darkSolidFill = Color(0xFF211D19),
        darkRimTop = Color(0x2EFFF5E8),
        darkRimBottom = Color(0x0DFFFFFF)
    ),
    previewSwatchesLight = listOf(Color(0xFFF4E7C9), Color(0xFFECCAB6), Color(0xFFD8E0CF), Color(0xFFF0D5D2)),
    previewSwatchesDark = listOf(Color(0xFF3D3422), Color(0xFF442C22), Color(0xFF283226), Color(0xFF422B2B)),
    pigments = mapOf(
        NoteColorKey.PARCHMENT to pigment(0xFFFFFDF9, 0xFFDFD7CB, 0xFF1F1C19, 0xFF3E3832, 0xFFFFFDF9),
        NoteColorKey.HONEY to pigment(0xFFF4E7C9, 0xFFE2D1AE, 0xFF3D3422, 0xFF594C32, 0xFFEAD9B2),
        NoteColorKey.TERRACOTTA to pigment(0xFFECCAB6, 0xFFD9B39D, 0xFF442C22, 0xFF603F31, 0xFFE2B79E),
        NoteColorKey.SAGE to pigment(0xFFD8E0CF, 0xFFC2CEB6, 0xFF283226, 0xFF3B4A38, 0xFFC4D1B7),
        NoteColorKey.SLATE to pigment(0xFFD2DCE0, 0xFFBCC8CD, 0xFF253035, 0xFF38474E, 0xFFBCCBD1),
        NoteColorKey.LAVENDER to pigment(0xFFDFD3DA, 0xFFCCBCC5, 0xFF362B32, 0xFF4E3F49, 0xFFCEBEC8),
        NoteColorKey.SAND to pigment(0xFFE8DFD1, 0xFFD6CBB9, 0xFF352F27, 0xFF4D4539, 0xFFD9CEBC),
        NoteColorKey.ROSE to pigment(0xFFF0D5D2, 0xFFDDBDB9, 0xFF422B2B, 0xFF5E3E3E, 0xFFE4C0BC)
    )
)

private val CoastalPalette = CuratedPaletteTheme(
    preset = NotePalettePreset.COASTAL,
    lightScheme = lightColorScheme(
        primary = Color(0xFF22577A),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCDE1EE),
        onPrimaryContainer = Color(0xFF072235),
        secondary = Color(0xFF4D6270),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD7E3EA),
        onSecondaryContainer = Color(0xFF10212B),
        tertiary = Color(0xFF2D6A66),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCBE6E3),
        onTertiaryContainer = Color(0xFF062725),
        background = Color(0xFFEDF2F5),
        onBackground = Color(0xFF182026),
        surface = Color(0xFFEDF2F5),
        onSurface = Color(0xFF182026),
        surfaceVariant = Color(0xFFE3EAF0),
        onSurfaceVariant = Color(0xFF414E58),
        surfaceContainerLowest = Color(0xFFFBFEFF),
        surfaceContainerLow = Color(0xFFF4F8FA),
        surfaceContainer = Color(0xFFE9EFF4),
        surfaceContainerHigh = Color(0xFFDFE7ED),
        surfaceContainerHighest = Color(0xFFD4DEE6),
        outline = Color(0xFFC4CFD8),
        outlineVariant = Color(0xFFD9E2E8),
        error = Color(0xFFA93636),
        errorContainer = Color(0xFFF5DCDC)
    ),
    darkScheme = darkColorScheme(
        primary = Color(0xFF96C7E8),
        onPrimary = Color(0xFF082E47),
        primaryContainer = Color(0xFF16425E),
        onPrimaryContainer = Color(0xFFCDE1EE),
        secondary = Color(0xFFB4C6D2),
        onSecondary = Color(0xFF1E303B),
        secondaryContainer = Color(0xFF314450),
        onSecondaryContainer = Color(0xFFD7E3EA),
        tertiary = Color(0xFF92CBC5),
        onTertiary = Color(0xFF083531),
        tertiaryContainer = Color(0xFF194B46),
        onTertiaryContainer = Color(0xFFCBE6E3),
        background = Color(0xFF101519),
        onBackground = Color(0xFFDFE6EB),
        surface = Color(0xFF101519),
        onSurface = Color(0xFFDFE6EB),
        surfaceVariant = Color(0xFF212930),
        onSurfaceVariant = Color(0xFFB6C2CB),
        surfaceContainerLowest = Color(0xFF161C22),
        surfaceContainerLow = Color(0xFF1A2127),
        surfaceContainer = Color(0xFF212930),
        surfaceContainerHigh = Color(0xFF2B343C),
        surfaceContainerHighest = Color(0xFF364049),
        outline = Color(0xFF3F4B55),
        outlineVariant = Color(0xFF29323A)
    ),
    glass = GlassTokens(
        lightFill = Color(0xDCF6FAFC),
        lightSolidFill = Color(0xFFFBFEFF),
        lightRimTop = Color(0xD1FFFFFF),
        lightRimBottom = Color(0x55B3C4D1),
        darkFill = Color(0xCC182026),
        darkSolidFill = Color(0xFF182026),
        darkRimTop = Color(0x2EE6F2FA),
        darkRimBottom = Color(0x0DFFFFFF)
    ),
    previewSwatchesLight = listOf(Color(0xFFC6DAE8), Color(0xFFCBE0DA), Color(0xFFD5D4E8), Color(0xFFF0EAD9)),
    previewSwatchesDark = listOf(Color(0xFF1C3344), Color(0xFF1D3532), Color(0xFF292A40), Color(0xFF343128)),
    pigments = mapOf(
        NoteColorKey.PARCHMENT to pigment(0xFFFBFEFF, 0xFFD2DCE3, 0xFF171E24, 0xFF32404B, 0xFFFBFEFF),
        NoteColorKey.HONEY to pigment(0xFFF0EAD9, 0xFFDDD5BF, 0xFF343128, 0xFF4C483B, 0xFFE5DCC4),
        NoteColorKey.TERRACOTTA to pigment(0xFFE8D3C8, 0xFFD6BCB0, 0xFF3C2D28, 0xFF56413A, 0xFFDCC1B3),
        NoteColorKey.SAGE to pigment(0xFFCBE0DA, 0xFFB2CCC4, 0xFF1D3532, 0xFF2E4D49, 0xFFB3D3C9),
        NoteColorKey.SLATE to pigment(0xFFC6DAE8, 0xFFACC6D8, 0xFF1C3344, 0xFF2E4B61, 0xFFACC9DF),
        NoteColorKey.LAVENDER to pigment(0xFFD5D4E8, 0xFFBEBCD6, 0xFF292A40, 0xFF3D3F5E, 0xFFBFBDE0),
        NoteColorKey.SAND to pigment(0xFFDDE1E3, 0xFFC7CED1, 0xFF2A3034, 0xFF3F484E, 0xFFCBD2D6),
        NoteColorKey.ROSE to pigment(0xFFE5D2D8, 0xFFD2BAC2, 0xFF392931, 0xFF523C47, 0xFFD8BDC6)
    )
)

private val MonoPalette = CuratedPaletteTheme(
    preset = NotePalettePreset.MONO,
    lightScheme = lightColorScheme(
        primary = Color(0xFF363940),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDDE0E6),
        onPrimaryContainer = Color(0xFF14161A),
        secondary = Color(0xFF5C6068),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE5E7EB),
        onSecondaryContainer = Color(0xFF1B1D21),
        tertiary = Color(0xFF4D5855),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFDCE3E1),
        onTertiaryContainer = Color(0xFF131A18),
        background = Color(0xFFF2F2F4),
        onBackground = Color(0xFF18191B),
        surface = Color(0xFFF2F2F4),
        onSurface = Color(0xFF18191B),
        surfaceVariant = Color(0xFFE8E9EC),
        onSurfaceVariant = Color(0xFF4B4E54),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8F8F9),
        surfaceContainer = Color(0xFFEEEEF0),
        surfaceContainerHigh = Color(0xFFE6E7EA),
        surfaceContainerHighest = Color(0xFFDADCE0),
        outline = Color(0xFFCCCFD5),
        outlineVariant = Color(0xFFDFDFE3),
        error = Color(0xFFB3261E),
        errorContainer = Color(0xFFF9DEDC)
    ),
    darkScheme = darkColorScheme(
        primary = Color(0xFFC8CDD6),
        onPrimary = Color(0xFF1A1C20),
        primaryContainer = Color(0xFF32363E),
        onPrimaryContainer = Color(0xFFE8EAF0),
        secondary = Color(0xFFB6BAC2),
        onSecondary = Color(0xFF23252A),
        secondaryContainer = Color(0xFF383B42),
        onSecondaryContainer = Color(0xFFE2E4E8),
        tertiary = Color(0xFFB4C0BC),
        onTertiary = Color(0xFF1D2623),
        tertiaryContainer = Color(0xFF313B38),
        onTertiaryContainer = Color(0xFFDCE3E1),
        background = Color(0xFF111113),
        onBackground = Color(0xFFE6E7EA),
        surface = Color(0xFF111113),
        onSurface = Color(0xFFE6E7EA),
        surfaceVariant = Color(0xFF222326),
        onSurfaceVariant = Color(0xFFBDC0C6),
        surfaceContainerLowest = Color(0xFF18191B),
        surfaceContainerLow = Color(0xFF1C1D20),
        surfaceContainer = Color(0xFF242529),
        surfaceContainerHigh = Color(0xFF2E3035),
        surfaceContainerHighest = Color(0xFF393C42),
        outline = Color(0xFF45484F),
        outlineVariant = Color(0xFF2C2E33)
    ),
    glass = GlassTokens(
        lightFill = Color(0xDFFFFFFF),
        lightSolidFill = Color(0xFFFFFFFF),
        lightRimTop = Color(0xDCFFFFFF),
        lightRimBottom = Color(0x55C0C2C8),
        darkFill = Color(0xCC1C1D21),
        darkSolidFill = Color(0xFF1C1D21),
        darkRimTop = Color(0x2EFFFFFF),
        darkRimBottom = Color(0x0DFFFFFF)
    ),
    previewSwatchesLight = listOf(Color(0xFFFFFFFF), Color(0xFFF1EFEA), Color(0xFFE4E8EC), Color(0xFFE5E8E4)),
    previewSwatchesDark = listOf(Color(0xFF191A1D), Color(0xFF272623), Color(0xFF21262B), Color(0xFF222723)),
    pigments = mapOf(
        NoteColorKey.PARCHMENT to pigment(0xFFFFFFFF, 0xFFD9DBDF, 0xFF191A1D, 0xFF36383E, 0xFFFFFFFF),
        NoteColorKey.HONEY to pigment(0xFFF1EFEA, 0xFFDDD9D0, 0xFF272623, 0xFF403E38, 0xFFE5E1D8),
        NoteColorKey.TERRACOTTA to pigment(0xFFECE7E3, 0xFFD8D0CA, 0xFF2B2523, 0xFF453C39, 0xFFDFD7D1),
        NoteColorKey.SAGE to pigment(0xFFE5E8E4, 0xFFD0D5CF, 0xFF222723, 0xFF38403A, 0xFFD5DBD4),
        NoteColorKey.SLATE to pigment(0xFFE4E8EC, 0xFFCDD4DA, 0xFF21262B, 0xFF374048, 0xFFD2DAE1),
        NoteColorKey.LAVENDER to pigment(0xFFE7E5EB, 0xFFD3D0D9, 0xFF25242B, 0xFF3D3B46, 0xFFD8D5E0),
        NoteColorKey.SAND to pigment(0xFFE8E6E1, 0xFFD4D1CA, 0xFF262522, 0xFF3E3C37, 0xFFDBD8D0),
        NoteColorKey.ROSE to pigment(0xFFECE5E7, 0xFFD8CFD2, 0xFF2B2427, 0xFF44393E, 0xFFDFD5D8)
    )
)

val AllCuratedPalettes: List<CuratedPaletteTheme> = listOf(
    ClassicPalette,
    BotanicalPalette,
    WarmPaperPalette,
    CoastalPalette,
    MonoPalette
)

fun NotePalettePreset.themeDefinition(): CuratedPaletteTheme = when (this) {
    NotePalettePreset.CLASSIC -> ClassicPalette
    NotePalettePreset.BOTANICAL -> BotanicalPalette
    NotePalettePreset.WARM_PAPER -> WarmPaperPalette
    NotePalettePreset.COASTAL -> CoastalPalette
    NotePalettePreset.MONO -> MonoPalette
}

fun NoteColorKey.palette(preset: NotePalettePreset = NotePalettePreset.CLASSIC): NotePigmentPalette =
    preset.themeDefinition().pigmentFor(this)
