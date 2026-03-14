package org.delcom.pam_p5_ifs23036.ui.screens.todos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import org.delcom.pam_p5_ifs23036.network.data.ResponseTodoData
import org.delcom.pam_p5_ifs23036.ui.components.*
import org.delcom.pam_p5_ifs23036.ui.theme.BrandPrimary
import org.delcom.pam_p5_ifs23036.ui.theme.BrandSecondary
import org.delcom.pam_p5_ifs23036.ui.viewmodels.*

@Composable
fun TodosScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateTodo by todoViewModel.uiState.collectAsState()

    var authToken by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    var currentPage by remember { mutableStateOf(1) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedUrgency by remember { mutableStateOf<String?>(null) }
    val allLoadedTodos = remember { mutableStateListOf<ResponseTodoData>() }
    var isLastPage by remember { mutableStateOf(false) }

    LaunchedEffect(uiStateAuth.auth) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
            currentPage = 1
            allLoadedTodos.clear()
            isLastPage = false
            todoViewModel.getAllTodos(authToken!!, currentPage, 10, selectedStatus, selectedUrgency)
        }
    }

    LaunchedEffect(uiStateTodo.todos) {
        if (uiStateTodo.todos is TodosUIState.Success) {
            val newTodos = (uiStateTodo.todos as TodosUIState.Success).data
            if (currentPage == 1) allLoadedTodos.clear()
            newTodos.forEach { newTodo ->
                if (allLoadedTodos.none { it.id == newTodo.id }) allLoadedTodos.add(newTodo)
            }
            if (newTodos.isEmpty() || newTodos.size < 10) isLastPage = true
        }
    }

    val listState = rememberLazyListState()
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull() ?: return@derivedStateOf false
            lastVisibleItem.index >= allLoadedTodos.size - 2 && !isLastPage && uiStateTodo.todos !is TodosUIState.Loading
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && authToken != null && !isLastPage) {
            currentPage++
            todoViewModel.getAllTodos(authToken!!, currentPage, 10, selectedStatus, selectedUrgency)
        }
    }

    fun resetAndFetch() {
        currentPage = 1
        allLoadedTodos.clear()
        isLastPage = false
        authToken?.let { todoViewModel.getAllTodos(it, currentPage, 10, selectedStatus, selectedUrgency) }
    }

    val menuItems = listOf(
        TopAppBarMenuItem("Profil", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, null, onClick = { authViewModel.logout(authToken ?: "") }, isDestructive = true)
    )

    val elegantGradient = Brush.horizontalGradient(colors = listOf(BrandPrimary, BrandSecondary))

    Scaffold(
        topBar = { TopAppBarComponent(navController, "Tugas Persiapan", false, customMenuItems = menuItems, authViewModel = authViewModel) },
        bottomBar = { BottomNavComponent(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.TodosAdd.path) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = RoundedCornerShape(16.dp)
            ) { Icon(Icons.Default.Add, "Tambah Tugas") }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            // Gradient Header with Search
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(24.dp)).background(elegantGradient).padding(24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Assignment, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Daftar Belanja & Persiapan", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it; resetAndFetch() },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cari tugas...") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray
                        )
                    )
                }
            }

            // Filter Section
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.FilterList, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                LazyRow(
                    contentPadding = PaddingValues(end = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { selectedStatus = null; resetAndFetch() },
                            label = { Text("Semua") },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedStatus == "done",
                            onClick = { selectedStatus = "done"; resetAndFetch() },
                            label = { Text("Selesai") },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedStatus == "pending",
                            onClick = { selectedStatus = "pending"; resetAndFetch() },
                            label = { Text("Pending") },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (allLoadedTodos.isEmpty() && uiStateTodo.todos !is TodosUIState.Loading) {
                    EmptyUI("Wah, belum ada tugas persiapan!")
                } else {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(allLoadedTodos, key = { it.id }) { todo ->
                            TodoItemModernUI(todo) { 
                                navController.navigate(ConstHelper.RouteNames.TodosDetail.path.replace("{todoId}", todo.id))
                            }
                        }
                        if (uiStateTodo.todos is TodosUIState.Loading) {
                            item { Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TodoItemModernUI(todo: ResponseTodoData, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onOpen() },
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ToolsHelper.getTodoImage(todo.id, todo.updatedAt),
                contentDescription = null,
                placeholder = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    todo.title ?: "Tugas Persiapan", 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    todo.description ?: "Tidak ada rincian tambahan.",
                    style = MaterialTheme.typography.bodySmall, 
                    maxLines = 1, 
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val urgencyColor = when(todo.urgency?.lowercase()) {
                        "high" -> Color(0xFFEF5350)
                        "medium" -> Color(0xFFFFA726)
                        else -> Color(0xFF66BB6A)
                    }
                    val urgencyLabel = when(todo.urgency?.lowercase()) {
                        "high" -> "Penting"
                        "medium" -> "Menengah"
                        else -> "Rendah"
                    }
                    Box(modifier = Modifier.size(8.dp).background(urgencyColor, CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(urgencyLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = urgencyColor)
                }
            }
            Checkbox(
                checked = todo.isDone, 
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary)
            )
        }
    }
}
