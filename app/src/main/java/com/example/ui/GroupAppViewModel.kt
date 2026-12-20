package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GroupMemberEntity
import com.example.data.GroupMemberRepository
import com.example.model.AppTab
import com.example.model.FormErrors
import com.example.model.FormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JoinFormUiState(
    val fullName: String = "",
    val email: String = "",
    val selectedGroup: String = "",
    val selectedRole: String = "",
    val selectedInterests: Set<String> = emptySet(),
    val termsAccepted: Boolean = false,
    val errors: FormErrors = FormErrors(),
    val hasAttemptedSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val submittedMember: GroupMemberEntity? = null,
    val submitCounter: Int = 0
)

class GroupAppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GroupMemberRepository = GroupMemberRepository(
        AppDatabase.getInstance(application).groupMemberDao()
    )

    private val _currentTab = MutableStateFlow(AppTab.CHATS)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _formState = MutableStateFlow(JoinFormUiState())
    val formState: StateFlow<JoinFormUiState> = _formState.asStateFlow()

    val members: StateFlow<List<GroupMemberEntity>> = repository.members
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _htmlSource: String by lazy {
        runCatching {
            application.assets.open("join_form.html").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
    }

    val htmlSource: String
        get() = _htmlSource

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun onFullNameChange(value: String) {
        _formState.update { state ->
            val updatedError = if (state.hasAttemptedSubmit || state.errors.fullName != null) {
                FormValidator.validateName(value)
            } else {
                state.errors.fullName
            }
            state.copy(
                fullName = value,
                errors = state.errors.copy(fullName = updatedError)
            )
        }
    }

    fun onEmailChange(value: String) {
        _formState.update { state ->
            val updatedError = if (state.hasAttemptedSubmit || state.errors.email != null) {
                FormValidator.validateEmail(value)
            } else {
                state.errors.email
            }
            state.copy(
                email = value,
                errors = state.errors.copy(email = updatedError)
            )
        }
    }

    fun onGroupSelected(group: String) {
        _formState.update { state ->
            val updatedError = if (state.hasAttemptedSubmit || state.errors.group != null) {
                FormValidator.validateGroup(group)
            } else {
                state.errors.group
            }
            state.copy(
                selectedGroup = group,
                errors = state.errors.copy(group = updatedError)
            )
        }
    }

    fun onRoleSelected(role: String) {
        _formState.update { state ->
            val updatedError = if (state.hasAttemptedSubmit || state.errors.role != null) {
                FormValidator.validateRole(role)
            } else {
                state.errors.role
            }
            state.copy(
                selectedRole = role,
                errors = state.errors.copy(role = updatedError)
            )
        }
    }

    fun onInterestToggled(interestKey: String) {
        _formState.update { state ->
            val next = if (interestKey in state.selectedInterests) {
                state.selectedInterests - interestKey
            } else {
                state.selectedInterests + interestKey
            }
            state.copy(selectedInterests = next)
        }
    }

    fun onTermsChange(accepted: Boolean) {
        _formState.update { state ->
            val updatedError = if (state.hasAttemptedSubmit || state.errors.terms != null) {
                FormValidator.validateTerms(accepted)
            } else {
                state.errors.terms
            }
            state.copy(
                termsAccepted = accepted,
                errors = state.errors.copy(terms = updatedError)
            )
        }
    }

    fun validateEmailNow() {
        _formState.update { state ->
            state.copy(
                errors = state.errors.copy(
                    email = FormValidator.validateEmail(state.email)
                )
            )
        }
    }

    fun submitForm() {
        val current = _formState.value
        val validationErrors = FormValidator.validateAll(
            fullName = current.fullName,
            email = current.email,
            groupName = current.selectedGroup,
            role = current.selectedRole,
            termsAccepted = current.termsAccepted
        )

        if (validationErrors.hasErrors) {
            _formState.update {
                it.copy(
                    hasAttemptedSubmit = true,
                    errors = validationErrors,
                    submittedMember = null
                )
            }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, hasAttemptedSubmit = true, errors = FormErrors()) }
            val saved = repository.joinGroup(
                fullName = current.fullName,
                email = current.email,
                groupName = current.selectedGroup,
                role = current.selectedRole,
                interests = current.selectedInterests.toList()
            )
            _formState.update {
                JoinFormUiState(
                    submittedMember = saved,
                    submitCounter = it.submitCounter + 1
                )
            }
        }
    }

    fun resetForm() {
        _formState.value = JoinFormUiState()
    }

    fun deleteMember(id: Long) {
        viewModelScope.launch {
            repository.removeMember(id)
        }
    }
}
