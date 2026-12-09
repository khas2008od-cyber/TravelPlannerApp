package com.example.travelplannerapp

import androidx.compose.foundation.background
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
import com.example.travelplannerapp.ui.theme.FitnessColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripFinanceScreen(
    trip: Trip,
    viewModel: ExpenseViewModel,
    onBack: () -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var expenseToDelete by remember {
        mutableStateOf<ActualExpense?>(null)
    }

    val symbol = trip.currency.currencySymbol()

    if (expenseToDelete != null) {
        val expense = expenseToDelete!!

        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) {
                    expenseToDelete = null
                }
            },
            title = {
                Text("Видалити витрату?")
            },
            text = {
                Text(
                    "Витрату «${expense.title}» буде видалено. " +
                            "Цю дію неможливо скасувати."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        viewModel.deleteExpense(expense.id) {
                            expenseToDelete = null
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
                        expenseToDelete = null
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    if (state.errorMessage != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearError()
            },
            title = {
                Text("Помилка")
            },
            text = {
                Text(state.errorMessage.orEmpty())
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearError()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        containerColor = FitnessColors.Background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Фінанси",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(
                            "← Назад",
                            color = FitnessColors.Cyan
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FitnessColors.Background
                )
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = FitnessColors.Green,
                contentColor = Color.Black,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "+",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 15.dp)
                )
            }
        }
    ) { padding ->

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = FitnessColors.Green
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 110.dp
                ),

                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "БЮДЖЕТ ПОДОРОЖІ",
                            color = FitnessColors.Pink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )

                        Text(
                            text = trip.name,
                            color = Color.White,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${trip.destination.city} · ${trip.currency}",
                            color = FitnessColors.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }

                item {
                    FinanceOverviewCard(
                        totalBudget = trip.budget,
                        planned = state.plannedTotal,
                        actual = state.actualTotal,
                        symbol = symbol
                    )
                }

                if (state.isOverallBudgetExceeded(trip.budget)) {
                    item {
                        FinanceWarningCard(
                            title = "Перевищено загальний бюджет",
                            message = "Фактичні витрати перевищують " +
                                    "ліміт подорожі на " +
                                    formatFinanceAmount(
                                        state.actualTotal - trip.budget,
                                        symbol
                                    )
                        )
                    }
                }

                if (state.overspentCategories.isNotEmpty()) {
                    item {
                        FinanceWarningCard(
                            title = "Перевитрати за категоріями",
                            message = state.overspentCategories.joinToString(
                                separator = "\n"
                            ) { comparison ->
                                "${comparison.category.label()}: +" +
                                        formatFinanceAmount(
                                            comparison.difference,
                                            symbol
                                        )
                            }
                        )
                    }
                }

                item {
                    FinanceSectionHeading(
                        title = "План і факт",
                        subtitle = "Порівняння витрат за категоріями"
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
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                FinanceLegend(
                                    color = FitnessColors.Cyan,
                                    title = "План"
                                )

                                FinanceLegend(
                                    color = FitnessColors.Green,
                                    title = "Факт"
                                )
                            }

                            state.comparisons.forEach { comparison ->
                                FinanceCategoryChart(
                                    comparison = comparison,
                                    symbol = symbol
                                )
                            }
                        }
                    }
                }

                item {
                    FinanceSectionHeading(
                        title = "Фактичні витрати",
                        subtitle = "${state.expenses.size} записів"
                    )
                }

                if (state.expenses.isEmpty()) {
                    item {
                        FinanceEmptyExpenses(
                            onAddExpense = onAddExpense
                        )
                    }
                } else {
                    items(
                        items = state.expenses,
                        key = { it.id }
                    ) { expense ->

                        FinanceExpenseCard(
                            expense = expense,
                            symbol = symbol,
                            routePointTitle = state.routePoints
                                .firstOrNull {
                                    it.id == expense.routePointId
                                }?.title,
                            onEdit = {
                                onEditExpense(expense.id)
                            },
                            onDelete = {
                                expenseToDelete = expense
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceOverviewCard(
    totalBudget: Double,
    planned: Double,
    actual: Double,
    symbol: String
) {
    val remaining = totalBudget - actual

    val progress = if (totalBudget > 0.0) {
        (actual / totalBudget)
            .toFloat()
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                text = "ЗАГАЛЬНИЙ БЮДЖЕТ",
                color = FitnessColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = formatFinanceAmount(
                    totalBudget,
                    symbol
                ),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = if (remaining < 0.0) {
                    FitnessColors.Pink
                } else {
                    FitnessColors.Green
                },
                trackColor = FitnessColors.SurfaceElevated
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                FinanceValueColumn(
                    title = "Заплановано",
                    value = formatFinanceAmount(planned, symbol),
                    color = FitnessColors.Cyan,
                    modifier = Modifier.weight(1f)
                )

                FinanceValueColumn(
                    title = "Витрачено",
                    value = formatFinanceAmount(actual, symbol),
                    color = FitnessColors.Green,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                color = FitnessColors.SurfaceElevated
            )

            Text(
                text = if (remaining >= 0.0) {
                    "Залишок бюджету"
                } else {
                    "Перевищення бюджету"
                },
                color = FitnessColors.TextSecondary,
                fontSize = 13.sp
            )

            Text(
                text = formatFinanceAmount(
                    kotlin.math.abs(remaining),
                    symbol
                ),
                color = if (remaining < 0.0) {
                    FitnessColors.Pink
                } else {
                    FitnessColors.Green
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FinanceValueColumn(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = FitnessColors.TextSecondary,
            fontSize = 12.sp
        )

        Text(
            text = value,
            color = color,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FinanceCategoryChart(
    comparison: CategoryBudgetComparison,
    symbol: String
) {
    val maximum = maxOf(
        comparison.planned,
        comparison.actual,
        1.0
    )

    val plannedProgress = (
            comparison.planned / maximum
            ).toFloat().coerceIn(0f, 1f)

    val actualProgress = (
            comparison.actual / maximum
            ).toFloat().coerceIn(0f, 1f)

    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = comparison.category.label(),
                modifier = Modifier.weight(1f),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            if (comparison.isOverspent) {
                Text(
                    text = "Перевитрата",
                    color = FitnessColors.Pink,
                    fontSize = 11.sp
                )
            }
        }

        FinanceBar(
            value = plannedProgress,
            color = FitnessColors.Cyan
        )

        FinanceBar(
            value = actualProgress,
            color = FitnessColors.Green
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "План: " +
                        formatFinanceAmount(
                            comparison.planned,
                            symbol
                        ),
                color = FitnessColors.TextSecondary,
                fontSize = 11.sp
            )

            Text(
                text = "Факт: " +
                        formatFinanceAmount(
                            comparison.actual,
                            symbol
                        ),
                color = if (comparison.isOverspent) {
                    FitnessColors.Pink
                } else {
                    FitnessColors.TextSecondary
                },
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun FinanceBar(
    value: Float,
    color: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(
                FitnessColors.SurfaceElevated,
                RoundedCornerShape(10.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(value.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(
                    color,
                    RoundedCornerShape(10.dp)
                )
        )
    }
}

@Composable
private fun FinanceWarningCard(
    title: String,
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Pink.copy(
                alpha = 0.13f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = "⚠ $title",
                color = FitnessColors.Pink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = message,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun FinanceExpenseCard(
    expense: ActualExpense,
    symbol: String,
    routePointTitle: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = expense.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${expense.category.label()} · " +
                                expense.date,
                        color = FitnessColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = formatFinanceAmount(
                        expense.amount,
                        symbol
                    ),
                    color = FitnessColors.Green,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (routePointTitle != null) {
                Text(
                    text = "Маршрут: $routePointTitle",
                    color = FitnessColors.Cyan,
                    fontSize = 12.sp
                )
            }

            if (expense.notes.isNotBlank()) {
                Text(
                    text = expense.notes,
                    color = FitnessColors.TextSecondary,
                    fontSize = 13.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                TextButton(
                    onClick = onEdit
                ) {
                    Text(
                        text = "Редагувати",
                        color = FitnessColors.Cyan
                    )
                }

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        text = "Видалити",
                        color = FitnessColors.Pink
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceEmptyExpenses(
    onAddExpense: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "€",
                fontSize = 46.sp,
                color = FitnessColors.Green,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Витрат поки немає",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Додайте першу витрату, щоб " +
                        "відстежувати фактичний бюджет.",
                color = FitnessColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Button(
                onClick = onAddExpense,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FitnessColors.Green,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "+ Додати витрату",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FinanceSectionHeading(
    title: String,
    subtitle: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Text(
            text = title,
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            color = FitnessColors.TextSecondary,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun FinanceLegend(
    color: Color,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {

        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color,
                    RoundedCornerShape(4.dp)
                )
        )

        Text(
            text = title,
            color = FitnessColors.TextSecondary,
            fontSize = 12.sp
        )
    }
}

private fun formatFinanceAmount(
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