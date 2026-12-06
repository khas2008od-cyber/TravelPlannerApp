package com.example.travelplannerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

enum class TripStatus {
    PLANNED, IN_PROGRESS, COMPLETED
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
    val notes: String? = null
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

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {
        composable("list") {
            TravelScreen(
                listViewModel = listViewModel,
                onTripClick = { id ->
                    navController.navigate("details/$id")
                }
            )
        }

        composable(
            route = "details/{itemId}",
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("itemId")
            val trip = id?.let { listViewModel.getTripById(it) }

            if (trip != null) {
                DetailScreen(
                    trip = trip,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun TravelScreen(
    listViewModel: ListViewModel,
    onTripClick: (Int) -> Unit
) {
    val state by listViewModel.uiState.collectAsStateWithLifecycle()

    val filteredTrips = state.items.filter {
        it.name.contains(state.query, ignoreCase = true) ||
                it.destination.city.contains(state.query, ignoreCase = true) ||
                it.destination.country.contains(state.query, ignoreCase = true)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Заголовок
            item {
                Text(
                    text = "МОЇ ПОДОРОЖІ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = FitnessColors.TextSecondary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Подорожі",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Фінансова статистика та факти про країни
            item {
                DashboardExtras(
                    trips = state.items
                )
            }

            // Заголовок списку
            item {
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Усі подорожі",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(14.dp))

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
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Знайдено: ${filteredTrips.size}",
                    fontSize = 13.sp,
                    color = FitnessColors.TextSecondary
                )

                if (state.errorMessage != null) {
                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = state.errorMessage ?: "",
                        color = FitnessColors.Orange
                    )
                }

                if (state.isLoading) {
                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Картки подорожей
            items(
                items = filteredTrips,
                key = { it.id }
            ) { trip ->

                val spent = trip.expenses.sumOf { it.amount }
                val remaining = trip.budget - spent

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onTripClick(trip.id)
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = FitnessColors.Surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = trip.status.label().uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = when (trip.status) {
                                TripStatus.PLANNED -> FitnessColors.Cyan
                                TripStatus.IN_PROGRESS -> FitnessColors.Green
                                TripStatus.COMPLETED -> FitnessColors.TextSecondary
                            },
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = trip.destination.city,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = trip.destination.country,
                                    fontSize = 14.sp,
                                    color = FitnessColors.TextSecondary
                                )

                                Spacer(Modifier.height(18.dp))

                                Text(
                                    text = "БЮДЖЕТ",
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = FitnessColors.TextSecondary
                                )

                                Text(
                                    text = "${trip.budget.toInt()} €",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            BudgetRing(
                                spent = spent,
                                budget = trip.budget,
                                modifier = Modifier.size(112.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        HorizontalDivider(
                            color = FitnessColors.SurfaceElevated
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column {
                                Text(
                                    text = "Витрачено",
                                    fontSize = 12.sp,
                                    color = FitnessColors.TextSecondary
                                )

                                Text(
                                    text = "${spent.toInt()} €",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FitnessColors.Pink
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Залишилось",
                                    fontSize = 12.sp,
                                    color = FitnessColors.TextSecondary
                                )

                                Text(
                                    text = "${remaining.toInt()} €",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (remaining < 0) {
                                        FitnessColors.Pink
                                    } else {
                                        FitnessColors.Green
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Досягнення розміщені ПІСЛЯ всіх подорожей
            item(key = "travel_achievements") {

                Spacer(Modifier.height(12.dp))

                TravelAchievements(
                    trips = state.items
                )
            }
        }
    }
}

@Composable
fun DetailScreen(
    trip: Trip,
    onBack: () -> Unit
) {
    val spent = trip.expenses.sumOf { it.amount }
    val remaining = trip.budget - spent

    Scaffold(
        containerColor = FitnessColors.Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                TextButton(onClick = onBack) {
                    Text("← Назад")
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {

            Text(
                text = trip.destination.city,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(20.dp))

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
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    BudgetRing(
                        spent = spent,
                        budget = trip.budget,
                        modifier = Modifier.size(180.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Бюджет: ${trip.budget.toInt()} €",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Витрачено: ${spent.toInt()} €",
                        color = FitnessColors.TextSecondary
                    )

                    Text(
                        text = "Залишок: ${remaining.toInt()} €",
                        color = if (remaining < 0) {
                            FitnessColors.Pink
                        } else {
                            FitnessColors.Green
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Витрати",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(12.dp))

            trip.expenses.forEach { expense ->
                Text(
                    text = "${expense.title}: ${expense.amount.toInt()} €",
                    modifier = Modifier.padding(vertical = 6.dp),
                    color = Color.White
                )
            }

            if (trip.notes != null) {
                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Нотатки",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = trip.notes,
                    color = FitnessColors.TextSecondary
                )
            }
        }
    }
}