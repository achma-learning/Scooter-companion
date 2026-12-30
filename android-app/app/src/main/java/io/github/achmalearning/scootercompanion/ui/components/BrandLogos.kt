package io.github.achmalearning.scootercompanion.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.achmalearning.scootercompanion.R

private data class BrandSpec(
    @DrawableRes val logoRes: Int?,
    val usesLightBg: Boolean,
    val primaryColor: Color,
    val accentColor: Color
)

private fun brandSpecFor(brand: String): BrandSpec? {
    val b = brand.trim()
    if (b.isEmpty()) return null
    return when {
        b.contains("kymco", ignoreCase = true) -> BrandSpec(R.drawable.logo_kymco, true, Color(0xFF991B1B), Color(0xFFDC2626))
        b.contains("sym", ignoreCase = true) -> BrandSpec(R.drawable.logo_sym, true, Color(0xFF1E3A8A), Color(0xFF2563EB))
        b.contains("honda", ignoreCase = true) -> BrandSpec(R.drawable.logo_honda, true, Color(0xFF991B1B), Color(0xFFEF4444))
        b.contains("yamaha", ignoreCase = true) -> BrandSpec(R.drawable.logo_yamaha, true, Color(0xFF1E40AF), Color(0xFF3B82F6))
        b.contains("zontes", ignoreCase = true) -> BrandSpec(R.drawable.logo_zontes, false, Color(0xFF1F2937), Color(0xFFEA580C))
        b.contains("yadea", ignoreCase = true) -> BrandSpec(R.drawable.logo_brand_yadea, false, Color(0xFF1E293B), Color(0xFFF97316))
        else -> null
    }
}

/** Maps a scooter brand name to its bundled drawable resource, if available. */
@DrawableRes
fun scooterBrandLogoRes(brand: String): Int? = brandSpecFor(brand)?.logoRes

/** Maps a Moroccan ACAPS insurer name to its bundled vector logo, if available. */
@DrawableRes
fun insurerLogoRes(insurer: String): Int? = when {
    insurer.contains("Sanlam", ignoreCase = true) -> R.drawable.logo_insurer_sanlam
    insurer.contains("Wafa", ignoreCase = true) -> R.drawable.logo_insurer_wafa
    insurer.contains("RMA", ignoreCase = true) -> R.drawable.logo_insurer_rma
    insurer.contains("AXA", ignoreCase = true) -> R.drawable.logo_insurer_axa
    insurer.contains("Atlanta", ignoreCase = true) -> R.drawable.logo_insurer_atlantasanad
    insurer.contains("Allianz", ignoreCase = true) -> R.drawable.logo_insurer_allianz
    insurer.contains("MCMA", ignoreCase = true) -> R.drawable.logo_insurer_mcma
    else -> null
}

/** Maps a gear/accessory/oil brand name to its bundled vector logo, if available. */
@DrawableRes
fun gearBrandLogoRes(name: String): Int? = when {
    name.contains("Ipone", ignoreCase = true) -> R.drawable.logo_brand_ipone
    name.contains("Givi", ignoreCase = true) -> R.drawable.logo_brand_givi
    name.contains("Nolan", ignoreCase = true) -> R.drawable.logo_brand_nolan
    name.contains("Yadea", ignoreCase = true) -> R.drawable.logo_brand_yadea
    else -> null
}

/** Common Moroccan scooter insurers for one-tap selection in the insurance dialog. */
val moroccanInsurers = listOf(
    "Wafa Assurance",
    "AXA Assurance",
    "Sanlam Maroc",
    "RMA",
    "AtlantaSanad",
    "Allianz Maroc",
    "MCMA"
)

/**
 * Reusable scooter manufacturer emblem. Raster PNG logos sit on a crisp white tile for contrast
 * in both light and dark themes; vector emblems sit on their brand tint. Falls back to a monogram.
 */
@Composable
fun BrandLogoMark(
    brand: String,
    size: Dp = 32.dp,
    circular: Boolean = true,
    modifier: Modifier = Modifier
) {
    val spec = brandSpecFor(brand)
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.28f)
    val primary = spec?.primaryColor ?: MaterialTheme.colorScheme.primary
    val accent = spec?.accentColor ?: MaterialTheme.colorScheme.primary
    val bgColor = if (spec?.usesLightBg == true) Color.White else primary

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgColor)
            .border(1.dp, accent.copy(alpha = 0.4f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (spec?.logoRes != null) {
            val scale = if (spec.usesLightBg) 0.86f else 0.74f
            Image(
                painter = painterResource(spec.logoRes),
                contentDescription = "$brand logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size * scale)
            )
        } else {
            val monogram = brand.trim().take(2).uppercase().ifEmpty { "SC" }
            Text(
                text = monogram,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.38f).sp,
                maxLines = 1
            )
        }
    }
}

/** Compact brand pill for the garage hero header. */
@Composable
fun BrandHeaderPill(
    brand: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val label = brand.trim()
    if (label.isEmpty()) return
    val spec = brandSpecFor(label)
    val primary = spec?.primaryColor ?: MaterialTheme.colorScheme.primary
    val accent = spec?.accentColor ?: MaterialTheme.colorScheme.primary
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BrandLogoMark(brand = label, size = 22.dp, circular = true)
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = primary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = modifier
        ) { content() }
    } else {
        Surface(
            shape = CircleShape,
            color = primary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = modifier
        ) { content() }
    }
}

/** Insurer badge showing the bundled vector logo when matched, or a fallback shield badge. */
@Composable
fun InsurerLogoBadge(
    insurer: String,
    fallbackTint: Color,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val logoRes = insurerLogoRes(insurer)
    if (logoRes != null) {
        Image(
            painter = painterResource(logoRes),
            contentDescription = "$insurer logo",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.25f))
        )
    } else {
        IconBadge(Icons.Filled.Shield, fallbackTint, size)
    }
}

/** Gear/accessory brand badge showing the bundled vector logo when matched, or a thumbs-up badge. */
@Composable
fun GearBrandBadge(
    name: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val logoRes = gearBrandLogoRes(name)
    if (logoRes != null) {
        Image(
            painter = painterResource(logoRes),
            contentDescription = "$name logo",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.25f))
        )
    } else {
        IconBadge(Icons.Filled.ThumbUp, MaterialTheme.colorScheme.primary, size)
    }
}
