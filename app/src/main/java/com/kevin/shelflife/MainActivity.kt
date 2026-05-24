package com.kevin.shelflife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kevin.shelflife.notifications.ExpiryCheckWorker
import com.kevin.shelflife.ui.screens.AddItemScreen
import com.kevin.shelflife.ui.screens.HomeScreen
import com.kevin.shelflife.ui.screens.PantryScreen
import com.kevin.shelflife.ui.screens.RecipeDetailScreen
import com.kevin.shelflife.ui.screens.RecipesScreen
import com.kevin.shelflife.ui.screens.ScannerScreen
import com.kevin.shelflife.ui.screens.ShoppingListScreen
import com.kevin.shelflife.ui.screens.StatsScreen
import com.kevin.shelflife.ui.theme.ShelfLifeTheme
import com.kevin.shelflife.ui.viewmodel.PantryViewModel
import com.kevin.shelflife.ui.viewmodel.RecipeViewModel
import com.kevin.shelflife.ui.viewmodel.StatsViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Pantry : Screen("pantry", "Pantry", Icons.Default.Restaurant)
    object Recipes : Screen("recipes", "Recipes", Icons.Default.List)
    object Stats : Screen("stats", "Stats", Icons.Default.PieChart)
    object Shopping : Screen("shopping", "Shopping", Icons.Default.ShoppingCart)
    object Scanner : Screen("scanner", "Scan", Icons.Default.Add)
    object AddItem : Screen("addItem", "Add Item", Icons.Default.Add)
    object RecipeDetail : Screen("recipeDetail/{recipeId}", "Recipe", Icons.Default.List)
}

val bottomNavItems = listOf(Screen.Home, Screen.Pantry, Screen.Recipes, Screen.Stats, Screen.Shopping)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ExpiryCheckWorker.schedule(this)

        setContent {
            ShelfLifeTheme {
                ShelfLifeApp()
            }
        }
    }
}

@Composable
fun ShelfLifeApp() {
    val navController = rememberNavController()
    val pantryViewModel: PantryViewModel = viewModel()
    val recipeViewModel: RecipeViewModel = viewModel()
    val statsViewModel: StatsViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                BottomNavigationBar(navController, currentRoute)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    pantryViewModel = pantryViewModel,
                    recipeViewModel = recipeViewModel,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(Screen.Pantry.route) {
                PantryScreen(
                    viewModel = pantryViewModel,
                    onAddItem = { navController.navigate(Screen.AddItem.route) }
                )
            }
            composable(Screen.Recipes.route) {
                RecipesScreen(
                    viewModel = recipeViewModel,
                    pantryViewModel = pantryViewModel,
                    onRecipeClick = { recipe ->
                        recipeViewModel.selectRecipe(recipe)
                        navController.navigate("recipeDetail/${recipe.id}")
                    }
                )
            }
            composable(Screen.Stats.route) {
                StatsScreen(viewModel = statsViewModel)
            }
            composable(Screen.Shopping.route) {
                ShoppingListScreen(viewModel = pantryViewModel)
            }
            composable(Screen.Scanner.route) {
                ScannerScreen(
                    onClose = { navController.popBackStack() },
                    onItemScanned = { item ->
                        pantryViewModel.addItem(item)
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.AddItem.route) {
                AddItemScreen(
                    onSave = { item ->
                        pantryViewModel.addItem(item)
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
            composable("recipeDetail/{recipeId}") {
                RecipeDetailScreen(
                    viewModel = recipeViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar {
        bottomNavItems.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
