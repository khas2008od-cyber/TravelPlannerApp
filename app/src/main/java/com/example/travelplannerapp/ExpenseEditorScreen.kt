package com.example.travelplannerapp

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplannerapp.ui.theme.FitnessColors
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEditorScreen(
    trip: Trip,
    routePoints: List<RoutePoint>,
    expense: ActualExpense? = null,
    isSaving: Boolean = false,
    onBack: () -> Unit,
    onSave: (
        title: String,
        category: BudgetCategory,
        amount: Double,
        date: String,
        routePointId: Int?,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    val isEditing = expense != null

    var title by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.title ?: "")
    }

    var categoryName by rememberSaveable(expense?.id) {
        mutableStateOf(
            expense?.category?.name ?: BudgetCategory.FOOD.name
        )
    }

    var amountText by rememberSaveable(expense?.id) {
        mutableStateOf(
            expense?.amount?.let {
                if (it % 1.0 == 0.0) {
                    it.toLong().toString()
                } else {
                    it.toString()
                }
            } ?: ""
        )
    }

    var date by rememberSaveable(expense?.id) {
        mutableStateOf(
            expense?.date
                ?: trip.startDate.ifBlank {
                    LocalDate.now().toString()
                }
        )
    }

    var selectedPointId by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.routePointId)
    }

    var notes by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.notes ?: "")
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    var pointExpanded by remember {
        mutableStateOf(false)
    }

    val selectedCategory = BudgetCategory.entries
        .firstOrNull { it.name == categoryName }
        ?: BudgetCategory.FOOD

    val selectedPoint = routePoints.firstOrNull {
        it.id == selectedPointId
    }

    val amount = amountText
        .replace(',', '.')
        .toDoubleOrNull()

    val validDate = try {
        val selected = LocalDate.parse(date)

        val validStart = trip.startDate.isBlank() ||
                !selected.isBefore(LocalDate.parse(trip.startDate))

        val validEnd = trip.endDate.isBlank() ||
                !selected.isAfter(LocalDate.parse(trip.endDate))

        validStart && validEnd

    } catch (_: Exception) {
        false
    }

    val isValid =
        title.isNotBlank() &&
                validDate &&
                amount != null &&
                amount.isFinite() &&
                amount > 0.0 &&
                (
                        selectedPointId == null ||
                                selectedPoint != null
                        )

    fun showDatePicker() {
        val initial = try {
            LocalDate.parse(date)
        } catch (_: Exception) {
            LocalDate.now()
        }

        DatePickerDialog(
            context,
            { _, year, month, day ->
                date = LocalDate.of(
                    year,
                    month + 1,
                    day
                ).toString()
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }

    Scaffold(
        containerColor = FitnessColors.Background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) {
                            "Редагувати витрату"
                        } else {
                            "Нова витрата"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        enabled = !isSaving
                    ) {
                        Text(
                            text = "← Назад",
                            color = FitnessColors.Cyan
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FitnessColors.Background
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),

            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                text = "ФАКТИЧНІ ВИТРАТИ",
                color = FitnessColors.Pink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = if (isEditing) {
                    "Зміни витрату"
                } else {
                    "Скільки витратив?"
                },
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = trip.name,
                color = FitnessColors.TextSecondary,
                fontSize = 14.sp
            )

            ExpenseEditorSection(
                title = "ОСНОВНА ІНФОРМАЦІЯ"
            ) {

                ExpenseEditorTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Назва витрати",
                    placeholder = "Наприклад, Готель у Римі"
                )

                ExpenseEditorTextField(
                    value = amountText,

                    onValueChange = { value ->
                        amountText = value.filter {
                            it.isDigit() ||
                                    it == '.' ||
                                    it == ','
                        }
                    },

                    label = "Фактична сума",
                    placeholder = "Наприклад, 450",
                    keyboardType = KeyboardType.Decimal
                )

                Text(
                    text = "Валюта: ${trip.currency}",
                    color = FitnessColors.Green,
                    fontSize = 13.sp
                )
            }

            ExpenseEditorSection(
                title = "КАТЕГОРІЯ"
            ) {

                Box {

                    OutlinedButton(
                        onClick = {
                            categoryExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            text = selectedCategory.label(),
                            color = FitnessColors.Cyan
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = "⌄",
                            color = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,

                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {

                        BudgetCategory.entries.forEach { category ->

                            DropdownMenuItem(
                                text = {
                                    Text(category.label())
                                },

                                onClick = {
                                    categoryName = category.name
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            ExpenseEditorSection(
                title = "ДАТА ВИТРАТИ"
            ) {

                OutlinedButton(
                    onClick = {
                        showDatePicker()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = "Дата: $date",
                        color = Color.White
                    )
                }

                if (!validDate) {

                    Text(
                        text = "Дата має входити в період подорожі.",
                        color = FitnessColors.Pink,
                        fontSize = 13.sp
                    )
                }

                if (
                    trip.startDate.isNotBlank() &&
                    trip.endDate.isNotBlank()
                ) {

                    Text(
                        text = "Період: " +
                                "${trip.startDate} — ${trip.endDate}",
                        color = FitnessColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            ExpenseEditorSection(
                title = "ЗВ'ЯЗОК ІЗ МАРШРУТОМ"
            ) {

                Text(
                    text = "Можна прив'язати витрату до конкретної " +
                            "точки маршруту або залишити без прив'язки.",
                    color = FitnessColors.TextSecondary,
                    fontSize = 13.sp
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            pointExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            text = selectedPoint?.title
                                ?: "Без прив'язки",
                            color = FitnessColors.Cyan,
                            maxLines = 1
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = "⌄",
                            color = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = pointExpanded,

                        onDismissRequest = {
                            pointExpanded = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Без прив'язки")
                            },

                            onClick = {
                                selectedPointId = null
                                pointExpanded = false
                            }
                        )

                        routePoints.forEach { point ->

                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(point.title)

                                        Text(
                                            text = "${point.date} · " +
                                                    point.city,
                                            fontSize = 12.sp,
                                            color = FitnessColors.TextSecondary
                                        )
                                    }
                                },

                                onClick = {
                                    selectedPointId = point.id
                                    pointExpanded = false

                                    if (!isEditing) {
                                        categoryName = point.category.name
                                    }
                                }
                            )
                        }
                    }
                }

                if (selectedPointId != null && selectedPoint == null) {
                    Text(
                        text = "Пов'язану точку не знайдено. " +
                                "Оберіть іншу або приберіть прив'язку.",
                        color = FitnessColors.Pink,
                        fontSize = 12.sp
                    )
                }

                if (selectedPoint != null) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = FitnessColors.SurfaceElevated
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = selectedPoint.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Заплановано: " +
                                        "${selectedPoint.estimatedCost} " +
                                        trip.currency.currencySymbol(),
                                color = FitnessColors.Green,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            ExpenseEditorSection(
                title = "ПРИМІТКИ"
            ) {

                OutlinedTextField(
                    value = notes,

                    onValueChange = {
                        notes = it
                    },

                    label = {
                        Text("Додаткова інформація")
                    },

                    placeholder = {
                        Text("Наприклад, оплачено карткою")
                    },

                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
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

            Button(
                onClick = {
                    if (isValid && amount != null) {
                        onSave(
                            title.trim(),
                            selectedCategory,
                            amount,
                            date,
                            selectedPointId,
                            notes.trim()
                        )
                    }
                },

                enabled = isValid && !isSaving,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),

                shape = RoundedCornerShape(20.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = FitnessColors.Green,
                    contentColor = Color.Black
                )
            ) {

                if (isSaving) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = if (isEditing) {
                            "Зберегти зміни →"
                        } else {
                            "Додати витрату →"
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ExpenseEditorSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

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
                text = title,
                color = FitnessColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            content()
        }
    }
}

@Composable
private fun ExpenseEditorTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {

    OutlinedTextField(
        value = value,

        onValueChange = onValueChange,

        label = {
            Text(label)
        },

        placeholder = {
            Text(placeholder)
        },

        modifier = Modifier.fillMaxWidth(),
        singleLine = true,

        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),

        shape = RoundedCornerShape(16.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = FitnessColors.Green,
            unfocusedBorderColor = FitnessColors.SurfaceElevated,
            focusedLabelColor = FitnessColors.Green,
            unfocusedLabelColor = FitnessColors.TextSecondary,
            cursorColor = FitnessColors.Green
        )
    )
}