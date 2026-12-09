package com.example.travelplannerapp

import android.app.DatePickerDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.travelplannerapp.ui.theme.FitnessColors
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripRouteScreen(
    trip: Trip,
    viewModel: RouteViewModel,
    onBack: () -> Unit,
    onAddPoint: () -> Unit,
    onEditPoint: ((Int) -> Unit)? = null,
    onOpenFinance: (() -> Unit)? = null,
    onStartTrip: (() -> Unit)? = null,
    onCompleteTrip: (() -> Unit)? = null,
    onReopenTrip: (() -> Unit)? = null,
    onUseTemplate: (() -> Unit)? = null,
    actualTotal: Double? = null,
    isUpdatingTrip: Boolean = false
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var pointToDelete by remember {
        mutableStateOf<RoutePoint?>(null)
    }

    var showCompleteDialog by remember {
        mutableStateOf(false)
    }

    var showReopenDialog by remember {
        mutableStateOf(false)
    }

    val symbol = trip.currency.currencySymbol()
    val isCompleted = trip.status == TripStatus.COMPLETED
    val canEdit = !isCompleted && !state.isSaving

    fun showDatePicker(point: RoutePoint) {
        val initial = runCatching {
            LocalDate.parse(point.date)
        }.getOrElse {
            LocalDate.now()
        }

        val start = runCatching {
            LocalDate.parse(trip.startDate)
        }.getOrNull()

        val end = runCatching {
            LocalDate.parse(trip.endDate)
        }.getOrNull()

        val zone = ZoneId.systemDefault()

        val dialog = DatePickerDialog(
            context,
            { _, year, month, day ->
                val selected = LocalDate.of(
                    year,
                    month + 1,
                    day
                )

                val valid =
                    (start == null || !selected.isBefore(start)) &&
                            (end == null || !selected.isAfter(end))

                if (valid) {
                    viewModel.movePointToDate(
                        pointId = point.id,
                        newDate = selected.toString()
                    )
                }
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        )

        start?.let {
            dialog.datePicker.minDate = it
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
        }

        end?.let {
            dialog.datePicker.maxDate = it
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
        }

        dialog.show()
    }

    pointToDelete?.let { point ->
        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) {
                    pointToDelete = null
                }
            },
            title = {
                Text("Видалити точку?")
            },
            text = {
                Text(
                    "Точку «${point.title}» буде видалено. " +
                            "Пов'язані фактичні витрати залишаться " +
                            "в подорожі без прив'язки до точки."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        viewModel.deletePoint(point.id) {
                            pointToDelete = null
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
                        pointToDelete = null
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showCompleteDialog = false
            },
            title = {
                Text("Завершити подорож?")
            },
            text = {
                Text(
                    "Маршрут і всі витрати будуть збережені. " +
                            "Ви зможете переглянути фінансовий звіт " +
                            "або використати подорож як шаблон."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isUpdatingTrip,
                    onClick = {
                        showCompleteDialog = false
                        onCompleteTrip?.invoke()
                    }
                ) {
                    Text(
                        "Завершити",
                        color = FitnessColors.Green
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCompleteDialog = false
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    if (showReopenDialog) {
        AlertDialog(
            onDismissRequest = {
                showReopenDialog = false
            },
            title = {
                Text("Відновити подорож?")
            },
            text = {
                Text(
                    "Подорож знову стане запланованою. " +
                            "Усі точки маршруту та витрати залишаться."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isUpdatingTrip,
                    onClick = {
                        showReopenDialog = false
                        onReopenTrip?.invoke()
                    }
                ) {
                    Text("Відновити")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReopenDialog = false
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    state.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = {
                Text("Помилка")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::clearError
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
                        text = "Маршрут",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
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
            if (!isCompleted) {
                FloatingActionButton(
                    onClick = {
                        if (!state.isSaving) {
                            onAddPoint()
                        }
                    },
                    containerColor = FitnessColors.Green,
                    contentColor = Color.Black,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "+",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
                    top = 18.dp,
                    bottom = 110.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "МІЙ МАРШРУТ",
                            color = FitnessColors.Pink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )

                        Text(
                            text = trip.name,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${trip.destination.city}, " +
                                    trip.destination.country,
                            color = FitnessColors.TextSecondary,
                            fontSize = 14.sp
                        )

                        Text(
                            text = "${trip.startDate} — ${trip.endDate}",
                            color = FitnessColors.Cyan,
                            fontSize = 13.sp
                        )
                    }
                }

                item {
                    RouteStatusCard(
                        status = trip.status,
                        isUpdating = isUpdatingTrip,
                        onStart = onStartTrip,
                        onComplete = onCompleteTrip?.let {
                            { showCompleteDialog = true }
                        },
                        onReopen = onReopenTrip?.let {
                            { showReopenDialog = true }
                        },
                        onUseTemplate = onUseTemplate
                    )
                }

                if (isCompleted && actualTotal != null) {
                    item {
                        CompletedTripSummary(
                            budget = trip.budget,
                            planned = state.plannedTotal,
                            actual = actualTotal,
                            symbol = symbol
                        )
                    }
                }

                item {
                    RouteBudgetCard(
                        totalBudget = trip.budget,
                        plannedTotal = state.plannedTotal,
                        symbol = symbol
                    )
                }

                onOpenFinance?.let { openFinance ->
                    item {
                        Button(
                            onClick = openFinance,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FitnessColors.Cyan,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = if (isCompleted) {
                                    "Фінансовий звіт →"
                                } else {
                                    "Фінанси та фактичні витрати →"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (state.plannedTotal > trip.budget) {
                    item {
                        RouteWarningCard(
                            message = "Заплановані витрати " +
                                    "перевищують бюджет на " +
                                    routeMoney(
                                        state.plannedTotal - trip.budget,
                                        symbol
                                    )
                        )
                    }
                }

                item {
                    RouteSectionTitle(
                        title = "Бюджет за категоріями",
                        subtitle = "Заплановані витрати"
                    )
                }

                item {
                    RouteCategoryBudgetCard(
                        totals = state.plannedByCategory,
                        symbol = symbol
                    )
                }

                item {
                    RouteSectionTitle(
                        title = "План подорожі",
                        subtitle = "${state.points.size} точок маршруту"
                    )
                }

                val itineraryDays = routeItineraryDays(
                    trip = trip,
                    points = state.points
                )

                if (itineraryDays.isEmpty()) {
                    item {
                        RouteEmptyCard(
                            canEdit = !isCompleted,
                            onAddPoint = onAddPoint
                        )
                    }
                }

                itineraryDays.forEach { date ->

                    val dayPoints =
                        state.pointsByDay[date].orEmpty()

                    item(key = "day_$date") {
                        RouteDayHeader(
                            date = date,
                            pointsCount = dayPoints.size,
                            plannedTotal = dayPoints.sumOf {
                                it.estimatedCost
                            },
                            symbol = symbol
                        )
                    }

                    if (dayPoints.isEmpty()) {
                        item(key = "empty_$date") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = FitnessColors.Surface
                                )
                            ) {
                                Text(
                                    text = "На цей день нічого не заплановано",
                                    modifier = Modifier.padding(18.dp),
                                    color = FitnessColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    items(
                        items = dayPoints,
                        key = { "point_${it.id}" }
                    ) { point ->

                        val position = dayPoints.indexOfFirst {
                            it.id == point.id
                        }

                        RoutePointCard(
                            point = point,
                            symbol = symbol,
                            canMoveUp = position > 0,
                            canMoveDown = position < dayPoints.lastIndex,
                            enabled = canEdit,
                            showControls = !isCompleted,
                            onMoveUp = {
                                viewModel.movePointUp(point.id)
                            },
                            onMoveDown = {
                                viewModel.movePointDown(point.id)
                            },
                            onChangeDate = {
                                showDatePicker(point)
                            },
                            onEdit = onEditPoint?.let { callback ->
                                { callback(point.id) }
                            },
                            onDelete = {
                                pointToDelete = point
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteStatusCard(
    status: TripStatus,
    isUpdating: Boolean,
    onStart: (() -> Unit)?,
    onComplete: (() -> Unit)?,
    onReopen: (() -> Unit)?,
    onUseTemplate: (() -> Unit)?
) {
    val statusColor = when (status) {
        TripStatus.PLANNED -> FitnessColors.Cyan
        TripStatus.IN_PROGRESS -> FitnessColors.Orange
        TripStatus.COMPLETED -> FitnessColors.Green
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "СТАТУС ПОДОРОЖІ",
                color = FitnessColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = status.label(),
                color = statusColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            when (status) {
                TripStatus.PLANNED -> {
                    Text(
                        text = "Підготуй маршрут і бюджет майбутньої подорожі.",
                        color = FitnessColors.TextSecondary,
                        fontSize = 13.sp
                    )

                    onStart?.let {
                        RouteActionButton(
                            title = "Почати подорож",
                            color = FitnessColors.Green,
                            enabled = !isUpdating,
                            onClick = it
                        )
                    }

                    onComplete?.let {
                        TextButton(
                            onClick = it,
                            enabled = !isUpdating
                        ) {
                            Text(
                                "Позначити як завершену",
                                color = FitnessColors.TextSecondary
                            )
                        }
                    }
                }

                TripStatus.IN_PROGRESS -> {
                    Text(
                        text = "Відстежуй фактичні витрати під час подорожі.",
                        color = FitnessColors.TextSecondary,
                        fontSize = 13.sp
                    )

                    onComplete?.let {
                        RouteActionButton(
                            title = "Завершити подорож",
                            color = FitnessColors.Green,
                            enabled = !isUpdating,
                            onClick = it
                        )
                    }
                }

                TripStatus.COMPLETED -> {
                    Text(
                        text = "Подорож завершено. Маршрут та витрати збережені.",
                        color = FitnessColors.TextSecondary,
                        fontSize = 13.sp
                    )

                    onUseTemplate?.let {
                        RouteActionButton(
                            title = "Використати як шаблон",
                            color = FitnessColors.Cyan,
                            enabled = !isUpdating,
                            onClick = it
                        )
                    }

                    onReopen?.let {
                        OutlinedButton(
                            onClick = it,
                            enabled = !isUpdating,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Відновити подорож")
                        }
                    }
                }
            }

            if (isUpdating) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = statusColor,
                    trackColor = FitnessColors.SurfaceElevated
                )
            }
        }
    }
}

@Composable
private fun RouteActionButton(
    title: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.Black
        )
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CompletedTripSummary(
    budget: Double,
    planned: Double,
    actual: Double,
    symbol: String
) {
    val remaining = budget - actual
    val difference = actual - planned

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "ПІДСУМКИ ПОДОРОЖІ",
                color = FitnessColors.Green,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = routeMoney(actual, symbol),
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Загальні фактичні витрати",
                color = FitnessColors.TextSecondary,
                fontSize = 13.sp
            )

            HorizontalDivider(
                color = FitnessColors.SurfaceElevated
            )

            RouteSummaryRow(
                title = "Загальний бюджет",
                value = routeMoney(budget, symbol),
                color = Color.White
            )

            RouteSummaryRow(
                title = "Заплановано",
                value = routeMoney(planned, symbol),
                color = FitnessColors.Cyan
            )

            RouteSummaryRow(
                title = if (remaining >= 0) {
                    "Залишок бюджету"
                } else {
                    "Перевищення бюджету"
                },
                value = routeMoney(
                    kotlin.math.abs(remaining),
                    symbol
                ),
                color = if (remaining >= 0) {
                    FitnessColors.Green
                } else {
                    FitnessColors.Pink
                }
            )

            RouteSummaryRow(
                title = "Відхилення від плану",
                value = routeMoney(difference, symbol),
                color = if (difference > 0) {
                    FitnessColors.Pink
                } else {
                    FitnessColors.Green
                }
            )
        }
    }
}

@Composable
private fun RouteSummaryRow(
    title: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = FitnessColors.TextSecondary,
            fontSize = 13.sp
        )

        Text(
            text = value,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun RouteBudgetCard(
    totalBudget: Double,
    plannedTotal: Double,
    symbol: String
) {
    val remaining = totalBudget - plannedTotal

    val progress = if (totalBudget > 0.0) {
        (plannedTotal / totalBudget)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "ЗАПЛАНОВАНІ ВИТРАТИ",
                color = FitnessColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = routeMoney(plannedTotal, symbol),
                color = FitnessColors.Cyan,
                fontSize = 34.sp,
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
                    FitnessColors.Cyan
                },
                trackColor = FitnessColors.SurfaceElevated
            )

            RouteSummaryRow(
                title = "Загальний бюджет",
                value = routeMoney(totalBudget, symbol),
                color = Color.White
            )

            RouteSummaryRow(
                title = if (remaining >= 0.0) {
                    "Ще можна запланувати"
                } else {
                    "Перевищення плану"
                },
                value = routeMoney(
                    kotlin.math.abs(remaining),
                    symbol
                ),
                color = if (remaining >= 0.0) {
                    FitnessColors.Green
                } else {
                    FitnessColors.Pink
                }
            )
        }
    }
}

@Composable
private fun RouteCategoryBudgetCard(
    totals: Map<BudgetCategory, Double>,
    symbol: String
) {
    val total = totals.values.sum()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            BudgetCategory.entries.forEach { category ->

                val amount = totals[category] ?: 0.0

                val progress = if (total > 0.0) {
                    (amount / total)
                        .toFloat()
                        .coerceIn(0f, 1f)
                } else {
                    0f
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RouteSummaryRow(
                        title = category.label(),
                        value = routeMoney(amount, symbol),
                        color = FitnessColors.Cyan
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = FitnessColors.Cyan,
                        trackColor = FitnessColors.SurfaceElevated
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteDayHeader(
    date: String,
    pointsCount: Int,
    plannedTotal: Double,
    symbol: String
) {
    val formattedDate = runCatching {
        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern(
                "dd MMMM yyyy",
                Locale.forLanguageTag("uk")
            )
        )
    }.getOrDefault(date)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = formattedDate,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$pointsCount точок",
                color = FitnessColors.TextSecondary,
                fontSize = 12.sp
            )
        }

        Text(
            text = routeMoney(plannedTotal, symbol),
            color = FitnessColors.Green,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RoutePointCard(
    point: RoutePoint,
    symbol: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    enabled: Boolean,
    showControls: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onChangeDate: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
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
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = point.title,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${point.time} · ${point.city}",
                        color = FitnessColors.TextSecondary,
                        fontSize = 12.sp
                    )

                    Text(
                        text = "${point.pointType.label()} · " +
                                point.category.label(),
                        color = FitnessColors.Cyan,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = routeMoney(
                        point.estimatedCost,
                        symbol
                    ),
                    color = FitnessColors.Green,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (point.notes.isNotBlank()) {
                Text(
                    text = point.notes,
                    color = FitnessColors.TextSecondary,
                    fontSize = 13.sp
                )
            }

            if (showControls) {
                HorizontalDivider(
                    color = FitnessColors.SurfaceElevated
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onMoveUp,
                        enabled = enabled && canMoveUp,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("↑", fontSize = 18.sp)
                    }

                    OutlinedButton(
                        onClick = onMoveDown,
                        enabled = enabled && canMoveDown,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("↓", fontSize = 18.sp)
                    }

                    OutlinedButton(
                        onClick = onChangeDate,
                        enabled = enabled,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(2f)
                    ) {
                        Text(
                            "Інший день",
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    onEdit?.let {
                        TextButton(
                            onClick = it,
                            enabled = enabled
                        ) {
                            Text(
                                "Редагувати",
                                color = FitnessColors.Cyan
                            )
                        }
                    }

                    TextButton(
                        onClick = onDelete,
                        enabled = enabled
                    ) {
                        Text(
                            "Видалити",
                            color = FitnessColors.Pink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteWarningCard(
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
        Text(
            text = "⚠ $message",
            modifier = Modifier.padding(18.dp),
            color = FitnessColors.Pink,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )
    }
}

@Composable
private fun RouteEmptyCard(
    canEdit: Boolean,
    onAddPoint: () -> Unit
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
                text = "◎",
                color = FitnessColors.Green,
                fontSize = 46.sp
            )

            Text(
                text = "Маршрут поки порожній",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            if (canEdit) {
                Text(
                    text = "Додайте міста, пам'ятки, житло або переїзди.",
                    color = FitnessColors.TextSecondary,
                    fontSize = 13.sp
                )

                Button(
                    onClick = onAddPoint,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitnessColors.Green,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "+ Додати точку",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteSectionTitle(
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

private fun routeItineraryDays(
    trip: Trip,
    points: List<RoutePoint>
): List<String> {

    val dates = points.map {
        it.date
    }.toMutableSet()

    val start = runCatching {
        LocalDate.parse(trip.startDate)
    }.getOrNull()

    val end = runCatching {
        LocalDate.parse(trip.endDate)
    }.getOrNull()

    if (start != null && end != null && !end.isBefore(start)) {
        var current: LocalDate = start
        var count = 0

        while (!current.isAfter(end) && count < 3660) {
            dates.add(current.toString())
            current = current.plusDays(1)
            count++
        }
    }

    return dates.sorted()
}

private fun routeMoney(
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