package com.nestor.app.presentation.document

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nestor.app.core.ui.components.NestorTopBar
import com.nestor.app.core.ui.theme.AccentGold
import com.nestor.app.core.ui.theme.Beige
import com.nestor.app.core.ui.theme.DarkGreen
import com.nestor.app.core.ui.theme.DarkGreenVariant
import com.nestor.app.core.ui.theme.TextSecondary
import com.nestor.app.domain.model.DocumentType

@Composable
fun DocumentScreen(
    onNavigateBack: () -> Unit,
    viewModel: DocumentViewModel = hiltViewModel(),
) {
    val state by viewModel.formState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) snackbarHostState.showSnackbar("Document saved!")
    }

    Scaffold(
        containerColor = DarkGreen,
        topBar = {
            NestorTopBar(title = "Document Generator", onNavigateBack = onNavigateBack)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnimatedContent(
                targetState = state.showPreview,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "view_toggle",
            ) { showPreview ->
                if (showPreview) {
                    DocumentPreview(
                        content = state.generatedContent,
                        isGenerating = state.isGenerating,
                        isSaved = state.isSaved,
                        onCopy = { clipboard.setText(AnnotatedString(state.generatedContent)) },
                        onSave = viewModel::saveDocument,
                        onReset = viewModel::resetForm,
                    )
                } else {
                    DocumentForm(
                        state = state,
                        onTypeSelected = viewModel::onTypeSelected,
                        onSenderNameChanged = viewModel::onSenderNameChanged,
                        onRecipientNameChanged = viewModel::onRecipientNameChanged,
                        onSubjectChanged = viewModel::onSubjectChanged,
                        onDetailsChanged = viewModel::onDetailsChanged,
                        onGenerate = viewModel::generateDocument,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DocumentForm(
    state: DocumentFormState,
    onTypeSelected: (DocumentType) -> Unit,
    onSenderNameChanged: (String) -> Unit,
    onRecipientNameChanged: (String) -> Unit,
    onSubjectChanged: (String) -> Unit,
    onDetailsChanged: (String) -> Unit,
    onGenerate: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionLabel("Document Type")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DocumentType.entries.forEach { type ->
                TypeChip(
                    label = type.label,
                    selected = state.documentType == type,
                    onClick = { onTypeSelected(type) },
                )
            }
        }
        SectionLabel("Your Details")
        NestorTextField(value = state.senderName, onValueChange = onSenderNameChanged, placeholder = "Your full name *")
        NestorTextField(value = state.recipientName, onValueChange = onRecipientNameChanged, placeholder = "Recipient name / organization")
        SectionLabel("Subject")
        NestorTextField(value = state.subject, onValueChange = onSubjectChanged, placeholder = "Brief subject *")
        SectionLabel("Details")
        NestorTextField(
            value = state.details,
            onValueChange = onDetailsChanged,
            placeholder = "Describe your situation in detail…",
            minLines = 4,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onGenerate,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = DarkGreen),
        ) {
            Text(text = "Generate Document", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun DocumentPreview(
    content: String,
    isGenerating: Boolean,
    isSaved: Boolean,
    onCopy: () -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Generated Document", style = MaterialTheme.typography.titleMedium)
            if (isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(4.dp),
                    color = AccentGold,
                    strokeWidth = 2.dp,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkGreenVariant)
                .padding(20.dp),
        ) {
            Text(text = content, style = MaterialTheme.typography.bodyMedium, color = Beige)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onCopy,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenVariant),
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null)
                Text(text = " Copy", style = MaterialTheme.typography.labelLarge, color = Beige)
            }
            Button(
                onClick = onSave,
                enabled = !isSaved,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = DarkGreen),
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Text(text = if (isSaved) " Saved" else " Save", style = MaterialTheme.typography.labelLarge)
            }
        }
        Button(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(0.5f)),
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = AccentGold)
            Text(text = " New Document", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun TypeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) AccentGold else DarkGreenVariant)
            .border(1.dp, if (selected) AccentGold else Color.Transparent, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) DarkGreen else Beige,
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelLarge, color = AccentGold)
}

@Composable
private fun NestorTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = placeholder, color = TextSecondary) },
        minLines = minLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DarkGreenVariant,
            unfocusedContainerColor = DarkGreenVariant,
            focusedBorderColor = AccentGold,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = Beige,
            unfocusedTextColor = Beige,
            cursorColor = AccentGold,
        ),
    )
}
