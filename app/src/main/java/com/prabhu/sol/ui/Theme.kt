package com.prabhu.sol.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhu.sol.R
import com.prabhu.sol.net.Kind

/** Sol colours. */
object S {
    val Green = Color(0xFF178A5B)
    val GreenDark = Color(0xFF0F5C3C)
    val GreenLight = Color(0xFFE3F4EC)
    val Bg = Color(0xFFF3F7F5)
    val Card = Color.White
    val Ink = Color(0xFF14201A)
    val Muted = Color(0xFF6B7A72)
    val Line = Color(0xFFE3E9E6)
    val Red = Color(0xFFD93B41)
    val RedLight = Color(0xFFFDECEC)
    val Blue = Color(0xFF2F6FED)
    val BlueLight = Color(0xFFEAF0FE)
    val Amber = Color(0xFFC97A00)
    val AmberLight = Color(0xFFFFF3DC)
    val Gold = Color(0xFFFFC857)
    val Purple = Color(0xFF7C4DDB)
    val PurpleLight = Color(0xFFF1EBFD)

    fun kind(k: Kind): Color = when (k) {
        Kind.CORRECTNESS -> Red
        Kind.CLARITY -> Blue
        Kind.ENGAGEMENT -> Amber
    }

    fun kindLight(k: Kind): Color = when (k) {
        Kind.CORRECTNESS -> RedLight
        Kind.CLARITY -> BlueLight
        Kind.ENGAGEMENT -> AmberLight
    }
}

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_medium, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

@Composable
fun SolTheme(content: @Composable () -> Unit) {
    val base = Typography()
    fun TextStyle.p() = copy(fontFamily = Poppins)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = S.Green,
            onPrimary = Color.White,
            primaryContainer = S.GreenLight,
            onPrimaryContainer = S.GreenDark,
            secondary = S.GreenDark,
            background = S.Bg,
            surface = Color.White,
            onSurface = S.Ink,
            onBackground = S.Ink,
            surfaceVariant = Color(0xFFEDF2EF),
            outline = S.Line,
            error = S.Red,
        ),
        typography = Typography(
            displaySmall = base.displaySmall.p(),
            headlineLarge = base.headlineLarge.p(),
            headlineMedium = base.headlineMedium.p(),
            headlineSmall = base.headlineSmall.p(),
            titleLarge = base.titleLarge.p(),
            titleMedium = base.titleMedium.p(),
            titleSmall = base.titleSmall.p(),
            bodyLarge = base.bodyLarge.p(),
            bodyMedium = base.bodyMedium.p(),
            bodySmall = base.bodySmall.p(),
            labelLarge = base.labelLarge.p(),
            labelMedium = base.labelMedium.p(),
            labelSmall = base.labelSmall.p(),
        ),
        content = content,
    )
}

@Composable
fun SCard(
    modifier: Modifier = Modifier,
    color: Color = S.Card,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .clip(shape)
            .background(color)
            .border(1.dp, S.Line.copy(alpha = 0.7f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp),
        fontSize = 12.sp,
        letterSpacing = 1.sp,
        fontWeight = FontWeight.SemiBold,
        color = S.Muted,
    )
}

@Composable
fun Pill(
    text: String,
    selected: Boolean = false,
    color: Color = S.Green,
    light: Color = S.GreenLight,
    leading: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .clip(shape)
            .background(if (selected) color else light)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) Text(leading + " ", fontSize = 13.sp)
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = if (selected) Color.White else color, maxLines = 1)
    }
}

@Composable
fun RoundIcon(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = S.GreenDark,
    bg: Color = S.GreenLight,
    size: Dp = 40.dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(if (enabled) bg else bg.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) tint else tint.copy(alpha = 0.4f), modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun ThinDivider() = HorizontalDivider(color = S.Line, thickness = 1.dp)

@Composable
fun ToggleRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = S.Muted)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = S.Green))
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color = S.Green, icon: ImageVector? = null, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = S.Ink)
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = S.Muted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

fun timeAgo(t: Long): String {
    val d = (System.currentTimeMillis() - t) / 1000
    return when {
        d < 60 -> "just now"
        d < 3600 -> "${d / 60} min ago"
        d < 86_400 -> "${d / 3600} h ago"
        d < 7 * 86_400 -> "${d / 86_400} d ago"
        else -> java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.UK).format(java.util.Date(t))
    }
}
