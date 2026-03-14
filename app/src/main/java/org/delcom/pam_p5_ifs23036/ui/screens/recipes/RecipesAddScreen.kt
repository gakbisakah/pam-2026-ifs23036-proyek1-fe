package org.delcom.pam_p5_ifs23036.ui.screens.recipes

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p5_ifs23036.helper.ConstHelper
import org.delcom.pam_p5_ifs23036.helper.RouteHelper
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
fun RecipesAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()

    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Sarapan") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val categories = listOf("Sarapan", "Makan Siang", "Makan Malam", "Camilan", "Minuman", "Lainnya")
    val elegantGradient = Brush.horizontalGradient(colors = listOf(BrandPrimary, BrandSecondary))

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) selectedImageUri = uri
    }

    LaunchedEffect(uiStateRecipe.recipeAdd) {
        if (uiStateRecipe.recipeAdd is RecipeActionUIState.Success) {
            val successState = uiStateRecipe.recipeAdd as RecipeActionUIState.Success
            val recipeId = successState.data
            
            if (selectedImageUri != null && recipeId != null) {
                val auth = (uiStateAuth.auth as? AuthUIState.Success)?.data
                val authToken = auth?.authToken ?: ""
                val part = ToolsHelper.uriToMultipart(context, selectedImageUri!!, "file")
                recipeViewModel.putRecipeImage(authToken, recipeId, part)
            } else {
                recipeViewModel.resetActionStates()
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, "🎉 Selamat! Resep '$title' berhasil dibagikan.")
                RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, removeBackStack = true)
            }
        } else if (uiStateRecipe.recipeAdd is RecipeActionUIState.Error) {
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, (uiStateRecipe.recipeAdd as RecipeActionUIState.Error).message)
            recipeViewModel.resetActionStates()
        }
    }

    LaunchedEffect(uiStateRecipe.recipeChangeImage) {
        if (uiStateRecipe.recipeChangeImage is RecipeActionUIState.Success) {
            recipeViewModel.resetActionStates()
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, "✨ Resep '$title' dengan foto berhasil dipublikasikan!")
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, removeBackStack = true)
        } else if (uiStateRecipe.recipeChangeImage is RecipeActionUIState.Error) {
            recipeViewModel.resetActionStates()
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.WARNING, "Resep tersimpan, namun foto gagal diunggah.")
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, removeBackStack = true)
        }
    }

    Scaffold(
        topBar = { TopAppBarComponent(navController, "Tambah Resep", true, authViewModel = authViewModel) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Header with Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(elegantGradient)
                    .padding(24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text("Bagikan Resep Anda", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Jadilah inspirasi bagi koki lainnya.", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                // Image Picker Section
                Text("Visualisasikan Masakan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { photoPicker.launch(arrayOf("image/*")) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Pilih Foto Terbaik", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(28.dp))

                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Judul Resep") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Default.Title, null, tint = MaterialTheme.colorScheme.primary) },
                    placeholder = { Text("Contoh: Rendang Daging Sapi Spesial") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Deskripsi Singkat") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Default.Description, null, tint = MaterialTheme.colorScheme.primary) },
                    placeholder = { Text("Ceritakan sedikit tentang resep ini...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text("Kategori Hidangan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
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

                Text("Detail Persiapan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ingredients, onValueChange = { ingredients = it },
                    label = { Text("Bahan-bahan Utama") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("Daftar bahan yang diperlukan...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = instructions, onValueChange = { instructions = it },
                    label = { Text("Langkah-langkah Memasak") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("Tahapan memasak yang mudah diikuti...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = {
                        val auth = (uiStateAuth.auth as? AuthUIState.Success)?.data
                        val authToken = auth?.authToken ?: ""
                        val userId = auth?.user?.id ?: ""

                        if (title.isNotEmpty() && ingredients.isNotEmpty() && instructions.isNotEmpty()) {
                            recipeViewModel.postRecipe(authToken, RequestRecipe(title, description, ingredients, instructions, category, userId))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    enabled = uiStateRecipe.recipeAdd !is RecipeActionUIState.Loading && 
                             uiStateRecipe.recipeChangeImage !is RecipeActionUIState.Loading &&
                             title.isNotBlank()
                ) {
                    if (uiStateRecipe.recipeAdd is RecipeActionUIState.Loading || uiStateRecipe.recipeChangeImage is RecipeActionUIState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Icon(Icons.Default.Save, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Publikasikan Sekarang", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        if (uiStateRecipe.recipeAdd is RecipeActionUIState.Loading || uiStateRecipe.recipeChangeImage is RecipeActionUIState.Loading) {
            LoadingUI()
        }
    }
}
