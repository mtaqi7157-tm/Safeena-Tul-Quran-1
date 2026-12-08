package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.*
import com.example.ui.components.SafeenaTopAppBar
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val admin by adminViewModel.loggedInAdmin.collectAsStateWithLifecycle()
    val loginError by adminViewModel.loginError.collectAsStateWithLifecycle()
    val statusMessage by adminViewModel.statusMessage.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        SafeenaTopAppBar(
            title = if (admin == null) "Admin Login" else "Admin CMS Dashboard",
            subtitle = admin?.let { "${it.displayName} (${it.role})" } ?: "Protected Management Portal",
            onBack = onBack,
            actions = {
                if (admin != null) {
                    IconButton(
                        onClick = { adminViewModel.logout() },
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout Admin", tint = Color.White)
                    }
                }
            }
        )

        if (statusMessage != null) {
            Surface(
                color = LocalSafeenaColors.current.softBannerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(statusMessage ?: "", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { adminViewModel.clearStatusMessage() }) {
                        Text("Dismiss")
                    }
                }
            }
        }

        if (admin == null) {
            AdminLoginForm(
                loginError = loginError,
                onLogin = { u, p -> adminViewModel.login(u, p) }
            )
        } else {
            AdminDashboardBody(admin = admin!!, vm = adminViewModel)
        }
    }
}

@Composable
private fun AdminLoginForm(
    loginError: String?,
    onLogin: (String, String) -> Unit
) {
    val colors = LocalSafeenaColors.current
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.readingPaper,
            border = BorderStroke(1.dp, colors.goldAccent)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = colors.headerGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Idara Safeena Hussaini Admin", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Sign in with your administrator credentials. Passwords are stored using salted PBKDF2-HMAC-SHA256 hashes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.readingMutedInk
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_username_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
                )
                if (loginError != null) {
                    Text(loginError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onLogin(username, password) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.headerGreen),
                    modifier = Modifier.fillMaxWidth().testTag("admin_login_button")
                ) {
                    Text("Sign In to Admin Panel")
                }
                Text(
                    text = "Initial Setup Account: admin / Safeena@114 (Please change after first login).",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.readingMutedInk
                )
            }
        }
    }
}

