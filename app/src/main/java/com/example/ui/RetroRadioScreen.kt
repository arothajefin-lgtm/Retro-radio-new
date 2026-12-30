package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.RetroRadioTheme
import com.example.model.RadioCatalog
import com.example.model.RadioStation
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
import com.example.ui.theme.HeartRed
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMeter
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSection
import com.example.ui.theme.LampOn
import com.example.ui.theme.LedGlowHalo
import com.example.ui.theme.LedGreenOn
import com.example.ui.theme.LedRedOff
import com.example.ui.theme.LedRedOn
import com.example.ui.theme.MalayalamSerifFontFamily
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
import com.example.ui.theme.WalnutHighlight
import com.example.ui.theme.WalnutMedium
import kotlin.math.roundToInt

@Composable
fun RetroRadioScreen(
    viewModel: RadioViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    RetroRadioContent(
        state = state,
        onTogglePower = viewModel::togglePower,
        onOpenFavorites = { viewModel.setFavoritesDialogVisible(true) },
        onSelectLanguage = viewModel::selectLanguage,
        onScrubTuning = viewModel::scrubTuning,
        onCommitTuning = viewModel::commitTuning,
        onPrevStation = viewModel::previousStation,
        onNextStation = viewModel::nextStation,
        onToggleCurrentFavorite = viewModel::toggleCurrentFavorite,
        onVolumeChange = viewModel::setVolume,
        onOpenSearch = { viewModel.setSearchDialogVisible(true) },
        onToggleNoise = viewModel::toggleNoiseEnabled,
        onOpenSleepTimer = { viewModel.setSleepTimerDialogVisible(true) },
        onStartSleepTimer = viewModel::startSleepTimer,
        onCancelSleepTimer = viewModel::cancelSleepTimer,
        onDismissSleepTimer = { viewModel.setSleepTimerDialogVisible(false) },
        onOpenPrivacy = { viewModel.setPrivacyDialogVisible(true) },
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onSelectSearchedStation = viewModel::selectSearchedStation,
        onSubmitSearch = viewModel::submitSearch,
        onDismissSearch = { viewModel.setSearchDialogVisible(false) },
        onPlayFavoriteStation = viewModel::playFavoriteStation,
        onRemoveFavorite = viewModel::removeFavorite,
        onDismissFavorites = { viewModel.setFavoritesDialogVisible(false) },
        onDismissPrivacy = { viewModel.setPrivacyDialogVisible(false) }
    )
}

