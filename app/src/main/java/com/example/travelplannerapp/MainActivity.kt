package com.example.travelplannerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.travelplannerapp.ui.theme.FitnessColors
import com.example.travelplannerapp.ui.theme.TravelPlannerAppTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.Locale

enum class TripStatus {
    PLANNED,
    IN_PROGRESS,
    COMPLETED
}

data class Destination(
    val country: String,
    val city: String
)

data class Expense(
    val title: String,
    val amount: Double
)

data class Trip(
    val id: Int,
    val name: String,
    val destination: Destination,
    val budget: Double,
    val status: TripStatus,
    val expenses: List<Expense>,
    val notes: String? = null,
    val startDate: String = "",
    val endDate: String = "",
    val currency: String = "EUR",
    val source: String = "USER"
)

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

fun TripStatus.label(): String {
    return when (this) {
        TripStatus.PLANNED -> "Заплановано"
        TripStatus.IN_PROGRESS -> "У процесі"
        TripStatus.COMPLETED -> "Завершено"
    }
}

fun String.currencySymbol(): String {
    return when (uppercase()) {
        "EUR" -> "€"
        "USD" -> "$"
        "UAH" -> "₴"
        "GBP" -> "£"
        "PLN" -> "zł"
        "CZK" -> "Kč"
        else -> this
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TravelPlannerAppTheme {
                TravelApp()
            }
        }
    }
}

