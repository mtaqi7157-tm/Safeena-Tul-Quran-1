package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.JuzSummary
import com.example.data.local.SurahEntity
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily

@Composable
fun SurahIndexScreen(
    surahs: List<SurahEntity>,
    onBack: (() -> Unit)? = null,
    onOpenSurah: (Int) -> Unit,
    onPlaySurah: (SurahEntity) -> Unit
) {
    val colors = LocalSafeenaColors.current
    var query by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("All") }

    val filtered = remember(surahs, query, filterType) {
        surahs.filter { s ->
            val matchesFilter = when (filterType) {
                "Meccan" -> s.revelationType.equals("Meccan", ignoreCase = true)
                "Medinan" -> s.revelationType.equals("Medinan", ignoreCase = true)
                else -> true
            }
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                s.englishName.contains(q, ignoreCase = true) ||
                s.englishNameTranslation.contains(q, ignoreCase = true) ||
                s.nameAr.contains(q) ||
                s.nameUr.contains(q) ||
                s.id.toString() == q
            matchesFilter && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(
            title = "Quran Majeed • Surah Index",
            subtitle = "فہرستِ سورہ ہائے قرآن مجید (114 Surahs)",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Filter Surah by name, Urdu, or number (1–114)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter Surahs") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("surah_filter_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All" to "All (114)", "Meccan" to "Makki", "Medinan" to "Madani").forEach { (key, label) ->
                    FilterChip(
                        selected = filterType == key,
                        onClick = { filterType = key },
                        label = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { surah ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("surah_item_${surah.id}")
                            .clickable { onOpenSurah(surah.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = colors.readingPaper,
                        border = BorderStroke(1.dp, colors.goldBorder),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.headerGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = surah.id.toString(),
                                    color = colors.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surah.englishName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.readingInk
                                )
                                Text(
                                    text = "${surah.englishNameTranslation} • ${surah.revelationType} (${surah.revelationTypeUr}) • ${surah.ayahCount} Ayahs",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.readingMutedInk
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = surah.nameAr,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 20.sp,
                                    color = colors.headerGreen
                                )
                                Text(
                                    text = surah.nameUr,
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 13.sp,
                                    color = colors.goldAccent
                                )
                            }
                            IconButton(
                                onClick = { onPlaySurah(surah) },
                                modifier = Modifier.testTag("play_surah_${surah.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play Surah ${surah.englishName}",
                                    tint = colors.headerGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParaIndexScreen(
    juzList: List<JuzSummary>,
    onBack: (() -> Unit)? = null,
    onOpenJuz: (surahId: Int, ayahNumber: Int) -> Unit
) {
    val colors = LocalSafeenaColors.current

    val urduJuzTitles = remember {
        listOf(
            "الم", "سيقول", "تلك الرسل", "لن تنالوا", "والمحصنات",
            "لا يحب الله", "وإذا سمعوا", "ولو أننا", "قال الملأ", "واعلموا",
            "يعتذرون", "وما من دابة", "وما أبرئ", "ربما", "سبحان الذي",
            "قال ألم", "اقترب للناس", "قد أفلح", "وقال الذين", "أمن خلق",
            "اتل ما أوحي", "ومن يقنت", "وما لي", "فمن أظلم", "إليه يرد",
            "حم", "قال فما خطبكم", "قد سمع الله", "تبارك الذي", "عم يتساءلون"
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(
            title = "Para / Juz Index",
            subtitle = "فہرستِ تیس پارے (30 Juz)",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(juzList, key = { it.juzNumber }) { juz ->
                val titleAr = urduJuzTitles.getOrElse(juz.juzNumber - 1) { "الجزء ${juz.juzNumber}" }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("juz_item_${juz.juzNumber}")
                        .clickable { onOpenJuz(juz.startSurahId, juz.startAyahNumber) },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.dp, colors.goldBorder),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.headerGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "J${juz.juzNumber}",
                                color = colors.goldAccent,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Para ${juz.juzNumber} • Starts at ${juz.startSurahEnglishName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.readingInk
                            )
                            Text(
                                text = "Surah ${juz.startSurahId}, Ayah ${juz.startAyahNumber} • ${juz.ayahCount} Ayahs",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.readingMutedInk
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = titleAr,
                                fontFamily = ArabicQuranFontFamily,
                                fontSize = 20.sp,
                                color = colors.headerGreen
                            )
                            Text(
                                text = juz.startSurahNameUr,
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 13.sp,
                                color = colors.goldAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
