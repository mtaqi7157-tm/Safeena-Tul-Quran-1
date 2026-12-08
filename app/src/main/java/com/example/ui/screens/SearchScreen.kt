package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.QuranSearchResults
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily

@Composable
fun SearchScreen(
    query: String,
    isSearching: Boolean,
    results: QuranSearchResults,
    onQueryChange: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenReader: (Int, Int) -> Unit
) {
    val colors = LocalSafeenaColors.current
    val suggestions = listOf("Al-Fatihah", "2:255", "Juz 30", "الرحمن", "رحم", "Mercy")

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(
            title = "Search Quran Majeed",
            subtitle = "Surah, Arabic, Urdu, English, Ayah No, or Juz",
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
                onValueChange = onQueryChange,
                placeholder = { Text("Search Surah, '2:255', 'Juz 30', Arabic, or Urdu...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("quran_search_input")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestions) { chip ->
                    AssistChip(
                        onClick = { onQueryChange(chip) },
                        label = { Text(chip) }
                    )
                }
            }

            if (isSearching) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.headerGreen)
                }
            } else if (query.isBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Search across all 114 Surahs, 30 Paras, Uthmani Arabic text, Maulana Fateh Muhammad Jalandhry Urdu translation, and English.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.readingMutedInk
                    )
                }
            } else if (results.surahMatches.isEmpty() && results.juzMatches.isEmpty() && results.ayahMatches.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Quran matches found for \"$query\".",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.readingMutedInk
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (results.juzMatches.isNotEmpty()) {
                        item {
                            Text(
                                text = "Matching Paras (Juz)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(results.juzMatches, key = { "juz_${it.juzNumber}" }) { juz ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenReader(juz.startSurahId, juz.startAyahNumber) },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder)
                            ) {
                                ListItem(
                                    headlineContent = { Text("Para / Juz ${juz.juzNumber} — ${juz.startSurahEnglishName}") },
                                    supportingContent = { Text("Opens Surah ${juz.startSurahId}, Ayah ${juz.startAyahNumber}") }
                                )
                            }
                        }
                    }

                    if (results.surahMatches.isNotEmpty()) {
                        item {
                            Text(
                                text = "Matching Surahs (${results.surahMatches.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(results.surahMatches, key = { "surah_${it.id}" }) { s ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_surah_${s.id}")
                                    .clickable { onOpenReader(s.id, 1) },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${s.id}. ${s.englishName}", fontWeight = FontWeight.SemiBold)
                                        Text("${s.englishNameTranslation} • ${s.ayahCount} Ayahs", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(s.nameUr, fontFamily = UrduNastaliqFontFamily, fontSize = 16.sp, color = colors.headerGreen)
                                }
                            }
                        }
                    }

                    if (results.ayahMatches.isNotEmpty()) {
                        item {
                            Text(
                                text = "Matching Ayahs (${results.ayahMatches.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(results.ayahMatches, key = { "ayah_${it.globalNumber}" }) { hit ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_ayah_${hit.surahId}_${hit.numberInSurah}")
                                    .clickable { onOpenReader(hit.surahId, hit.numberInSurah) },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "${hit.surahEnglishName} (${hit.surahNameUr}) • ${hit.surahId}:${hit.numberInSurah} • Juz ${hit.juz}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = hit.textAr,
                                            fontFamily = ArabicQuranFontFamily,
                                            fontSize = 20.sp,
                                            lineHeight = 34.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = hit.textUr,
                                            fontFamily = UrduNastaliqFontFamily,
                                            fontSize = 15.sp,
                                            lineHeight = 26.sp,
                                            color = colors.readingMutedInk,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
