package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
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
import com.example.data.local.BookmarkEntity
import com.example.data.local.DuaEntity
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    bookmarkedDuas: List<DuaEntity>,
    onBack: (() -> Unit)? = null,
    onOpenReader: (Int, Int) -> Unit,
    onRemoveBookmark: (Int, Int) -> Unit,
    onToggleDuaBookmark: (DuaEntity) -> Unit
) {
    val colors = LocalSafeenaColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(
            title = "Bookmarks",
            subtitle = "محفوظ آیات اور دعائیں",
            onBack = onBack
        )

        if (bookmarks.isEmpty() && bookmarkedDuas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = colors.goldAccent,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No bookmarks saved yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tap the bookmark icon on any Quran Ayah or Dua to save it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.readingMutedInk
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (bookmarks.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Quran Ayahs (${bookmarks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(bookmarks, key = { "bm_${it.surahId}_${it.numberInSurah}" }) { bm ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bookmark_item_${bm.surahId}_${bm.numberInSurah}")
                                .clickable { onOpenReader(bm.surahId, bm.numberInSurah) },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${bm.surahEnglishName} (${bm.surahNameUr}) • ${bm.surahId}:${bm.numberInSurah}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.headerGreen
                                    )
                                    IconButton(onClick = { onRemoveBookmark(bm.surahId, bm.numberInSurah) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove bookmark")
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = bm.textAr,
                                        fontFamily = ArabicQuranFontFamily,
                                        fontSize = 20.sp,
                                        lineHeight = 34.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bm.textUr,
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

                if (bookmarkedDuas.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Duas (${bookmarkedDuas.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(bookmarkedDuas, key = { "bm_dua_${it.id}" }) { dua ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(dua.titleEn, style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { onToggleDuaBookmark(dua) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove Dua bookmark")
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = dua.arabicText,
                                        fontFamily = ArabicQuranFontFamily,
                                        fontSize = 19.sp,
                                        lineHeight = 32.sp,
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
