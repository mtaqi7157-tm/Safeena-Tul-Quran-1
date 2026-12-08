package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AudioPlaybackState
import com.example.data.local.AudioReciterEntity
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.SurahEntity
import com.example.data.preferences.ReaderSettings
import com.example.ui.components.BismillahCard
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    surahId: Int,
    initialAyahNumber: Int,
    viewModel: MainViewModel,
    readerSettings: ReaderSettings,
    bookmarks: List<BookmarkEntity>,
    reciters: List<AudioReciterEntity>,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onNavigateToSurah: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalSafeenaColors.current
    val coroutineScope = rememberCoroutineScope()

    val surah by viewModel.observeSurah(surahId).collectAsStateWithLifecycle(initialValue = null)
    val ayahs by viewModel.observeAyahs(surahId).collectAsStateWithLifecycle(initialValue = emptyList())

    val listState = rememberLazyListState()
    var showSettingsSheet by remember { mutableStateOf(false) }
    var focusedAyahNumber by remember(surahId, initialAyahNumber) { mutableIntStateOf(initialAyahNumber) }

    val bookmarkedKeys = remember(bookmarks) {
        bookmarks.map { it.surahId to it.numberInSurah }.toHashSet()
    }

    // Scroll to initial ayah when ayahs load and save last read position
    LaunchedEffect(surahId, initialAyahNumber, ayahs.size) {
        val currentSurah = surah
        if (currentSurah != null && ayahs.isNotEmpty()) {
            val targetIdx = ayahs.indexOfFirst { it.numberInSurah == initialAyahNumber }.coerceAtLeast(0)
            // +1 if Bismillah header exists (surahId != 1 && surahId != 9), plus 1 for surah header
            val headerOffset = if (surahId != 1 && surahId != 9) 2 else 1
            listState.scrollToItem((targetIdx + headerOffset).coerceAtMost(ayahs.size + headerOffset))
            val targetAyah = ayahs.getOrNull(targetIdx)
            if (targetAyah != null) {
                focusedAyahNumber = targetAyah.numberInSurah
                viewModel.saveLastRead(currentSurah, targetAyah)
            }
        }
    }

    val currentAyahObj = remember(ayahs, focusedAyahNumber) {
        ayahs.firstOrNull { it.numberInSurah == focusedAyahNumber } ?: ayahs.firstOrNull()
    }

    Scaffold(
        topBar = {
            SafeenaTopAppBar(
                title = surah?.let { "${it.id}. ${it.englishName}" } ?: "Surah $surahId",
                subtitle = surah?.let { "${it.nameUr} • Juz ${currentAyahObj?.juz ?: 1} • ${it.ayahCount} Ayahs" },
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { viewModel.setDarkMode(!readerSettings.isDarkMode) },
                        modifier = Modifier.testTag("reader_dark_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (readerSettings.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle light or dark reading mode",
                            tint = colors.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Reader settings", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = colors.headerGreen,
                contentColor = Color.White,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { if (surahId > 1) onNavigateToSurah(surahId - 1, 1) },
                        enabled = surahId > 1,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("prev_surah_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                        Text("Prev Surah", fontSize = 12.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val prevNum = (focusedAyahNumber - 1).coerceAtLeast(1)
                                focusedAyahNumber = prevNum
                                val idx = ayahs.indexOfFirst { it.numberInSurah == prevNum }.coerceAtLeast(0)
                                val offset = if (surahId != 1 && surahId != 9) 2 else 1
                                coroutineScope.launch { listState.animateScrollToItem(idx + offset) }
                                val s = surah
                                val a = ayahs.getOrNull(idx)
                                if (s != null && a != null) viewModel.saveLastRead(s, a)
                            },
                            enabled = focusedAyahNumber > 1,
                            modifier = Modifier.testTag("prev_ayah_button")
                        ) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Previous Ayah", tint = colors.goldAccent)
                        }
                        Text(
                            text = "Ayah $focusedAyahNumber/${surah?.ayahCount ?: ayahs.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.goldAccent
                        )
                        IconButton(
                            onClick = {
                                val maxAyah = surah?.ayahCount ?: ayahs.size
                                val nextNum = (focusedAyahNumber + 1).coerceAtMost(maxAyah)
                                focusedAyahNumber = nextNum
                                val idx = ayahs.indexOfFirst { it.numberInSurah == nextNum }.coerceAtLeast(0)
                                val offset = if (surahId != 1 && surahId != 9) 2 else 1
                                coroutineScope.launch { listState.animateScrollToItem(idx + offset) }
                                val s = surah
                                val a = ayahs.getOrNull(idx)
                                if (s != null && a != null) viewModel.saveLastRead(s, a)
                            },
                            enabled = focusedAyahNumber < (surah?.ayahCount ?: ayahs.size),
                            modifier = Modifier.testTag("next_ayah_button")
                        ) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Next Ayah", tint = colors.goldAccent)
                        }
                    }

                    TextButton(
                        onClick = { if (surahId < 114) onNavigateToSurah(surahId + 1, 1) },
                        enabled = surahId < 114,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("next_surah_button")
                    ) {
                        Text("Next Surah", fontSize = 12.sp)
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                    }
                }
            }
        }
    ) { innerPadding ->
        if (surah == null || ayahs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.headerGreen)
            }
        } else {
            val currentSurah = surah!!
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Surah Information Header Card
                item(key = "surah_header") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.headerGreen,
                        border = BorderStroke(1.2.dp, colors.goldAccent)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = currentSurah.nameAr,
                                fontFamily = ArabicQuranFontFamily,
                                fontSize = 30.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${currentSurah.nameUr}  •  ${currentSurah.englishName} (${currentSurah.englishNameTranslation})",
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 15.sp,
                                color = colors.goldAccent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${currentSurah.revelationType} (${currentSurah.revelationTypeUr}) • ${currentSurah.ayahCount} Ayahs • ترجمہ: مولانا فتح محمد جالندھری",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.playFullSurah(currentSurah) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.goldAccent,
                                        contentColor = colors.headerGreen
                                    ),
                                    modifier = Modifier.testTag("reader_play_full_surah")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Recite Surah", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { showSettingsSheet = true },
                                    border = BorderStroke(1.dp, colors.goldAccent),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Font & Reciter")
                                }
                            }
                        }
                    }
                }

                // Respect Quran structure: Bismillah heading for Surahs 2..114 except Surah 9 At-Tawbah
                if (currentSurah.id != 1 && currentSurah.id != 9) {
                    item(key = "bismillah_heading") {
                        BismillahCard()
                    }
                }

                // Ayah Cards
                items(ayahs, key = { it.globalNumber }) { ayah ->
                    val isBookmarked = bookmarkedKeys.contains(ayah.surahId to ayah.numberInSurah)
                    val isCurrentlyPlaying = audioState.isVisible &&
                        audioState.currentSurahId == ayah.surahId &&
                        audioState.currentAyahNumber == ayah.numberInSurah &&
                        audioState.isPlaying

                    AyahCard(
                        surah = currentSurah,
                        ayah = ayah,
                        arabicFontSizeSp = readerSettings.arabicFontSizeSp,
                        urduFontSizeSp = readerSettings.urduFontSizeSp,
                        showEnglish = readerSettings.showEnglishTranslation,
                        isBookmarked = isBookmarked,
                        isFocused = focusedAyahNumber == ayah.numberInSurah,
                        isPlayingAudio = isCurrentlyPlaying,
                        onPlay = {
                            focusedAyahNumber = ayah.numberInSurah
                            viewModel.saveLastRead(currentSurah, ayah)
                            viewModel.playAyah(currentSurah, ayahs, ayah.numberInSurah)
                        },
                        onBookmark = {
                            focusedAyahNumber = ayah.numberInSurah
                            viewModel.toggleBookmark(currentSurah, ayah)
                        },
                        onCopy = {
                            val formatted = "${ayah.textAr}\n\n${ayah.textUr}\n(ترجمہ: مولانا فتح محمد جالندھری)\n[${currentSurah.englishName} ${currentSurah.id}:${ayah.numberInSurah}]"
                            copyToClipboard(context, "Ayah ${currentSurah.id}:${ayah.numberInSurah}", formatted)
                        },
                        onShare = {
                            val formatted = "${ayah.textAr}\n\n${ayah.textUr}\n(ترجمہ: مولانا فتح محمد جالندھری)\n— ${currentSurah.englishName} (${currentSurah.id}:${ayah.numberInSurah}) | Safeenat-ul-Quran"
                            shareText(context, "${currentSurah.englishName} ${currentSurah.id}:${ayah.numberInSurah}", formatted)
                        },
                        onSetLastRead = {
                            focusedAyahNumber = ayah.numberInSurah
                            viewModel.saveLastRead(currentSurah, ayah)
                        }
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Quran Reader Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text("Arabic Font Size: ${readerSettings.arabicFontSizeSp.toInt()} sp")
                Slider(
                    value = readerSettings.arabicFontSizeSp,
                    onValueChange = { viewModel.updateArabicFontSize(it) },
                    valueRange = 20f..44f
                )

                Text("Urdu Jalandhry Font Size: ${readerSettings.urduFontSizeSp.toInt()} sp")
                Slider(
                    value = readerSettings.urduFontSizeSp,
                    onValueChange = { viewModel.updateUrduFontSize(it) },
                    valueRange = 14f..30f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Reading Mode")
                    Switch(
                        checked = readerSettings.isDarkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show English Translation")
                    Switch(
                        checked = readerSettings.showEnglishTranslation,
                        onCheckedChange = { viewModel.setShowEnglish(it) }
                    )
                }

                Text("Select Reciter (Qari)", style = MaterialTheme.typography.titleMedium)
                reciters.forEach { reciter ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = readerSettings.selectedReciterId == reciter.id,
                            onClick = { viewModel.selectReciter(reciter.id) }
                        )
                        Column {
                            Text(reciter.nameEn, style = MaterialTheme.typography.bodyLarge)
                            Text("${reciter.nameUr} • ${reciter.style}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun AyahCard(
    surah: SurahEntity,
    ayah: AyahEntity,
    arabicFontSizeSp: Float,
    urduFontSizeSp: Float,
    showEnglish: Boolean,
    isBookmarked: Boolean,
    isFocused: Boolean,
    isPlayingAudio: Boolean,
    onPlay: () -> Unit,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSetLastRead: () -> Unit
) {
    val colors = LocalSafeenaColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${surah.id}_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isPlayingAudio) colors.softBannerBg else colors.readingPaper,
        border = BorderStroke(
            width = if (isFocused || isPlayingAudio) 1.6.dp else 1.dp,
            color = if (isFocused || isPlayingAudio) colors.goldAccent else colors.goldBorder
        ),
        tonalElevation = if (isFocused) 2.dp else 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.headerGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${ayah.numberInSurah}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Juz ${ayah.juz} • Page ${ayah.page}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.readingMutedInk
                    )
                    if (ayah.sajda) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.goldAccent.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Sajdah",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.headerGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onPlay, modifier = Modifier.testTag("play_ayah_${surah.id}_${ayah.numberInSurah}")) {
                        Icon(
                            imageVector = if (isPlayingAudio) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                            contentDescription = "Play Ayah ${ayah.numberInSurah}",
                            tint = colors.headerGreen
                        )
                    }
                    IconButton(onClick = onBookmark, modifier = Modifier.testTag("bookmark_ayah_${surah.id}_${ayah.numberInSurah}")) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Ayah ${ayah.numberInSurah}",
                            tint = if (isBookmarked) colors.goldAccent else colors.readingMutedInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Arabic Uthmani Text (Strictly RTL)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "${ayah.textAr}  ﴿${toArabicDigits(ayah.numberInSurah)}﴾",
                    fontFamily = ArabicQuranFontFamily,
                    fontSize = arabicFontSizeSp.sp,
                    lineHeight = (arabicFontSizeSp * 1.75f).sp,
                    color = colors.readingInk,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.goldBorder)
                Spacer(modifier = Modifier.height(10.dp))

                // Maulana Fateh Muhammad Jalandhry Urdu Translation (Strictly RTL)
                Text(
                    text = ayah.textUr,
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = urduFontSizeSp.sp,
                    lineHeight = (urduFontSizeSp * 1.9f).sp,
                    color = colors.readingMutedInk,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showEnglish) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ayah.textEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.readingMutedInk
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onSetLastRead) {
                    Icon(Icons.Filled.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mark Read", fontSize = 12.sp)
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Ayah", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = "Share Ayah", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
