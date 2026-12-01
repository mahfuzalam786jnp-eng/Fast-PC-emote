package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.EmoteRepository
import com.example.model.AppLinksConfig
import com.example.model.Emote
import com.example.model.UiState
import com.example.ui.FastEmoteViewModel
import com.example.ui.components.TacticalErrorScreen
import com.example.ui.components.TacticalLoadingScreen
import com.example.ui.components.UnconfiguredLinkDialog
import com.example.ui.components.launchExternalCommunityLink
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.EmoteSelectionScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FullscreenEmotePreviewDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.FastEmoteTheme
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TextMuted
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object FastEmoteRoutes {
    const val HOME = "home"
    const val EMOTES = "emotes"
    const val FAVORITES = "favorites"
    const val CATEGORIES = "categories"
    const val PROFILE = "profile"
    const val ADMIN = "admin"
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = FastEmoteRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BottomNavTab(
        route = FastEmoteRoutes.EMOTES,
        labelRes = R.string.nav_emotes,
        selectedIcon = Icons.Filled.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports,
        testTag = "nav_emotes"
    ),
    BottomNavTab(
        route = FastEmoteRoutes.FAVORITES,
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    ),
    BottomNavTab(
        route = FastEmoteRoutes.CATEGORIES,
        labelRes = R.string.nav_categories,
        selectedIcon = Icons.Filled.Category,
        unselectedIcon = Icons.Outlined.Category,
        testTag = "nav_categories"
    ),
    BottomNavTab(
        route = FastEmoteRoutes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FastEmoteTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            FastEmoteAuthenticatedApp(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                isEmailVerified = user.isEmailVerified,
                userDisplayName = user.displayName.orEmpty(),
                userPhotoUrl = user.photoUrl?.toString().orEmpty()
            )
        }
    }
}

