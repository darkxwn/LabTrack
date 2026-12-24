package com.darkxwn.labtrack.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R

private const val CUSTOM_TEACHER_SENTINEL = "__LABTRACK_CUSTOM_TEACHER__"

/**
 * Shared teachers selector used inside Discipline Detail and Discipline Edit:
 * - Upper rounded card contains dropdown rows for selected instructors.
 * - Protruding bottom tab (matching the home progress widget tab style) adds another instructor.
 */
@Composable
fun TeachersMetaBlock(
    selectedTeachers: List<String>,
    savedTeachers: List<String>,
    onTeachersChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    sectionTitle: String? = null
) {
    var expandedRowIndex by remember { mutableIntStateOf(-1) }
    var customDialogTargetIndex by remember { mutableStateOf<Int?>(null) } // null = closed, -1 = append new
    var showAddChooser by remember { mutableStateOf(false) }

    val availableToAdd = remember(savedTeachers, selectedTeachers) {
        savedTeachers.filter { saved ->
            selectedTeachers.none { it.equals(saved, ignoreCase = true) }
        }
    }

    val cardShape = RoundedCornerShape(20.dp)
    val customOptionLabel = stringResource(R.string.teachers_new_option)
    val selectPlaceholder = stringResource(R.string.teachers_select_placeholder)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (sectionTitle != null) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                .animateContentSize()
        ) {
            if (selectedTeachers.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = cardShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        selectedTeachers.forEachIndexed { idx, currentTeacher ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            val rowCandidates = remember(savedTeachers, selectedTeachers, currentTeacher) {
                                val others = selectedTeachers
                                    .filterIndexed { i, _ -> i != idx }
                                    .map { it.lowercase() }
                                    .toSet()
                                val fromSaved = savedTeachers.filter { it.lowercase() !in others }
                                val merged = (listOf(currentTeacher) + fromSaved)
                                    .distinctBy { it.lowercase() }
                                merged
                            }

                            val dropdownOptions = remember(rowCandidates, customOptionLabel) {
                                rowCandidates.map { name ->
                                    LabTrackDropdownOption(value = name, label = name)
                                } + LabTrackDropdownOption(
                                    value = CUSTOM_TEACHER_SENTINEL,
                                    label = customOptionLabel
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                LabTrackDropdownCapsule(
                                    options = dropdownOptions,
                                    selected = currentTeacher,
                                    onSelect = { picked ->
                                        if (picked == CUSTOM_TEACHER_SENTINEL) {
                                            customDialogTargetIndex = idx
                                        } else {
                                            val updated = selectedTeachers.toMutableList()
                                            updated[idx] = picked
                                            onTeachersChange(updated)
                                        }
                                    },
                                    expanded = expandedRowIndex == idx,
                                    onExpandedChange = { isOpen ->
                                        expandedRowIndex = if (isOpen) idx else -1
                                    },
                                    capsuleColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        val updated = selectedTeachers.toMutableList()
                                        updated.removeAt(idx)
                                        onTeachersChange(updated)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom protruding tab styled like the progress widget's bottom strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) {
                        if (availableToAdd.isEmpty()) {
                            customDialogTargetIndex = -1
                        } else {
                            showAddChooser = true
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (selectedTeachers.isEmpty()) {
                        stringResource(R.string.teachers_add_button)
                    } else {
                        stringResource(R.string.teachers_add_more_button)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (showAddChooser) {
        AlertDialog(
            onDismissRequest = { showAddChooser = false },
            title = { Text(selectPlaceholder) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableToAdd.forEach { candidate ->
                        Surface(
                            onClick = {
                                showAddChooser = false
                                onTeachersChange(selectedTeachers + candidate)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = candidate,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            showAddChooser = false
                            customDialogTargetIndex = -1
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = customOptionLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddChooser = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    customDialogTargetIndex?.let { targetIdx ->
        val initial = if (targetIdx in selectedTeachers.indices) selectedTeachers[targetIdx] else ""
        var draft by remember(targetIdx, initial) { mutableStateOf(initial) }
        AlertDialog(
            onDismissRequest = { customDialogTargetIndex = null },
            title = { Text(stringResource(R.string.teachers_add_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text(stringResource(R.string.field_teacher_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = draft.trim()
                        if (trimmed.isNotEmpty()) {
                            val updated = selectedTeachers.toMutableList()
                            if (targetIdx in updated.indices) {
                                updated[targetIdx] = trimmed
                            } else if (updated.none { it.equals(trimmed, ignoreCase = true) }) {
                                updated.add(trimmed)
                            }
                            onTeachersChange(updated)
                        }
                        customDialogTargetIndex = null
                    },
                    enabled = draft.trim().isNotEmpty()
                ) {
                    Text(stringResource(if (targetIdx in selectedTeachers.indices) R.string.action_save else R.string.action_add))
                }
            },
            dismissButton = {
                TextButton(onClick = { customDialogTargetIndex = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