@Composable
fun RetroRadioContent(
    state: RadioUiState,
    onTogglePower: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onScrubTuning: (Int) -> Unit = {},
    onCommitTuning: () -> Unit = {},
    onPrevStation: () -> Unit = {},
    onNextStation: () -> Unit = {},
    onToggleCurrentFavorite: () -> Unit = {},
    onVolumeChange: (Float) -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onToggleNoise: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onStartSleepTimer: (Int) -> Unit = {},
    onCancelSleepTimer: () -> Unit = {},
    onDismissSleepTimer: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onSelectSearchedStation: (RadioStation) -> Unit = {},
    onSubmitSearch: () -> Unit = {},
    onDismissSearch: () -> Unit = {},
    onPlayFavoriteStation: (RadioStation) -> Unit = {},
    onRemoveFavorite: (RadioStation) -> Unit = {},
    onDismissFavorites: () -> Unit = {},
    onDismissPrivacy: () -> Unit = {}
) {
    val outerShape = RoundedCornerShape(28.dp)
    val innerCabinetShape = RoundedCornerShape(20.dp)

    val vuStatusLabel = when (val st = state.statusText) {
        StatusText.Empty -> stringResource(R.string.status_standby)
        is StatusText.Resource -> stringResource(st.resId)
        is StatusText.StationCount -> stringResource(R.string.status_stations_count, st.count)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(StudioBackdropTop, StudioBackdropBottom))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        val compactScrollMode = maxHeight < 580.dp
        val deckHeight = (maxHeight * 0.245f).coerceIn(132.dp, 206.dp)

        // Walnut outer cabinet frame
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxHeight()
                .shadow(16.dp, outerShape)
                .clip(outerShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(WalnutDark, WalnutHighlight, WalnutMedium, WalnutDark)
                    )
                )
                .border(2.dp, BrassBorderDark, outerShape)
                .padding(start = 7.dp, end = 7.dp, top = 6.dp, bottom = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Inner brass-trimmed parchment body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(innerCabinetShape)
                    .border(2.5.dp, BrassGold, innerCabinetShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CreamEdge, CreamLight, CreamMid, CreamShadow)
                        )
                    )
                    .then(
                        if (compactScrollMode) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    )
            ) {
                // 1. Walnut wood header matching reference image
                RadioHeader(
                    isPoweredOn = state.isPoweredOn,
                    favoritesCount = state.favorites.size,
                    onTogglePower = onTogglePower,
                    onOpenFavorites = onOpenFavorites
                )

                // 2. Main radio face (fills remaining height cleanly on phone)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (compactScrollMode) Modifier else Modifier.weight(1f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = if (compactScrollMode) {
                        Arrangement.spacedBy(4.dp)
                    } else {
                        Arrangement.SpaceBetween
                    }
                ) {
                    // Upper Asymmetric Deck: Speaker Grill + Circular VU Meter + Arch FM Meter
                    AsymmetricRadioDeck(
                        vuLevel = state.vuLevel,
                        vuStatusLabel = vuStatusLabel,
                        dialProgress = state.dialProgress,
                        isOnAir = state.isOnAirLampLit,
                        leftCaption = if (state.selectedLanguage == "malayalam") "KERALA" else state.selectedLanguage.take(7).uppercase(),
                        rightCaption = "${state.currentIndex + 1} / ${state.stations.size.coerceAtLeast(1)}",
                        deckHeight = deckHeight
                    )

                    HorizontalDivider(thickness = 2.dp, color = BrassBorder)

                    // Language selector
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        SectionHeaderRow(
                            left = stringResource(R.string.label_language),
                            right = stringResource(R.string.label_languages_available)
                        )
                        LanguagePillSelector(
                            selectedLanguageCode = state.selectedLanguage,
                            onSelectLanguage = onSelectLanguage
                        )
                    }

                    // Tuning slider
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        RangeHeaderRow(
                            left = stringResource(R.string.label_freq_min),
                            center = stringResource(R.string.label_tuning),
                            right = stringResource(R.string.label_freq_max)
                        )
                        TuningSlider(
                            currentIndex = state.currentIndex,
                            maxIndex = (state.stations.size - 1).coerceAtLeast(0),
                            onScrub = onScrubTuning,
                            onCommit = onCommitTuning
                        )
                    }

                    // Band quick buttons tray
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        SectionHeaderRow(
                            left = stringResource(R.string.label_band),
                            right = "${state.stations.size} ST"
                        )
                        QuickBandTray(
                            selectedLanguageCode = state.selectedLanguage,
                            onSelectLanguage = onSelectLanguage
                        )
                    }

                    // Station card + PREV / NEXT buttons
                    StationControlRow(
                        stationName = state.currentStation?.name ?: "—",
                        stationSubtitle = state.currentStation?.subtitle
                            ?: stringResource(R.string.station_subtitle_default),
                        stationMeta = "${state.currentIndex + 1} / ${state.stations.size.coerceAtLeast(1)} • ${stringResource(R.string.station_meta_credits)}",
                        isFavorite = state.isCurrentFavorite,
                        hasStations = state.stations.isNotEmpty(),
                        onPrev = onPrevStation,
                        onNext = onNextStation,
                        onToggleFavorite = onToggleCurrentFavorite
                    )

                    // Volume slider (synced 1:1 with system STREAM_MUSIC volume)
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        val volumePct = (state.volume * 100f).roundToInt().coerceIn(0, 100)
                        RangeHeaderRow(
                            left = stringResource(R.string.label_vol_min),
                            center = "${stringResource(R.string.label_volume)} • ${stringResource(R.string.sleep_timer_volume_pct, volumePct)}",
                            right = stringResource(R.string.label_vol_max)
                        )
                        VolumeSlider(
                            volume = state.volume,
                            maxSteps = state.maxVolumeSteps,
                            onVolumeChange = onVolumeChange
                        )
                    }

                    // Bottom circular brass action buttons (Search + Sleep Timer + Tuning Noise toggle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularBrassButton(
                            icon = Icons.Filled.Search,
                            contentDesc = stringResource(R.string.cd_search_station),
                            isHighlighted = false,
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("search_open_button")
                        )
                        Spacer(modifier = Modifier.width(18.dp))
                        CircularBrassButton(
                            icon = Icons.Filled.Bedtime,
                            contentDesc = stringResource(R.string.cd_sleep_timer),
                            isHighlighted = state.isSleepTimerActive,
                            onClick = onOpenSleepTimer,
                            modifier = Modifier.testTag("sleep_timer_button")
                        )
                        if (state.isSleepTimerActive) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.5.dp, LampOn, RoundedCornerShape(8.dp))
                                    .background(WalnutDark)
                                    .clickable(role = Role.Button, onClick = onOpenSleepTimer)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("sleep_timer_badge")
                            ) {
                                Text(
                                    text = formatSleepTimer(state.sleepTimerRemainingMs),
                                    fontFamily = RetroSerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = BrassHighlight,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(18.dp))
                        CircularBrassButton(
                            icon = Icons.Filled.GraphicEq,
                            contentDesc = stringResource(R.string.cd_toggle_noise),
                            isHighlighted = state.noiseEnabled,
                            onClick = onToggleNoise,
                            modifier = Modifier.testTag("noise_toggle_button")
                        )
                    }
                }
            }

            // Docked bottom brass footer tab matching reference image
            DockedBrassFooter(
                onPrivacyClick = onOpenPrivacy
            )
        }
    }

    // Search dialog
    if (state.showSearchDialog) {
        SearchStationDialog(
            query = state.searchQuery,
            stations = state.stations,
            onQueryChange = onSearchQueryChange,
            onSelectStation = onSelectSearchedStation,
            onSubmit = onSubmitSearch,
            onDismiss = onDismissSearch
        )
    }

    // Favorites dialog
    if (state.showFavoritesDialog) {
        FavoritesListDialog(
            favorites = state.favorites,
            onPlayStation = onPlayFavoriteStation,
            onRemoveFavorite = onRemoveFavorite,
            onDismiss = onDismissFavorites
        )
    }

    // Sleep timer dialog
    if (state.showSleepTimerDialog) {
        SleepTimerDialog(
            remainingMs = state.sleepTimerRemainingMs,
            onStartTimer = onStartSleepTimer,
            onCancelTimer = onCancelSleepTimer,
            onDismiss = onDismissSleepTimer
        )
    }

    // Privacy dialog
    if (state.showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = onDismissPrivacy,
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
                    onClick = onDismissPrivacy,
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

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun RetroRadioScreenPreview() {
    RetroRadioTheme {
        RetroRadioContent(
            state = RadioUiState(
                selectedLanguage = "malayalam",
                stations = RadioCatalog.airMalayalamStations,
                currentIndex = 1,
                isPoweredOn = false,
                statusText = StatusText.StationCount(RadioCatalog.airMalayalamStations.size)
            )
        )
    }
}

@Composable
private fun RadioHeader(
    isPoweredOn: Boolean,
    favoritesCount: Int,
    onTogglePower: () -> Unit,
    onOpenFavorites: () -> Unit
) {
    val ledDesc = stringResource(R.string.cd_power_led)
    val favsDesc = stringResource(R.string.cd_open_favorites)
    val ledColor by animateColorAsState(
        targetValue = if (isPoweredOn) LedRedOn else LedRedOff,
        label = "power_led"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(colors = listOf(WalnutMedium, WalnutDark, WalnutMedium))
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BrassPowerToggle(
                    isPoweredOn = isPoweredOn,
                    onToggle = onTogglePower
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .then(
                            if (isPoweredOn) {
                                Modifier.shadow(8.dp, CircleShape, ambientColor = LedGlowHalo, spotColor = LedGlowHalo)
                            } else {
                                Modifier
                            }
                        )
                        .clip(CircleShape)
                        .border(1.5.dp, BrassGold, CircleShape)
                        .background(ledColor)
                        .semantics { contentDescription = ledDesc }
                )
            }

            RadioEmblemBanner(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            )

            // Top-right circular Favorites cards button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(4.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .border(2.dp, BrassHighlight, CircleShape)
                    .background(
                        Brush.radialGradient(colors = listOf(CreamButtonTop, BrassGold))
                    )
                    .clickable(role = Role.Button, onClickLabel = favsDesc, onClick = onOpenFavorites)
                    .testTag("show_favorites_button")
                    .semantics { contentDescription = favsDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CollectionsBookmark,
                    contentDescription = null,
                    tint = WalnutDark,
                    modifier = Modifier.size(20.dp)
                )
                if (favoritesCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(HeartRed)
                            .border(1.dp, CreamLight, CircleShape)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 3.dp, color = BrassGold)
    }
}

