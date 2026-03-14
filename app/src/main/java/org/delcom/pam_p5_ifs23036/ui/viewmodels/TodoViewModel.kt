package org.delcom.pam_p5_ifs23036.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.data.*
import org.delcom.pam_p5_ifs23036.network.todos.service.ITodoRepository
import javax.inject.Inject

sealed interface TodosUIState {
    data class Success(val data: List<ResponseTodoData>) : TodosUIState
    data class Error(val message: String) : TodosUIState
    object Loading : TodosUIState
    object Idle : TodosUIState
}

sealed interface TodoUIState {
    data class Success(val data: ResponseTodoData) : TodoUIState
    data class Error(val message: String) : TodoUIState
    object Loading : TodoUIState
    object Idle : TodoUIState
}

sealed interface TodoActionUIState {
    data class Success(val message: String) : TodoActionUIState
    data class Error(val message: String) : TodoActionUIState
    object Loading : TodoActionUIState
    object Idle : TodoActionUIState
}

data class UIStateTodo(
    val todos: TodosUIState = TodosUIState.Idle,
    val todo: TodoUIState = TodoUIState.Idle,
    val todoAdd: TodoActionUIState = TodoActionUIState.Idle,
    val todoChange: TodoActionUIState = TodoActionUIState.Idle,
    val todoDelete: TodoActionUIState = TodoActionUIState.Idle,
    val todoChangeCover: TodoActionUIState = TodoActionUIState.Idle,
    val stats: TodoActionUIState = TodoActionUIState.Idle // Simplified for now
)

@HiltViewModel
@Keep
class TodoViewModel @Inject constructor(
    private val repository: ITodoRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateTodo())
    val uiState = _uiState.asStateFlow()

    fun getAllTodos(
        authToken: String, 
        page: Int = 1, 
        perPage: Int = 10, 
        status: String? = null, 
        urgency: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(todos = TodosUIState.Loading) }
            val result = runCatching { repository.getTodos(authToken, page, perPage, status, urgency) }
            _uiState.update { it.copy(todos = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success" && res.data != null) TodosUIState.Success(res.data.todos)
                    else TodosUIState.Error(res.message)
                },
                onFailure = { e -> TodosUIState.Error(e.message ?: "Gagal memuat todos") }
            ))}
        }
    }

    fun getTodoById(authToken: String, todoId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(todo = TodoUIState.Loading) }
            val result = runCatching { repository.getTodoById(authToken, todoId) }
            _uiState.update { it.copy(todo = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success" && res.data != null) TodoUIState.Success(res.data.todo)
                    else TodoUIState.Error(res.message)
                },
                onFailure = { e -> TodoUIState.Error(e.message ?: "Gagal memuat detail todo") }
            ))}
        }
    }

    fun postTodo(authToken: String, title: String, description: String, urgency: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(todoAdd = TodoActionUIState.Loading) }
            val result = runCatching { repository.postTodo(authToken, RequestTodo(title, description, false, urgency)) }
            _uiState.update { it.copy(todoAdd = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") TodoActionUIState.Success(res.message)
                    else TodoActionUIState.Error(res.message)
                },
                onFailure = { e -> TodoActionUIState.Error(e.message ?: "Gagal menambah todo") }
            ))}
        }
    }

    fun putTodo(authToken: String, todoId: String, title: String, description: String, isDone: Boolean, urgency: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(todoChange = TodoActionUIState.Loading) }
            val result = runCatching { repository.putTodo(authToken, todoId, RequestTodo(title, description, isDone, urgency)) }
            _uiState.update { it.copy(todoChange = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") TodoActionUIState.Success(res.message)
                    else TodoActionUIState.Error(res.message)
                },
                onFailure = { e -> TodoActionUIState.Error(e.message ?: "Gagal memperbarui todo") }
            ))}
        }
    }

    fun deleteTodo(authToken: String, todoId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(todoDelete = TodoActionUIState.Loading) }
            val result = runCatching { repository.deleteTodo(authToken, todoId) }
            _uiState.update { it.copy(todoDelete = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") TodoActionUIState.Success(res.message)
                    else TodoActionUIState.Error(res.message)
                },
                onFailure = { e -> TodoActionUIState.Error(e.message ?: "Gagal menghapus todo") }
            ))}
        }
    }

    fun putTodoCover(authToken: String, todoId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(todoChangeCover = TodoActionUIState.Loading) }
            val result = runCatching { repository.putTodoCover(authToken, todoId, file) }
            _uiState.update { it.copy(todoChangeCover = result.fold(
                onSuccess = { res -> 
                    if (res.status == "success") TodoActionUIState.Success(res.message)
                    else TodoActionUIState.Error(res.message)
                },
                onFailure = { e -> TodoActionUIState.Error(e.message ?: "Gagal memperbarui cover") }
            ))}
        }
    }

    fun resetActionStates() {
        _uiState.update { it.copy(
            todoAdd = TodoActionUIState.Idle,
            todoChange = TodoActionUIState.Idle,
            todoDelete = TodoActionUIState.Idle,
            todoChangeCover = TodoActionUIState.Idle
        )}
    }
}