@Composable
private fun AdminDashboardBody(admin: AdminAccountEntity, vm: AdminViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = LocalSafeenaColors.current

    val stats by vm.stats.collectAsStateWithLifecycle()
    val cms by vm.cmsSettings.collectAsStateWithLifecycle()
    val duas by vm.allDuas.collectAsStateWithLifecycle()
    val hadiths by vm.allHadiths.collectAsStateWithLifecycle()
    val events by vm.allEvents.collectAsStateWithLifecycle()
    val announcements by vm.allAnnouncements.collectAsStateWithLifecycle()
    val reciters by vm.allReciters.collectAsStateWithLifecycle()
    val admins by vm.allAdmins.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("Overview") }
    val tabs = listOf("Overview", "Daily & Home", "Duas", "Hadith & Cal", "Audio & Theme", "Pages", "Security")

    var confirmDeleteAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var showAddDuaDialog by remember { mutableStateOf<DuaEntity?>(null) }
    var showAddHadithDialog by remember { mutableStateOf(false) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddAnnouncementDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val json = vm.exportBackup()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, "Backup exported", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                if (!content.isNullOrBlank()) {
                    vm.importBackup(content)
                }
            }
        }
    }

    LaunchedEffect(Unit) { vm.refreshStats() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab) },
                    modifier = Modifier.testTag("admin_tab_$tab")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                "Overview" -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.softBannerBg,
                            border = BorderStroke(1.dp, colors.goldAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = colors.headerGreen)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Integrity Lock Active: Verified Arabic Uthmani Quran text (6,236 Ayahs) and Maulana Fateh Muhammad Jalandhry Urdu translation are read-only and protected against accidental edits or deletion.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    item {
                        stats?.let { s ->
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Dashboard Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                listOf(
                                    "Surahs / Ayahs" to "${s.totalSurahs} Surahs • ${s.totalAyahs} Ayahs",
                                    "Duas & Azkar" to "${s.publishedDuas} published / ${s.totalDuas} total",
                                    "Hadiths & Calendar" to "${s.totalHadiths} Hadiths • ${s.totalCalendarEvents} Hijri Events",
                                    "Audio & Announcements" to "${s.enabledReciters} Active Reciters • ${s.totalAnnouncements} Announcements",
                                    "Saved Bookmarks" to "${s.totalBookmarks} Ayahs bookmarked"
                                ).forEach { (k, v) ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.readingPaper,
                                        border = BorderStroke(1.dp, colors.goldBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(k, fontWeight = FontWeight.SemiBold)
                                            Text(v, color = colors.headerGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { exportLauncher.launch("safeenat_cms_backup.json") },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.headerGreen)
                            ) {
                                Text("Export Backup")
                            }
                            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json")) }) {
                                Text("Restore Backup")
                            }
                        }
                    }
                }

                "Daily & Home" -> {
                    item {
                        var dailySurah by remember(cms) { mutableStateOf(cms.dailyAyahSurahId.toString()) }
                        var dailyAyahNum by remember(cms) { mutableStateOf(cms.dailyAyahNumber.toString()) }
                        var welcome by remember(cms) { mutableStateOf(cms.welcomeMessage) }
                        var reminder by remember(cms) { mutableStateOf(cms.featuredReminder) }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Manage Daily Ayah & Homepage", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = dailySurah,
                                        onValueChange = { dailySurah = it.filter(Char::isDigit) },
                                        label = { Text("Surah (1-114)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = dailyAyahNum,
                                        onValueChange = { dailyAyahNum = it.filter(Char::isDigit) },
                                        label = { Text("Ayah No") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = welcome,
                                    onValueChange = { welcome = it },
                                    label = { Text("Welcome Message") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = reminder,
                                    onValueChange = { reminder = it },
                                    label = { Text("Featured Islamic Reminder") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Show Daily Ayah")
                                    Switch(checked = cms.showDailyAyah, onCheckedChange = { v -> vm.updateCms({ it.copy(showDailyAyah = v) }) })
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Show Daily Hadith")
                                    Switch(checked = cms.showDailyHadith, onCheckedChange = { v -> vm.updateCms({ it.copy(showDailyHadith = v) }) })
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Show Daily Dua")
                                    Switch(checked = cms.showDailyDua, onCheckedChange = { v -> vm.updateCms({ it.copy(showDailyDua = v) }) })
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Show Reading Progress")
                                    Switch(checked = cms.showProgress, onCheckedChange = { v -> vm.updateCms({ it.copy(showProgress = v) }) })
                                }
                                Button(
                                    onClick = {
                                        val s = (dailySurah.toIntOrNull() ?: 2).coerceIn(1, 114)
                                        val a = (dailyAyahNum.toIntOrNull() ?: 1).coerceAtLeast(1)
                                        vm.updateCms({
                                            it.copy(
                                                dailyAyahSurahId = s,
                                                dailyAyahNumber = a,
                                                welcomeMessage = welcome,
                                                featuredReminder = reminder
                                            )
                                        }, "Homepage & Daily Ayah updated.")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.headerGreen)
                                ) {
                                    Text("Save Homepage Settings")
                                }
                            }
                        }
                    }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Announcements", style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { showAddAnnouncementDialog = true }) { Text("Add Announcement") }
                        }
                    }
                    items(announcements, key = { "ann_${it.id}" }) { ann ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ListItem(
                                headlineContent = { Text(ann.title) },
                                supportingContent = { Text(ann.message) },
                                trailingContent = {
                                    IconButton(onClick = {
                                        confirmDeleteAction = "Delete announcement '${ann.title}'?" to { vm.deleteAnnouncement(ann.id) }
                                    }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete announcement")
                                    }
                                }
                            )
                        }
                    }
                }

                "Duas" -> {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Manage Duas & Azkar (${duas.size})", style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = {
                                    showAddDuaDialog = DuaEntity(
                                        category = DuaCategories.DAILY_DUAS,
                                        titleEn = "",
                                        titleUr = "",
                                        arabicText = "",
                                        urduTranslation = "",
                                        englishTranslation = "",
                                        reference = ""
                                    )
                                },
                                modifier = Modifier.testTag("admin_add_dua_button")
                            ) {
                                Text("Add Dua")
                            }
                        }
                    }
                    items(duas, key = { "adm_dua_${it.id}" }) { dua ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dua.titleEn, fontWeight = FontWeight.SemiBold)
                                        Text("${dua.category} • ${if (dua.isPublished) "Published" else "Unpublished"}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row {
                                        TextButton(onClick = { vm.updateCms({ it.copy(dailyDuaId = dua.id) }, "Daily Dua set to '${dua.titleEn}'.") }) {
                                            Text("Set Daily")
                                        }
                                        IconButton(onClick = { vm.toggleDuaPublished(dua) }) {
                                            Icon(
                                                if (dua.isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = "Publish or unpublish Dua"
                                            )
                                        }
                                        IconButton(onClick = { showAddDuaDialog = dua }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit Dua")
                                        }
                                        IconButton(onClick = {
                                            confirmDeleteAction = "Delete Dua '${dua.titleEn}'?" to { vm.deleteDua(dua.id) }
                                        }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete Dua")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Hadith & Cal" -> {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Manage Hadiths (${hadiths.size})", style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { showAddHadithDialog = true }) { Text("Add Hadith") }
                        }
                    }
                    items(hadiths, key = { "adm_h_${it.id}" }) { h ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ListItem(
                                headlineContent = { Text(h.englishTranslation, maxLines = 2) },
                                supportingContent = { Text("${h.reference} • ${h.narrator}") },
                                trailingContent = {
                                    Row {
                                        TextButton(onClick = { vm.updateCms({ it.copy(dailyHadithId = h.id) }, "Daily Hadith updated.") }) {
                                            Text("Set Daily")
                                        }
                                        IconButton(onClick = {
                                            confirmDeleteAction = "Delete Hadith (${h.reference})?" to { vm.deleteHadith(h.id) }
                                        }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete Hadith")
                                        }
                                    }
                                }
                            )
                        }
                    }
                    item {
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Islamic Calendar Events (${events.size})", style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { showAddEventDialog = true }) { Text("Add Event") }
                        }
                    }
                    items(events, key = { "adm_ev_${it.id}" }) { ev ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ListItem(
                                headlineContent = { Text("${ev.hijriDay} ${ev.hijriMonthName}: ${ev.titleEn}") },
                                supportingContent = { Text(ev.description) },
                                trailingContent = {
                                    IconButton(onClick = {
                                        confirmDeleteAction = "Delete event '${ev.titleEn}'?" to { vm.deleteCalendarEvent(ev.id) }
                                    }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete event")
                                    }
                                }
                            )
                        }
                    }
                }

                "Audio & Theme" -> {
                    item {
                        Text("Manage Audio Sources (Reciters)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(reciters, key = { "rec_${it.id}" }) { reciter ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ListItem(
                                headlineContent = { Text(reciter.nameEn) },
                                supportingContent = { Text("${reciter.nameUr} • ${reciter.style}") },
                                trailingContent = {
                                    Switch(
                                        checked = reciter.isEnabled,
                                        onCheckedChange = { vm.toggleReciterEnabled(reciter) }
                                    )
                                }
                            )
                        }
                    }

                    if (admin.role == "SUPER_ADMIN") {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text("Theme Colors (Primary Green & Gold)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(
                                    "Classic Emerald" to (0xFF0A3622L to 0xFFC9A227L),
                                    "Madinah Green" to (0xFF104B30L to 0xFFD4AF37L),
                                    "Midnight Teal" to (0xFF08343AL to 0xFFE0B44AL)
                                ).forEach { (label, pair) ->
                                    Button(
                                        onClick = {
                                            vm.updateCms(
                                                { it.copy(primaryGreenHex = pair.first, goldAccentHex = pair.second) },
                                                "Theme updated to $label"
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(pair.first))
                                    ) {
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(pair.second)))
                                        Spacer(Modifier.width(6.dp))
                                        Text(label, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                "Pages" -> {
                    item {
                        var aboutTitle by remember(cms) { mutableStateOf(cms.aboutTitle) }
                        var aboutEn by remember(cms) { mutableStateOf(cms.aboutBodyEn) }
                        var aboutUr by remember(cms) { mutableStateOf(cms.aboutBodyUr) }
                        var email by remember(cms) { mutableStateOf(cms.contactEmail) }
                        var phone by remember(cms) { mutableStateOf(cms.contactPhone) }
                        var address by remember(cms) { mutableStateOf(cms.contactAddress) }
                        var privacy by remember(cms) { mutableStateOf(cms.privacyPolicyText) }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Manage About, Contact & Privacy Policy", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(value = aboutTitle, onValueChange = { aboutTitle = it }, label = { Text("About Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = aboutEn, onValueChange = { aboutEn = it }, label = { Text("About Body (English)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = aboutUr, onValueChange = { aboutUr = it }, label = { Text("About Body (Urdu)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Contact Email") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Contact Address") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = privacy, onValueChange = { privacy = it }, label = { Text("Privacy Policy") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        vm.updateCms({
                                            it.copy(
                                                aboutTitle = aboutTitle,
                                                aboutBodyEn = aboutEn,
                                                aboutBodyUr = aboutUr,
                                                contactEmail = email,
                                                contactPhone = phone,
                                                contactAddress = address,
                                                privacyPolicyText = privacy
                                            )
                                        }, "About, Contact, and Privacy pages updated.")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.headerGreen)
                                ) {
                                    Text("Save Pages")
                                }
                            }
                        }
                    }
                }

                "Security" -> {
                    item {
                        var currentPw by remember { mutableStateOf("") }
                        var newPw by remember { mutableStateOf("") }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.readingPaper,
                            border = BorderStroke(1.dp, colors.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Change Admin Password", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(
                                    value = currentPw,
                                    onValueChange = { currentPw = it },
                                    label = { Text("Current Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newPw,
                                    onValueChange = { newPw = it },
                                    label = { Text("New Password (min 6 chars)") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        vm.changePassword(currentPw, newPw)
                                        currentPw = ""
                                        newPw = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.headerGreen)
                                ) {
                                    Text("Update Password")
                                }
                            }
                        }
                    }

                    if (admin.role == "SUPER_ADMIN") {
                        item {
                            var newUser by remember { mutableStateOf("") }
                            var newDisplay by remember { mutableStateOf("") }
                            var newPass by remember { mutableStateOf("") }
                            var newRole by remember { mutableStateOf("CONTENT_EDITOR") }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Role-Based Admin Accounts", style = MaterialTheme.typography.titleMedium)
                                    OutlinedTextField(value = newUser, onValueChange = { newUser = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = newDisplay, onValueChange = { newDisplay = it }, label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(
                                        value = newPass,
                                        onValueChange = { newPass = it },
                                        label = { Text("Password") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(selected = newRole == "CONTENT_EDITOR", onClick = { newRole = "CONTENT_EDITOR" }, label = { Text("Content Editor") })
                                        FilterChip(selected = newRole == "SUPER_ADMIN", onClick = { newRole = "SUPER_ADMIN" }, label = { Text("Super Admin") })
                                    }
                                    Button(onClick = {
                                        vm.createAdmin(newUser, newDisplay, newRole, newPass)
                                        newUser = ""; newDisplay = ""; newPass = ""
                                    }) { Text("Create Admin Account") }
                                }
                            }
                        }

                        items(admins, key = { "adm_u_${it.username}" }) { acc ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.readingPaper,
                                border = BorderStroke(1.dp, colors.goldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ListItem(
                                    headlineContent = { Text("${acc.displayName} (@${acc.username})") },
                                    supportingContent = { Text("Role: ${acc.role}") },
                                    trailingContent = {
                                        if (acc.username != "admin") {
                                            IconButton(onClick = {
                                                confirmDeleteAction = "Delete admin '@${acc.username}'?" to { vm.deleteAdmin(acc.username) }
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete admin")
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation before deletion
    confirmDeleteAction?.let { (message, onConfirm) ->
        AlertDialog(
            onDismissRequest = { confirmDeleteAction = null },
            title = { Text("Confirm Deletion") },
            text = { Text(message) },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirm()
                        confirmDeleteAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAction = null }) { Text("Cancel") }
            }
        )
    }

    // Add / Edit Dua Dialog
    showAddDuaDialog?.let { editing ->
        var titleEn by remember(editing) { mutableStateOf(editing.titleEn) }
        var titleUr by remember(editing) { mutableStateOf(editing.titleUr) }
        var category by remember(editing) { mutableStateOf(editing.category) }
        var arabic by remember(editing) { mutableStateOf(editing.arabicText) }
        var urdu by remember(editing) { mutableStateOf(editing.urduTranslation) }
        var english by remember(editing) { mutableStateOf(editing.englishTranslation) }
        var ref by remember(editing) { mutableStateOf(editing.reference) }

        AlertDialog(
            onDismissRequest = { showAddDuaDialog = null },
            title = { Text(if (editing.id == 0L) "Add Dua" else "Edit Dua") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 360.dp)) {
                    item { OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }) }
                    item { OutlinedTextField(value = titleUr, onValueChange = { titleUr = it }, label = { Text("Title (Urdu)") }) }
                    item { OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }) }
                    item { OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text("Arabic Text") }) }
                    item { OutlinedTextField(value = urdu, onValueChange = { urdu = it }, label = { Text("Urdu Translation") }) }
                    item { OutlinedTextField(value = english, onValueChange = { english = it }, label = { Text("English Translation") }) }
                    item { OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Authentic Reference") }) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titleEn.isNotBlank() && arabic.isNotBlank() && ref.isNotBlank()) {
                        vm.saveDua(
                            editing.copy(
                                category = category.ifBlank { DuaCategories.DAILY_DUAS },
                                titleEn = titleEn.trim(),
                                titleUr = titleUr.trim(),
                                arabicText = arabic.trim(),
                                urduTranslation = urdu.trim(),
                                englishTranslation = english.trim(),
                                reference = ref.trim()
                            )
                        )
                        showAddDuaDialog = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDuaDialog = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddHadithDialog) {
        var ar by remember { mutableStateOf("") }
        var ur by remember { mutableStateOf("") }
        var en by remember { mutableStateOf("") }
        var ref by remember { mutableStateOf("") }
        var narrator by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddHadithDialog = false },
            title = { Text("Add Authentic Hadith") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ar, onValueChange = { ar = it }, label = { Text("Arabic") })
                    OutlinedTextField(value = ur, onValueChange = { ur = it }, label = { Text("Urdu") })
                    OutlinedTextField(value = en, onValueChange = { en = it }, label = { Text("English") })
                    OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Reference") })
                    OutlinedTextField(value = narrator, onValueChange = { narrator = it }, label = { Text("Narrator") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (ar.isNotBlank() && ref.isNotBlank()) {
                        vm.saveHadith(HadithEntity(arabicText = ar, urduTranslation = ur, englishTranslation = en, reference = ref, narrator = narrator))
                        showAddHadithDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddHadithDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddEventDialog) {
        var day by remember { mutableStateOf("1") }
        var month by remember { mutableStateOf("1") }
        var monthName by remember { mutableStateOf("Muharram") }
        var titleEn by remember { mutableStateOf("") }
        var titleUr by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddEventDialog = false },
            title = { Text("Add Hijri Calendar Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = day, onValueChange = { day = it.filter(Char::isDigit) }, label = { Text("Day") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = month, onValueChange = { month = it.filter(Char::isDigit) }, label = { Text("Month") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = monthName, onValueChange = { monthName = it }, label = { Text("Month Name") })
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Event Title") })
                    OutlinedTextField(value = titleUr, onValueChange = { titleUr = it }, label = { Text("Urdu Title") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titleEn.isNotBlank()) {
                        vm.saveCalendarEvent(
                            CalendarEventEntity(
                                hijriDay = (day.toIntOrNull() ?: 1).coerceIn(1, 30),
                                hijriMonth = (month.toIntOrNull() ?: 1).coerceIn(1, 12),
                                hijriMonthName = monthName.ifBlank { "Muharram" },
                                titleEn = titleEn,
                                titleUr = titleUr,
                                description = desc
                            )
                        )
                        showAddEventDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddEventDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddAnnouncementDialog) {
        var title by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAnnouncementDialog = false },
            title = { Text("Add Announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Message") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && msg.isNotBlank()) {
                        vm.saveAnnouncement(AnnouncementEntity(title = title, message = msg))
                        showAddAnnouncementDialog = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showAddAnnouncementDialog = false }) { Text("Cancel") } }
        )
    }
}