@Composable
private fun AsymmetricRadioDeck(
    vuLevel: Float,
    vuStatusLabel: String,
    dialProgress: Float,
    isOnAir: Boolean,
    leftCaption: String,
    rightCaption: String,
    deckHeight: Dp
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(deckHeight)
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, BrassBorder, RoundedCornerShape(10.dp))
            .background(DeckRecess)
            .padding(5.dp)
    ) {
        val vuSize = minOf(maxWidth * 0.45f, deckHeight * 0.78f)
        val grillWidth = maxWidth * 0.68f
        val grillHeight = deckHeight * 0.36f
        val freqWidth = maxWidth * 0.56f
        val freqHeight = deckHeight * 0.54f

        // Top-right woven speaker grill with compass medallion
        SpeakerGrillWithMedallion(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(grillWidth)
                .height(grillHeight)
        )

        // Bottom-right arch FM frequency dial
        FrequencyMeterDial(
            dialProgress = dialProgress,
            isOnAir = isOnAir,
            leftCaption = leftCaption,
            rightCaption = rightCaption,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(freqWidth)
                .height(freqHeight)
        )

        // Middle-left circular VU meter overlapping curved deck region
        VuMeterDial(
            level = vuLevel,
            statusLabel = vuStatusLabel,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 2.dp, y = (-4).dp)
                .size(vuSize)
        )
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
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
            color = InkSection
        )
        Text(
            text = right,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.0.sp,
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
            fontSize = 10.5.sp,
            color = InkSection
        )
        Text(
            text = center,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            letterSpacing = 1.sp,
            color = InkSection
        )
        Text(
            text = right,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            color = InkSection
        )
    }
}

