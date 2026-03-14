package org.delcom.pam_p5_ifs23036.ui.screens.todos

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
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
import org.delcom.pam_p5_ifs23036.helper.ConstHelper
import org.delcom.pam_p5_ifs23036.helper.RouteHelper
import org.delcom.pam_p5_ifs23036.helper.SuspendHelper
import org.delcom.pam_p5_ifs23036.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p5_ifs23036.helper.ToolsHelper
import org.delcom.pam_p5_ifs23036.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p5_ifs23036.network.data.ResponseTodoData
import org.delcom.pam_p5_ifs23036.ui.components.BottomDialog
import org.delcom.pam_p5_ifs23036.ui.components.BottomDialogType
import org.delcom.pam_p5_ifs23036.ui.components.BottomNavComponent
import org.delcom.pam_p5_ifs23036.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23036.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23036.ui.components.TopAppBarMenuItem
import org.delcom.pam_p5_ifs23036.ui.theme.BrandPrimary
import org.delcom.pam_p5_ifs23036.ui.theme.BrandSecondary
import org.delcom.pam_p5_ifs23036.ui.viewmodels.*

@Composable
fun TodosDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel,
    todoId: String
) {
    val uiStateTodo by todoViewModel.uiState.collectAsState()
    val uiStateAuth by authViewModel.uiState.collectAsState()

    var isConfirmDelete by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            return@LaunchedEffect
        }
        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        todoViewModel.resetActionStates()
        todoViewModel.getTodoById(authToken!!, todoId)
    }

    LaunchedEffect(uiStateTodo.todo) {
        if (uiStateTodo.todo is TodoUIState.Error) {
            SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, (uiStateTodo.todo as TodoUIState.Error).message)
        }
    }

    LaunchedEffect(uiStateTodo.todoDelete) {
        if (uiStateTodo.todoDelete is TodoActionUIState.Success) {
            SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, (uiStateTodo.todoDelete as TodoActionUIState.Success).message)
            RouteHelper.to(navController, ConstHelper.RouteNames.Todos.path, true)
        } else if (uiStateTodo.todoDelete is TodoActionUIState.Error) {
            SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, (uiStateTodo.todoDelete as TodoActionUIState.Error).message)
        }
    }

    LaunchedEffect(uiStateTodo.todoChangeCover) {
        if (uiStateTodo.todoChangeCover is TodoActionUIState.Success) {
            SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, (uiStateTodo.todoChangeCover as TodoActionUIState.Success).message)
            authToken?.let { todoViewModel.getTodoById(it, todoId) }
        } else if (uiStateTodo.todoChangeCover is TodoActionUIState.Error) {
            SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, (uiStateTodo.todoChangeCover as TodoActionUIState.Error).message)
        }
    }

    val todoData = (uiStateTodo.todo as? TodoUIState.Success)?.data

    val detailMenuItems = if (todoData != null) listOf(
        TopAppBarMenuItem("Edit", Icons.Filled.Edit, null, onClick = {
            RouteHelper.to(navController, ConstHelper.RouteNames.TodosEdit.path.replace("{todoId}", todoId))
        }),
        TopAppBarMenuItem("Hapus", Icons.Filled.Delete, null, onClick = { isConfirmDelete = true }, isDestructive = true),
    ) else emptyList()

    Scaffold(
        topBar = { TopAppBarComponent(navController, "Detail Persiapan", true, customMenuItems = detailMenuItems, authViewModel = authViewModel) },
        bottomBar = { BottomNavComponent(navController) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            when (val state = uiStateTodo.todo) {
                is TodoUIState.Loading -> LoadingUI()
                is TodoUIState.Success -> {
                    TodoDetailModernUI(
                        todo = state.data,
                        onChangeCover = { context, uri ->
                            val filePart = uriToMultipart(context, uri, "file")
                            todoViewModel.putTodoCover(authToken!!, todoId, filePart)
                        },
                    )
                }
                is TodoUIState.Error -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.message, color = MaterialTheme.colorScheme.onSurface) }
                else -> {}
            }
            
            if (uiStateTodo.todoDelete is TodoActionUIState.Loading || uiStateTodo.todoChangeCover is TodoActionUIState.Loading) {
                LoadingUI()
            }

            BottomDialog(
                type = BottomDialogType.ERROR,
                show = isConfirmDelete,
                onDismiss = { isConfirmDelete = false },
                title = "Hapus Tugas",
                message = "Anda yakin ingin menghapus catatan persiapan ini secara permanen?",
                confirmText = "Ya, Hapus",
                onConfirm = {
                    todoViewModel.deleteTodo(authToken!!, todoId)
                    isConfirmDelete = false
                },
                cancelText = "Batal",
                destructiveAction = true
            )
        }
    }
}

@Composable
fun TodoDetailModernUI(
    todo: ResponseTodoData,
    onChangeCover: (context: Context, file: Uri) -> Unit,
) {
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) dataFile = uri
    }

    val gradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Cover Section
        Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
            AsyncImage(
                model = dataFile ?: ToolsHelper.getTodoImage(todo.id, todo.updatedAt),
                contentDescription = "Cover Todo",
                placeholder = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(gradient))
            
            IconButton(
                onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(Icons.Default.CameraAlt, null, tint = Color.White)
            }

            if (dataFile != null) {
                Button(
                    onClick = { onChangeCover(context, dataFile!!); dataFile = null },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Foto", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondary)
                }
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {
            // Status & Urgency Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                val urgencyColor = when(todo.urgency?.lowercase()) {
                    "high" -> Color(0xFFEF5350)
                    "medium" -> Color(0xFFFFA726)
                    else -> Color(0xFF66BB6A)
                }
                val urgencyLabel = when(todo.urgency?.lowercase()) {
                    "high" -> "Prioritas Tinggi"
                    "medium" -> "Prioritas Sedang"
                    else -> "Prioritas Rendah"
                }
                
                Surface(color = urgencyColor.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(urgencyColor, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(urgencyLabel, color = urgencyColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Surface(color = if(todo.isDone) MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if(todo.isDone) "Selesai" else "Dalam Proses", 
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = if(todo.isDone) MaterialTheme.colorScheme.secondary else Color.Gray,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            Text(todo.title ?: "Tanpa Judul", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Deskripsi / Rincian", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(12.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Text(
                    todo.description ?: "Tidak ada rincian yang diberikan.", 
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 26.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}
