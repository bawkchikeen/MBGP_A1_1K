package com.nyp.scaffoldingapp.ui.forum

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CreatePostDialog(
    availableTags: List<String>,
    validationErrors: ForumValidationErrors,
    isSubmitting: Boolean,
    actionError: String?,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTagChange: (String) -> Unit,
    onSubmit: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedTag by remember(availableTags) {
        mutableStateOf(availableTags.firstOrNull() ?: "")
    }
    var tagMenuExpanded by remember { mutableStateOf(false) }

    // Dismiss only after a successful POST.
    var wasSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(isSubmitting, actionError) {
        if (wasSubmitting && !isSubmitting && actionError == null) {
            onDismiss()
        }

        wasSubmitting = isSubmitting
    }

    val tags = if (availableTags.isNotEmpty()) {
        availableTags
    } else {
        listOf(
            "Strawberries",
            "Apples",
            "Recommendations",
            "Growing",
            "Recipes"
        )
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) {
                onDismiss()
            }
        },
        title = {
            Text("Create a discussion")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        onTitleChange(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Title") },
                    supportingText = {
                        Text("${title.length}/80")
                    },
                    isError = validationErrors.title != null,
                    singleLine = true,
                    enabled = !isSubmitting
                )

                if (validationErrors.title != null) {
                    Text(
                        text = validationErrors.title,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        onDescriptionChange(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Description") },
                    supportingText = {
                        Text("${description.length}/500")
                    },
                    isError = validationErrors.description != null,
                    minLines = 3,
                    maxLines = 5,
                    enabled = !isSubmitting
                )

                if (validationErrors.description != null) {
                    Text(
                        text = validationErrors.description,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Category selector.
                Box {
                    OutlinedButton(
                        onClick = {
                            tagMenuExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting
                    ) {
                        Text(
                            if (selectedTag.isBlank()) {
                                "Select a category"
                            } else {
                                "Category: $selectedTag"
                            }
                        )
                    }

                    DropdownMenu(
                        expanded = tagMenuExpanded,
                        onDismissRequest = {
                            tagMenuExpanded = false
                        }
                    ) {
                        tags.forEach { tag ->
                            DropdownMenuItem(
                                text = { Text(tag) },
                                onClick = {
                                    selectedTag = tag
                                    onTagChange(tag)
                                    tagMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                if (validationErrors.tag != null) {
                    Text(
                        text = validationErrors.tag,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (actionError != null) {
                    Text(
                        text = actionError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(title, description, selectedTag)
                },
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Submit")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Cancel")
            }
        }
    )
}
