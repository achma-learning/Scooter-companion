package io.github.achmalearning.scootercompanion.ui.screens.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.achmalearning.scootercompanion.R
import io.github.achmalearning.scootercompanion.domain.DrivingLicenceCatalog
import io.github.achmalearning.scootercompanion.ui.common.appViewModel
import io.github.achmalearning.scootercompanion.ui.components.BackTopBar
import io.github.achmalearning.scootercompanion.ui.components.BrandLogoMark
import io.github.achmalearning.scootercompanion.ui.components.Callout
import io.github.achmalearning.scootercompanion.ui.components.InfoRow
import io.github.achmalearning.scootercompanion.ui.components.Panel
import io.github.achmalearning.scootercompanion.ui.components.ScreenPadding
import io.github.achmalearning.scootercompanion.ui.components.SectionTitle
import io.github.achmalearning.scootercompanion.ui.components.StatTile
import io.github.achmalearning.scootercompanion.ui.components.StatusPill
import io.github.achmalearning.scootercompanion.ui.components.VSpace
import io.github.achmalearning.scootercompanion.ui.screens.garage.GarageViewModel
import io.github.achmalearning.scootercompanion.ui.theme.LocalStatusColors
import kotlin.math.roundToInt

/** Moroccan Driving Licence (Permis AM / A1 / A) & two-wheeler road-law guide ported from v2. */
@Composable
fun DrivingLicenceGuideScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val vm = appViewModel { GarageViewModel(context, it) }
    val s = vm.state.collectAsStateWithLifecycle().value
    val engineCc = s?.profile?.engineCc?.takeIf { it > 0 }
    val recommended = DrivingLicenceCatalog.recommendedCategoryForCc(engineCc)
    var speedSlider by remember { mutableFloatStateOf(50f) }
    val estimate = DrivingLicenceCatalog.estimateStoppingDistance(speedSlider.roundToInt())
    val colors = LocalStatusColors.current

    Scaffold(topBar = { BackTopBar(stringResource(R.string.licence_title), onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = ScreenPadding) {
            if (recommended != null && engineCc != null) {
                item {
                    Callout(
                        title = stringResource(R.string.licence_for_your_scooter, recommended),
                        text = stringResource(R.string.licence_for_your_scooter_body, engineCc, recommended),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item { SectionTitle(stringResource(R.string.licence_categories_title)) }
            items(DrivingLicenceCatalog.categories, key = { it.code }) { cat ->
                val isMatch = cat.code == recommended
                Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.licence_cat_header, cat.code),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (isMatch) StatusPill(stringResource(R.string.licence_your_cat), MaterialTheme.colorScheme.primary)
                            StatusPill(stringResource(R.string.licence_min_age, cat.minAge), colors.ok)
                        }
                        VSpace(4.dp)
                        Text(
                            text = stringResource(
                                when (cat.code) {
                                    "AM" -> R.string.licence_desc_am
                                    "A1" -> R.string.licence_desc_a1
                                    "A" -> R.string.licence_desc_a
                                    else -> R.string.licence_desc_b
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        VSpace(4.dp)
                        val meta = buildString {
                            if (cat.probationYears > 0) {
                                append(stringResource(R.string.licence_probation, cat.probationYears, cat.probationPoints))
                            } else {
                                append(stringResource(R.string.licence_no_practical))
                            }
                            if (cat.grants.isNotEmpty()) {
                                append(" · ")
                                append(stringResource(R.string.licence_grants, cat.grants.joinToString(", ")))
                            }
                        }
                        Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                SectionTitle(stringResource(R.string.licence_stopping_title))
                Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(R.string.licence_speed_value, estimate.speedKmh),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = speedSlider,
                            onValueChange = { speedSlider = it },
                            valueRange = 20f..120f,
                            steps = 9
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatTile("${estimate.reactionMeters} m", stringResource(R.string.licence_reaction), Modifier.weight(1f))
                            StatTile("${estimate.dryTotalMeters} m", stringResource(R.string.licence_dry_total), Modifier.weight(1f), accent = colors.soon)
                            StatTile("${estimate.wetTotalMeters} m", stringResource(R.string.licence_wet_total), Modifier.weight(1f), accent = colors.due)
                        }
                        VSpace(6.dp)
                        Text(
                            text = stringResource(R.string.licence_stopping_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { SectionTitle(stringResource(R.string.licence_fines_title)) }
            items(DrivingLicenceCatalog.fineTiers, key = { it.degree }) { tier ->
                Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.licence_fine_degree, tier.degree),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${tier.standardMad} DH", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.due)
                        }
                        VSpace(4.dp)
                        InfoRow(stringResource(R.string.licence_fine_24h), "${tier.immediate24hMad} DH")
                        InfoRow(stringResource(R.string.licence_fine_15d), "${tier.within15DaysMad} DH")
                    }
                }
            }

            item { SectionTitle(stringResource(R.string.licence_points_title)) }
            item {
                Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        DrivingLicenceCatalog.pointDeductions.forEach { rule ->
                            val labelRes = when (rule.id) {
                                "dui" -> R.string.licence_pt_dui
                                "speed_50" -> R.string.licence_pt_speed50
                                "red_light" -> R.string.licence_pt_redlight
                                "wrong_way" -> R.string.licence_pt_wrongway
                                "night_no_lights" -> R.string.licence_pt_lights
                                "no_helmet" -> R.string.licence_pt_helmet
                                else -> R.string.licence_pt_phone
                            }
                            InfoRow(stringResource(labelRes), "-${rule.points} pts")
                        }
                    }
                }
                VSpace(8.dp)
                Callout(
                    title = stringResource(R.string.licence_autoroute_title),
                    text = stringResource(
                        R.string.licence_autoroute_body,
                        DrivingLicenceCatalog.AUTOROUTE_MIN_CC,
                        DrivingLicenceCatalog.AUTOROUTE_MIN_SPEED_KMH
                    ),
                    color = colors.soon
                )
            }
        }
    }
}

