package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GroupMembershipEntity
import com.example.data.GroupRoomEntity
import com.example.data.UserProfileEntity
import com.example.ui.theme.LocalSemanticColors

@Composable
fun GroupMembersDialog(
    group: GroupRoomEntity,
    allPeople: List<UserProfileEntity>,
    memberships: List<GroupMembershipEntity>,
    onAddExisting: (UserProfileEntity) -> Unit,
    onCreateAndAdd: (displayName: String, handleId: String, phone: String) -> Unit,
    onRemoveMember: (memberUid: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    val addedToast = stringResource(R.string.group_member_added_toast)
    val removedToast = stringResource(R.string.group_member_removed_toast)

    val memberUids = remember(memberships) { memberships.map { it.memberUid }.toSet() }

    var newName by remember { mutableStateOf("") }
    var newHandle by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var handleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.group_add_member_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${group.name} • ${memberships.size} ${stringResource(R.string.group_member_count_suffix)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.slateBody
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick-add ANY brand-new person directly into this group
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = semantic.subtleSurface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.group_add_new_section),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = semantic.navyTitle
                            )
                            OutlinedTextField(
                                value = newName,
                                onValueChange = {
                                    newName = it
                                    nameError = false
                                },
                                label = { Text(stringResource(R.string.field_display_name)) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                isError = nameError,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("group_add_new_name")
                            )
                            OutlinedTextField(
                                value = newHandle,
                                onValueChange = {
                                    newHandle = it
                                    handleError = false
                                },
                                label = { Text(stringResource(R.string.field_user_id)) },
                                leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
                                singleLine = true,
                                isError = handleError,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("group_add_new_handle")
                            )
                            OutlinedTextField(
                                value = newPhone,
                                onValueChange = { newPhone = it },
                                label = { Text(stringResource(R.string.field_phone)) },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("group_add_new_phone")
                            )
                            Button(
                                onClick = {
                                    val badName = newName.isBlank()
                                    val badId = newHandle.isBlank()
                                    nameError = badName
                                    handleError = badId
                                    if (!badName && !badId) {
                                        onCreateAndAdd(newName, newHandle, newPhone)
                                        newName = ""
                                        newHandle = ""
                                        newPhone = ""
                                        Toast.makeText(context, addedToast, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_create_and_add_to_group")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_add_new_to_group))
                            }
                        }
                    }
                }

                // Current members in the group
                if (memberships.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.group_members_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = semantic.navyTitle
                        )
                    }
                    items(items = memberships, key = { "${it.groupId}_${it.memberUid}" }) { member ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                displayName = member.memberName,
                                avatarPath = member.memberAvatarPath,
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.memberName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = semantic.navyTitle
                                )
                                Text(
                                    text = "@${member.memberHandle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.slateBody
                                )
                            }
                            IconButton(
                                onClick = {
                                    onRemoveMember(member.memberUid)
                                    Toast.makeText(context, removedToast, Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("remove_member_${member.memberUid}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonRemove,
                                    contentDescription = stringResource(R.string.btn_remove_from_group),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        HorizontalDivider(color = semantic.cardBorder)
                    }
                }

                // Add from existing saved IDs
                if (allPeople.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.group_add_existing_section),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = semantic.navyTitle
                        )
                    }
                    items(items = allPeople, key = { it.uid }) { user ->
                        val isAdded = user.uid in memberUids
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                displayName = user.displayName,
                                avatarPath = user.avatarPath,
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = semantic.navyTitle
                                )
                                Text(
                                    text = "@${user.handleId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.slateBody
                                )
                            }
                            if (isAdded) {
                                OutlinedButton(
                                    onClick = {
                                        onRemoveMember(user.uid)
                                        Toast.makeText(context, removedToast, Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.btn_added_in_group))
                                }
                            } else {
                                Button(
                                    onClick = {
                                        onAddExisting(user)
                                        Toast.makeText(context, addedToast, Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("add_existing_${user.uid}")
                                ) {
                                    Text(stringResource(R.string.btn_add_to_group))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_save))
            }
        }
    )
}
