package com.example.model

enum class AppTab(val route: String) {
    CHATS("chats"),
    VIDEOS("videos"),
    CAMERA("camera"),
    PROFILE("profile")
}

object GroupOptions {
    val availableGroups = listOf(
        "RAFI BHAI GC — মূল আড্ডা",
        "গেমিং ও মজা",
        "ফটোগ্রাফি ও রিলস",
        "ইভেন্ট ও মিটআপ",
        "সহায়তা ও আলোচনা"
    )

    val availableRoles = listOf(
        "সদস্য" to "সাধারণ সদস্য",
        "স্বেচ্ছাসেবক" to "স্বেচ্ছাসেবক",
        "মডারেটর" to "মডারেটর আবেদনকারী"
    )

    val availableInterests = listOf(
        "আলোচনা" to "নিয়মিত আলোচনা",
        "ইভেন্ট" to "অনলাইন ইভেন্ট ও ওয়ার্কশপ",
        "নেটওয়ার্কিং" to "নেটওয়ার্কিং ও মেন্টরশিপ"
    )
}

enum class ValidationErrorKey {
    NAME_REQUIRED,
    NAME_SHORT,
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    GROUP_REQUIRED,
    ROLE_REQUIRED,
    TERMS_REQUIRED
}

data class FormErrors(
    val fullName: ValidationErrorKey? = null,
    val email: ValidationErrorKey? = null,
    val group: ValidationErrorKey? = null,
    val role: ValidationErrorKey? = null,
    val terms: ValidationErrorKey? = null
) {
    val allErrors: List<ValidationErrorKey>
        get() = listOfNotNull(fullName, email, group, role, terms)

    val hasErrors: Boolean
        get() = allErrors.isNotEmpty()
}

object FormValidator {
    private val EMAIL_REGEX = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

    fun validateName(value: String): ValidationErrorKey? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> ValidationErrorKey.NAME_REQUIRED
            trimmed.length < 2 -> ValidationErrorKey.NAME_SHORT
            else -> null
        }
    }

    fun validateEmail(value: String): ValidationErrorKey? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> ValidationErrorKey.EMAIL_REQUIRED
            !EMAIL_REGEX.matches(trimmed) -> ValidationErrorKey.EMAIL_INVALID
            else -> null
        }
    }

    fun validateGroup(value: String): ValidationErrorKey? =
        if (value.isBlank()) ValidationErrorKey.GROUP_REQUIRED else null

    fun validateRole(value: String): ValidationErrorKey? =
        if (value.isBlank()) ValidationErrorKey.ROLE_REQUIRED else null

    fun validateTerms(accepted: Boolean): ValidationErrorKey? =
        if (!accepted) ValidationErrorKey.TERMS_REQUIRED else null

    fun validateAll(
        fullName: String,
        email: String,
        groupName: String,
        role: String,
        termsAccepted: Boolean
    ): FormErrors = FormErrors(
        fullName = validateName(fullName),
        email = validateEmail(email),
        group = validateGroup(groupName),
        role = validateRole(role),
        terms = validateTerms(termsAccepted)
    )
}
