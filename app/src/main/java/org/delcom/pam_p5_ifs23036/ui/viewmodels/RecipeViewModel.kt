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
import org.delcom.pam_p5_ifs23036.network.recipes.service.IRecipeRepository
import javax.inject.Inject

sealed interface RecipesUIState {
    data class Success(val data: List<ResponseRecipeData>, val hasReachedEnd: Boolean) : RecipesUIState
    data class Error(val message: String) : RecipesUIState
    object Loading : RecipesUIState
}

sealed interface RecipeStatsUIState {
    data class Success(val data: RecipeStatsData) : RecipeStatsUIState
    data class Error(val message: String) : RecipeStatsUIState
    object Loading : RecipeStatsUIState
}

sealed interface RecipeUIState {
    data class Success(val data: ResponseRecipeData) : RecipeUIState
    data class Error(val message: String) : RecipeUIState
    object Loading : RecipeUIState
}

sealed interface RecipeActionUIState {
    data class Success(val message: String, val data: String? = null) : RecipeActionUIState
    data class Error(val message: String) : RecipeActionUIState
    object Loading : RecipeActionUIState
    object Idle : RecipeActionUIState
}

data class UIStateRecipe(
    val recipes: RecipesUIState = RecipesUIState.Loading,
    val stats: RecipeStatsUIState = RecipeStatsUIState.Loading,
    val recipe: RecipeUIState = RecipeUIState.Loading,
    val recipeAdd: RecipeActionUIState = RecipeActionUIState.Idle,
    val recipeChange: RecipeActionUIState = RecipeActionUIState.Idle,
    val recipeDelete: RecipeActionUIState = RecipeActionUIState.Idle,
    val recipeChangeImage: RecipeActionUIState = RecipeActionUIState.Idle
)

