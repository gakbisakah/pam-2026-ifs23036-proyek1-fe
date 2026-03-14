package org.delcom.pam_p5_ifs23036.ui.screens.recipes

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p5_ifs23036.R
import org.delcom.pam_p5_ifs23036.helper.SuspendHelper
import org.delcom.pam_p5_ifs23036.helper.ToolsHelper
import org.delcom.pam_p5_ifs23036.network.data.RequestRecipe
import org.delcom.pam_p5_ifs23036.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23036.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23036.ui.theme.BrandPrimary
import org.delcom.pam_p5_ifs23036.ui.theme.BrandSecondary
import org.delcom.pam_p5_ifs23036.ui.viewmodels.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipesEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel,
    recipeId: String
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()

    var authToken by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val categories = listOf("Sarapan", "Makan Siang", "Makan Malam", "Camilan", "Minuman", "Lainnya")
    val elegantGradient = Brush.horizontalGradient(colors = listOf(BrandPrimary, BrandSecondary))

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) selectedImageUri = uri
    }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            val auth = (uiStateAuth.auth as AuthUIState.Success).data
            authToken = auth.authToken
            userId = auth.user?.id ?: ""
            recipeViewModel.getRecipeById(authToken, recipeId)
        }
    }

    LaunchedEffect(uiStateRecipe.recipe) {
        if (uiStateRecipe.recipe is RecipeUIState.Success) {
            val recipe = (uiStateRecipe.recipe as RecipeUIState.Success).data
            title = recipe.title ?: ""
            description = recipe.description ?: ""
            ingredients = recipe.ingredients ?: ""
            instructions = recipe.instructions ?: ""
            category = recipe.category ?: "Lainnya"
        }
    }

    LaunchedEffect(uiStateRecipe.recipeChange) {
        if (uiStateRecipe.recipeChange is RecipeActionUIState.Success) {
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, (uiStateRecipe.recipeChange as RecipeActionUIState.Success).message)
            recipeViewModel.resetActionStates()
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiStateRecipe.recipeChangeImage) {
        if (uiStateRecipe.recipeChangeImage is RecipeActionUIState.Success) {
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, (uiStateRecipe.recipeChangeImage as RecipeActionUIState.Success).message)
            selectedImageUri = null
            recipeViewModel.resetActionStates()
        } else if (uiStateRecipe.recipeChangeImage is RecipeActionUIState.Error) {
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, (uiStateRecipe.recipeChangeImage as RecipeActionUIState.Error).message)
            recipeViewModel.resetActionStates()
        }
    }

    Scaffold(
        topBar = { TopAppBarComponent(navController, "Edit Resep", true, authViewModel = authViewModel) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            ) {
                // Image Header Section
                Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                    val recipeData = (uiStateRecipe.recipe as? RecipeUIState.Success)?.data
                    
                    AsyncImage(
                        model = selectedImageUri ?: ToolsHelper.getRecipeImage(recipeId, recipeData?.updatedAt),
                        contentDescription = null,
                        placeholder = painterResource(R.drawable.img_placeholder),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)))))
                    
                    IconButton(
                        onClick = { photoPicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Column(modifier = Modifier.padding(24.dp)) {
                    if (selectedImageUri != null) {
                        Button(
                            onClick = {
                                val part = ToolsHelper.uriToMultipart(context, selectedImageUri!!, "file")
                                recipeViewModel.putRecipeImage(authToken, recipeId, part)
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            enabled = uiStateRecipe.recipeChangeImage !is RecipeActionUIState.Loading
                        ) {
                            if (uiStateRecipe.recipeChangeImage is RecipeActionUIState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onSecondary)
                            } else {
                                Text("Simpan Foto Baru", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("Judul Resep") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.Title, null, tint = MaterialTheme.colorScheme.primary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        label = { Text("Deskripsi") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.Description, null, tint = MaterialTheme.colorScheme.primary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Kategori", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontWeight = FontWeight.Bold) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = ingredients, onValueChange = { ingredients = it },
                        label = { Text("Bahan-bahan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = instructions, onValueChange = { instructions = it },
                        label = { Text("Langkah Memasak") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(40.dp))
                    Button(
                        onClick = {
                            recipeViewModel.putRecipe(authToken, recipeId, RequestRecipe(title, description, ingredients, instructions, category, userId))
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = uiStateRecipe.recipeChange !is RecipeActionUIState.Loading
                    ) {
                        Icon(Icons.Default.Save, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Simpan Perubahan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary)
                    }
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }

            if (uiStateRecipe.recipeChange is RecipeActionUIState.Loading || uiStateRecipe.recipe is RecipeUIState.Loading) {
                LoadingUI()
            }
        }
    }
}