@Composable
fun FastEmoteAuthenticatedApp(
    currentUserId: String,
    userEmail: String,
    isEmailVerified: Boolean,
    userDisplayName: String,
    userPhotoUrl: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: FastEmoteViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FastEmoteViewModel(
                    repository = EmoteRepository(db),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    isEmailVerified = isEmailVerified,
                    userDisplayName = userDisplayName,
                    userPhotoUrl = userPhotoUrl
                )
            }
        }
    )

    val feedState by viewModel.feedState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isAdminBusy by viewModel.isAdminActionBusy.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedEmoteId by viewModel.selectedEmoteId.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val isLooping by viewModel.isLooping.collectAsStateWithLifecycle()
    val playbackSpeed by viewModel.playbackSpeed.collectAsStateWithLifecycle()
    val isFullscreenOpen by viewModel.isFullscreenOpen.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: FastEmoteRoutes.HOME

    var unconfiguredLinkModal by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.statusMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openEmoteInStage(emote: Emote) {
        viewModel.selectEmote(emote)
        navigateToTab(FastEmoteRoutes.EMOTES)
    }

    fun handleCommunityLink(label: String, url: String, placeholder: String) {
        launchExternalCommunityLink(
            context = context,
            rawUrl = url,
            onNotConfigured = { unconfiguredLinkModal = label to placeholder },
            onLaunchError = { err -> scope.launch { snackbarHostState.showSnackbar(err) } }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val showNavRail = maxWidth >= 600.dp && currentRoute != FastEmoteRoutes.ADMIN
        val showBottomBar = maxWidth < 600.dp && currentRoute != FastEmoteRoutes.ADMIN

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = CharcoalSurface,
                        contentColor = NeonGreen,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        bottomNavTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = NeonGreen,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavRail) {
                    NavigationRail(
                        containerColor = CharcoalSurface,
                        contentColor = NeonGreen,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        bottomNavTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = NeonGreen,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (val state = feedState) {
                        is UiState.Loading -> TacticalLoadingScreen()
                        is UiState.Error -> TacticalErrorScreen(
                            message = state.message,
                            onRetry = viewModel::retrySync
                        )
                        is UiState.Success -> {
                            val payload = state.data
                            NavHost(
                                navController = navController,
                                startDestination = FastEmoteRoutes.HOME,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 1100.dp)
                            ) {
                                composable(FastEmoteRoutes.HOME) {
                                    HomeScreen(
                                        payload = payload,
                                        selectedCategory = selectedCategory,
                                        searchQuery = searchQuery,
                                        isAdmin = isAdmin,
                                        matchesCategory = viewModel::matchesCategory,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onOpenEmoteInStage = ::openEmoteInStage,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onOpenYouTube = {
                                            handleCommunityLink(
                                                label = "YouTube Channel",
                                                url = payload.appLinks.youtubeUrl,
                                                placeholder = AppLinksConfig.DEFAULT_YOUTUBE_PLACEHOLDER
                                            )
                                        },
                                        onOpenTelegram = {
                                            handleCommunityLink(
                                                label = "Telegram Support",
                                                url = payload.appLinks.telegramUrl,
                                                placeholder = AppLinksConfig.DEFAULT_TELEGRAM_PLACEHOLDER
                                            )
                                        },
                                        onOpenAdminPanel = { navController.navigate(FastEmoteRoutes.ADMIN) },
                                        onSeeAllEmotes = { navigateToTab(FastEmoteRoutes.EMOTES) }
                                    )
                                }

                                composable(FastEmoteRoutes.EMOTES) {
                                    EmoteSelectionScreen(
                                        payload = payload,
                                        selectedEmoteId = selectedEmoteId,
                                        selectedCategory = selectedCategory,
                                        searchQuery = searchQuery,
                                        isPlaying = isPlaying,
                                        isLooping = isLooping,
                                        playbackSpeed = playbackSpeed,
                                        matchesCategory = viewModel::matchesCategory,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onSelectEmote = { viewModel.selectEmote(it, recordView = true) },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onToggleLoop = viewModel::toggleLoop,
                                        onCycleSpeed = viewModel::cyclePlaybackSpeed,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onOpenFullscreen = viewModel::openFullscreen
                                    )
                                }

                                composable(FastEmoteRoutes.FAVORITES) {
                                    FavoritesScreen(
                                        payload = payload,
                                        onOpenEmoteInStage = ::openEmoteInStage,
                                        onRemoveFavorite = { emote ->
                                            viewModel.toggleFavorite(emote, currentlyFavorite = true)
                                        },
                                        onExploreEmotes = { navigateToTab(FastEmoteRoutes.EMOTES) }
                                    )
                                }

                                composable(FastEmoteRoutes.CATEGORIES) {
                                    CategoriesScreen(
                                        payload = payload,
                                        selectedCategory = selectedCategory,
                                        matchesCategory = viewModel::matchesCategory,
                                        onSelectCategoryAndOpenEmotes = { cat ->
                                            viewModel.selectCategory(cat)
                                            navigateToTab(FastEmoteRoutes.EMOTES)
                                        }
                                    )
                                }

                                composable(FastEmoteRoutes.PROFILE) {
                                    ProfileScreen(
                                        payload = payload,
                                        userDisplayName = userDisplayName,
                                        userEmail = userEmail,
                                        userPhotoUrl = userPhotoUrl,
                                        isAdmin = isAdmin,
                                        onOpenEmoteInStage = ::openEmoteInStage,
                                        onOpenFavoritesTab = { navigateToTab(FastEmoteRoutes.FAVORITES) },
                                        onOpenTelegram = {
                                            handleCommunityLink(
                                                label = "Telegram Support",
                                                url = payload.appLinks.telegramUrl,
                                                placeholder = AppLinksConfig.DEFAULT_TELEGRAM_PLACEHOLDER
                                            )
                                        },
                                        onOpenYouTube = {
                                            handleCommunityLink(
                                                label = "YouTube Channel",
                                                url = payload.appLinks.youtubeUrl,
                                                placeholder = AppLinksConfig.DEFAULT_YOUTUBE_PLACEHOLDER
                                            )
                                        },
                                        onOpenAdminPanel = { navController.navigate(FastEmoteRoutes.ADMIN) },
                                        onSignOut = {
                                            signOut(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        }
                                    )
                                }

                                composable(FastEmoteRoutes.ADMIN) {
                                    AdminPanelScreen(
                                        isAdmin = isAdmin,
                                        isBusy = isAdminBusy,
                                        payload = payload,
                                        onBack = { navController.popBackStack() },
                                        onSaveEmote = viewModel::saveEmoteAdmin,
                                        onDeleteEmote = viewModel::deleteEmoteAdmin,
                                        onSyncStarterPack = viewModel::syncStarterPackAdmin,
                                        onAddCategory = viewModel::addCategoryAdmin,
                                        onDeleteCategory = viewModel::deleteCategoryAdmin,
                                        onUpdateLinks = viewModel::updateAppLinksAdmin
                                    )
                                }
                            }

                            if (isFullscreenOpen) {
                                val activeEmote = payload.emotes.firstOrNull { it.id == selectedEmoteId }
                                    ?: payload.emotes.firstOrNull()
                                if (activeEmote != null) {
                                    FullscreenEmotePreviewDialog(
                                        emote = activeEmote,
                                        isPlaying = isPlaying,
                                        isLooping = isLooping,
                                        playbackSpeed = playbackSpeed,
                                        isFavorite = activeEmote.id in payload.favoriteIds,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onToggleLoop = viewModel::toggleLoop,
                                        onCycleSpeed = viewModel::cyclePlaybackSpeed,
                                        onToggleFavorite = {
                                            viewModel.toggleFavorite(
                                                activeEmote,
                                                activeEmote.id in payload.favoriteIds
                                            )
                                        },
                                        onDismiss = viewModel::closeFullscreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val linkDialog = unconfiguredLinkModal
    if (linkDialog != null) {
        UnconfiguredLinkDialog(
            channelLabel = linkDialog.first,
            placeholderText = linkDialog.second,
            isAdmin = isAdmin,
            onDismiss = { unconfiguredLinkModal = null },
            onOpenAdminPanel = { navController.navigate(FastEmoteRoutes.ADMIN) }
        )
    }
}
