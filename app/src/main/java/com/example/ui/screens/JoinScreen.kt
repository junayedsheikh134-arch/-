package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GroupMemberEntity
import com.example.model.GroupOptions
import com.example.model.ValidationErrorKey
import com.example.ui.JoinFormUiState
import com.example.ui.theme.LocalSemanticColors

@Composable
fun JoinScreen(
    uiState: JoinFormUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailDone: () -> Unit,
    onGroupSelected: (String) -> Unit,
    onRoleSelected: (String) -> Unit,
    onInterestToggled: (String) -> Unit,
    onTermsChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onReset: () -> Unit,
    onSeeMembers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val semantic = LocalSemanticColors.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(uiState.errors.hasErrors, uiState.submittedMember) {
        if (uiState.hasAttemptedSubmit && uiState.errors.hasErrors) {
            scrollState.animateScrollTo(0)
        } else if (uiState.submittedMember != null) {
            scrollState.animateScrollTo(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeroBannerCard()

            if (uiState.submittedMember != null) {
                SuccessConfirmationCard(
                    member = uiState.submittedMember,
                    onJoinAnother = onReset,
                    onSeeMembers = onSeeMembers
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.form_heading),
                                style = MaterialTheme.typography.headlineSmall,
                                color = semantic.navyTitle
                            )
                            Text(
                                text = stringResource(R.string.form_description),
                                style = MaterialTheme.typography.bodyMedium,
                                color = semantic.slateBody
                            )
                        }

                        AnimatedVisibility(
                            visible = uiState.hasAttemptedSubmit && uiState.errors.hasErrors,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            ErrorSummaryBanner(errors = uiState.errors.allErrors)
                        }

                        // Full Name Field
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RequiredFieldLabel(text = stringResource(R.string.label_full_name))
                            OutlinedTextField(
                                value = uiState.fullName,
                                onValueChange = onFullNameChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("full_name_input"),
                                placeholder = { Text(stringResource(R.string.hint_full_name)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = if (uiState.errors.fullName != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    )
                                },
                                trailingIcon = if (uiState.fullName.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { onFullNameChange("") }) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = stringResource(R.string.cd_clear_field),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } else null,
                                isError = uiState.errors.fullName != null,
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = formFieldColors(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                )
                            )
                            InlineErrorText(error = uiState.errors.fullName)
                        }

                        // Email Field
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RequiredFieldLabel(text = stringResource(R.string.label_email))
                            OutlinedTextField(
                                value = uiState.email,
                                onValueChange = onEmailChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("email_input"),
                                placeholder = { Text(stringResource(R.string.hint_email)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Email,
                                        contentDescription = null,
                                        tint = if (uiState.errors.email != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    )
                                },
                                trailingIcon = if (uiState.email.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { onEmailChange("") }) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = stringResource(R.string.cd_clear_field),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } else null,
                                isError = uiState.errors.email != null,
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = formFieldColors(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        onEmailDone()
                                        focusManager.clearFocus()
                                    }
                                )
                            )
                            InlineErrorText(error = uiState.errors.email)
                        }

                        // Group Dropdown
                        GroupDropdownField(
                            selectedGroup = uiState.selectedGroup,
                            onGroupSelected = onGroupSelected,
                            error = uiState.errors.group
                        )

                        // Role Radio Option Group
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RequiredFieldLabel(text = stringResource(R.string.label_role))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (uiState.errors.role != null) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    semantic.subtleSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.errors.role != null) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        semantic.cardBorder
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    GroupOptions.availableRoles.forEach { (value, label) ->
                                        val isSelected = uiState.selectedRole == value
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .selectable(
                                                    selected = isSelected,
                                                    onClick = { onRoleSelected(value) },
                                                    role = Role.RadioButton
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                                .testTag("role_option_$value"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { onRoleSelected(value) },
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                            InlineErrorText(error = uiState.errors.role)
                        }

                        // Optional Interests Checkboxes
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.label_interests),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = semantic.subtleSurface,
                                border = BorderStroke(1.dp, semantic.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    GroupOptions.availableInterests.forEach { (key, label) ->
                                        val checked = key in uiState.selectedInterests
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .toggleable(
                                                    value = checked,
                                                    onValueChange = { onInterestToggled(key) },
                                                    role = Role.Checkbox
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                                .testTag("interest_option_$key"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { onInterestToggled(key) },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Terms Agreement Checkbox
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (uiState.errors.terms != null) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    semantic.subtleSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.errors.terms != null) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        semantic.cardBorder
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .toggleable(
                                            value = uiState.termsAccepted,
                                            onValueChange = onTermsChange,
                                            role = Role.Checkbox
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("terms_checkbox"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = uiState.termsAccepted,
                                        onCheckedChange = onTermsChange,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                    Text(
                                        text = "${stringResource(R.string.label_terms)} *",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            InlineErrorText(error = uiState.errors.terms)
                        }

                        // Action Buttons
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onSubmit()
                                },
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_join_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.btn_submit),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onReset()
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, semantic.inputBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reset_form_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = semantic.slateBody
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.btn_reset),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = semantic.slateBody
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = stringResource(R.string.cd_info_privacy),
                                modifier = Modifier.size(14.dp),
                                tint = semantic.slateBody
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.local_storage_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.slateBody
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeroBannerCard() {
    val semantic = LocalSemanticColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_group_hero),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "RAFI BHAI GC",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .size(72.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_app_logo),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupDropdownField(
    selectedGroup: String,
    onGroupSelected: (String) -> Unit,
    error: ValidationErrorKey?
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RequiredFieldLabel(text = stringResource(R.string.label_group))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedGroup,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(stringResource(R.string.hint_group)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = if (error != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                isError = error != null,
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = formFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .testTag("group_dropdown")
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                GroupOptions.availableGroups.forEach { group ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = group,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (group == selectedGroup) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onGroupSelected(group)
                            expanded = false
                        },
                        modifier = Modifier.testTag("group_item_$group")
                    )
                }
            }
        }
        InlineErrorText(error = error)
    }
}

