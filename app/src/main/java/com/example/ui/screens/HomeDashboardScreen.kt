package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.*
import com.example.data.preferences.CmsSettings
import com.example.data.preferences.ReadingProgress
import com.example.ui.components.IslamicGeometricWatermark
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.util.HijriDateHelper

data class QuickNavTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val testTag: String
)

@Composable
fun HomeDashboardScreen(
    cms: CmsSettings,
    progress: ReadingProgress,
    dailyAyah: AyahWithSurah?,
    dailyHadith: HadithEntity?,
    dailyDua: DuaEntity?,
    announcements: List<AnnouncementEntity>,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    onOpenReader: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSafeenaColors.current
    val hijriToday = remember { HijriDateHelper.today() }

    val quickSections = remember(progress) {
        listOf(
            QuickNavTile("Quran Majeed", "114 Surahs", Icons.AutoMirrored.Filled.MenuBook, "surah_index", "quick_quran"),
            QuickNavTile("Para Index", "30 Paras (Juz)", Icons.Filled.ViewModule, "para_index", "quick_para"),
            QuickNavTile("Dua & Azkar", "8 Categories", Icons.Filled.Favorite, "dua_azkar", "quick_dua"),
            QuickNavTile("Bookmarks", "Saved Ayahs", Icons.Filled.Bookmark, "bookmarks", "quick_bookmarks"),
            QuickNavTile("Search", "Arabic & Urdu", Icons.Filled.Search, "search", "quick_search"),
            QuickNavTile("Daily Ayah", "Verse of Day", Icons.Filled.AutoAwesome, "daily_ayah", "quick_daily_ayah"),
            QuickNavTile("Daily Hadith", "Authentic Sunnah", Icons.Filled.FormatQuote, "daily_hadith", "quick_daily_hadith"),
            QuickNavTile("Hijri Calendar", "Islamic Dates", Icons.Filled.CalendarMonth, "calendar", "quick_calendar"),
            QuickNavTile("Continue", "S${progress.lastSurahId}:${progress.lastAyahNumber}", Icons.Filled.PlayArrow, "continue_reading", "quick_continue"),
            QuickNavTile("About Us", "Safeena Hussaini", Icons.Filled.Info, "about", "quick_about"),
            QuickNavTile("Contact", "Reach Idara", Icons.Filled.Call, "contact", "quick_contact"),
            QuickNavTile("Privacy", "Policy & Trust", Icons.Filled.VerifiedUser, "privacy", "quick_privacy"),
            QuickNavTile("Admin Panel", "CMS & Settings", Icons.Filled.AdminPanelSettings, "admin", "quick_admin")
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        IslamicGeometricWatermark(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Sanctuary Banner with Bismillah, Title, Islamic Date & Welcome
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.headerGreen)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_quran),
                        contentDescription = "Islamic geometric illumination header",
                        contentScale = ContentScale.Crop,
                        alpha = 0.42f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        colors.headerGreen.copy(alpha = 0.55f),
                                        colors.headerGreen.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "SAFEENAT-UL-QURAN",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = "سفینۃ القرآن • ادارہ سفینہ حسینی",
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { onNavigate("search") },
                                    modifier = Modifier.testTag("home_search_button")
                                ) {
                                    Icon(Icons.Filled.Search, contentDescription = "Search Quran", tint = Color.White)
                                }
                                IconButton(
                                    onClick = { onToggleDarkMode(!isDarkMode) },
                                    modifier = Modifier.testTag("home_theme_button")
                                ) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = "Toggle theme",
                                        tint = colors.goldAccent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                fontFamily = ArabicQuranFontFamily,
                                fontSize = 28.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, colors.goldAccent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "${hijriToday.formattedEn}  •  ${hijriToday.formattedGregorian}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = cms.welcomeMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Continue Reading Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("continue_reading_card")
                        .clickable { onOpenReader(progress.lastSurahId, progress.lastAyahNumber) },
                    shape = RoundedCornerShape(18.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.2.dp, colors.goldAccent.copy(alpha = 0.55f)),
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(colors.headerGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Continue Reading",
                                tint = colors.goldAccent
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CONTINUE READING",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.goldAccent,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp
                            )
                            Text(
                                text = "${progress.lastSurahEnglishName} (${progress.lastSurahNameUr})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.readingInk
                            )
                            Text(
                                text = "Last Read: Ayah ${progress.lastAyahNumber} • Juz ${progress.lastJuz}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.readingMutedInk
                            )
                        }
                        FilledTonalButton(
                            onClick = { onOpenReader(progress.lastSurahId, progress.lastAyahNumber) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.headerGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("continue_reading_button")
                        ) {
                            Text("Resume")
                        }
                    }
                }
            }

            // Quran Reading Progress
            if (cms.showProgress) {
                item {
                    val fraction = (progress.ayahsReadCount.toFloat() / 6236f).coerceIn(0f, 1f)
                    val pct = (fraction * 100).toInt()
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
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Quran Reading Progress",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.readingInk
                                )
                                Text(
                                    text = "${progress.ayahsReadCount} / 6,236 Ayahs ($pct%)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.goldAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                color = colors.headerGreen,
                                trackColor = colors.softBannerBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }

            // Quick Access to all Quran Sections
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeaderRow(
                        title = "Explore Safeenat-ul-Quran",
                        urduTitle = "قرآن مجید اور تمام اسلامی گوشے"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        items(quickSections, key = { it.route }) { tile ->
                            Surface(
                                modifier = Modifier
                                    .width(126.dp)
                                    .testTag(tile.testTag)
                                    .clickable {
                                        if (tile.route == "continue_reading") {
                                            onOpenReader(progress.lastSurahId, progress.lastAyahNumber)
                                        } else {
                                            onNavigate(tile.route)
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder),
                                tonalElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.headerGreen.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.title,
                                            tint = colors.headerGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.readingInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tile.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.readingMutedInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Ayah Card
            if (cms.showDailyAyah && dailyAyah != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onOpenReader(dailyAyah.surahId, dailyAyah.numberInSurah) },
                        shape = RoundedCornerShape(18.dp),
                        color = colors.readingPaper,
                        border = BorderStroke(1.dp, colors.goldBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DAILY AYAH • ${dailyAyah.surahEnglishName} ${dailyAyah.surahId}:${dailyAyah.numberInSurah}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { onNavigate("daily_ayah") }) {
                                    Text("Read", color = colors.headerGreen)
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dailyAyah.textAr,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 40.sp,
                                    color = colors.readingInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = dailyAyah.textUr,
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 28.sp,
                                    color = colors.readingMutedInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ترجمہ: مولانا فتح محمد جالندھری",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.goldAccent
                            )
                        }
                    }
                }
            }

            // Daily Hadith Card
            if (cms.showDailyHadith && dailyHadith != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onNavigate("daily_hadith") },
                        shape = RoundedCornerShape(18.dp),
                        color = colors.readingPaper,
                        border = BorderStroke(1.dp, colors.goldBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DAILY HADITH",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dailyHadith.reference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.readingMutedInk
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dailyHadith.arabicText,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp,
                                    color = colors.readingInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dailyHadith.urduTranslation,
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 27.sp,
                                    color = colors.readingMutedInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dailyHadith.englishTranslation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.readingInk
                            )
                        }
                    }
                }
            }

            // Daily Dua Card
            if (cms.showDailyDua && dailyDua != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onNavigate("dua_azkar") },
                        shape = RoundedCornerShape(18.dp),
                        color = colors.readingPaper,
                        border = BorderStroke(1.dp, colors.goldBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "DAILY DUA • ${dailyDua.titleEn}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = dailyDua.reference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.readingMutedInk
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dailyDua.arabicText,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 21.sp,
                                    lineHeight = 36.sp,
                                    color = colors.readingInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dailyDua.urduTranslation,
                                    fontFamily = UrduNastaliqFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 27.sp,
                                    color = colors.readingMutedInk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Featured Islamic Reminder & Announcements
            if (cms.showReminders) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.softBannerBg,
                        border = BorderStroke(1.dp, colors.goldBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TipsAndUpdates,
                                contentDescription = "Islamic reminder",
                                tint = colors.goldAccent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = cms.featuredReminder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.readingInk
                            )
                        }
                    }
                }
            }

            if (cms.showAnnouncements && announcements.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeaderRow(title = "Idara Announcements", urduTitle = "ادارہ سفینہ حسینی کے اعلانات")
                        announcements.take(3).forEach { ann ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = ann.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.headerGreen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = ann.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.readingMutedInk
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