@Composable
private fun LanguagePillSelector(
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
                .heightIn(min = 48.dp)
                .shadow(2.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .border(2.dp, BrassBorderDark, RoundedCornerShape(10.dp))
                .padding(1.5.dp)
                .clip(RoundedCornerShape(9.dp))
                .border(1.5.dp, BrassHighlight, RoundedCornerShape(9.dp))
                .background(
                    Brush.verticalGradient(colors = listOf(CreamButtonTop, CreamButtonBottom))
                )
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("language_dropdown")
                .semantics { contentDescription = dropdownDesc },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selected.scriptLabel,
                fontFamily = MalayalamSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = selected.englishLabel,
                    fontFamily = RetroSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    color = InkMuted
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = InkDark
                )
            }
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
                            text = lang.combinedLabel,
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
private fun QuickBandTray(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, BrassBorderDark, RoundedCornerShape(10.dp))
            .background(BrassBorderDark)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RadioCatalog.quickBands.forEach { band ->
            val isActive = band.code == selectedLanguageCode
            val shortLabel = band.shortCode ?: band.code.take(3).uppercase()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .border(
                        width = if (isActive) 2.dp else 1.5.dp,
                        color = if (isActive) BrassHighlight else BrassBorder,
                        shape = RoundedCornerShape(7.dp)
                    )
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
private fun VintageBrassSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true,
    steps: Int = 0,
    contentDescriptionText: String,
    testTagName: String
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp),
        contentAlignment = Alignment.Center
    ) {
        // Metallic grooved track + vertical-ribbed brass thumb drawn visually
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
        ) {
            val thumbW = 28.dp.toPx()
            val thumbH = 26.dp.toPx()
            val padX = thumbW / 2f
            val trackLen = (size.width - thumbW).coerceAtLeast(1f)
            val centerY = size.height / 2f
            val trackH = 10.dp.toPx()

            // Outer brass groove frame
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(BrassBorderDark, BrassGold)),
                topLeft = Offset(2.dp.toPx(), centerY - trackH / 2f - 1.5.dp.toPx()),
                size = Size(size.width - 4.dp.toPx(), trackH + 3.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Inner recessed dark rail
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(SliderTrackBottom, SliderTrackTop)),
                topLeft = Offset(4.dp.toPx(), centerY - trackH / 2f),
                size = Size(size.width - 8.dp.toPx(), trackH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            // Active brass fill up to thumb
            val thumbCenterX = padX + trackLen * fraction
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(BrassHighlight, BrassBorder)),
                topLeft = Offset(4.dp.toPx(), centerY - 2.dp.toPx()),
                size = Size((thumbCenterX - 4.dp.toPx()).coerceAtLeast(0f), 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )

            // Ribbed rectangular brass thumb knob
            val thumbLeft = thumbCenterX - thumbW / 2f
            val thumbTop = centerY - thumbH / 2f
            drawRoundRect(
                color = WalnutDark,
                topLeft = Offset(thumbLeft + 1.dp.toPx(), thumbTop + 2.dp.toPx()),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(BrassBorderDark, BrassHighlight, BrassGold, BrassBorderDark)
                ),
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            drawRoundRect(
                color = BrassHighlight,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx())
            )
            // Vertical knurled ribs
            for (r in -2..2) {
                val rx = thumbCenterX + r * 4.dp.toPx()
                drawLine(
                    color = BrassBorderDark,
                    start = Offset(rx, thumbTop + 4.dp.toPx()),
                    end = Offset(rx, thumbTop + thumbH - 4.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx()
                )
            }
        }

        // Real accessible M3 Slider (transparent visual overlay for gestures & TalkBack)
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier
                .fillMaxWidth()
                .requiredHeight(48.dp)
                .testTag(testTagName)
                .semantics { contentDescription = contentDescriptionText },
            colors = SliderDefaults.colors(
                thumbColor = Color.Transparent,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
                disabledThumbColor = Color.Transparent,
                disabledActiveTrackColor = Color.Transparent,
                disabledInactiveTrackColor = Color.Transparent
            )
        )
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

    VintageBrassSlider(
        value = currentIndex.toFloat().coerceIn(0f, upper),
        valueRange = 0f..upper,
        onValueChange = { if (enabled) onScrub(it.roundToInt()) },
        onValueChangeFinished = { if (enabled) onCommit() },
        enabled = enabled,
        contentDescriptionText = sliderDesc,
        testTagName = "tuning_slider"
    )
}

