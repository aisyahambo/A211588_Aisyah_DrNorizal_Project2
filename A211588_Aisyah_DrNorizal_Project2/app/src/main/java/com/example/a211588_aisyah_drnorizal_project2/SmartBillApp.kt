package com.example.a211588_aisyah_drnorizal_project2

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * ROUTES (Part 2) - 5 screens.
 * The enum name ("Home", "MeterReading", ...) is the route string in the NavHost.
 */
enum class SmartBillScreen(val title: String, val emoji: String) {
    Home(title = "SmartBill", emoji = "⌂"),
    MeterReading(title = "Submit Meter Reading", emoji = "➕"),
    Calculation(title = "Bill Calculation", emoji = "🧮"),
    History(title = "Bill History", emoji = "📋"),
    BillDetails(title = "Bill Details", emoji = "🧾"),
    EnergyWeather(title = "Energy Weather", emoji = "🌤️"),      // Project 2: Web API + GPS screen
    Community(title = "Community Board", emoji = "🌍")           // Project 2: Firebase screen
}

// Only these 4 screens appear as tabs in the bottom bar
val bottomTabs = listOf(
    SmartBillScreen.Home,
    SmartBillScreen.MeterReading,
    SmartBillScreen.Community,
    SmartBillScreen.History
)

/** Top bar: current screen title + back arrow when we can go back. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartBillAppBar(
    currentScreen: SmartBillScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = currentScreen.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Text(text = "←", fontSize = 24.sp)
                }
            }
        }
    )
}

/** Bottom bar with 3 tabs. */
@Composable
fun SmartBillBottomBar(
    currentScreen: SmartBillScreen,
    onTabSelected: (SmartBillScreen) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        bottomTabs.forEach { screen ->
            NavigationBarItem(
                selected = currentScreen == screen,
                onClick = { onTabSelected(screen) },
                icon = { Text(text = screen.emoji, fontSize = 20.sp) },
                label = {
                    Text(
                        text = when (screen) {
                            SmartBillScreen.Home -> "Home"
                            SmartBillScreen.MeterReading -> "Add Reading"
                            SmartBillScreen.Community -> "Community"
                            else -> "History"
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            )
        }
    }
}

/** The whole app: owns the NavController and the ONE shared ViewModel. */
@Composable
fun SmartBillApp(
    viewModel: SmartBillViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    // Which screen is showing now? (read from the back stack)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = SmartBillScreen.valueOf(
        backStackEntry?.destination?.route ?: SmartBillScreen.Home.name
    )

    // Observe the ViewModel. When uiState changes, the screens recompose.
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            SmartBillAppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() }
            )
        },
        bottomBar = {
            SmartBillBottomBar(
                currentScreen = currentScreen,
                onTabSelected = { screen ->
                    navController.navigate(screen.name) {
                        popUpTo(SmartBillScreen.Home.name)  // keep Home at the bottom
                        launchSingleTop = true              // no duplicate screens
                    }
                }
            )
        }
    ) { innerPadding ->

        // NAVHOST: maps each route to its screen
        NavHost(
            navController = navController,
            startDestination = SmartBillScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ---------- Screen 1: Home (dashboard) ----------
            composable(route = SmartBillScreen.Home.name) {
                HomeScreen(
                    uiState = uiState,
                    onSubmitReadingClicked = {
                        navController.navigate(SmartBillScreen.MeterReading.name)
                    },
                    onViewBillClicked = { id ->
                        viewModel.selectBill(id)
                        navController.navigate(SmartBillScreen.BillDetails.name)
                    },
                    onHistoryClicked = {
                        navController.navigate(SmartBillScreen.History.name)
                    },
                    onWeatherClicked = {
                        navController.navigate(SmartBillScreen.EnergyWeather.name)
                    }
                )
            }

            // ---------- Screen 2: Meter Reading (form input) ----------
            composable(route = SmartBillScreen.MeterReading.name) {
                MeterReadingScreen(
                    onCalculateClicked = { period, kwh ->
                        val valid = viewModel.calculateDraft(period, kwh)
                        if (valid) {
                            navController.navigate(SmartBillScreen.Calculation.name)
                        }
                        valid
                    },
                    onCancelClicked = { navController.navigateUp() }
                )
            }

            // ---------- Screen 3: Calculation (processing) ----------
            composable(route = SmartBillScreen.Calculation.name) {
                CalculationScreen(
                    draftBill = uiState.draftBill,
                    // last saved bill (not the draft itself) for the comparison card
                    previousBill = uiState.bills.firstOrNull { it.id != uiState.draftBill?.id },
                    onSaveClicked = {
                        viewModel.saveDraft()   // ADD the bill to the shared list
                        navController.navigate(SmartBillScreen.BillDetails.name) {
                            popUpTo(SmartBillScreen.Home.name)  // back from Details -> Home
                        }
                    },
                    onEditClicked = { navController.navigateUp() }
                )
            }

            // ---------- Screen 4: Bill History (summary list) ----------
            composable(route = SmartBillScreen.History.name) {
                HistoryScreen(
                    uiState = uiState,
                    onBillClicked = { id ->
                        viewModel.selectBill(id)
                        navController.navigate(SmartBillScreen.BillDetails.name)
                    }
                )
            }

            // ---------- Screen 5: Bill Details (item detail) ----------
            composable(route = SmartBillScreen.BillDetails.name) {
                BillDetailsScreen(
                    bill = uiState.selectedBill,
                    customerName = uiState.customerName,
                    accountNo = uiState.accountNo,
                    onPayClicked = { id -> viewModel.markAsPaid(id) },
                    onBackHomeClicked = {
                        navController.popBackStack(SmartBillScreen.Home.name, inclusive = false)
                    },
                    onDeleteClicked = { id ->
                        viewModel.deleteBill(id)    // DELETE from Room
                        navController.navigateUp()  // go back to the previous screen
                    },
                    onShareClicked = { id ->
                        viewModel.shareBill(id)     // ADD to Firestore (cloud)
                    }
                )
            }

            // ---------- Screen 7: Community Board (Firebase Firestore) ----------
            composable(route = SmartBillScreen.Community.name) {
                CommunityScreen(
                    communityUiState = viewModel.communityUiState,
                    currentName = uiState.customerName,
                    onNameSaved = { name -> viewModel.updateCustomerName(name) }
                )
            }

            // ---------- Screen 6: Energy Weather (Web API + GPS sensor) ----------
            composable(route = SmartBillScreen.EnergyWeather.name) {
                EnergyWeatherScreen(
                    weatherUiState = viewModel.weatherUiState,
                    onRefreshClicked = { viewModel.refreshWeather() },
                    onUseLocationClicked = { viewModel.useMyLocation() },
                    onPermissionDenied = { viewModel.onLocationPermissionDenied() }
                )
            }
        }
    }
}
