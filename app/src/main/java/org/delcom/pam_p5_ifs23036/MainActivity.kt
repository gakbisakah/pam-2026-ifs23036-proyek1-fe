package org.delcom.pam_p5_ifs23036

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_p5_ifs23036.ui.UIApp
import org.delcom.pam_p5_ifs23036.ui.theme.DelcomTheme
import org.delcom.pam_p5_ifs23036.ui.viewmodels.AuthViewModel
import org.delcom.pam_p5_ifs23036.ui.viewmodels.RecipeViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val recipeViewModel: RecipeViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by authViewModel.isDarkMode.collectAsState()
            
            DelcomTheme(darkTheme = isDarkMode ?: false) {
                UIApp(
                    recipeViewModel = recipeViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }
}
