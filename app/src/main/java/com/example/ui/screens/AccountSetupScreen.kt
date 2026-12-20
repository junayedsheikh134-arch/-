package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.UserAvatar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNoticeBg
import com.example.ui.theme.LocalNoticeBorder
import com.example.ui.theme.LocalNoticeText
import com.example.ui.theme.LocalSemanticColors
import com.example.util.OtpChallenge
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AuthStep {
    PHONE,
    OTP,
    PROFILE
}

private val COUNTRY_CODES = listOf(
    "+880" to "BD +880",
    "+91" to "IN +91",
    "+92" to "PK +92",
    "+1" to "US +1",
    "+44" to "UK +44",
    "+966" to "SA +966",
    "+971" to "AE +971",
    "+60" to "MY +60"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSetupScreen(
    activeChallenge: OtpChallenge?,
    onRequestOtp: (fullPhoneNumber: String) -> OtpChallenge,
    onVerifyOtp: (code: String) -> Boolean,
    onClearOtp: () -> Unit,
    onPickPhoto: suspend (android.net.Uri) -> String?,
    onCompleteAccount: (displayName: String, handleId: String, fullPhoneNumber: String, avatarPath: String) -> Unit,
    onSkip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    val scope = rememberCoroutineScope()
    val smsUnavailableMsg = stringResource(R.string.sms_app_unavailable)

    var step by remember { mutableStateOf(AuthStep.PHONE) }
    var countryCode by remember { mutableStateOf("+880") }
    var codeMenuExpanded by remember { mutableStateOf(false) }
    var phoneDigits by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf(false) }

    var otpInput by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<Int?>(null) }
    var resendSeconds by remember { mutableIntStateOf(0) }

    var displayName by remember { mutableStateOf("") }
    var handleId by remember { mutableStateOf("") }
    var avatarPath by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var handleError by remember { mutableStateOf(false) }

    val fullPhone = "$countryCode${phoneDigits.trim().filter { it.isDigit() }}"

    LaunchedEffect(step, resendSeconds) {
        if (step == AuthStep.OTP && resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                onPickPhoto(uri)?.let { avatarPath = it }
            }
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
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // App logo + header
            Image(
                painter = painterResource(id = R.drawable.img_app_logo),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.account_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = semantic.navyTitle,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.account_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = semantic.slateBody,
                    textAlign = TextAlign.Center
                )
            }

            // Step Progress Dots
            StepIndicatorRow(currentStep = step)

            // Honest Local Demo Mode Disclosure
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LocalNoticeBg,
                border = BorderStroke(1.dp, LocalNoticeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = LocalNoticeText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.otp_demo_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalNoticeText
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = step,
                    label = "auth_step_transition"
                ) { currentStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (currentStep) {
                            AuthStep.PHONE -> {
                                Text(
                                    text = stringResource(R.string.account_step_phone),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.navyTitle
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    ExposedDropdownMenuBox(
                                        expanded = codeMenuExpanded,
                                        onExpandedChange = { codeMenuExpanded = !codeMenuExpanded },
                                        modifier = Modifier.width(126.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = countryCode,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(stringResource(R.string.country_code_label)) },
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = codeMenuExpanded)
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                .testTag("country_code_dropdown")
                                        )
                                        ExposedDropdownMenu(
                                            expanded = codeMenuExpanded,
                                            onDismissRequest = { codeMenuExpanded = false }
                                        ) {
                                            COUNTRY_CODES.forEach { (code, label) ->
                                                DropdownMenuItem(
                                                    text = { Text(label) },
                                                    onClick = {
                                                        countryCode = code
                                                        codeMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = phoneDigits,
                                        onValueChange = { input ->
                                            phoneDigits = input.filter { it.isDigit() }.take(12)
                                            if (phoneError) phoneError = false
                                        },
                                        label = { Text(stringResource(R.string.phone_number_label)) },
                                        placeholder = { Text(stringResource(R.string.phone_number_hint)) },
                                        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                        singleLine = true,
                                        isError = phoneError,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = semantic.inputBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("auth_phone_input")
                                    )
                                }

                                if (phoneError) {
                                    Text(
                                        text = stringResource(R.string.error_phone_invalid),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        val clean = phoneDigits.filter { it.isDigit() }
                                        if (clean.length < 8) {
                                            phoneError = true
                                        } else {
                                            phoneError = false
                                            otpInput = ""
                                            otpError = null
                                            onRequestOtp(fullPhone)
                                            resendSeconds = 30
                                            step = AuthStep.OTP
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("btn_send_otp")
                                ) {
                                    Text(stringResource(R.string.btn_send_otp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            AuthStep.OTP -> {
                                Text(
                                    text = stringResource(R.string.account_step_otp),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.navyTitle
                                )
                                Text(
                                    text = "${stringResource(R.string.otp_sent_prefix)} $fullPhone",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.slateBody
                                )

                                // Transparent Demo OTP Box
                                if (activeChallenge != null && activeChallenge.isDemoMode) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.otp_demo_code_label),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                text = activeChallenge.demoCode,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 6.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.testTag("demo_otp_code_text")
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val smsBody = "Friend Zone ভেরিফিকেশন কোড: ${activeChallenge.demoCode}"
                                            val smsIntent = Intent(
                                                Intent.ACTION_SENDTO,
                                                Uri.parse("smsto:$fullPhone")
                                            ).apply {
                                                putExtra("sms_body", smsBody)
                                            }
                                            runCatching {
                                                context.startActivity(smsIntent)
                                            }.onFailure {
                                                Toast.makeText(context, smsUnavailableMsg, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("btn_send_via_sms")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Sms,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.btn_send_via_sms))
                                    }
                                }

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { value ->
                                        otpInput = value.filter { it.isDigit() }.take(6)
                                        otpError = null
                                    },
                                    label = { Text(stringResource(R.string.otp_label)) },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                    singleLine = true,
                                    isError = otpError != null,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_otp_input")
                                )

                                otpError?.let { resId ->
                                    Text(
                                        text = stringResource(resId),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (otpInput.length != 6) {
                                            otpError = R.string.error_otp_length
                                        } else if (!onVerifyOtp(otpInput)) {
                                            otpError = R.string.error_otp_wrong
                                        } else {
                                            otpError = null
                                            step = AuthStep.PROFILE
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("btn_verify_otp")
                                ) {
                                    Text(stringResource(R.string.btn_verify_otp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            onClearOtp()
                                            otpInput = ""
                                            otpError = null
                                            step = AuthStep.PHONE
                                        }
                                    ) {
                                        Text(stringResource(R.string.btn_change_number))
                                    }

                                    TextButton(
                                        enabled = resendSeconds == 0,
                                        onClick = {
                                            onRequestOtp(fullPhone)
                                            otpInput = ""
                                            otpError = null
                                            resendSeconds = 30
                                        },
                                        modifier = Modifier.testTag("btn_resend_otp")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (resendSeconds > 0) {
                                                "${stringResource(R.string.btn_resend_otp)} (${resendSeconds}s)"
                                            } else {
                                                stringResource(R.string.btn_resend_otp)
                                            }
                                        )
                                    }
                                }
                            }

                            AuthStep.PROFILE -> {
                                Text(
                                    text = stringResource(R.string.account_step_profile),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.navyTitle
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = semantic.success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$fullPhone • ${stringResource(R.string.verified_badge)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = semantic.success,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        contentAlignment = Alignment.BottomEnd,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("account_pick_photo_button")
                                    ) {
                                        UserAvatar(
                                            displayName = displayName.ifBlank { "?" },
                                            avatarPath = avatarPath,
                                            size = 86.dp,
                                            contentDescription = stringResource(R.string.cd_pick_photo)
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.CameraAlt,
                                                    contentDescription = stringResource(R.string.cd_pick_photo),
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = displayName,
                                    onValueChange = {
                                        displayName = it
                                        nameError = false
                                    },
                                    label = { Text(stringResource(R.string.field_display_name)) },
                                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                    isError = nameError,
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("account_name_input")
                                )
                                if (nameError) {
                                    Text(
                                        text = stringResource(R.string.person_name_error),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                OutlinedTextField(
                                    value = handleId,
                                    onValueChange = {
                                        handleId = it
                                        handleError = false
                                    },
                                    label = { Text(stringResource(R.string.field_user_id)) },
                                    leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
                                    isError = handleError,
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("account_id_input")
                                )
                                if (handleError) {
                                    Text(
                                        text = stringResource(R.string.person_id_error),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        val badName = displayName.isBlank()
                                        val badId = handleId.isBlank()
                                        nameError = badName
                                        handleError = badId
                                        if (!badName && !badId) {
                                            onCompleteAccount(displayName, handleId, fullPhone, avatarPath)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("btn_complete_account")
                                ) {
                                    Text(stringResource(R.string.btn_create_account))
                                }
                            }
                        }
                    }
                }
            }

            if (onSkip != null) {
                OutlinedButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_skip_account")
                ) {
                    Text(stringResource(R.string.btn_skip_account))
                }
            }
        }
    }
}

@Composable
private fun StepIndicatorRow(currentStep: AuthStep) {
    val activeIdx = currentStep.ordinal
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AuthStep.entries.forEachIndexed { idx, _ ->
            val reached = idx <= activeIdx
            Surface(
                shape = CircleShape,
                color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .height(8.dp)
                    .width(if (idx == activeIdx) 28.dp else 10.dp)
            ) {}
        }
    }
}