@HiltViewModel
@Keep
class RecipeViewModel @Inject constructor(
    private val repository: IRecipeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateRecipe())
    val uiState = _uiState.asStateFlow()

    private var currentPage = 1
    private var allRecipes = mutableListOf<ResponseRecipeData>()
    
    // Save filters to allow refresh
    private var lastSearch: String? = null
    private var lastCategory: String? = null

    fun getRecipeStats(authToken: String, userId: String) {
        if (authToken.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(stats = RecipeStatsUIState.Loading) }
            val result = runCatching { repository.getRecipeStats(authToken, userId) }
            _uiState.update { it.copy(stats = result.fold(
                onSuccess = { res -> 
                    if (res.isSuccessful && res.body()?.status == "success") {
                        RecipeStatsUIState.Success(res.body()!!.data)
                    } else {
                        RecipeStatsUIState.Error("Gagal memuat statistik")
                    }
                },
                onFailure = { e -> RecipeStatsUIState.Error(e.message ?: "Gagal memuat statistik") }
            ))}
        }
    }

    fun getAllRecipes(authToken: String, search: String? = null, category: String? = null, reset: Boolean = false) {
        if (authToken.isEmpty()) return
        if (reset) {
            currentPage = 1
            allRecipes.clear()
            lastSearch = search
            lastCategory = if (category == "Semua") null else category
        }
        
        viewModelScope.launch {
            if (reset) _uiState.update { it.copy(recipes = RecipesUIState.Loading) }
            val result = runCatching { repository.getRecipes(authToken, currentPage, 10, lastSearch, lastCategory) }
            _uiState.update { state -> 
                result.fold(
                    onSuccess = { res -> 
                        val newRecipes = res.body()?.data ?: emptyList()
                        if (reset) allRecipes.clear()
                        allRecipes.addAll(newRecipes)
                        currentPage++
                        state.copy(recipes = RecipesUIState.Success(allRecipes.toList(), newRecipes.size < 10))
                    },
                    onFailure = { e -> state.copy(recipes = RecipesUIState.Error(e.message ?: "Gagal memuat resep")) }
                )
            }
        }
    }

    fun postRecipe(authToken: String, request: RequestRecipe) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeAdd = RecipeActionUIState.Loading) }
            val result = runCatching { repository.createRecipe(authToken, request) }
            val actionResult = result.fold(
                onSuccess = { res -> 
                    if (res.isSuccessful) RecipeActionUIState.Success("Berhasil menambah resep", res.body()?.data?.id)
                    else RecipeActionUIState.Error("Gagal menambah resep: ${res.message()}") 
                },
                onFailure = { e -> RecipeActionUIState.Error(e.message ?: "Gagal menambah resep") }
            )
            
            _uiState.update { it.copy(recipeAdd = actionResult) }
            
            if (actionResult is RecipeActionUIState.Success) {
                // Refresh list automatically
                getAllRecipes(authToken, reset = true)
                getRecipeStats(authToken, request.userId)
            }
        }
    }

    fun getRecipeById(authToken: String, recipeId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipe = RecipeUIState.Loading) }
            val result = runCatching { repository.getRecipeById(authToken, recipeId) }
            _uiState.update { it.copy(recipe = result.fold(
                onSuccess = { res -> 
                    val recipe = res.body()?.data
                    if (res.isSuccessful && recipe != null) RecipeUIState.Success(recipe) 
                    else RecipeUIState.Error("Gagal memuat detail resep") 
                },
                onFailure = { e -> RecipeUIState.Error(e.message ?: "Gagal memuat detail resep") }
            ))}
        }
    }

    fun putRecipe(authToken: String, recipeId: String, request: RequestRecipe) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeChange = RecipeActionUIState.Loading) }
            val result = runCatching { repository.updateRecipe(authToken, recipeId, request) }
            val actionResult = result.fold(
                onSuccess = { res -> 
                    if (res.isSuccessful) RecipeActionUIState.Success("Berhasil memperbarui resep") 
                    else RecipeActionUIState.Error("Gagal memperbarui resep") 
                },
                onFailure = { e -> RecipeActionUIState.Error(e.message ?: "Gagal memperbarui resep") }
            )
            
            _uiState.update { it.copy(recipeChange = actionResult) }
            
            if (actionResult is RecipeActionUIState.Success) {
                getAllRecipes(authToken, reset = true)
                getRecipeById(authToken, recipeId) // Refresh detail
            }
        }
    }

    fun deleteRecipe(authToken: String, recipeId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeDelete = RecipeActionUIState.Loading) }
            val result = runCatching { repository.deleteRecipe(authToken, recipeId) }
            val actionResult = result.fold(
                onSuccess = { res -> 
                    if (res.isSuccessful) RecipeActionUIState.Success("Berhasil menghapus resep") 
                    else RecipeActionUIState.Error("Gagal menghapus resep") 
                },
                onFailure = { e -> RecipeActionUIState.Error(e.message ?: "Gagal menghapus resep") }
            )
            
            _uiState.update { it.copy(recipeDelete = actionResult) }
            
            if (actionResult is RecipeActionUIState.Success) {
                getAllRecipes(authToken, reset = true)
            }
        }
    }

    fun putRecipeImage(authToken: String, recipeId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeChangeImage = RecipeActionUIState.Loading) }
            val result = runCatching { repository.updateRecipeImage(authToken, recipeId, file) }
            val actionResult = result.fold(
                onSuccess = { res -> 
                    if (res.isSuccessful) RecipeActionUIState.Success("Berhasil memperbarui gambar") 
                    else RecipeActionUIState.Error("Gagal memperbarui gambar") 
                },
                onFailure = { e -> RecipeActionUIState.Error(e.message ?: "Gagal memperbarui gambar") }
            )
            
            _uiState.update { it.copy(recipeChangeImage = actionResult) }
            
            if (actionResult is RecipeActionUIState.Success) {
                getAllRecipes(authToken, reset = true)
                getRecipeById(authToken, recipeId) // Refresh detail agar UI mendapatkan imagePath/updatedAt terbaru
            }
        }
    }

    fun resetActionStates() {
        _uiState.update { it.copy(
            recipeAdd = RecipeActionUIState.Idle,
            recipeChange = RecipeActionUIState.Idle,
            recipeDelete = RecipeActionUIState.Idle,
            recipeChangeImage = RecipeActionUIState.Idle
        )}
    }
}