@Composable
fun TravelApp() {

    val navController = rememberNavController()

    val listViewModel: ListViewModel = koinViewModel()

    val state by listViewModel.uiState
        .collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {

        composable("list") {

            TravelScreen(
                listViewModel = listViewModel,
                onTripClick = { id ->
                    navController.navigate("details/$id")
                },
                onCreateClick = {
                    navController.navigate("create")
                },
                onTemplateClick = { id ->
                    navController.navigate("createFrom/$id")
                }
            )
        }

        composable("create") {

            CreateTripScreen(
                onBack = {
                    navController.popBackStack()
                },
                onCreateTrip = {
                        name,
                        country,
                        city,
                        startDate,
                        endDate,
                        currency,
                        budget ->

                    listViewModel.createTrip(
                        name = name,
                        country = country,
                        city = city,
                        startDate = startDate,
                        endDate = endDate,
                        currency = currency,
                        budget = budget,
                        onSuccess = {
                            navController.popBackStack()
                        }
                    )
                }
            )
        }

        composable(
            route = "createFrom/{templateId}",
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val templateId = entry.arguments
                ?.getInt("templateId") ?: -1

            val template = state.items.firstOrNull {
                it.id == templateId
            }

            if (template != null) {

                CreateTripScreen(
                    template = template,
                    onBack = {
                        navController.popBackStack()
                    },
                    onCreateTrip = {
                            name,
                            country,
                            city,
                            startDate,
                            endDate,
                            currency,
                            budget ->

                        listViewModel.createTrip(
                            name = name,
                            country = country,
                            city = city,
                            startDate = startDate,
                            endDate = endDate,
                            currency = currency,
                            budget = budget,
                            onSuccess = {
                                navController.popBackStack()
                            }
                        )
                    }
                )

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "details/{itemId}",
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val tripId = entry.arguments
                ?.getInt("itemId") ?: -1

            val trip = state.items.firstOrNull {
                it.id == tripId
            }

            if (trip != null) {

                if (trip.source == "USER") {

                    val routeViewModel: RouteViewModel =
                        koinViewModel(
                            key = "route_${trip.id}",
                            parameters = {
                                parametersOf(trip.id)
                            }
                        )

                    val expenseViewModel: ExpenseViewModel =
                        koinViewModel(
                            key = "summary_${trip.id}",
                            parameters = {
                                parametersOf(trip.id)
                            }
                        )

                    val financeState by expenseViewModel.uiState
                        .collectAsStateWithLifecycle()

                    TripRouteScreen(
                        trip = trip,
                        viewModel = routeViewModel,

                        onBack = {
                            navController.popBackStack()
                        },

                        onAddPoint = {
                            navController.navigate(
                                "addPoint/${trip.id}"
                            )
                        },

                        onEditPoint = { pointId ->
                            navController.navigate(
                                "editPoint/${trip.id}/$pointId"
                            )
                        },

                        onOpenFinance = {
                            navController.navigate(
                                "finance/${trip.id}"
                            )
                        },

                        onStartTrip = {
                            listViewModel.startTrip(trip.id)
                        },

                        onCompleteTrip = {
                            listViewModel.completeTrip(trip.id)
                        },

                        onReopenTrip = {
                            listViewModel.reopenTrip(trip.id)
                        },

                        onUseTemplate = {
                            navController.navigate(
                                "createFrom/${trip.id}"
                            )
                        },

                        actualTotal = if (financeState.isLoading) {
                            null
                        } else {
                            financeState.actualTotal
                        },

                        isUpdatingTrip = state.isSaving
                    )

                } else {

                    DetailScreen(
                        trip = trip,
                        onBack = {
                            navController.popBackStack()
                        },
                        onUseTemplate = {
                            navController.navigate(
                                "createFrom/${trip.id}"
                            )
                        }
                    )
                }

            } else if (state.isLoading) {

                AppLoadingScreen()

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "addPoint/{tripId}",
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val tripId = entry.arguments
                ?.getInt("tripId") ?: -1

            val trip = state.items.firstOrNull {
                it.id == tripId && it.source == "USER"
            }

            if (
                trip != null &&
                trip.status != TripStatus.COMPLETED
            ) {

                val routeViewModel: RouteViewModel =
                    koinViewModel(
                        key = "add_route_${trip.id}",
                        parameters = {
                            parametersOf(trip.id)
                        }
                    )

                val routeState by routeViewModel.uiState
                    .collectAsStateWithLifecycle()

                AddRoutePointScreen(
                    trip = trip,
                    isSaving = routeState.isSaving,

                    onBack = {
                        navController.popBackStack()
                    },

                    onSave = {
                            title,
                            country,
                            city,
                            date,
                            time,
                            pointType,
                            category,
                            estimatedCost,
                            notes ->

                        routeViewModel.addPoint(
                            title = title,
                            country = country,
                            city = city,
                            date = date,
                            time = time,
                            pointType = pointType,
                            category = category,
                            estimatedCost = estimatedCost,
                            notes = notes,
                            onSuccess = {
                                navController.popBackStack()
                            }
                        )
                    }
                )

                AppErrorDialog(
                    message = routeState.errorMessage,
                    onDismiss = routeViewModel::clearError
                )

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "editPoint/{tripId}/{pointId}",
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                },
                navArgument("pointId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val tripId = entry.arguments
                ?.getInt("tripId") ?: -1

            val pointId = entry.arguments
                ?.getInt("pointId") ?: -1

            val trip = state.items.firstOrNull {
                it.id == tripId && it.source == "USER"
            }

            if (
                trip != null &&
                trip.status != TripStatus.COMPLETED
            ) {

                val routeViewModel: RouteViewModel =
                    koinViewModel(
                        key = "edit_route_${trip.id}",
                        parameters = {
                            parametersOf(trip.id)
                        }
                    )

                val routeState by routeViewModel.uiState
                    .collectAsStateWithLifecycle()

                val point = routeState.points.firstOrNull {
                    it.id == pointId
                }

                if (routeState.isLoading) {

                    AppLoadingScreen()

                } else if (point != null) {

                    AddRoutePointScreen(
                        trip = trip,
                        isSaving = routeState.isSaving,
                        existingPoint = point,

                        onBack = {
                            navController.popBackStack()
                        },

                        onSave = {
                                title,
                                country,
                                city,
                                date,
                                time,
                                pointType,
                                category,
                                estimatedCost,
                                notes ->

                            routeViewModel.updatePoint(
                                point = point.copy(
                                    title = title,
                                    country = country,
                                    city = city,
                                    date = date,
                                    time = time,
                                    pointType = pointType,
                                    category = category,
                                    estimatedCost = estimatedCost,
                                    notes = notes
                                ),
                                onSuccess = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    )

                } else {

                    MissingTripScreen(
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                AppErrorDialog(
                    message = routeState.errorMessage,
                    onDismiss = routeViewModel::clearError
                )

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "finance/{tripId}",
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val tripId = entry.arguments
                ?.getInt("tripId") ?: -1

            val trip = state.items.firstOrNull {
                it.id == tripId && it.source == "USER"
            }

            if (trip != null) {

                val expenseViewModel: ExpenseViewModel =
                    koinViewModel(
                        key = "finance_${trip.id}",
                        parameters = {
                            parametersOf(trip.id)
                        }
                    )

                TripFinanceScreen(
                    trip = trip,
                    viewModel = expenseViewModel,

                    onBack = {
                        navController.popBackStack()
                    },

                    onAddExpense = {
                        navController.navigate(
                            "addExpense/${trip.id}"
                        )
                    },

                    onEditExpense = { expenseId ->
                        navController.navigate(
                            "editExpense/${trip.id}/$expenseId"
                        )
                    }
                )

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "addExpense/{tripId}",
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val tripId = entry.arguments
                ?.getInt("tripId") ?: -1

            val trip = state.items.firstOrNull {
                it.id == tripId && it.source == "USER"
            }

            if (trip != null) {

                val expenseViewModel: ExpenseViewModel =
                    koinViewModel(
                        key = "add_expense_${trip.id}",
                        parameters = {
                            parametersOf(trip.id)
                        }
                    )

                val expenseState by expenseViewModel.uiState
                    .collectAsStateWithLifecycle()

                if (expenseState.isLoading) {

                    AppLoadingScreen()

                } else {

                    ExpenseEditorScreen(
                        trip = trip,
                        routePoints = expenseState.routePoints,
                        isSaving = expenseState.isSaving,

                        onBack = {
                            navController.popBackStack()
                        },

                        onSave = {
                                title,
                                category,
                                amount,
                                date,
                                routePointId,
                                notes ->

                            expenseViewModel.addExpense(
                                title = title,
                                category = category,
                                amount = amount,
                                date = date,
                                routePointId = routePointId,
                                notes = notes,
                                onSuccess = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    )
                }

                AppErrorDialog(
                    message = expenseState.errorMessage,
                    onDismiss = expenseViewModel::clearError
                )

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = "editExpense/{tripId}/{expenseId}",
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                },
                navArgument("expenseId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val tripId = entry.arguments
                ?.getInt("tripId") ?: -1

            val expenseId = entry.arguments
                ?.getInt("expenseId") ?: -1

            val trip = state.items.firstOrNull {
                it.id == tripId && it.source == "USER"
            }

            if (trip != null) {

                val expenseViewModel: ExpenseViewModel =
                    koinViewModel(
                        key = "edit_expense_${trip.id}",
                        parameters = {
                            parametersOf(trip.id)
                        }
                    )

                val expenseState by expenseViewModel.uiState
                    .collectAsStateWithLifecycle()

                val expense = expenseState.expenses.firstOrNull {
                    it.id == expenseId
                }

                if (expenseState.isLoading) {

                    AppLoadingScreen()

                } else if (expense != null) {

                    ExpenseEditorScreen(
                        trip = trip,
                        routePoints = expenseState.routePoints,
                        expense = expense,
                        isSaving = expenseState.isSaving,

                        onBack = {
                            navController.popBackStack()
                        },

                        onSave = {
                                title,
                                category,
                                amount,
                                date,
                                routePointId,
                                notes ->

                            expenseViewModel.updateExpense(
                                expense = expense.copy(
                                    title = title,
                                    category = category,
                                    amount = amount,
                                    date = date,
                                    routePointId = routePointId,
                                    notes = notes
                                ),
                                onSuccess = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    )

                } else {

                    MissingTripScreen(
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                AppErrorDialog(
                    message = expenseState.errorMessage,
                    onDismiss = expenseViewModel::clearError
                )

            } else {

                MissingTripScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }

    AppErrorDialog(
        message = state.errorMessage,
        onDismiss = listViewModel::clearError
    )
}

@Composable
fun TravelScreen(
    listViewModel: ListViewModel,
    onTripClick: (Int) -> Unit,
    onCreateClick: () -> Unit,
    onTemplateClick: (Int) -> Unit
) {

    val state by listViewModel.uiState
        .collectAsStateWithLifecycle()

    var tripToDelete by remember {
        mutableStateOf<Trip?>(null)
    }

    var showSuggestions by remember {
        mutableStateOf(false)
    }

    val filteredTrips = state.items.filter { trip ->

        trip.name.contains(
            state.query,
            ignoreCase = true
        ) ||
                trip.destination.city.contains(
                    state.query,
                    ignoreCase = true
                ) ||
                trip.destination.country.contains(
                    state.query,
                    ignoreCase = true
                )
    }

    val userTrips = filteredTrips.filter {
        it.source == "USER"
    }

    val suggestedTrips = filteredTrips.filter {
        it.source == "SUGGESTED"
    }

    tripToDelete?.let { trip ->

        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) {
                    tripToDelete = null
                }
            },

            title = {
                Text("Видалити подорож?")
            },

            text = {
                Text(
                    "Подорож «${trip.name}», її маршрут " +
                            "та витрати будуть видалені. " +
                            "Цю дію неможливо скасувати."
                )
            },

            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        listViewModel.deleteTrip(trip.id) {
                            tripToDelete = null
                        }
                    }
                ) {
                    Text(
                        "Видалити",
                        color = FitnessColors.Pink
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        tripToDelete = null
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    Scaffold(
        containerColor = FitnessColors.Background
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 24.dp,
                bottom = 40.dp
            ),

            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            item {

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "TRAVEL PLANNER",
                        color = FitnessColors.Green,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "Мої подорожі",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Плануй маршрут. Контролюй бюджет.",
                        color = FitnessColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            item {

                Button(
                    onClick = onCreateClick,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),

                    shape = RoundedCornerShape(18.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitnessColors.Green,
                        contentColor = Color.Black
                    )
                ) {

                    Text(
                        text = "+ Нова подорож",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {

                OutlinedTextField(
                    value = state.query,

                    onValueChange = {
                        listViewModel.updateSearch(it)
                    },

                    placeholder = {
                        Text("Пошук подорожі")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    shape = RoundedCornerShape(16.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = FitnessColors.Green,
                        unfocusedBorderColor = FitnessColors.SurfaceElevated,
                        cursorColor = FitnessColors.Green
                    )
                )
            }

            item {

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = "ТВОЇ ПЛАНИ",
                        color = FitnessColors.Green,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "Подорожі",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Знайдено: ${userTrips.size}",
                        color = FitnessColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            if (state.isLoading) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = FitnessColors.Green
                        )
                    }
                }

            } else if (userTrips.isEmpty()) {

                item {

                    EmptyUserTripsCard(
                        onCreateClick = onCreateClick
                    )
                }

            } else {

                items(
                    items = userTrips,
                    key = { "user_${it.id}" }
                ) { trip ->

                    UserTripCard(
                        trip = trip,
                        onClick = {
                            onTripClick(trip.id)
                        },
                        onDelete = {
                            tripToDelete = trip
                        },
                        onUseTemplate = {
                            onTemplateClick(trip.id)
                        }
                    )
                }
            }

            if (suggestedTrips.isNotEmpty()) {

                item {

                    OutlinedButton(
                        onClick = {
                            showSuggestions = !showSuggestions
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            text = if (showSuggestions) {
                                "Приховати готові шаблони ↑"
                            } else {
                                "Готові шаблони подорожей ↓"
                            },
                            color = FitnessColors.Cyan
                        )
                    }
                }

                if (showSuggestions) {

                    items(
                        items = suggestedTrips,
                        key = { "suggested_${it.id}" }
                    ) { trip ->

                        SuggestedTemplateCard(
                            trip = trip,
                            onClick = {
                                onTripClick(trip.id)
                            },
                            onUseTemplate = {
                                onTemplateClick(trip.id)
                            }
                        )
                    }
                }
            }

            item {

                DashboardExtras(
                    trips = state.items
                )
            }

            item {

                TravelAchievements(
                    trips = state.userTrips
                )
            }
        }
    }
}

@Composable
private fun UserTripCard(
    trip: Trip,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onUseTemplate: () -> Unit
) {

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val statusColor = when (trip.status) {
        TripStatus.PLANNED -> FitnessColors.Cyan
        TripStatus.IN_PROGRESS -> FitnessColors.Orange
        TripStatus.COMPLETED -> FitnessColors.Green
    }

    val expenseViewModel: ExpenseViewModel =
        koinViewModel(
            key = "card_finance_${trip.id}",
            parameters = {
                parametersOf(trip.id)
            }
        )

    val financeState by expenseViewModel.uiState
        .collectAsStateWithLifecycle()

    val actual = financeState.actualTotal

    val progress = if (trip.budget > 0.0) {
        (actual / trip.budget)
            .toFloat()
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = trip.status.label().uppercase(),
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Box {

                    TextButton(
                        onClick = {
                            menuExpanded = true
                        }
                    ) {

                        Text(
                            text = "⋮",
                            color = Color.White,
                            fontSize = 23.sp
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Використати як шаблон")
                            },
                            onClick = {
                                menuExpanded = false
                                onUseTemplate()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Видалити",
                                    color = FitnessColors.Pink
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Text(
                text = trip.name,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${trip.destination.city}, " +
                        trip.destination.country,
                color = FitnessColors.TextSecondary,
                fontSize = 13.sp
            )

            if (
                trip.startDate.isNotBlank() &&
                trip.endDate.isNotBlank()
            ) {

                Text(
                    text = "${trip.startDate} — ${trip.endDate}",
                    color = FitnessColors.Cyan,
                    fontSize = 12.sp
                )
            }

            HorizontalDivider(
                color = FitnessColors.SurfaceElevated
            )

            Text(
                text = "ЗАГАЛЬНИЙ БЮДЖЕТ",
                color = FitnessColors.TextSecondary,
                fontSize = 11.sp
            )

            Text(
                text = appMoney(
                    trip.budget,
                    trip.currency
                ),
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            if (!financeState.isLoading &&
                financeState.errorMessage == null
            ) {

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp),
                    color = if (actual > trip.budget) {
                        FitnessColors.Pink
                    } else {
                        FitnessColors.Green
                    },
                    trackColor = FitnessColors.SurfaceElevated
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Витрачено: " +
                                appMoney(actual, trip.currency),
                        color = FitnessColors.TextSecondary,
                        fontSize = 12.sp
                    )

                    Text(
                        text = if (trip.budget > 0.0) {
                            "${(actual / trip.budget * 100).toInt()}%"
                        } else {
                            "0%"
                        },
                        color = if (actual > trip.budget) {
                            FitnessColors.Pink
                        } else {
                            FitnessColors.Green
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Text(
                text = if (trip.status == TripStatus.COMPLETED) {
                    "Переглянути підсумки →"
                } else {
                    "Відкрити маршрут →"
                },
                color = FitnessColors.Cyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SuggestedTemplateCard(
    trip: Trip,
    onClick: () -> Unit,
    onUseTemplate: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = trip.destination.country.uppercase(),
                color = FitnessColors.TextSecondary,
                fontSize = 11.sp
            )

            Text(
                text = trip.destination.city,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Орієнтовний бюджет: " +
                        appMoney(trip.budget, trip.currency),
                color = FitnessColors.Green,
                fontSize = 13.sp
            )

            TextButton(
                onClick = onUseTemplate
            ) {

                Text(
                    text = "Використати як шаблон →",
                    color = FitnessColors.Cyan
                )
            }
        }
    }
}

@Composable
private fun EmptyUserTripsCard(
    onCreateClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "◎",
                color = FitnessColors.Green,
                fontSize = 42.sp
            )

            Text(
                text = "Подорожей поки немає",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Створи першу подорож та сплануй маршрут.",
                color = FitnessColors.TextSecondary,
                fontSize = 13.sp
            )

            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FitnessColors.Green,
                    contentColor = Color.Black
                )
            ) {

                Text("+ Створити подорож")
            }
        }
    }
}

@Composable
fun DetailScreen(
    trip: Trip,
    onBack: () -> Unit,
    onUseTemplate: (() -> Unit)? = null
) {

    Scaffold(
        containerColor = FitnessColors.Background,

        topBar = {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(onClick = onBack) {

                    Text(
                        text = "← Назад",
                        color = FitnessColors.Cyan
                    )
                }
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(24.dp),

            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            item {

                Text(
                    text = trip.destination.country.uppercase(),
                    color = FitnessColors.Pink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {

                Text(
                    text = trip.destination.city,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = FitnessColors.Surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "ОРІЄНТОВНИЙ БЮДЖЕТ",
                            color = FitnessColors.TextSecondary,
                            fontSize = 12.sp
                        )

                        Text(
                            text = appMoney(
                                trip.budget,
                                trip.currency
                            ),
                            color = FitnessColors.Green,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = trip.notes
                                ?: "Готовий шаблон для планування подорожі.",
                            color = FitnessColors.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            onUseTemplate?.let { callback ->

                item {

                    Button(
                        onClick = callback,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),

                        shape = RoundedCornerShape(18.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = FitnessColors.Green,
                            contentColor = Color.Black
                        )
                    ) {

                        Text(
                            text = "Використати як шаблон →",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLoadingScreen() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FitnessColors.Background),

        contentAlignment = Alignment.Center
    ) {

        CircularProgressIndicator(
            color = FitnessColors.Green
        )
    }
}

@Composable
private fun MissingTripScreen(
    onBack: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FitnessColors.Background),

        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Запис недоступний",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = onBack,

                colors = ButtonDefaults.buttonColors(
                    containerColor = FitnessColors.Green,
                    contentColor = Color.Black
                )
            ) {

                Text("← Назад")
            }
        }
    }
}

@Composable
private fun AppErrorDialog(
    message: String?,
    onDismiss: () -> Unit
) {

    if (message != null) {

        AlertDialog(
            onDismissRequest = onDismiss,

            title = {
                Text("Помилка")
            },

            text = {
                Text(message)
            },

            confirmButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("OK")
                }
            }
        )
    }
}

private fun appMoney(
    amount: Double,
    currency: String
): String {

    return String.format(
        Locale.getDefault(),
        "%,.2f %s",
        amount,
        currency.currencySymbol()
    )
}