package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AyahWithSurah
import com.example.data.local.CalendarEventEntity
import com.example.data.local.HadithEntity
import com.example.data.preferences.CmsSettings
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.util.HijriDateHelper

@Composable
fun DailyAyahScreen(
    dailyAyah: AyahWithSurah?,
    onBack: () -> Unit,
    onOpenInReader: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalSafeenaColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(title = "Daily Ayah", subtitle = "آج کی قرآنی آیت", onBack = onBack)

        if (dailyAyah == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.headerGreen)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.2.dp, colors.goldAccent)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "${dailyAyah.surahEnglishName} (${dailyAyah.surahNameUr}) • Ayah ${dailyAyah.surahId}:${dailyAyah.numberInSurah}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.goldAccent
                        )
                        Spacer(Modifier.height(14.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = dailyAyah.textAr,
                                fontFamily = ArabicQuranFontFamily,
                                fontSize = 28.sp,
                                lineHeight = 48.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = dailyAyah.textUr,
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 34.sp,
                                color = colors.readingMutedInk,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = dailyAyah.textEn,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.readingInk
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "ترجمہ: مولانا فتح محمد جالندھری",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.goldAccent
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenInReader(dailyAyah.surahId, dailyAyah.numberInSurah) },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.headerGreen)
                            ) {
                                Text("Open in Reader")
                            }
                            OutlinedButton(onClick = {
                                copyToClipboard(context, "Daily Ayah", "${dailyAyah.textAr}\n\n${dailyAyah.textUr}")
                            }) {
                                Text("Copy")
                            }
                            OutlinedButton(onClick = {
                                shareText(context, "Daily Ayah", "${dailyAyah.textAr}\n\n${dailyAyah.textUr}\n(${dailyAyah.surahEnglishName} ${dailyAyah.surahId}:${dailyAyah.numberInSurah})")
                            }) {
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyHadithScreen(
    hadiths: List<HadithEntity>,
    featuredHadithId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalSafeenaColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(title = "Daily Hadith", subtitle = "احادیثِ مبارکہ", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(hadiths, key = { it.id }) { h ->
                val isFeatured = h.id == featuredHadithId
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(if (isFeatured) 1.5.dp else 1.dp, if (isFeatured) colors.goldAccent else colors.goldBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isFeatured) "FEATURED DAILY HADITH" else "AUTHENTIC HADITH",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(h.reference, style = MaterialTheme.typography.labelSmall, color = colors.readingMutedInk)
                        }
                        Spacer(Modifier.height(10.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = h.arabicText,
                                fontFamily = ArabicQuranFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 38.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = h.urduTranslation,
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 29.sp,
                                color = colors.readingMutedInk,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(h.englishTranslation, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Narrator: ${h.narrator}", style = MaterialTheme.typography.labelSmall, color = colors.readingMutedInk)
                            Row {
                                IconButton(onClick = {
                                    copyToClipboard(context, "Hadith", "${h.arabicText}\n\n${h.urduTranslation}\n(${h.reference})")
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Hadith", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = {
                                    shareText(context, "Hadith (${h.reference})", "${h.arabicText}\n\n${h.urduTranslation}\n\n${h.englishTranslation}\n(${h.reference})")
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share Hadith", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IslamicCalendarScreen(
    events: List<CalendarEventEntity>,
    onBack: () -> Unit
) {
    val colors = LocalSafeenaColors.current
    val today = remember { HijriDateHelper.today() }

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(title = "Islamic Calendar", subtitle = "اسلامی ہجری تقویم", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.headerGreen,
                    border = BorderStroke(1.dp, colors.goldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("TODAY'S HIJRI DATE", style = MaterialTheme.typography.labelSmall, color = colors.goldAccent)
                        Spacer(Modifier.height(4.dp))
                        Text(today.formattedEn, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text(today.monthNameAr, fontFamily = UrduNastaliqFontFamily, fontSize = 18.sp, color = colors.goldAccent)
                        Text(today.formattedGregorian, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }

            items(events, key = { it.id }) { ev ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.dp, colors.goldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            modifier = Modifier
                                .size(58.dp)
                                .background(colors.headerGreen, RoundedCornerShape(12.dp)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("${ev.hijriDay}", color = colors.goldAccent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(ev.hijriMonthName.take(3).uppercase(), color = Color.White, fontSize = 10.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.titleEn, style = MaterialTheme.typography.titleMedium)
                            if (ev.titleUr.isNotBlank()) {
                                Text(ev.titleUr, fontFamily = UrduNastaliqFontFamily, fontSize = 14.sp, color = colors.headerGreen)
                            }
                            Text(ev.description, style = MaterialTheme.typography.bodyMedium, color = colors.readingMutedInk)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(cms: CmsSettings, onBack: () -> Unit) {
    val colors = LocalSafeenaColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(title = "About Safeena Hussaini", subtitle = "تعارفِ ادارہ سفینہ حسینی", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.dp, colors.goldBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(cms.aboutTitle, style = MaterialTheme.typography.headlineMedium, color = colors.headerGreen)
                        Text(cms.aboutBodyEn, style = MaterialTheme.typography.bodyLarge)
                        HorizontalDivider(color = colors.goldBorder)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = cms.aboutBodyUr,
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 30.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.softBannerBg,
                    border = BorderStroke(1.dp, colors.goldBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Dataset Attribution & Integrity", style = MaterialTheme.typography.titleMedium, color = colors.headerGreen)
                        Text("• Arabic Text: Verified Quran Uthmani Script (Tanzil / AlQuran.cloud)", style = MaterialTheme.typography.bodyMedium)
                        Text("• Urdu Translation: مولانا فتح محمد جالندھری (Maulana Fateh Muhammad Jalandhry)", style = MaterialTheme.typography.bodyMedium)
                        Text("• Complete 114 Surahs, 30 Paras (Juz), and 6,236 Ayahs verified and protected locally.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactScreen(cms: CmsSettings, onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalSafeenaColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(title = "Contact", subtitle = "رابطہ کریں", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(
                Triple("Email", cms.contactEmail, Icons.Filled.Email),
                Triple("Phone", cms.contactPhone, Icons.Filled.Phone),
                Triple("Address", cms.contactAddress, Icons.Filled.LocationOn),
                Triple("Website", cms.contactWebsite, Icons.Filled.Language)
            ).forEach { (label, value, icon) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.dp, colors.goldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ListItem(
                        leadingContent = { Icon(icon, contentDescription = label, tint = colors.headerGreen) },
                        headlineContent = { Text(label, style = MaterialTheme.typography.labelLarge, color = colors.goldAccent) },
                        supportingContent = { Text(value, style = MaterialTheme.typography.bodyLarge) },
                        trailingContent = {
                            IconButton(onClick = { copyToClipboard(context, label, value) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(cms: CmsSettings, onBack: () -> Unit) {
    val colors = LocalSafeenaColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(title = "Privacy Policy", subtitle = "رازداری کی پالیسی", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.readingPaper,
                    border = BorderStroke(1.dp, colors.goldBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Safeenat-ul-Quran Privacy Policy", style = MaterialTheme.typography.titleLarge, color = colors.headerGreen)
                        Text(cms.privacyPolicyText, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