@Composable
private fun VolumeSlider(
    volume: Float,
    maxSteps: Int,
    onVolumeChange: (Float) -> Unit
) {
    val sliderDesc = stringResource(R.string.cd_volume_slider)
    VintageBrassSlider(
        value = volume.coerceIn(0f, 1f),
        valueRange = 0f..1f,
        steps = (maxSteps - 1).coerceAtLeast(0),
        onValueChange = onVolumeChange,
        contentDescriptionText = sliderDesc,
        testTagName = "volume_slider"
    )
}

@Composable
private fun StationControlRow(
    stationName: String,
    stationSubtitle: String,
    stationMeta: String,
    isFavorite: Boolean,
    hasStations: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val favDesc = stringResource(R.string.cd_toggle_favorite)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StationNavButton(
            arrow = "◀",
            label = stringResource(R.string.label_prev),
            desc = stringResource(R.string.cd_prev_station),
            enabled = hasStations,
            onClick = onPrev,
            modifier = Modifier
                .widthIn(min = 56.dp)
                .testTag("prev_button")
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 64.dp)
                .shadow(3.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .border(2.5.dp, BrassBorderDark, RoundedCornerShape(14.dp))
                .padding(1.5.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, BrassHighlight, RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(colors = listOf(StationCardTop, StationCardBottom))
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(start = 10.dp, end = 42.dp, top = 6.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stationName,
                    fontFamily = MalayalamSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = InkMeter,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stationSubtitle,
                    fontFamily = RetroSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.8.sp,
                    color = InkMeter,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stationMeta,
                    fontFamily = RetroSerifFontFamily,
                    fontSize = 10.sp,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                enabled = hasStations,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .testTag("add_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = favDesc,
                    tint = if (isFavorite) HeartRed else InkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        StationNavButton(
            arrow = "▶",
            label = stringResource(R.string.label_next),
            desc = stringResource(R.string.cd_next_station),
            enabled = hasStations,
            onClick = onNext,
            modifier = Modifier
                .widthIn(min = 56.dp)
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
            .defaultMinSize(minWidth = 56.dp, minHeight = 64.dp)
            .shadow(3.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, BrassBorderDark, RoundedCornerShape(10.dp))
            .padding(1.5.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.5.dp, BrassHighlight, RoundedCornerShape(9.dp))
            .background(
                Brush.verticalGradient(colors = listOf(CreamButtonTop, CreamButtonBottom))
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = desc,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .semantics { contentDescription = desc },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = arrow,
            fontSize = 15.sp,
            color = if (enabled) InkDark else InkMuted
        )
        Text(
            text = label,
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (enabled) InkDark else InkMuted
        )
    }
}

@Composable
private fun CircularBrassButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .border(2.5.dp, if (isHighlighted) LampOn else BrassBorderDark, CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
            .border(1.5.dp, BrassHighlight, CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isHighlighted) {
                        listOf(ActiveBandTop, ActiveBandBottom)
                    } else {
                        listOf(CreamButtonTop, CreamButtonBottom)
                    }
                )
            )
            .clickable(role = Role.Button, onClickLabel = contentDesc, onClick = onClick)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InkDark,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun DockedBrassFooter(
    onPrivacyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .shadow(4.dp, tabShape)
            .clip(tabShape)
            .border(2.dp, BrassHighlight, tabShape)
            .background(
                Brush.verticalGradient(colors = listOf(BrassGold, BrassBorderDark))
            )
            .clickable(role = Role.Button, onClick = onPrivacyClick)
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("privacy_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(LedGreenOn)
                .border(1.dp, WalnutDark, CircleShape)
        )
        Text(
            text = "${stringResource(R.string.footer_developed_by)}  |  ${stringResource(R.string.footer_privacy)}",
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            letterSpacing = 0.9.sp,
            color = FooterText,
            maxLines = 1
        )
    }
}

@Composable
private fun SearchStationDialog(
    query: String,
    stations: List<RadioStation>,
    onQueryChange: (String) -> Unit,
    onSelectStation: (RadioStation) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val filtered = remember(query, stations) {
        val q = query.trim()
        if (q.isEmpty()) stations else stations.filter { it.name.contains(q, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamLight,
        titleContentColor = InkDark,
        title = {
            Text(
                text = stringResource(R.string.search_dialog_title),
                fontFamily = MalayalamSerifFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            fontFamily = MalayalamSerifFontFamily,
                            color = InkMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search_station),
                            tint = InkDark
                        )
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = InkMuted
                                )
                            }
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focusManager.clearFocus()
                        onSubmit()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SearchFieldBg,
                        unfocusedContainerColor = SearchFieldBg,
                        focusedBorderColor = BrassBorder,
                        unfocusedBorderColor = BrassBorder,
                        focusedTextColor = InkDark,
                        unfocusedTextColor = InkDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = stringResource(R.string.status_not_found),
                        fontFamily = MalayalamSerifFontFamily,
                        color = InkMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.urlResolved }) { station ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, BrassBorder, RoundedCornerShape(8.dp))
                                    .background(CreamMid)
                                    .clickable { onSelectStation(station) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = station.name,
                                        fontFamily = MalayalamSerifFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = station.subtitle,
                                        fontFamily = RetroSerifFontFamily,
                                        fontSize = 10.sp,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.dialog_close),
                    fontFamily = MalayalamSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = WalnutDark
                )
            }
        }
    )
}

