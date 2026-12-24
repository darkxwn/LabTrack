package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.darkxwn.labtrack.BuildConfig
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.update.AppVersion
import com.darkxwn.labtrack.ui.UpdateUiState
import com.darkxwn.labtrack.ui.components.LabTrackDropdownCapsule
import com.darkxwn.labtrack.ui.components.LabTrackDropdownOption
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private const val GITHUB_PROJECT_URL = "https://github.com/darkxwn/LabTrack"
private const val GITHUB_AUTHOR_URL = "https://github.com/darkxwn"

@Composable
fun DisclaimerScreen(
    liquidGlassLevel: LiquidGlassLevel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LabTrackSubmenuScreen(
        title = stringResource(R.string.settings_disclaimer),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            DisclaimerSection(
                number = 1,
                title = stringResource(R.string.disclaimer_section_1_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_1_p1),
                    stringResource(R.string.disclaimer_section_1_p2)
                )
            )
            DisclaimerSection(
                number = 2,
                title = stringResource(R.string.disclaimer_section_2_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_2_p1),
                    stringResource(R.string.disclaimer_section_2_p2)
                )
            )
            DisclaimerSection(
                number = 3,
                title = stringResource(R.string.disclaimer_section_3_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_3_p1),
                    stringResource(R.string.disclaimer_section_3_p2)
                )
            )
            DisclaimerSection(
                number = 4,
                title = stringResource(R.string.disclaimer_section_4_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_4_p1)
                )
            )
        }
    }
}