@Composable
private fun RequiredFieldLabel(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "*",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ErrorSummaryBanner(errors: List<ValidationErrorKey>) {
    val semantic = LocalSemanticColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, semantic.errorBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("error_summary_banner")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Error,
                    contentDescription = stringResource(R.string.cd_error_icon),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.error_banner_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            errors.forEach { key ->
                Text(
                    text = "• ${errorMessageFor(key)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(start = 26.dp)
                )
            }
        }
    }
}

@Composable
private fun InlineErrorText(error: ValidationErrorKey?) {
    AnimatedVisibility(
        visible = error != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        if (error != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.cd_error_icon),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = errorMessageFor(error),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SuccessConfirmationCard(
    member: GroupMemberEntity,
    onJoinAnother: () -> Unit,
    onSeeMembers: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = semantic.successContainer,
        border = BorderStroke(1.dp, semantic.successBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("success_confirmation_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(semantic.success),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(R.string.cd_success_icon),
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.success_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = semantic.success
                    )
                    Text(
                        text = stringResource(R.string.success_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.successBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow(label = "নাম", value = member.fullName)
                    HorizontalDivider(color = semantic.cardBorder)
                    SummaryRow(label = "ইমেইল", value = member.email)
                    HorizontalDivider(color = semantic.cardBorder)
                    SummaryRow(label = "গ্রুপ", value = member.groupName)
                    HorizontalDivider(color = semantic.cardBorder)
                    SummaryRow(label = "ভূমিকা", value = member.role)
                    if (member.interests.isNotEmpty()) {
                        HorizontalDivider(color = semantic.cardBorder)
                        SummaryRow(label = "আগ্রহ", value = member.interests.joinToString(", "))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSeeMembers,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("see_members_button")
                ) {
                    Text(
                        text = stringResource(R.string.see_members),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(
                    onClick = onJoinAnother,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, semantic.success),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("join_another_button")
                ) {
                    Text(
                        text = stringResource(R.string.join_another),
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.success
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = LocalSemanticColors.current.slateBody
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = LocalSemanticColors.current.inputBorder,
    errorBorderColor = MaterialTheme.colorScheme.error,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
)

@Composable
private fun errorMessageFor(key: ValidationErrorKey): String = when (key) {
    ValidationErrorKey.NAME_REQUIRED -> stringResource(R.string.error_name_required)
    ValidationErrorKey.NAME_SHORT -> stringResource(R.string.error_name_short)
    ValidationErrorKey.EMAIL_REQUIRED -> stringResource(R.string.error_email_required)
    ValidationErrorKey.EMAIL_INVALID -> stringResource(R.string.error_email_invalid)
    ValidationErrorKey.GROUP_REQUIRED -> stringResource(R.string.error_group_required)
    ValidationErrorKey.ROLE_REQUIRED -> stringResource(R.string.error_role_required)
    ValidationErrorKey.TERMS_REQUIRED -> stringResource(R.string.error_terms_required)
}
