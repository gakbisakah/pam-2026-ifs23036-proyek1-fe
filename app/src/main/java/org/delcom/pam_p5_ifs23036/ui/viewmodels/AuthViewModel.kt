package org.delcom.pam_p5_ifs23036.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.auth.service.IAuthRepository
import org.delcom.pam_p5_ifs23036.network.data.*
import org.delcom.pam_p5_ifs23036.prefs.AuthTokenPref
import javax.inject.Inject

sealed interface AuthUIState {
    data class Success(val data: ResponseAuthLogin) : AuthUIState
    data class Error(val message: String) : AuthUIState
    object Loading : AuthUIState
    object Idle : AuthUIState
}

sealed interface UserProfileUIState {
    data class Success(val data: ResponseUserData) : UserProfileUIState
    data class Error(val message: String) : UserProfileUIState
    object Loading : UserProfileUIState
    object Idle : UserProfileUIState
}

sealed interface AuthActionUIState {
    data class Success(val message: String) : AuthActionUIState
    data class Error(val message: String) : AuthActionUIState
    object Loading : AuthActionUIState
    object Idle : AuthActionUIState
}

sealed interface AuthLogoutUIState {
    data class Success(val message: String) : AuthLogoutUIState
    data class Error(val message: String) : AuthLogoutUIState
    object Loading : AuthLogoutUIState
    object Idle : AuthLogoutUIState
}

data class UIStateAuth(
    val auth: AuthUIState = AuthUIState.Idle,
    val profile: UserProfileUIState = UserProfileUIState.Idle,
    val authRegister: AuthActionUIState = AuthActionUIState.Idle,
    val authLogout: AuthLogoutUIState = AuthLogoutUIState.Idle,
    val authRefreshToken: AuthActionUIState = AuthActionUIState.Idle,
    val authUpdate: AuthActionUIState = AuthActionUIState.Idle,
)