@Composable
private fun DisclaimerSection(
    number: Int,
    title: String,
    paragraphs: List<String>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        paragraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 22.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    liquidGlassLevel: LiquidGlassLevel,
    updateState: UpdateUiState,
    includePreReleases: Boolean,
    onIncludePreReleasesChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onSelectUpdateRelease: (String) -> Unit,
    onDownloadOrInstallUpdate: () -> Unit,
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val appIconBitmap = remember(context) {
        runCatching {
            context.packageManager
                .getApplicationIcon(context.packageName)
                .toBitmap(width = 192, height = 192)
                .asImageBitmap()
        }.getOrNull()
    }
    val telegramStubMessage = stringResource(R.string.about_telegram_stub_message)

    LabTrackSubmenuScreen(
        title = stringResource(R.string.settings_about),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (appIconBitmap != null) {
                Image(
                    bitmap = appIconBitmap,
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(76.dp).clip(RoundedCornerShape(20.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = stringResource(R.string.app_name),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val isCurrentPreRelease = remember {
                AppVersion.parse(BuildConfig.VERSION_NAME)?.isPreRelease == true
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    if (isCurrentPreRelease) {
                        PreReleaseCapsule(compact = false)
                    }
                }
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = stringResource(R.string.about_license_badge),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            AboutUpdateCard(
                updateState = updateState,
                includePreReleases = includePreReleases,
                onIncludePreReleasesChange = onIncludePreReleasesChange,
                onCheckUpdates = onCheckUpdates,
                onSelectRelease = onSelectUpdateRelease,
                onDownloadOrInstall = onDownloadOrInstallUpdate
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.about_section_more),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AboutExternalLinkRow(
                    icon = Icons.Rounded.Code,
                    title = stringResource(R.string.about_github),
                    onClick = { runCatching { uriHandler.openUri(GITHUB_PROJECT_URL) } }
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                AboutExternalLinkRow(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    title = stringResource(R.string.about_telegram),
                    onClick = { onShowMessage(telegramStubMessage) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.about_section_author),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { runCatching { uriHandler.openUri(GITHUB_AUTHOR_URL) } }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.author_avatar),
                    contentDescription = stringResource(R.string.about_author_nick),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.about_author_nick),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "github.com/darkxwn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutExternalLinkRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PreReleaseCapsule(compact: Boolean) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accent = Color(0xFFE08A3A)
    val bgColor = accent.copy(alpha = if (isDark) 0.20f else 0.16f)
    val textColor = if (isDark) Color(0xFFF2B880) else Color(0xFF9A5616)

    Surface(shape = RoundedCornerShape(50), color = bgColor) {
        Text(
            text = "PRE",
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            color = textColor,
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 2.dp else 5.dp)
        )
    }
}

@Composable
private fun AboutUpdateCard(
    updateState: UpdateUiState,
    includePreReleases: Boolean,
    onIncludePreReleasesChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onSelectRelease: (String) -> Unit,
    onDownloadOrInstall: () -> Unit
) {
    val selected = updateState.selectedRelease
    val isError = updateState.checkError != null
    val isUpToDate = selected == null && !isError && !updateState.isChecking && updateState.hasCompletedCheck
    val canCheck = !updateState.isChecking && !updateState.isDownloading
    val rowTitle = stringResource(if (updateState.isChecking) R.string.update_checking else R.string.about_check_updates)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = canCheck, role = Role.Button, onClick = onCheckUpdates)
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (updateState.isChecking) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                } else {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = rowTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (isError) {
                        Text(text = updateState.checkError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    } else if (isUpToDate) {
                        Text(text = stringResource(R.string.update_status_up_to_date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (isError) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                } else if (isUpToDate) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                } else if (selected != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.NewReleases, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Switch) { onIncludePreReleasesChange(!includePreReleases) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.update_include_prereleases), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(checked = includePreReleases, onCheckedChange = onIncludePreReleasesChange)
            }

            AnimatedVisibility(visible = selected != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                if (selected != null) {
                    var versionMenuExpanded by remember { mutableStateOf(false) }
                    val isAlreadyDownloaded = updateState.downloadedTagName == selected.tagName && !updateState.downloadedApkPath.isNullOrBlank()

                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                    Text(text = selected.tagName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (selected.isPreRelease) PreReleaseCapsule(compact = true)
                                }
                                if (updateState.availableReleases.size > 1) {
                                    val prereleaseLabel = stringResource(R.string.update_prerelease_badge)
                                    val versionOptions = remember(updateState.availableReleases, prereleaseLabel) {
                                        updateState.availableReleases.map { release ->
                                            LabTrackDropdownOption(
                                                value = release.tagName,
                                                label = release.tagName,
                                                menuLabel = if (release.isPreRelease) "${release.tagName} ($prereleaseLabel)" else release.tagName
                                            )
                                        }
                                    }
                                    LabTrackDropdownCapsule(
                                        options = versionOptions,
                                        selected = selected.tagName,
                                        onSelect = onSelectRelease,
                                        expanded = versionMenuExpanded,
                                        onExpandedChange = { versionMenuExpanded = it },
                                        enabled = !updateState.isDownloading,
                                        labelOverride = stringResource(R.string.update_version_label),
                                        compact = true
                                    )
                                }
                            }
                            val apkSizeMb = if (selected.apkAsset.sizeBytes > 0L) {
                                String.format(Locale.US, " • %.1f MB", selected.apkAsset.sizeBytes / (1024.0 * 1024.0))
                            } else ""
                            Text(
                                text = "${selected.apkAsset.name}$apkSizeMb",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selected.releaseNotes.isNotBlank()) {
                                Text(
                                    text = selected.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (updateState.isDownloading) {
                                val total = updateState.totalBytes
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (total > 0L) {
                                        val fraction = (updateState.bytesDownloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                        WavyDownloadProgressBar(progress = fraction, modifier = Modifier.fillMaxWidth())
                                        Text(
                                            text = stringResource(R.string.update_downloading, (fraction * 100f).toInt()),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    } else {
                                        WavyDownloadProgressBar(progress = null, modifier = Modifier.fillMaxWidth())
                                        Text(
                                            text = stringResource(R.string.update_downloading_indeterminate),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                            updateState.downloadError?.let { errorText ->
                                Text(text = errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            Button(onClick = onDownloadOrInstall, enabled = !updateState.isDownloading, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(if (isAlreadyDownloaded) R.string.update_install_ready else R.string.update_download_and_install),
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
private fun WavyDownloadProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wavyDownload")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "wavyPhase"
    )
    val indeterminateOffset by infiniteTransition.animateFloat(
        initialValue = -0.36f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1450, easing = LinearEasing), RepeatMode.Restart),
        label = "wavyTravel"
    )
    val smoothProgress by animateFloatAsState(
        targetValue = (progress ?: 0f).coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "wavyProgress"
    )
    val path = remember { Path() }

    Canvas(modifier = modifier.fillMaxWidth().height(16.dp)) {
        val w = size.width
        val centerY = size.height / 2f
        val strokeWidth = 3.5.dp.toPx()
        val halfStroke = strokeWidth / 2f
        val wavelength = 24.dp.toPx()
        val maxAmplitude = 3.dp.toPx()
        val gap = 5.dp.toPx()
        val stepPx = 2.dp.toPx().coerceAtLeast(2f)
        val waveStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val twoPi = (2.0 * PI).toFloat()

        fun drawWaveSegment(startX: Float, endX: Float, amp: Float) {
            if (endX <= startX) return
            path.reset()
            var x = startX
            path.moveTo(x, centerY + sin((x / wavelength) * twoPi - phase) * amp)
            while (x < endX) {
                x = (x + stepPx).coerceAtMost(endX)
                path.lineTo(x, centerY + sin((x / wavelength) * twoPi - phase) * amp)
            }
            drawPath(path = path, color = activeColor, style = waveStroke)
        }

        if (progress != null) {
            val clamped = smoothProgress.coerceIn(0f, 1f)
            val usableW = (w - strokeWidth).coerceAtLeast(0f)
            val activeEndX = (halfStroke + usableW * clamped).coerceIn(halfStroke, w - halfStroke)
            val ampFactor = minOf(clamped / 0.08f, (1f - clamped) / 0.06f, 1f).coerceIn(0f, 1f)
            val trackStartX = (activeEndX + gap).coerceAtMost(w - halfStroke)

            if (trackStartX < w - halfStroke) {
                drawLine(trackColor, Offset(trackStartX, centerY), Offset(w - halfStroke, centerY), strokeWidth, StrokeCap.Round)
            }
            if (clamped > 0.002f) {
                drawWaveSegment(halfStroke, activeEndX, maxAmplitude * ampFactor)
            }
            if (clamped < 0.99f) {
                drawCircle(activeColor, strokeWidth * 0.45f, Offset(w - halfStroke, centerY))
            }
        } else {
            drawLine(trackColor, Offset(halfStroke, centerY), Offset(w - halfStroke, centerY), strokeWidth, StrokeCap.Round)
            val segStart = (indeterminateOffset * w).coerceIn(halfStroke, w - halfStroke)
            val segEnd = ((indeterminateOffset + 0.36f) * w).coerceIn(halfStroke, w - halfStroke)
            if (segEnd > segStart + 2f) {
                drawWaveSegment(segStart, segEnd, maxAmplitude)
            }
        }
    }
}
