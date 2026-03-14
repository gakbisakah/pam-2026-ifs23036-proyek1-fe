package org.delcom.pam_p5_ifs23036.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p5_ifs23036.R
import org.delcom.pam_p5_ifs23036.helper.ConstHelper
import org.delcom.pam_p5_ifs23036.helper.RouteHelper
import org.delcom.pam_p5_ifs23036.helper.SuspendHelper
import org.delcom.pam_p5_ifs23036.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p5_ifs23036.helper.ToolsHelper
import org.delcom.pam_p5_ifs23036.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p5_ifs23036.network.data.ResponseUserData
import org.delcom.pam_p5_ifs23036.ui.components.BottomNavComponent
import org.delcom.pam_p5_ifs23036.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23036.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23036.ui.components.TopAppBarMenuItem
import org.delcom.pam_p5_ifs23036.ui.theme.BrandPrimary
import org.delcom.pam_p5_ifs23036.ui.theme.BrandSecondary
import org.delcom.pam_p5_ifs23036.ui.viewmodels.*

@Composable
fun ProfileScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    var isActionLoading by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
            authViewModel.getUserMe(authToken!!)
        } else {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    LaunchedEffect(uiStateAuth.authUpdate) {
        when (val state = uiStateAuth.authUpdate) {
            is AuthActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                authToken?.let { authViewModel.getUserMe(it) }
                authViewModel.resetActionStates()
                isActionLoading = false
            }
            is AuthActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isActionLoading = false
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    val menuItems = listOf(
        TopAppBarMenuItem("Keluar", Icons.AutoMirrored.Filled.Logout, null, onClick = { 
            isActionLoading = true
            authViewModel.logout(authToken ?: "") 
        }, isDestructive = true)
    )

    Scaffold(
        topBar = { TopAppBarComponent(navController, "Profil Akun", true, customMenuItems = menuItems, authViewModel = authViewModel) },
        bottomBar = { BottomNavComponent(navController) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            when (val profileState = uiStateAuth.profile) {
                is UserProfileUIState.Loading -> LoadingUI()
                is UserProfileUIState.Success -> {
                    ProfileUI(
                        profile = profileState.data,
                        onUpdateInfo = { name, username ->
                            isActionLoading = true
                            authViewModel.putUserMe(authToken!!, name, username, null)
                        },
                        onUpdatePassword = { old, new ->
                            isActionLoading = true
                            authViewModel.putUserMePassword(authToken!!, old, new)
                        },
                        onUpdatePhoto = { context, uri ->
                            isActionLoading = true
                            val filePart = uriToMultipart(context, uri, "file")
                            authViewModel.putUserMePhoto(authToken!!, filePart)
                        }
                    )
                }
                is UserProfileUIState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(profileState.message, color = MaterialTheme.colorScheme.error)
                            Button(onClick = { authToken?.let { authViewModel.getUserMe(it) } }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                else -> {}
            }
            if (isActionLoading) LoadingUI()
        }
    }
}

@Composable
fun ProfileUI(
    profile: ResponseUserData,
    onUpdateInfo: (String, String) -> Unit,
    onUpdatePassword: (String, String) -> Unit,
    onUpdatePhoto: (Context, Uri) -> Unit
){
    val context = LocalContext.current
    var name by remember { mutableStateOf(profile.name ?: "") }
    var username by remember { mutableStateOf(profile.username ?: "") }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val isAdmin = profile.role == "ADMIN"

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !isAdmin) selectedPhotoUri = uri
    }

    // Gradient tetap menggunakan brand colors agar tetap aesthetic, namun teks di atasnya dipastikan putih/kontras
    val headerGradient = Brush.verticalGradient(listOf(BrandPrimary, BrandSecondary))

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // --- HEADER SECTION ---
        Box(
            modifier = Modifier.fillMaxWidth().height(260.dp).background(headerGradient),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    AsyncImage(
                        model = if (isAdmin) R.drawable.img_placeholder else (selectedPhotoUri ?: ToolsHelper.getUserImage(profile.id, profile.updatedAt)),
                        contentDescription = "Avatar",
                        placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder),
                        modifier = Modifier
                            .size(135.dp)
                            .shadow(15.dp, CircleShape)
                            .clip(CircleShape)
                            .border(6.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    
                    if (!isAdmin) {
                        Surface(
                            modifier = Modifier.size(42.dp).clip(CircleShape).clickable { photoPicker.launch(arrayOf("image/*")) },
                            color = Color.White,
                            shadowElevation = 8.dp
                        ) {
                            Icon(Icons.Default.CameraAlt, null, tint = BrandPrimary, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(profile.name ?: "User", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                
                Surface(
                    color = Color.Black.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if(isAdmin) Icons.Default.Shield else Icons.Default.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if(isAdmin) "SYSTEM ADMINISTRATOR" else "ACTIVE MEMBER", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    }
                }

                if (selectedPhotoUri != null && !isAdmin) {
                    TextButton(onClick = { onUpdatePhoto(context, selectedPhotoUri!!); selectedPhotoUri = null }) {
                        Text("Simpan Foto Baru", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }

        // --- CONTENT SECTION ---
        Column(modifier = Modifier.padding(20.dp)) {
            
            ElevatedCard(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Identitas Profil", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = name, onValueChange = { if(!isAdmin) name = it }, 
                        label = { Text("Nama Lengkap") }, 
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                        enabled = !isAdmin,
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = if(isAdmin) Color.Gray else MaterialTheme.colorScheme.primary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            disabledBorderColor = Color.Transparent,
                            disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = username, onValueChange = { if(!isAdmin) username = it }, 
                        label = { Text("Username") }, 
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                        enabled = !isAdmin,
                        leadingIcon = { Icon(Icons.Default.Badge, null, tint = if(isAdmin) Color.Gray else MaterialTheme.colorScheme.primary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            disabledBorderColor = Color.Transparent,
                            disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    
                    if (!isAdmin) {
                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = { onUpdateInfo(name, username) }, 
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Save, null)
                            Spacer(Modifier.width(12.dp))
                            Text("Simpan Perubahan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECURITY / ADMIN INFO ---
            if (!isAdmin) {
                ElevatedCard(
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Text("Keamanan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = oldPassword, onValueChange = { oldPassword = it }, label = { Text("Sandi Lama") },
                            modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(18.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newPassword, onValueChange = { newPassword = it }, label = { Text("Sandi Baru") },
                            modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(18.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Konfirmasi Sandi") },
                            modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(18.dp),
                            isError = confirmPassword.isNotEmpty() && confirmPassword != newPassword
                        )

                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = { onUpdatePassword(oldPassword, newPassword); oldPassword = ""; newPassword = ""; confirmPassword = "" },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            enabled = newPassword.isNotEmpty() && newPassword == confirmPassword
                        ) {
                            Text("Ganti Kata Sandi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Row(Modifier.padding(26.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(18.dp))
                        Text(
                            "Akun ini memiliki hak akses Administrator Sistem. Profil dan kredensial dikunci demi menjaga integritas data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}
