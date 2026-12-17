package ashborne.visor.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import ashborne.visor.R

private fun spaceGrotesk(weight: FontWeight) = Font(
    resId = R.font.space_grotesk,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val SpaceGrotesk = FontFamily(
    spaceGrotesk(FontWeight.Normal),
    spaceGrotesk(FontWeight.Medium),
    spaceGrotesk(FontWeight.SemiBold),
    spaceGrotesk(FontWeight.Bold),
)

object VisorType {
    private val Base = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Normal)

    val Eyebrow = Base.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.14.em)
    val Brand = Base.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.02.em)
    val Display = Base.copy(fontSize = 44.sp, fontWeight = FontWeight.Bold, lineHeight = 1.05.em)
    val Title = Base.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold, lineHeight = 1.1.em)
    val Body = Base.copy(fontSize = 15.sp, lineHeight = 1.45.em)
    val BodyLarge = Base.copy(fontSize = 16.sp)
    val RowTitle = Base.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    val ContactName = Base.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val Caption = Base.copy(fontSize = 13.sp)
    val CaptionStrong = Base.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    val Hint = Base.copy(fontSize = 14.sp)
    val HintStrong = Base.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
    val Status = Base.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    val NavLabel = Base.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    val ButtonSmall = Base.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    val ButtonRow = Base.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    val ButtonLarge = Base.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val ButtonTall = Base.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    val ButtonHuge = Base.copy(fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    val Avatar = Base.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold)
    val Spoken = Base.copy(fontSize = 26.sp, fontWeight = FontWeight.Medium, lineHeight = 1.25.em)
}
