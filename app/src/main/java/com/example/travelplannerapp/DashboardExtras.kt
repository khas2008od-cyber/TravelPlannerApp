package com.example.travelplannerapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplannerapp.domain.ActualExpenseRepository
import com.example.travelplannerapp.domain.RoutePointRepository
import com.example.travelplannerapp.ui.theme.FitnessColors
import kotlinx.coroutines.flow.combine
import org.koin.compose.koinInject
import java.util.Locale

private data class DashboardTripFinance(
    val currency: String,
    val budget: Double,
    val planned: Double,
    val actual: Double
)

private data class DashboardCountryFact(
    val country: String,
    val city: String,
    val fact: String,
    val color: Color
)

@Composable
fun DashboardExtras(
    trips: List<Trip>
) {
    val expenseRepository =
        koinInject<ActualExpenseRepository>()

    val routeRepository =
        koinInject<RoutePointRepository>()

    val userTrips = trips.filter {
        it.source == "USER"
    }

    var finances by remember(userTrips) {
        mutableStateOf<List<DashboardTripFinance>>(emptyList())
    }

    var isLoading by remember(userTrips) {
        mutableStateOf(userTrips.isNotEmpty())
    }

    var hasError by remember(userTrips) {
        mutableStateOf(false)
    }

    LaunchedEffect(
        userTrips,
        expenseRepository,
        routeRepository
    ) {
        if (userTrips.isEmpty()) {
            finances = emptyList()
            isLoading = false
            return@LaunchedEffect
        }

        try {
            val flows = userTrips.map { trip ->

                combine(
                    routeRepository.observePlannedTotal(trip.id),
                    expenseRepository.observeActualTotal(trip.id)
                ) { planned, actual ->

                    DashboardTripFinance(
                        currency = trip.currency.uppercase(),
                        budget = trip.budget,
                        planned = planned,
                        actual = actual
                    )
                }
            }

            combine(flows) { values ->
                values.toList()
            }.collect { values ->
                finances = values
                isLoading = false
                hasError = false
            }

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            isLoading = false
            hasError = true
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = "Фінансова статистика",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = FitnessColors.Green
                    )
                }
            }

            hasError -> {
                Text(
                    text = "Не вдалося завантажити статистику",
                    color = FitnessColors.Pink,
                    fontSize = 13.sp
                )
            }

            finances.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = FitnessColors.Surface
                    )
                ) {
                    Text(
                        text = "Створіть подорож, щоб відстежувати бюджет.",
                        modifier = Modifier.padding(20.dp),
                        color = FitnessColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            else -> {
                finances.groupBy {
                    it.currency
                }.toSortedMap().forEach { (currency, values) ->

                    DashboardFinanceCard(
                        currency = currency,
                        budget = values.sumOf { it.budget },
                        planned = values.sumOf { it.planned },
                        actual = values.sumOf { it.actual }
                    )
                }
            }
        }

        Text(
            text = "Відкривай світ",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Цікаві факти про країни",
            color = FitnessColors.TextSecondary,
            fontSize = 13.sp
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(dashboardCountryFacts()) { fact ->
                DashboardCountryCard(fact)
            }
        }
    }
}

@Composable
private fun DashboardFinanceCard(
    currency: String,
    budget: Double,
    planned: Double,
    actual: Double
) {
    val symbol = currency.currencySymbol()
    val remaining = budget - actual

    val progress = if (budget > 0.0) {
        (actual / budget).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "ЗАГАЛЬНИЙ БЮДЖЕТ · $currency",
                color = FitnessColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = dashboardMoney(budget, symbol),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = if (actual > budget) {
                    FitnessColors.Pink
                } else {
                    FitnessColors.Green
                },
                trackColor = FitnessColors.SurfaceElevated
            )

            DashboardFinanceRow(
                title = "Заплановано",
                amount = planned,
                symbol = symbol,
                color = FitnessColors.Cyan
            )

            DashboardFinanceRow(
                title = "Фактично витрачено",
                amount = actual,
                symbol = symbol,
                color = FitnessColors.Green
            )

            HorizontalDivider(
                color = FitnessColors.SurfaceElevated
            )

            DashboardFinanceRow(
                title = if (remaining >= 0.0) {
                    "Залишок бюджету"
                } else {
                    "Перевищення бюджету"
                },
                amount = kotlin.math.abs(remaining),
                symbol = symbol,
                color = if (remaining >= 0.0) {
                    FitnessColors.Green
                } else {
                    FitnessColors.Pink
                }
            )

            if (planned > budget) {
                Text(
                    text = "Заплановані витрати перевищують бюджет.",
                    color = FitnessColors.Pink,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun DashboardFinanceRow(
    title: String,
    amount: Double,
    symbol: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = FitnessColors.TextSecondary,
            fontSize = 13.sp
        )

        Text(
            text = dashboardMoney(amount, symbol),
            color = color,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DashboardCountryCard(
    fact: DashboardCountryFact
) {
    Box(
        modifier = Modifier
            .width(200.dp)
            .height(220.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        fact.color.copy(alpha = 0.35f),
                        FitnessColors.Surface
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = fact.country.uppercase(),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(65.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    fact.color,
                                    Color.Transparent
                                )
                            ),
                            shape = RoundedCornerShape(50)
                        )
                )
            }

            Text(
                text = fact.city,
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = fact.fact,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

private fun dashboardCountryFacts(): List<DashboardCountryFact> {
    return listOf(

        DashboardCountryFact(
            country = "Франція",
            city = "Париж",
            fact = "Лувр спочатку був середньовічною фортецею.",
            color = Color(0xFFA855F7)
        ),

        DashboardCountryFact(
            country = "Італія",
            city = "Рим",
            fact = "Купол Пантеону зберігся ще з часів Стародавнього Риму.",
            color = Color(0xFFFF914D)
        ),

        DashboardCountryFact(
            country = "Іспанія",
            city = "Мадрид",
            fact = "Мадрид є столицею Іспанії з 1561 року.",
            color = Color(0xFFFF375F)
        ),

        DashboardCountryFact(
            country = "Японія",
            city = "Токіо",
            fact = "Раніше Токіо мав назву Едо.",
            color = Color(0xFF32D7F3)
        ),

        DashboardCountryFact(
            country = "Німеччина",
            city = "Берлін",
            fact = "Берлінська стіна впала у 1989 році.",
            color = Color(0xFF34C759)
        ),

        DashboardCountryFact(
            country = "Україна",
            city = "Київ",
            fact = "Софійський собор є пам'яткою Світової спадщини ЮНЕСКО.",
            color = Color(0xFF0A84FF)
        )
    )
}

private fun dashboardMoney(
    amount: Double,
    symbol: String
): String {
    return String.format(
        Locale.getDefault(),
        "%,.2f %s",
        amount,
        symbol
    )
}