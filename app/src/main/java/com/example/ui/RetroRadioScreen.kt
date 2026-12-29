package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.RadioCatalog
import com.example.ui.theme.ActiveBandBottom
import com.example.ui.theme.ActiveBandTop
import com.example.ui.theme.BrassBorder
import com.example.ui.theme.BrassBorderDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassHighlight
import com.example.ui.theme.CabinetBorder
import com.example.ui.theme.CreamButtonBottom
import com.example.ui.theme.CreamButtonTop
import com.example.ui.theme.CreamEdge
import com.example.ui.theme.CreamLight
import com.example.ui.theme.CreamMid
import com.example.ui.theme.CreamShadow
import com.example.ui.theme.DeckRecess
import com.example.ui.theme.FooterText
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMeter
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSection
import com.example.ui.theme.InkStatus
import com.example.ui.theme.LedGlowHalo
import com.example.ui.theme.LedRedOff
import com.example.ui.theme.LedRedOn
import com.example.ui.theme.MalayalamSerifFontFamily
import com.example.ui.theme.NameplateBottom
import com.example.ui.theme.NameplateText
import com.example.ui.theme.NameplateTop
import com.example.ui.theme.RetroSerifFontFamily
import com.example.ui.theme.SearchFieldBg
import com.example.ui.theme.SliderTrackBottom
import com.example.ui.theme.SliderTrackTop
import com.example.ui.theme.StationCardBottom
import com.example.ui.theme.StationCardInnerShadow
import com.example.ui.theme.StationCardTop
import com.example.ui.theme.StudioBackdropBottom
import com.example.ui.theme.StudioBackdropTop
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutMedium
import kotlin.math.roundToInt