@HiltViewModel
@Keep
class AuthViewModel @Inject constructor(
    private val repository: IAuthRepository,
    private val authTokenPref: AuthTokenPref
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateAuth())
    val uiState = _uiState.asStateFlow()

    val isDarkMode = authTokenPref.getThemeMode().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch {
            authTokenPref.saveThemeMode(isDark)
        }
    }

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authRegister = AuthActionUIState.Loading) }
            val result = runCatching {
                repository.postRegister(RequestAuthRegister(name, username, password))
            }.fold(
                onSuccess = {
                    if (it.status == "success") AuthActionUIState.Success(it.data?.userId ?: "")
                    else AuthActionUIState.Error(it.message)
                },
                onFailure = { AuthActionUIState.Error(it.message ?: "Terjadi kesalahan") }
            )
            _uiState.update { it.copy(authRegister = result) }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            try {
                val response = repository.postLogin(RequestAuthLogin(username, password))
                if (response.status == "success" && response.data != null) {
                    // Simpan token secara sinkron dalam coroutine ini sebelum update UI state
                    authTokenPref.saveAuthToken(response.data.authToken)
                    authTokenPref.saveRefreshToken(response.data.refreshToken)
                    response.data.user?.id?.let { id -> authTokenPref.saveUserId(id) }
                    response.data.user?.role?.let { role -> authTokenPref.saveUserRole(role) }
                    response.data.user?.name?.let { name -> authTokenPref.saveUserName(name) }
                    
                    _uiState.update { it.copy(
                        auth = AuthUIState.Success(response.data),
                        authLogout = AuthLogoutUIState.Idle // Reset logout state agar tidak redirect balik
                    ) }
                } else {
                    _uiState.update { it.copy(auth = AuthUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(auth = AuthUIState.Error(e.message ?: "Koneksi gagal")) }
            }
        }
    }

    fun getUserMe(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = UserProfileUIState.Loading) }
            val result = runCatching { repository.getUserMe(authToken) }
            _uiState.update { it.copy(profile = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success" && res.data != null) {
                        viewModelScope.launch {
                            res.data.id.let { authTokenPref.saveUserId(it) }
                            res.data.role?.let { authTokenPref.saveUserRole(it) }
                            res.data.name?.let { authTokenPref.saveUserName(it) }
                        }
                        UserProfileUIState.Success(res.data) 
                    }
                    else UserProfileUIState.Error(res.message) 
                },
                onFailure = { e -> UserProfileUIState.Error(e.message ?: "Gagal memuat profil") }
            ))}
        }
    }

    fun putUserMe(authToken: String, name: String, username: String, about: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(authUpdate = AuthActionUIState.Loading) }
            val result = runCatching { repository.putUserMe(authToken, RequestUserChange(name, username, about)) }
            _uiState.update { it.copy(authUpdate = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") {
                        viewModelScope.launch {
                            authTokenPref.saveUserName(name)
                        }
                        AuthActionUIState.Success(res.message)
                    }
                    else AuthActionUIState.Error(res.message) 
                },
                onFailure = { e -> AuthActionUIState.Error(e.message ?: "Gagal memperbarui profil") }
            ))}
        }
    }

    fun putUserMePassword(authToken: String, old: String, new: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authUpdate = AuthActionUIState.Loading) }
            val result = runCatching { repository.putUserMePassword(authToken, RequestUserChangePassword(old, new)) }
            _uiState.update { it.copy(authUpdate = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") AuthActionUIState.Success(res.message) 
                    else AuthActionUIState.Error(res.message) 
                },
                onFailure = { e -> AuthActionUIState.Error(e.message ?: "Gagal memperbarui password") }
            ))}
        }
    }

    fun putUserMePhoto(authToken: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(authUpdate = AuthActionUIState.Loading) }
            val result = runCatching { repository.putUserMePhoto(authToken, file) }
            _uiState.update { it.copy(authUpdate = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") AuthActionUIState.Success(res.message) 
                    else AuthActionUIState.Error(res.message) 
                },
                onFailure = { e -> AuthActionUIState.Error(e.message ?: "Gagal memperbarui foto") }
            ))}
        }
    }

    fun logout(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Loading) }
            
            // Bersihkan token
            authTokenPref.clearAuthToken()
            authTokenPref.clearRefreshToken()
            authTokenPref.clearUserId()
            authTokenPref.clearUserRole()
            authTokenPref.clearUserName()
            
            runCatching {
                repository.postLogout(RequestAuthLogout(authToken = authToken))
            }
            
            _uiState.update { it.copy(
                authLogout = AuthLogoutUIState.Success("Berhasil keluar"),
                auth = AuthUIState.Idle,
                profile = UserProfileUIState.Idle
            ) }
        }
    }

    fun loadTokenFromPreferences() {
        viewModelScope.launch {
            val authToken = authTokenPref.getAuthToken()
            val refreshToken = authTokenPref.getRefreshToken()
            val userId = authTokenPref.getUserId()
            val role = authTokenPref.getUserRole()
            val name = authTokenPref.getUserName()

            if (authToken.isNullOrEmpty() || refreshToken.isNullOrEmpty()) {
                _uiState.update { it.copy(auth = AuthUIState.Idle) }
            } else {
                _uiState.update { it.copy(
                    auth = AuthUIState.Success(ResponseAuthLogin(authToken, refreshToken, user = ResponseUserData(id = userId ?: "", role = role, name = name)))
                ) }
            }
        }
    }

    fun resetAuthState() {
        _uiState.update { it.copy(auth = AuthUIState.Idle) }
    }

    fun resetActionStates() {
        _uiState.update { it.copy(
            authRegister = AuthActionUIState.Idle,
            authLogout = AuthLogoutUIState.Idle,
            authRefreshToken = AuthActionUIState.Idle,
            authUpdate = AuthActionUIState.Idle
        )}
    }
}
