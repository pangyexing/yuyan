package com.yuyan.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yuyan.feature.chat.ChatScreen
import com.yuyan.feature.knowledge.KnowledgeScreen
import com.yuyan.feature.library.LibraryScreen
import com.yuyan.feature.reading.ReadingScreen
import com.yuyan.feature.summary.SummaryScreen
import kotlinx.serialization.Serializable

// Navigation routes
@Serializable object LibraryRoute
@Serializable object ReadingRoute
@Serializable object KnowledgeRoute
@Serializable data class ReadingBookRoute(val bookId: Long)
@Serializable data class ChatRoute(val sessionId: Long)
@Serializable data class SummaryRoute(val date: String = "")

data class TopLevelDestination(
    val route: Any,
    val icon: ImageVector,
    val label: String,
)

val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(LibraryRoute, Icons.Default.LibraryBooks, "书架"),
    TopLevelDestination(ReadingRoute, Icons.Default.AutoStories, "阅读"),
    TopLevelDestination(KnowledgeRoute, Icons.Default.School, "知识"),
)

@Composable
fun YuyanApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Hide bottom bar on detail screens
    val showBottomBar = currentDestination?.let { dest ->
        TOP_LEVEL_DESTINATIONS.any { dest.hasRoute(it.route::class) }
    } ?: true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TOP_LEVEL_DESTINATIONS.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(destination.route::class)
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LibraryRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<LibraryRoute> {
                LibraryScreen(
                    onNavigateToReading = { bookId ->
                        navController.navigate(ReadingBookRoute(bookId))
                    }
                )
            }
            composable<ReadingRoute> {
                ReadingScreen()
            }
            composable<ReadingBookRoute> { backStackEntry ->
                val bookId = backStackEntry.arguments?.getLong("bookId") ?: 0L
                ReadingScreen(
                    bookId = bookId,
                    onNavigateToChat = { sessionId ->
                        navController.navigate(ChatRoute(sessionId))
                    }
                )
            }
            composable<KnowledgeRoute> {
                KnowledgeScreen(
                    onNavigateToSummary = { date ->
                        navController.navigate(SummaryRoute(date))
                    }
                )
            }
            composable<ChatRoute> {
                ChatScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable<SummaryRoute> {
                SummaryScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