@Composable
fun RetroRadioScreen(
    viewModel: RadioViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    val cabinetShape = RoundedCornerShape(
        topStart = 36.dp,
        topEnd = 36.dp,
        bottomStart = 24.dp,
        bottomEnd = 24.dp
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StudioBackdropTop, StudioBackdropBottom)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .shadow(16.dp, cabinetShape)
                .clip(cabinetShape)
                .border(6.dp, CabinetBorder, cabinetShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(CreamEdge, CreamLight, CreamMid, CreamShadow)
                    )
                )
        ) {
            // Walnut wood header
            RadioHeader(
                isPoweredOn = state.isPoweredOn,
                onTogglePower = viewModel::togglePower
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Analog Meter & Speaker Deck
                RadioDeck(
                    vuLevel = state.vuLevel,
                    dialProgress = state.dialProgress,
                    isOnAir = state.isOnAirLampLit
                )

                // Language selector
                SectionHeaderRow(
                    left = stringResource(R.string.label_language),
                    right = stringResource(R.string.label_languages_available)
                )
                LanguageSelector(
                    selectedLanguageCode = state.selectedLanguage,
                    onSelectLanguage = viewModel::selectLanguage
                )

                // Band quick buttons
                SectionHeaderRow(
                    left = stringResource(R.string.label_band),
                    right = "${state.stations.size} ST"
                )
                QuickBandRow(
                    selectedLanguageCode = state.selectedLanguage,
                    onSelectLanguage = viewModel::selectLanguage
                )

                // Tuning slider
                RangeHeaderRow(
                    left = stringResource(R.string.label_freq_min),
                    center = stringResource(R.string.label_tuning),
                    right = stringResource(R.string.label_freq_max)
                )
                TuningSlider(
                    currentIndex = state.currentIndex,
                    maxIndex = (state.stations.size - 1).coerceAtLeast(0),
                    onScrub = viewModel::scrubTuning,
                    onCommit = viewModel::commitTuning
                )

                // Station row: PREV | Station Card | NEXT
                StationControlRow(
                    stationName = state.currentStation?.name ?: "—",
                    stationSubtitle = state.currentStation?.subtitle
                        ?: stringResource(R.string.station_subtitle_default),
                    stationMeta = "${state.currentIndex + 1} / ${state.stations.size.coerceAtLeast(1)} • ${stringResource(R.string.station_meta_credits)}",
                    hasStations = state.stations.isNotEmpty(),
                    onPrev = viewModel::previousStation,
                    onNext = viewModel::nextStation
                )

                // Volume slider
                RangeHeaderRow(
                    left = stringResource(R.string.label_vol_min),
                    center = stringResource(R.string.label_volume),
                    right = stringResource(R.string.label_vol_max)
                )
                VolumeSlider(
                    volume = state.volume,
                    onVolumeChange = viewModel::setVolume
                )

                // Search input
                StationSearchField(
                    query = state.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChanged,
                    onSubmit = {
                        focusManager.clearFocus()
                        viewModel.submitSearch()
                    }
                )

                // Favorites buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VintageActionButton(
                        text = stringResource(R.string.action_add_favorite),
                        enabled = state.currentStation != null,
                        onClick = viewModel::addCurrentToFavorites,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_favorite_button")
                    )
                    VintageActionButton(
                        text = stringResource(R.string.action_show_favorites),
                        enabled = true,
                        onClick = viewModel::showFavorites,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("show_favorites_button")
                    )
                }

                // Noise / Tuning sound switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.setNoiseEnabled(!state.noiseEnabled) }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_noise_toggle),
                        fontFamily = RetroSerifFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp,
                        color = InkSection
                    )
                    Switch(
                        checked = state.noiseEnabled,
                        onCheckedChange = viewModel::setNoiseEnabled,
                        modifier = Modifier.testTag("noise_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BrassHighlight,
                            checkedTrackColor = WalnutMedium,
                            checkedBorderColor = BrassBorder,
                            uncheckedThumbColor = CreamMid,
                            uncheckedTrackColor = SliderTrackTop,
                            uncheckedBorderColor = BrassBorder
                        )
                    )
                }

                // Status message
                val statusString = when (val st = state.statusText) {
                    StatusText.Empty -> ""
                    is StatusText.Resource -> stringResource(st.resId)
                    is StatusText.StationCount -> stringResource(R.string.status_stations_count, st.count)
                }
                Text(
                    text = statusString,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 20.dp)
                        .testTag("status_message"),
                    fontFamily = MalayalamSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = InkStatus,
                    textAlign = TextAlign.Center
                )
            }

            // Brass Footer
            RadioFooter(
                onPrivacyClick = { viewModel.setPrivacyDialogVisible(true) }
            )
        }
    }

    if (state.showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setPrivacyDialogVisible(false) },
            containerColor = CreamLight,
            titleContentColor = InkDark,
            textContentColor = InkSection,
            title = {
                Text(
                    text = stringResource(R.string.privacy_dialog_title),
                    fontFamily = MalayalamSerifFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.privacy_dialog_body),
                    fontFamily = MalayalamSerifFontFamily
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.setPrivacyDialogVisible(false) },
                    modifier = Modifier.testTag("privacy_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.privacy_dialog_close),
                        fontFamily = MalayalamSerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = WalnutDark
                    )
                }
            }
        )
    }
}

@Composable
private fun RadioHeader(
    isPoweredOn: Boolean,
    onTogglePower: () -> Unit
) {
    val powerDesc = stringResource(R.string.cd_power_button)
    val ledDesc = stringResource(R.string.cd_power_led)
    val ledColor by animateColorAsState(
        targetValue = if (isPoweredOn) LedRedOn else LedRedOff,
        label = "power_led"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(WalnutMedium, WalnutDark, WalnutMedium)
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Power button + label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.5.dp, BrassGold, RoundedCornerShape(12.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(BrassHighlight, BrassBorderDark)
                            )
                        )
                        .clickable(
                            role = Role.Button,
                            onClickLabel = powerDesc,
                            onClick = onTogglePower
                        )
                        .testTag("power_button")
                        .semantics { contentDescription = powerDesc },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PowerSettingsNew,
                        contentDescription = null,
                        tint = if (isPoweredOn) BrassHighlight else CreamLight,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.power_off_on),
                    fontFamily = RetroSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = BrassHighlight
                )
            }

            // Red Power LED
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .then(
                        if (isPoweredOn) {
                            Modifier.shadow(8.dp, CircleShape, ambientColor = LedGlowHalo, spotColor = LedGlowHalo)
                        } else {
                            Modifier
                        }
                    )
                    .clip(CircleShape)
                    .border(2.dp, BrassGold, CircleShape)
                    .background(ledColor)
                    .semantics { contentDescription = ledDesc }
            )

            // Embossed RETRO RADIO brass nameplate
            Box(
                modifier = Modifier
                    .weight(1f)
                    .shadow(4.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .border(2.5.dp, BrassGold, RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NameplateTop, NameplateBottom)
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.header_title),
                    fontFamily = RetroSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.2.sp,
                    color = NameplateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Header decorative mark
            Text(
                text = "◉",
                fontSize = 20.sp,
                color = BrassHighlight,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        HorizontalDivider(thickness = 4.dp, color = BrassGold)
    }
}

