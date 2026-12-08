package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DuaCategories
import com.example.data.local.DuaEntity
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily

@Composable
fun DuaAzkarScreen(
    duas: List<DuaEntity>,
    onBack: (() -> Unit)? = null,
    onToggleBookmark: (DuaEntity) -> Unit,
    onPlayAudio: (DuaEntity) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalSafeenaColors.current
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember { listOf("All") + DuaCategories.allCategories + listOf("Bookmarked") }
    val filteredDuas = remember(duas, selectedCategory) {
        when (selectedCategory) {
            "All" -> duas
            "Bookmarked" -> duas.filter { it.isBookmarked }
            else -> duas.filter { it.category == selectedCategory }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(
            title = "Dua & Azkar",
            subtitle = "مسنون دعائیں اور صبح و شام کے اذکار",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_dua_banner),
                        contentDescription = "Dua and Azkar header illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(colors.headerGreen.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column {
                            Text(
                                text = "Authentic Supplications",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "مستند قرآنی اور مسنون دعائیں",
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 15.sp,
                                color = colors.goldAccent
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("dua_cat_$cat")
                        )
                    }
                }
            }

            if (filteredDuas.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No supplications found in this category.", color = colors.readingMutedInk)
                    }
                }
            } else {
                items(filteredDuas, key = { it.id }) { dua ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.readingPaper,
                        border = BorderStroke(1.dp, colors.goldBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dua.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = dua.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.readingInk
                                    )
                                    if (dua.titleUr.isNotBlank()) {
                                        Text(
                                            text = dua.titleUr,
                                            fontFamily = UrduNastaliqFontFamily,
                                            fontSize = 14.sp,
                                            color = colors.headerGreen
                                        )
                                    }
                                }
                                IconButton(onClick = { onToggleBookmark(dua) }) {
                                    Icon(
                                        imageVector = if (dua.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Bookmark Dua",
                                        tint = if (dua.isBookmarked) colors.goldAccent else colors.readingMutedInk
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dua.arabicText,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 40.sp,
                                    color = colors.readingInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = dua.urduTranslation,
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 28.sp,
                                    color = colors.readingMutedInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (dua.englishTranslation.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = dua.englishTranslation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.readingInk
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = colors.goldBorder)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Source: ${dua.reference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.goldAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!dua.audioUrl.isNullOrBlank()) {
                                        IconButton(onClick = { onPlayAudio(dua) }) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play Dua Audio", tint = colors.headerGreen)
                                        }
                                    }
                                    IconButton(onClick = {
                                        copyToClipboard(
                                            context,
                                            dua.titleEn,
                                            "${dua.arabicText}\n\n${dua.urduTranslation}\n\n${dua.englishTranslation}\n(${dua.reference})"
                                        )
                                    }) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Dua", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        shareText(
                                            context,
                                            dua.titleEn,
                                            "${dua.titleEn}\n${dua.arabicText}\n\n${dua.urduTranslation}\n(${dua.reference}) — Safeenat-ul-Quran"
                                        )
                                    }) {
                                        Icon(Icons.Filled.Share, contentDescription = "Share Dua", modifier = Modifier.size(18.dp))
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