/** Dedicated Engine Oil Care guide ported from v2, tailored to the user's scooter specs when known. */
@Composable
fun EngineOilCareScreen(onBack: () -> Unit, onLogOilChange: () -> Unit) {
    val context = LocalContext.current
    val vm = appViewModel { GarageViewModel(context, it) }
    val s = vm.state.collectAsStateWithLifecycle().value
    val brand = s?.profile?.brand.orEmpty()
    val oilSpec = s?.model?.spec("engine_oil") ?: s?.model?.spec("oil")
    val oilCapacity = s?.model?.spec("oil_capacity")
    val colors = LocalStatusColors.current

    Scaffold(topBar = { BackTopBar(stringResource(R.string.care_oil_guide_title), onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = ScreenPadding) {
            item {
                Panel(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (brand.isNotBlank()) BrandLogoMark(brand = brand, size = 44.dp, circular = false)
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = s?.model?.name ?: stringResource(R.string.care_oil_guide_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.care_oil_guide_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (oilSpec != null || oilCapacity != null) {
                item {
                    Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            oilSpec?.let { InfoRow(stringResource(R.string.care_oil_spec_label), it) }
                            oilCapacity?.let { InfoRow(stringResource(R.string.care_oil_cap_label), it) }
                        }
                    }
                }
            }
            item {
                Callout(
                    title = stringResource(R.string.care_oil_heat_title),
                    text = stringResource(R.string.care_oil_heat_body),
                    color = colors.soon
                )
            }
            item { SectionTitle(stringResource(R.string.care_steps_title)) }
            val steps = listOf(
                R.string.care_oil_step_1,
                R.string.care_oil_step_2,
                R.string.care_oil_step_3,
                R.string.care_oil_step_4,
                R.string.care_oil_step_5
            )
            items(steps.withIndex().toList(), key = { it.index }) { (idx, res) ->
                Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        StatusPill("${idx + 1}", MaterialTheme.colorScheme.primary)
                        Text(stringResource(res), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
            item {
                VSpace(12.dp)
                Button(onClick = onLogOilChange, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.CheckCircle, null)
                    Text("  " + stringResource(R.string.care_oil_log_action))
                }
            }
        }
    }
}

/** Dedicated Transmission (Gear Oil & CVT) Care guide ported from v2. */
@Composable
fun TransmissionCareScreen(onBack: () -> Unit, onLogGearOil: () -> Unit) {
    val context = LocalContext.current
    val vm = appViewModel { GarageViewModel(context, it) }
    val s = vm.state.collectAsStateWithLifecycle().value
    val brand = s?.profile?.brand.orEmpty()
    val gearOilSpec = s?.model?.spec("gear_oil")
    val colors = LocalStatusColors.current

    Scaffold(topBar = { BackTopBar(stringResource(R.string.care_cvt_guide_title), onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = ScreenPadding) {
            item {
                Panel(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (brand.isNotBlank()) BrandLogoMark(brand = brand, size = 44.dp, circular = false)
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = s?.model?.name ?: stringResource(R.string.care_cvt_guide_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.care_cvt_guide_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (gearOilSpec != null) {
                item {
                    Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            InfoRow(stringResource(R.string.care_cvt_oil_label), gearOilSpec)
                        }
                    }
                }
            }
            item {
                Callout(
                    title = stringResource(R.string.care_cvt_signs_title),
                    text = stringResource(R.string.care_cvt_signs_body),
                    color = colors.soon
                )
            }
            item { SectionTitle(stringResource(R.string.care_steps_title)) }
            val steps = listOf(
                R.string.care_cvt_step_1,
                R.string.care_cvt_step_2,
                R.string.care_cvt_step_3,
                R.string.care_cvt_step_4,
                R.string.care_cvt_step_5
            )
            items(steps.withIndex().toList(), key = { it.index }) { (idx, res) ->
                Panel(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        StatusPill("${idx + 1}", MaterialTheme.colorScheme.primary)
                        Text(stringResource(res), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
            item {
                VSpace(12.dp)
                Button(onClick = onLogGearOil, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Build, null)
                    Text("  " + stringResource(R.string.care_cvt_log_action))
                }
            }
        }
    }
}