@Composable
private fun RadioDeck(
    vuLevel: Float,
    dialProgress: Float,
    isOnAir: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.dp))
            .border(3.dp, BrassBorder, RoundedCornerShape(10.dp))
            .background(DeckRecess)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Circular VU Meter
        Box(
            modifier = Modifier
                .weight(0.92f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            VuMeterDial(
                level = vuLevel,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Right: Speaker Grill (top) + Arch Frequency Meter (bottom)
        Column(
            modifier = Modifier
                .weight(1.08f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpeakerGrill(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            )
            FrequencyMeterDial(
                dialProgress = dialProgress,
                isOnAir = isOnAir,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    left: String,
    right: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = left,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            color = InkSection
        )
        Text(
            text = right,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
            color = InkSection
        )
    }
}

@Composable
private fun RangeHeaderRow(
    left: String,
    center: String,
    right: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = left,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = InkSection
        )
        Text(
            text = center,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = InkSection
        )
        Text(
            text = right,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = InkSection
        )
    }
}

@Composable
private fun LanguageSelector(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = remember(selectedLanguageCode) {
        RadioCatalog.languages.find { it.code == selectedLanguageCode } ?: RadioCatalog.languages.first()
    }
    val dropdownDesc = stringResource(R.string.cd_language_dropdown)

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .shadow(3.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .border(2.5.dp, BrassBorder, RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CreamButtonTop, CreamButtonBottom)
                    )
                )
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("language_dropdown")
                .semantics { contentDescription = dropdownDesc },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selected.label,
                fontFamily = MalayalamSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = InkDark
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(CreamLight)
                .widthIn(min = 260.dp)
        ) {
            RadioCatalog.languages.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = lang.label,
                            fontFamily = MalayalamSerifFontFamily,
                            fontWeight = if (lang.code == selectedLanguageCode) FontWeight.Bold else FontWeight.Medium,
                            color = InkDark
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelectLanguage(lang.code)
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickBandRow(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        RadioCatalog.quickBands.forEach { band ->
            val isActive = band.code == selectedLanguageCode
            val shortLabel = band.shortCode ?: band.code.take(3).uppercase()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .shadow(if (isActive) 1.dp else 3.dp, RoundedCornerShape(9.dp))
                    .clip(RoundedCornerShape(9.dp))
                    .border(2.dp, BrassBorder, RoundedCornerShape(9.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (isActive) {
                                listOf(ActiveBandTop, ActiveBandBottom)
                            } else {
                                listOf(CreamButtonTop, CreamButtonBottom)
                            }
                        )
                    )
                    .clickable(role = Role.Button) { onSelectLanguage(band.code) }
                    .testTag("band_${shortLabel.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = shortLabel,
                    fontFamily = RetroSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = InkDark
                )
            }
        }
    }
}

@Composable
private fun TuningSlider(
    currentIndex: Int,
    maxIndex: Int,
    onScrub: (Int) -> Unit,
    onCommit: () -> Unit
) {
    val sliderDesc = stringResource(R.string.cd_tuning_slider)
    val upper = maxIndex.coerceAtLeast(1).toFloat()
    val enabled = maxIndex > 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(SliderTrackTop, SliderTrackBottom)
                )
            )
            .border(1.5.dp, BrassBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp)
    ) {
        Slider(
            value = currentIndex.toFloat().coerceIn(0f, upper),
            onValueChange = { value ->
                if (enabled) onScrub(value.roundToInt())
            },
            onValueChangeFinished = {
                if (enabled) onCommit()
            },
            enabled = enabled,
            valueRange = 0f..upper,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tuning_slider")
                .semantics { contentDescription = sliderDesc },
            colors = SliderDefaults.colors(
                thumbColor = BrassHighlight,
                activeTrackColor = BrassGold,
                inactiveTrackColor = BrassBorderDark,
                disabledThumbColor = BrassBorder,
                disabledActiveTrackColor = BrassBorderDark,
                disabledInactiveTrackColor = SliderTrackTop
            )
        )
    }
}

