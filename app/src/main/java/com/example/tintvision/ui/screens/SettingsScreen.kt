package com.example.tintvision.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.ComponentActivity
import com.example.tintvision.R
import com.example.tintvision.ui.preferences.AppPreferences
import com.example.tintvision.ui.theme.AppAppearance
import com.example.tintvision.ui.theme.Background
import com.example.tintvision.ui.theme.CardBackground
import com.example.tintvision.ui.theme.CardBorder
import com.example.tintvision.ui.theme.NeonPurpleBright
import com.example.tintvision.ui.theme.NeonViolet
import com.example.tintvision.ui.theme.NeonVioletLight
import com.example.tintvision.ui.viewmodel.TintAnalysisViewModel

private val MutedText = Color(0xFFC9BEDD)

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsScreen(
    viewModel: TintAnalysisViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val preferences = remember(context) {
        context.getSharedPreferences(AppPreferences.FILE_NAME, android.content.Context.MODE_PRIVATE)
    }
    val selectedLanguage = remember { preferences.getString(AppPreferences.LANGUAGE, "en") ?: "en" }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var dialogContent by remember { mutableStateOf<Int?>(null) }
    var notificationsEnabled by remember {
        mutableStateOf(preferences.getBoolean(AppPreferences.NOTIFICATIONS_ENABLED, true))
    }
    val violetNeon = AppAppearance.isVioletNeon
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.settings),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(19.dp)
        ) {
            Spacer(Modifier.height(2.dp))

            SettingsSection(title = stringResource(R.string.preferences)) {
                SettingsActionRow(
                    icon = Icons.Default.Translate,
                    title = stringResource(R.string.language),
                    subtitle = stringResource(R.string.language_description),
                    trailing = {
                        Text(
                            languageLabel(selectedLanguage),
                            color = NeonVioletLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    onClick = { showLanguagePicker = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Default.Palette,
                    title = stringResource(R.string.appearance),
                    subtitle = stringResource(R.string.appearance_description)
                )
                AppearanceOption(
                    title = stringResource(R.string.dark_theme),
                    subtitle = stringResource(R.string.theme_dark_description),
                    selected = !violetNeon,
                    onClick = { AppAppearance.set(context, false) }
                )
                AppearanceOption(
                    title = stringResource(R.string.violet_neon_theme),
                    subtitle = stringResource(R.string.theme_neon_description),
                    selected = violetNeon,
                    onClick = { AppAppearance.set(context, true) }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Default.Notifications,
                    title = stringResource(R.string.notifications),
                    subtitle = stringResource(R.string.notification_description),
                    trailing = {
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { enabled ->
                                notificationsEnabled = enabled
                                preferences.edit()
                                    .putBoolean(AppPreferences.NOTIFICATIONS_ENABLED, enabled)
                                    .apply()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = NeonViolet,
                                uncheckedThumbColor = MutedText,
                                uncheckedTrackColor = Color(0xFF332B40)
                            )
                        )
                    },
                    onClick = {
                        notificationsEnabled = !notificationsEnabled
                        preferences.edit()
                            .putBoolean(
                                AppPreferences.NOTIFICATIONS_ENABLED,
                                notificationsEnabled
                            )
                            .apply()
                    }
                )
            }

            SettingsSection(title = stringResource(R.string.privacy_security)) {
                SettingsActionRow(
                    icon = Icons.Default.Policy,
                    title = stringResource(R.string.privacy_policy),
                    subtitle = stringResource(R.string.privacy_policy_summary),
                    onClick = { dialogContent = R.string.privacy_policy_details }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Default.Security,
                    title = stringResource(R.string.data_permissions),
                    subtitle = stringResource(R.string.data_permissions_summary),
                    onClick = { dialogContent = R.string.data_permissions_details }
                )
            }

            SettingsSection(title = stringResource(R.string.help_support)) {
                SettingsActionRow(
                    icon = Icons.Default.Quiz,
                    title = stringResource(R.string.faq),
                    subtitle = stringResource(R.string.faq_summary),
                    onClick = { dialogContent = R.string.faq_details }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = stringResource(R.string.how_to_use),
                    subtitle = stringResource(R.string.how_to_use_summary),
                    onClick = { dialogContent = R.string.how_to_use_details }
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Default.SupportAgent,
                    title = stringResource(R.string.contact_support),
                    subtitle = stringResource(R.string.support_details),
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/Mohamed22-Dev/TintVision/issues")
                                )
                            )
                        } catch (_: ActivityNotFoundException) {
                            android.widget.Toast.makeText(
                                context,
                                R.string.support_unavailable,
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showLanguagePicker) {
        AlertDialog(
            onDismissRequest = { showLanguagePicker = false },
            containerColor = CardBackground,
            title = {
                Text(
                    stringResource(R.string.select_language),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    LanguageOption(
                        label = stringResource(R.string.language_english),
                        selected = selectedLanguage == "en"
                    ) {
                        selectLanguage("en", preferences, activity) { showLanguagePicker = false }
                    }
                    LanguageOption(
                        label = stringResource(R.string.language_french),
                        selected = selectedLanguage == "fr"
                    ) {
                        selectLanguage("fr", preferences, activity) { showLanguagePicker = false }
                    }
                    LanguageOption(
                        label = stringResource(R.string.language_arabic),
                        selected = selectedLanguage == "ar"
                    ) {
                        selectLanguage("ar", preferences, activity) { showLanguagePicker = false }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguagePicker = false }) {
                    Text(stringResource(R.string.close), color = NeonVioletLight)
                }
            }
        )
    }

    dialogContent?.let { resource ->
        AlertDialog(
            onDismissRequest = { dialogContent = null },
            containerColor = CardBackground,
            title = {
                Text(
                    dialogTitle(resource),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    stringResource(resource),
                    color = MutedText,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { dialogContent = null }) {
                    Text(stringResource(R.string.close), color = NeonVioletLight)
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title,
            color = NeonVioletLight,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        val shape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, shape)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(CardBackground.copy(alpha = 0.96f), Color(0xE70D0818))
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(NeonViolet.copy(alpha = 0.8f), CardBorder.copy(alpha = 0.55f))
                    ),
                    shape
                )
                .padding(horizontal = 15.dp, vertical = 7.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NeonViolet.copy(alpha = 0.16f))
                .border(1.dp, NeonViolet.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = NeonVioletLight, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                color = MutedText,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(7.dp))
            trailing()
        } else if (onClick != null) {
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = NeonVioletLight.copy(alpha = 0.8f),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun AppearanceOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(start = 4.dp, end = 0.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = NeonVioletLight,
                unselectedColor = MutedText
            )
        )
        Spacer(Modifier.width(5.dp))
        Column {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = MutedText, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp),
        color = NeonViolet.copy(alpha = 0.18f)
    )
}

@Composable
private fun LanguageOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = NeonVioletLight)
        )
        Text(label, color = Color.White, fontSize = 15.sp)
    }
}

@Composable
private fun languageLabel(language: String): String = when (language) {
    "fr" -> stringResource(R.string.language_french)
    "ar" -> stringResource(R.string.language_arabic)
    else -> stringResource(R.string.language_english)
}

@Composable
private fun dialogTitle(resource: Int): String = when (resource) {
    R.string.privacy_policy_details -> stringResource(R.string.privacy_policy)
    R.string.data_permissions_details -> stringResource(R.string.data_permissions)
    R.string.faq_details -> stringResource(R.string.faq)
    else -> stringResource(R.string.how_to_use)
}

private fun selectLanguage(
    language: String,
    preferences: android.content.SharedPreferences,
    activity: ComponentActivity?,
    onSelected: () -> Unit
) {
    preferences.edit().putString(AppPreferences.LANGUAGE, language).apply()
    onSelected()
    activity?.recreate()
}
