package org.delcom.pam_p5_ifs23036.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p5_ifs23036.R
import org.delcom.pam_p5_ifs23036.helper.ConstHelper
import org.delcom.pam_p5_ifs23036.helper.RouteHelper
import org.delcom.pam_p5_ifs23036.helper.ToolsHelper
import org.delcom.pam_p5_ifs23036.network.data.ResponseRecipeData
import org.delcom.pam_p5_ifs23036.ui.components.*
import org.delcom.pam_p5_ifs23036.ui.theme.BrandPrimary
import org.delcom.pam_p5_ifs23036.ui.theme.BrandSecondary
import org.delcom.pam_p5_ifs23036.ui.viewmodels.*

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()

    var isInitialLoading by remember { mutableStateOf(true) }
    var authToken by remember { mutableStateOf<String?>(null) }
    var userRole by remember { mutableStateOf("USER") }
    var userName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        authViewModel.loadTokenFromPreferences()
    }

    LaunchedEffect(uiStateAuth.auth) {
        when (val authState = uiStateAuth.auth) {
            is AuthUIState.Success -> {
                authToken = authState.data.authToken
                userRole = authState.data.user?.role ?: "USER"
                userName = authState.data.user?.name ?: ""
                isInitialLoading = false
                
                // Fetch stats based on user role and ID
                val userId = authState.data.user?.id ?: ""
                val statsId = if (userRole == "ADMIN") "all" else userId
                
                recipeViewModel.getRecipeStats(authState.data.authToken, statsId)
                recipeViewModel.getAllRecipes(authState.data.authToken, reset = true)
                
                authViewModel.getUserMe(authState.data.authToken)
            }
            is AuthUIState.Error -> {
                isInitialLoading = false
                RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            }
            is AuthUIState.Idle -> {
                isInitialLoading = false
            }
            is AuthUIState.Loading -> {}
        }
    }

    LaunchedEffect(uiStateAuth.profile) {
        if (uiStateAuth.profile is UserProfileUIState.Success) {
            val profileData = (uiStateAuth.profile as UserProfileUIState.Success).data
            if (!profileData.name.isNullOrBlank()) {
                userName = profileData.name
            }
            if (!profileData.role.isNullOrBlank()) {
                userRole = profileData.role
            }
            
            // Update stats if profile provides more accurate role/id
            authToken?.let { token ->
                val statsId = if (userRole == "ADMIN") "all" else profileData.id
                recipeViewModel.getRecipeStats(token, statsId)
            }
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    if (isInitialLoading || uiStateAuth.auth is AuthUIState.Loading) {
        LoadingUI()
        return
    }

    val menuItems = listOf(
        TopAppBarMenuItem("Profil", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, null, onClick = { authViewModel.logout(authToken ?: "") }, isDestructive = true)
    )

    Scaffold(
        topBar = { 
            TopAppBarComponent(
                navController = navController, 
                title = "ResepKu", 
                showBackButton = false, 
                customMenuItems = menuItems,
                authViewModel = authViewModel
            ) 
        },
        bottomBar = { BottomNavComponent(navController) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            HomeUI(userName, userRole, uiStateRecipe.stats, uiStateRecipe.recipes, navController)
        }
    }
}

@Composable
fun HomeUI(
    userName: String,
    role: String,
    statsState: RecipeStatsUIState, 
    recipesState: RecipesUIState,
    navController: NavHostController
) {
    val elegantGradient = Brush.horizontalGradient(
        colors = listOf(BrandPrimary, BrandSecondary)
    )

    val recommendedRecipes = remember(recipesState) {
        if (recipesState is RecipesUIState.Success) {
            recipesState.data.shuffled().take(5)
        } else {
            emptyList()
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(elegantGradient)
        ) {
            Column(modifier = Modifier.padding(28.dp)) {
                val shortName = userName.substringBefore(" ").ifBlank { "User" }
                val greetingText = if (role == "ADMIN") "Selamat datang, Admin $shortName!" else "Halo, $shortName!"
                
                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (role == "ADMIN") "Ayo kelola resep hari ini." else "Cari inspirasi masak hari ini.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        if (role == "ADMIN") {
            AdminSection(navController, statsState)
        }

        if (statsState is RecipeStatsUIState.Success) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val totalLabel = if (role == "ADMIN") "Total Resep" else "Koleksi Resep"
                StatusCardModern(totalLabel, (statsState.data.total ?: 0).toString(), Icons.Filled.Restaurant, Modifier.weight(1f))
                StatusCardModern("Kategori", (statsState.data.categoryStats.size).toString(), Icons.Filled.Category, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Pilihan Editor", 
                style = MaterialTheme.typography.titleLarge, 
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.Recipes.path) }) {
                Text("Lihat Semua", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
        
        if (recommendedRecipes.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.height(260.dp)
            ) {
                items(recommendedRecipes) { recipe ->
                    RecommendationCardModern(recipe) { RouteHelper.to(navController, "recipes/${recipe.id}") }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Resep Terbaru", 
            style = MaterialTheme.typography.titleLarge, 
            modifier = Modifier.padding(horizontal = 20.dp),
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (recipesState is RecipesUIState.Success) {
            if (recipesState.data.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada resep.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                recipesState.data.take(10).forEach { recipe ->
                    RecipeHomeItemModernUI(recipe) { RouteHelper.to(navController, "recipes/${recipe.id}") }
                }
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun StatusCardModern(title: String, value: String, icon: ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdminSection(navController: NavHostController, statsState: RecipeStatsUIState) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(
            "Dashboard Kontrol", 
            style = MaterialTheme.typography.titleMedium, 
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(
                modifier = Modifier.weight(1f).clickable { RouteHelper.to(navController, ConstHelper.RouteNames.RecipesAdd.path) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tambah", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Card(
                modifier = Modifier.weight(1f).clickable { RouteHelper.to(navController, ConstHelper.RouteNames.Recipes.path) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Dashboard, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Kelola", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun RecommendationCardModern(recipe: ResponseRecipeData, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(220.dp).fillMaxHeight().clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box {
            AsyncImage(
                model = ToolsHelper.getRecipeImage(recipe.id, recipe.updatedAt),
                contentDescription = null,
                placeholder = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        recipe.category ?: "Lainnya", 
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    recipe.title ?: "", 
                    color = Color.White, 
                    fontWeight = FontWeight.ExtraBold, 
                    maxLines = 2, 
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RecipeHomeItemModernUI(recipe: ResponseRecipeData, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).clickable { onOpen() },
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ToolsHelper.getRecipeImage(recipe.id, recipe.updatedAt),
                contentDescription = null,
                placeholder = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(85.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.category ?: "Lainnya", 
                    style = MaterialTheme.typography.labelSmall, 
                    color = MaterialTheme.colorScheme.secondary, 
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    recipe.title ?: "Tanpa Judul", 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    recipe.description ?: "Tanpa Deskripsi", 
                    style = MaterialTheme.typography.bodySmall, 
                    maxLines = 1, 
                    overflow = TextOverflow.Ellipsis, 
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
