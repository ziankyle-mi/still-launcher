package com.still.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.still.launcher.data.AppEntry
import com.still.launcher.data.HomeFolder
import com.still.launcher.domain.StillGlyph
import com.still.launcher.ui.theme.StillTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderEditorSheet(
    folder: HomeFolder,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    onRename: (String) -> Unit,
    onToggleApp: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = StillTheme.colors
    val typography = StillTheme.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameText by remember(folder.id) { mutableStateOf(folder.name) }
    var filterQuery by remember(folder.id) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = {
            if (nameText.trim().isNotEmpty() && nameText.trim() != folder.name) {
                onRename(nameText.trim())
            }
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = colors.background,
        contentColor = colors.ink,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
        ) {
            // Header: FOLDER + DELETE + DONE
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "FOLDER  ·  ${folder.appKeys.size}",
                    style = typography.sectionLabel,
                    color = colors.accent,
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button, onClick = onDelete)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "DELETE",
                        style = typography.sectionLabel,
                        color = colors.inkMuted,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button) {
                            if (nameText.trim().isNotEmpty() && nameText.trim() != folder.name) {
                                onRename(nameText.trim())
                            }
                            onDismiss()
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "DONE",
                        style = typography.sectionLabel,
                        color = colors.accent,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pure-text hairline folder name field
            Text(
                text = "NAME",
                style = typography.sectionLabel,
                color = colors.inkMuted,
            )
            BasicTextField(
                value = nameText,
                onValueChange = {
                    nameText = it
                    if (it.trim().isNotEmpty()) onRename(it.trim())
                },
                singleLine = true,
                textStyle = typography.screenTitle.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.accent),
                decorationBox = { inner ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            if (nameText.isEmpty()) {
                                Text(
                                    text = "Folder name",
                                    style = typography.screenTitle,
                                    color = colors.inkMuted,
                                )
                            }
                            inner()
                        }
                        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    }
                },
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "APPS IN FOLDER",
                style = typography.sectionLabel,
                color = colors.inkMuted,
            )
            Spacer(modifier = Modifier.height(4.dp))

            BasicTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                singleLine = true,
                textStyle = typography.settingSubtitle.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.accent),
                decorationBox = { inner ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            if (filterQuery.isEmpty()) {
                                Text(
                                    text = "/ Filter apps...",
                                    style = typography.settingSubtitle,
                                    color = colors.inkMuted,
                                )
                            }
                            inner()
                        }
                        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                    }
                },
            )

            val sortedApps = remember(allApps, hiddenKeys, folder.appKeys, filterQuery) {
                val q = filterQuery.trim().lowercase()
                val inFolder = folder.appKeys.toSet()
                allApps
                    .filterNot { it.componentKey in hiddenKeys }
                    .filter {
                        q.isEmpty() ||
                            it.displayLabel.lowercase().contains(q) ||
                            it.rawLabel.lowercase().contains(q)
                    }
                    .sortedWith(
                        compareByDescending<AppEntry> { it.componentKey in inFolder }
                            .thenBy { it.displayLabel.lowercase() },
                    )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                sortedApps.forEach { app ->
                    val included = app.componentKey in folder.appKeys
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clickable { onToggleApp(app.componentKey) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = app.displayLabel,
                            style = typography.settingTitle,
                            color = if (included) colors.ink else colors.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (included) {
                            StillIcon(
                                glyph = StillGlyph.CHECK,
                                contentDescription = "In folder",
                                size = 16.dp,
                                tint = colors.accent,
                            )
                        } else {
                            Text(
                                text = "ADD",
                                style = typography.sectionLabel,
                                color = colors.inkMuted,
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                }
            }
        }
    }
}