@Composable
private fun VolumeSlider(
    volume: Float,
    onVolumeChange: (Float) -> Unit
) {
    val sliderDesc = stringResource(R.string.cd_volume_slider)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(SliderTrackTop, SliderTrackBottom)
                )
            )
            .border(1.5.dp, BrassBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp)
    ) {
        Slider(
            value = volume.coerceIn(0f, 1f),
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            steps = 19,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("volume_slider")
                .semantics { contentDescription = sliderDesc },
            colors = SliderDefaults.colors(
                thumbColor = BrassHighlight,
                activeTrackColor = BrassGold,
                inactiveTrackColor = BrassBorderDark
            )
        )
    }
}

@Composable
private fun StationControlRow(
    stationName: String,
    stationSubtitle: String,
    stationMeta: String,
    hasStations: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StationNavButton(
            arrow = "◀",
            label = stringResource(R.string.label_prev),
            desc = stringResource(R.string.cd_prev_station),
            enabled = hasStations,
            onClick = onPrev,
            modifier = Modifier
                .widthIn(min = 60.dp)
                .fillMaxHeight()
                .testTag("prev_button")
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 84.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(4.dp, BrassBorder, RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(StationCardTop, StationCardBottom)
                    )
                )
                .border(1.dp, StationCardInnerShadow, RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stationName,
                fontFamily = MalayalamSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = InkMeter,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stationSubtitle,
                fontFamily = RetroSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = InkMeter,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stationMeta,
                fontFamily = RetroSerifFontFamily,
                fontSize = 11.sp,
                color = InkMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        StationNavButton(
            arrow = "▶",
            label = stringResource(R.string.label_next),
            desc = stringResource(R.string.cd_next_station),
            enabled = hasStations,
            onClick = onNext,
            modifier = Modifier
                .widthIn(min = 60.dp)
                .fillMaxHeight()
                .testTag("next_button")
        )
    }
}

@Composable
private fun StationNavButton(
    arrow: String,
    label: String,
    desc: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 76.dp)
            .shadow(3.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .border(2.5.dp, BrassBorder, RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CreamButtonTop, CreamButtonBottom)
                )
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = desc,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .semantics { contentDescription = desc },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = arrow,
            fontSize = 18.sp,
            color = if (enabled) InkDark else InkMuted
        )
        Text(
            text = label,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (enabled) InkDark else InkMuted
        )
    }
}

@Composable
private fun StationSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val searchDesc = stringResource(R.string.cd_search_station)
    val clearDesc = stringResource(R.string.cd_clear_search)

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = stringResource(R.string.search_placeholder),
                fontFamily = MalayalamSerifFontFamily,
                fontSize = 13.sp,
                color = InkMuted
            )
        },
        leadingIcon = {
            IconButton(
                onClick = onSubmit,
                modifier = Modifier.testTag("search_submit_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = searchDesc,
                    tint = InkDark
                )
            }
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = clearDesc,
                        tint = InkMuted
                    )
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SearchFieldBg,
            unfocusedContainerColor = SearchFieldBg,
            focusedBorderColor = BrassBorder,
            unfocusedBorderColor = BrassBorder,
            focusedTextColor = InkDark,
            unfocusedTextColor = InkDark,
            cursorColor = WalnutMedium
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("search_input")
    )
}

@Composable
private fun VintageActionButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .shadow(3.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .border(2.5.dp, BrassBorder, RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CreamButtonTop, CreamButtonBottom)
                )
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(PaddingValues(horizontal = 8.dp, vertical = 10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = MalayalamSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (enabled) InkDark else InkMuted,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RadioFooter(
    onPrivacyClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 2.dp, color = BrassHighlight)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(BrassBorder, BrassBorderDark)
                    )
                )
                .clickable(role = Role.Button, onClick = onPrivacyClick)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("privacy_button"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${stringResource(R.string.footer_developed_by)}   |   ${stringResource(R.string.footer_privacy)}",
                fontFamily = RetroSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = FooterText,
                textAlign = TextAlign.Center
            )
        }
    }
}
