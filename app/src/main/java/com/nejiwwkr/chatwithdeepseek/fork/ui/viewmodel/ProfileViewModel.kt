package com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nejiwwkr.chatwithdeepseek.fork.CookAIApplication
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.AccountRepository
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val accountRepository = CookAIApplication.accountRepository

    private val _updateResult = MutableSharedFlow<UpdateResult>()
    val updateResult: SharedFlow<UpdateResult> = _updateResult

    fun updateUserInfo(nickname: String, bio: String, email: String, phone: String) {
        viewModelScope.launch {
            accountRepository.updateUserInfo(nickname, bio, email, phone,
                object : AccountRepository.RepositoryCallback<User> {
                    override fun onSuccess(data: User) {
                        viewModelScope.launch {
                            _updateResult.emit(UpdateResult.Success)
                        }
                    }

                    override fun onError(message: String) {
                        viewModelScope.launch {
                            _updateResult.emit(UpdateResult.Error(message))
                        }
                    }
                }
            )
        }
    }

    sealed class UpdateResult {
        data object Success : UpdateResult()
        data class Error(val message: String) : UpdateResult()
    }
}