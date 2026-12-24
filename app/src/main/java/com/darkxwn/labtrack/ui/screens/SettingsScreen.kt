package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.backup.ImportMode
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.NewSemesterResetOptions
import com.darkxwn.labtrack.ui.components.LabTrackDropdownCapsule
import com.darkxwn.labtrack.ui.components.LabTrackDropdownOption
import com.darkxwn.labtrack.ui.components.resolveSystemLanguageTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    pendingImportJson: String?,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenThemeSettings: () -> Unit,
    onOpenInterfaceSettings: () -> Unit,
    onOpenScheduleSettings: () -> Unit,
    onOpenTeachersSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenNotificationRules: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onConfirmImport: (ImportMode) -> Unit,
    onDismissImportDialog: () -> Unit,
    onNewSemesterReset: (NewSemesterResetOptions) -> Unit,
    onOpenDisclaimer: () -> Unit,
    onOpenAbout: () -> Unit,
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var languageMenuExpanded by remember { mutableStateOf(false) }
    var resetConfirmStep by remember { mutableIntStateOf(0) }

    val systemLanguageTag = remember { resolveSystemLanguageTag() }
    val systemLanguageName = if (AppLanguage.SYSTEM.resolvedLocaleTag(systemLanguageTag) == "ru") {
        stringResource(R.string.language_ru)
    } else {
        stringResource(R.string.language_en)
    }
    val selectedLanguageShortLabel = when (settings.language) {
        AppLanguage.SYSTEM -> stringResource(R.string.language_system_short)
        AppLanguage.RU -> stringResource(R.string.language_ru)
        AppLanguage.EN -> stringResource(R.string.language_en)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_settings),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 20.dp + bottomBarClearance
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle(stringResource(R.string.settings_section_general))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val languageChoices = listOf(
                        LabTrackDropdownOption(
                            value = AppLanguage.SYSTEM,
                            label = selectedLanguageShortLabel,
                            menuLabel = stringResource(R.string.language_system_option, systemLanguageName)
                        ),
                        LabTrackDropdownOption(AppLanguage.RU, stringResource(R.string.language_ru)),
                        LabTrackDropdownOption(AppLanguage.EN, stringResource(R.string.language_en))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.DropdownList) { languageMenuExpanded = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = stringResource(R.string.settings_language),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LabTrackDropdownCapsule(
                            options = languageChoices,
                            selected = settings.language,
                            onSelect = onLanguageChange,
                            expanded = languageMenuExpanded,
                            onExpandedChange = { languageMenuExpanded = it }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SettingsNavigationRow(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.settings_theme),
                        onClick = onOpenThemeSettings
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SettingsNavigationRow(
                        icon = Icons.Rounded.Widgets,
                        title = stringResource(R.string.settings_interface),
                        onClick = onOpenInterfaceSettings
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SettingsNavigationRow(
                        icon = Icons.Rounded.CalendarViewWeek,
                        title = stringResource(R.string.settings_schedule),
                        onClick = onOpenScheduleSettings
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SettingsNavigationRow(
                        icon = Icons.Rounded.Person,
                        title = stringResource(R.string.settings_teachers),
                        onClick = onOpenTeachersSettings
                    )
                }
            }

            SectionTitle(stringResource(R.string.settings_section_notifications))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PermissionStatusRow(
                            icon = Icons.Rounded.Notifications,
                            title = stringResource(R.string.settings_notifications_permission),
                            statusText = stringResource(
                                if (hasNotificationPermission) R.string.status_granted else R.string.status_not_granted
                            ),
                            isOk = hasNotificationPermission,
                            actionLabel = if (!hasNotificationPermission) stringResource(R.string.action_grant) else null,
                            onAction = onRequestNotificationPermission
                        )

                        PermissionStatusRow(
                            icon = Icons.Rounded.Schedule,
                            title = stringResource(R.string.settings_exact_alarms),
                            statusText = stringResource(
                                if (canScheduleExactAlarms) R.string.status_granted else R.string.status_exact_fallback
                            ),
                            isOk = canScheduleExactAlarms,
                            actionLabel = if (!canScheduleExactAlarms) stringResource(R.string.action_open_settings) else null,
                            onAction = onOpenExactAlarmSettings
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SettingsNavigationRow(
                        icon = Icons.Rounded.Tune,
                        title = stringResource(R.string.settings_notification_rules),
                        onClick = onOpenNotificationRules
                    )
                }
            }

            SectionTitle(stringResource(R.string.settings_section_backup))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                val density = LocalDensity.current
                var maxBackupRowHeightPx by remember(settings.language) { mutableIntStateOf(0) }
                val sharedBackupRowHeight = max(72.dp, with(density) { maxBackupRowHeightPx.toDp() })

                Column(modifier = Modifier.fillMaxWidth()) {
                    BackupSettingRow(
                        icon = Icons.Rounded.Upload,
                        title = stringResource(R.string.settings_export_json),
                        subtitle = stringResource(R.string.settings_export_desc),
                        minHeight = sharedBackupRowHeight,
                        onMeasuredHeightPx = { h -> if (h > maxBackupRowHeightPx) maxBackupRowHeightPx = h },
                        onClick = onExportClick
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    BackupSettingRow(
                        icon = Icons.Rounded.Download,
                        title = stringResource(R.string.settings_import_json),
                        subtitle = stringResource(R.string.settings_import_desc),
                        minHeight = sharedBackupRowHeight,
                        onMeasuredHeightPx = { h -> if (h > maxBackupRowHeightPx) maxBackupRowHeightPx = h },
                        onClick = onImportClick
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    BackupSettingRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = stringResource(R.string.settings_new_semester_title),
                        subtitle = stringResource(R.string.settings_new_semester_desc),
                        minHeight = sharedBackupRowHeight,
                        onMeasuredHeightPx = { h -> if (h > maxBackupRowHeightPx) maxBackupRowHeightPx = h },
                        tint = MaterialTheme.colorScheme.error,
                        onClick = { resetConfirmStep = 1 }
                    )
                }
            }

            SectionTitle(stringResource(R.string.settings_section_other))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsNavigationRow(
                        icon = Icons.Rounded.Description,
                        title = stringResource(R.string.settings_disclaimer),
                        onClick = onOpenDisclaimer
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    SettingsNavigationRow(
                        icon = Icons.Rounded.Info,
                        title = stringResource(R.string.settings_about),
                        onClick = onOpenAbout
                    )
                }
            }
        }
    }

    if (pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = onDismissImportDialog,
            title = { Text(stringResource(R.string.dialog_import_mode_title)) },
            text = { Text(stringResource(R.string.dialog_import_mode_body)) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onConfirmImport(ImportMode.MERGE) }) {
                        Text(stringResource(R.string.action_import_merge))
                    }
                    TextButton(onClick = { onConfirmImport(ImportMode.REPLACE) }) {
                        Text(
                            text = stringResource(R.string.action_import_replace),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissImportDialog) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (resetConfirmStep in 1..2) {
        NewSemesterResetBottomSheet(
            step = resetConfirmStep,
            onStepChange = { resetConfirmStep = it },
            onDismiss = { resetConfirmStep = 0 },
            onConfirmed = { options ->
                resetConfirmStep = 0
                onNewSemesterReset(options)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewSemesterResetBottomSheet(
    step: Int,
    onStepChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onConfirmed: (NewSemesterResetOptions) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val confirmWord = stringResource(R.string.new_semester_confirm_word)
    var typedWord by remember { mutableStateOf("") }
    var resetOptions by remember { mutableStateOf(NewSemesterResetOptions()) }
    val isWordMatched = typedWord.trim().equals(confirmWord, ignoreCase = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(if (step == 1) 28.dp else 10.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (step == 1) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.42f)
                        )
                )
                Box(
                    modifier = Modifier
                        .width(if (step == 2) 28.dp else 10.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (step == 2) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(200)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(150)))
                },
                label = "newSemesterResetStep"
            ) { currentStep ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (currentStep == 1) Icons.Rounded.DeleteForever else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (currentStep == 1) R.string.new_semester_step1_title
                                else R.string.new_semester_step2_title
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (currentStep == 1) {
                                stringResource(R.string.new_semester_step1_subtitle)
                            } else {
                                stringResource(R.string.new_semester_step2_body, confirmWord)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (currentStep == 1) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                ResetCheckboxRow(
                                    checked = resetOptions.resetDisciplinesAndWorks,
                                    icon = Icons.Rounded.MenuBook,
                                    text = stringResource(R.string.new_semester_item_disciplines),
                                    onToggle = {
                                        resetOptions = resetOptions.copy(
                                            resetDisciplinesAndWorks = !resetOptions.resetDisciplinesAndWorks
                                        )
                                    }
                                )
                                ResetCheckboxRow(
                                    checked = resetOptions.resetSchedule,
                                    icon = Icons.Rounded.Schedule,
                                    text = stringResource(R.string.new_semester_item_schedule),
                                    onToggle = {
                                        resetOptions = resetOptions.copy(
                                            resetSchedule = !resetOptions.resetSchedule
                                        )
                                    }
                                )
                                ResetCheckboxRow(
                                    checked = resetOptions.resetTeachers,
                                    icon = Icons.Rounded.Person,
                                    text = stringResource(R.string.new_semester_item_teachers),
                                    onToggle = {
                                        resetOptions = resetOptions.copy(
                                            resetTeachers = !resetOptions.resetTeachers
                                        )
                                    }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.34f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.new_semester_backup_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.action_cancel),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = {
                                    typedWord = ""
                                    onStepChange(2)
                                },
                                enabled = resetOptions.hasAnySelected,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.new_semester_step1_confirm),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = typedWord,
                            onValueChange = { typedWord = it },
                            placeholder = { Text(confirmWord) },
                            singleLine = true,
                            isError = typedWord.isNotBlank() && !isWordMatched,
                            trailingIcon = if (isWordMatched) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else null,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onStepChange(1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.new_semester_back),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = { onConfirmed(resetOptions) },
                                enabled = isWordMatched,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.new_semester_step2_confirm),
                                    fontWeight = FontWeight.SemiBold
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
private fun ResetCheckboxRow(
    checked: Boolean,
    icon: ImageVector,
    text: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() }
        )
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (checked) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (checked) FontWeight.Medium else FontWeight.Normal,
            color = if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BackupSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    minHeight: Dp,
    onMeasuredHeightPx: (Int) -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .onSizeChanged { size -> onMeasuredHeightPx(size.height) }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    statusText: String,
    isOk: Boolean,
    actionLabel: String?,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (actionLabel != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}
