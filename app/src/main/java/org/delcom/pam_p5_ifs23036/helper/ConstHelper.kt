package org.delcom.pam_p5_ifs23036.helper

object ConstHelper {
    const val BASE_URL = "http://10.0.2.2:8080/"

    sealed class RouteNames(val path: String) {
        object Home : RouteNames("home")
        object Profile : RouteNames("profile")
        
        // Recipe Routes
        object Recipes : RouteNames("recipes")
        object RecipesAdd : RouteNames("recipes/add")
        object RecipesDetail : RouteNames("recipes/{recipeId}")
        object RecipesEdit : RouteNames("recipes/{recipeId}/edit")
        
        // Auth Routes
        object AuthLogin : RouteNames("auth/login")
        object AuthRegister : RouteNames("auth/register")

        // Temporary placeholders to prevent compilation errors in legacy files
        object Todos : RouteNames("todos")
        object TodosAdd : RouteNames("todos/add")
        object TodosDetail : RouteNames("todos/{todoId}")
        object TodosEdit : RouteNames("todos/{todoId}/edit")
    }
}