@Composable
private fun FavoritesListDialog(
    favorites: List<RadioStation>,
    onPlayStation: (RadioStation) -> Unit,
    onRemoveFavorite: (RadioStation) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamLight,
        titleContentColor = InkDark,
        title = {
            Text(
                text = stringResource(R.string.favorites_dialog_title),
                fontFamily = MalayalamSerifFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (favorites.isEmpty()) {
                Text(
                    text = stringResource(R.string.favorites_empty_message),
                    fontFamily = MalayalamSerifFontFamily,
                    color = InkSection
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(favorites, key = { it.urlResolved }) { station ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BrassBorder, RoundedCornerShape(8.dp))
                                .background(CreamMid)
                                .clickable { onPlayStation(station) }
                                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = station.name,
                                    fontFamily = MalayalamSerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = InkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = station.subtitle,
                                    fontFamily = RetroSerifFontFamily,
                                    fontSize = 10.sp,
                                    color = InkMuted
                                )
                            }
                            IconButton(onClick = { onRemoveFavorite(station) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_toggle_favorite),
                                    tint = InkMuted
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.dialog_close),
                    fontFamily = MalayalamSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = WalnutDark
                )
            }
        }
    )
}

@Composable
private fun SleepTimerDialog(
    remainingMs: Long,
    onStartTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    var hoursText by remember { mutableStateOf("0") }
    var minutesText by remember { mutableStateOf("30") }

    val parsedHours = (hoursText.toIntOrNull() ?: 0).coerceIn(0, 23)
    val parsedMinutes = (minutesText.toIntOrNull() ?: 0).coerceIn(0, 59)
    val totalMinutes = parsedHours * 60 + parsedMinutes
    val presets = remember { listOf(15, 30, 45, 60, 90) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamLight,
        titleContentColor = InkDark,
        title = {
            Text(
                text = stringResource(R.string.sleep_timer_title),
                fontFamily = MalayalamSerifFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (remainingMs > 0L) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, LampOn, RoundedCornerShape(10.dp))
                            .background(WalnutDark)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.sleep_timer_active_label),
                            fontFamily = MalayalamSerifFontFamily,
                            fontSize = 13.sp,
                            color = CreamLight
                        )
                        Text(
                            text = formatSleepTimer(remainingMs),
                            fontFamily = RetroSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = BrassHighlight
                        )
                    }
                }

                // Quick preset buttons
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.sleep_timer_presets),
                        fontFamily = MalayalamSerifFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = InkSection
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { mins ->
                            val isSelected = totalMinutes == mins
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) LampOn else BrassBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .background(
                                        if (isSelected) ActiveBandTop else CreamMid
                                    )
                                    .clickable(role = Role.Button) {
                                        hoursText = (mins / 60).toString()
                                        minutesText = (mins % 60).toString()
                                    }
                                    .testTag("sleep_preset_${mins}m"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.sleep_timer_preset_format, mins),
                                    fontFamily = RetroSerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = InkDark
                                )
                            }
                        }
                    }
                }

                // Custom hours & minutes selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.sleep_timer_custom),
                        fontFamily = MalayalamSerifFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = InkSection
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TimerNumberStepperField(
                            label = stringResource(R.string.sleep_timer_hours),
                            valueText = hoursText,
                            onValueTextChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(2)
                                hoursText = digits
                            },
                            onStep = { delta ->
                                val next = (parsedHours + delta).coerceIn(0, 23)
                                hoursText = next.toString()
                            },
                            testTagPrefix = "sleep_hours",
                            modifier = Modifier.weight(1f)
                        )
                        TimerNumberStepperField(
                            label = stringResource(R.string.sleep_timer_minutes),
                            valueText = minutesText,
                            onValueTextChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(2)
                                minutesText = digits
                            },
                            onStep = { delta ->
                                val next = (parsedMinutes + delta).coerceIn(0, 59)
                                minutesText = next.toString()
                            },
                            testTagPrefix = "sleep_minutes",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (remainingMs > 0L) {
                    TextButton(
                        onClick = onCancelTimer,
                        modifier = Modifier.testTag("sleep_timer_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.sleep_timer_cancel),
                            fontFamily = MalayalamSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = HeartRed
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("sleep_timer_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.dialog_close),
                        fontFamily = MalayalamSerifFontFamily,
                        color = InkSection
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (totalMinutes > 0) onStartTimer(totalMinutes) },
                enabled = totalMinutes > 0,
                modifier = Modifier.testTag("sleep_timer_start_button")
            ) {
                Text(
                    text = stringResource(R.string.sleep_timer_start),
                    fontFamily = MalayalamSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (totalMinutes > 0) WalnutDark else InkMuted
                )
            }
        }
    )
}

@Composable
private fun TimerNumberStepperField(
    label: String,
    valueText: String,
    onValueTextChange: (String) -> Unit,
    onStep: (Int) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontFamily = MalayalamSerifFontFamily,
            fontSize = 11.sp,
            color = InkMuted
        )
        OutlinedTextField(
            value = valueText,
            onValueChange = onValueTextChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = RetroSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkDark,
                textAlign = TextAlign.Center
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SearchFieldBg,
                unfocusedContainerColor = SearchFieldBg,
                focusedBorderColor = BrassBorder,
                unfocusedBorderColor = BrassBorder,
                focusedTextColor = InkDark,
                unfocusedTextColor = InkDark
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = { onStep(-1) },
                modifier = Modifier.testTag("${testTagPrefix}_minus")
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "$label -",
                    tint = WalnutDark
                )
            }
            IconButton(
                onClick = { onStep(1) },
                modifier = Modifier.testTag("${testTagPrefix}_plus")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "$label +",
                    tint = WalnutDark
                )
            }
        }
    }
}
