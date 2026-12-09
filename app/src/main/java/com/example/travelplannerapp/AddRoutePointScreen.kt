package com.example.travelplannerapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoutePointScreen(
    trip: Trip,
    isSaving: Boolean,
    existingPoint: RoutePoint? = null,
    onBack: () -> Unit,
    onSave: (
        title: String,
        country: String,
        city: String,
        date: String,
        time: String,
        pointType: RoutePointType,
        category: BudgetCategory,
        estimatedCost: Double,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    val isEditing = existingPoint != null

    var title by rememberSaveable(existingPoint?.id) {
        mutableStateOf(existingPoint?.title ?: "")
    }

    var country by rememberSaveable(existingPoint?.id) {
        mutableStateOf(
            existingPoint?.country ?: trip.destination.country
        )
    }

    var city by rememberSaveable(existingPoint?.id) {
        mutableStateOf(
            existingPoint?.city ?: trip.destination.city
        )
    }

    var date by rememberSaveable(existingPoint?.id) {
        mutableStateOf(
            existingPoint?.date ?: trip.startDate.ifBlank {
                LocalDate.now().toString()
            }
        )
    }

    var time by rememberSaveable(existingPoint?.id) {
        mutableStateOf(existingPoint?.time ?: "09:00")
    }

    var pointTypeName by rememberSaveable(existingPoint?.id) {
        mutableStateOf(
            existingPoint?.pointType?.name
                ?: RoutePointType.ATTRACTION.name
        )
    }

    var categoryName by rememberSaveable(existingPoint?.id) {
        mutableStateOf(
            existingPoint?.category?.name
                ?: BudgetCategory.EXCURSIONS.name
        )
    }

    var costText by rememberSaveable(existingPoint?.id) {
        mutableStateOf(
            existingPoint?.estimatedCost?.let {
                if (it % 1.0 == 0.0) {
                    it.toLong().toString()
                } else {
                    it.toString()
                }
            } ?: "0"
        )
    }

    var notes by rememberSaveable(existingPoint?.id) {
        mutableStateOf(existingPoint?.notes ?: "")
    }

    var typeExpanded by remember {
        mutableStateOf(false)
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    val pointType = RoutePointType.entries
        .firstOrNull { it.name == pointTypeName }
        ?: RoutePointType.ATTRACTION

    val category = BudgetCategory.entries
        .firstOrNull { it.name == categoryName }
        ?: BudgetCategory.EXCURSIONS

    val estimatedCost = costText
        .replace(',', '.')
        .toDoubleOrNull()

    val startDate = runCatching {
        LocalDate.parse(trip.startDate)
    }.getOrNull()

    val endDate = runCatching {
        LocalDate.parse(trip.endDate)
    }.getOrNull()

    val validDate = runCatching {

        val selected = LocalDate.parse(date)

        (startDate == null || !selected.isBefore(startDate)) &&
                (endDate == null || !selected.isAfter(endDate))

    }.getOrDefault(false)

    val validTime = runCatching {
        LocalTime.parse(time)
    }.isSuccess

    val validCost =
        estimatedCost != null &&
                estimatedCost.isFinite() &&
                estimatedCost >= 0.0

    val isValid =
        title.isNotBlank() &&
                country.isNotBlank() &&
                city.isNotBlank() &&
                validDate &&
                validTime &&
                validCost

    fun showDatePicker() {

        var initial = runCatching {
            LocalDate.parse(date)
        }.getOrElse {
            LocalDate.now()
        }

        if (startDate != null && initial.isBefore(startDate)) {
            initial = startDate
        }

        if (endDate != null && initial.isAfter(endDate)) {
            initial = endDate
        }

        val dialog = DatePickerDialog(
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
        )

        val zone = ZoneId.systemDefault()

        if (startDate != null) {

            dialog.datePicker.minDate = startDate
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
        }

        if (endDate != null) {

            dialog.datePicker.maxDate = endDate
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
        }

        dialog.show()
    }

    fun showTimePicker() {

        val initial = runCatching {
            LocalTime.parse(time)
        }.getOrElse {
            LocalTime.of(9, 0)
        }

        TimePickerDialog(
            context,
            { _, hour, minute ->

                time = String.format(
                    Locale.ROOT,
                    "%02d:%02d",
                    hour,
                    minute
                )
            },
            initial.hour,
            initial.minute,
            true
        ).show()
    }

    Scaffold(
        containerColor = FitnessColors.Background,

        topBar = {

            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) {
                            "Редагування"
                        } else {
                            "Нова точка"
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
                .imePadding()
                .padding(20.dp),

            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Text(
                text = "ПЛАНУВАННЯ МАРШРУТУ",
                color = FitnessColors.Pink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = if (isEditing) {
                    "Редагуй свій маршрут"
                } else {
                    "Куди прямуємо?"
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

            RouteEditorSection(
                title = "МІСЦЕ ПРИЗНАЧЕННЯ"
            ) {

                RouteEditorField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Назва точки",
                    placeholder = "Наприклад, Колізей",
                    enabled = !isSaving
                )

                RouteEditorField(
                    value = country,
                    onValueChange = { country = it },
                    label = "Країна",
                    placeholder = "Італія",
                    enabled = !isSaving
                )

                RouteEditorField(
                    value = city,
                    onValueChange = { city = it },
                    label = "Місто",
                    placeholder = "Рим",
                    enabled = !isSaving
                )
            }

            RouteEditorSection(
                title = "ТИП ТОЧКИ"
            ) {

                Box {

                    OutlinedButton(
                        onClick = { typeExpanded = true },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            text = pointType.label(),
                            color = FitnessColors.Cyan
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = "⌄",
                            color = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = {
                            typeExpanded = false
                        }
                    ) {

                        RoutePointType.entries.forEach { type ->

                            DropdownMenuItem(
                                text = {
                                    Text(type.label())
                                },

                                onClick = {

                                    pointTypeName = type.name

                                    categoryName = when (type) {
                                        RoutePointType.CITY ->
                                            BudgetCategory.EXCURSIONS.name

                                        RoutePointType.ATTRACTION ->
                                            BudgetCategory.EXCURSIONS.name

                                        RoutePointType.ACCOMMODATION ->
                                            BudgetCategory.ACCOMMODATION.name

                                        RoutePointType.TRANSFER ->
                                            BudgetCategory.TRANSPORT.name
                                    }

                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            RouteEditorSection(
                title = "ДАТА ТА ЧАС"
            ) {

                OutlinedButton(
                    onClick = { showDatePicker() },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = "Дата: $date",
                        color = FitnessColors.Cyan
                    )
                }

                OutlinedButton(
                    onClick = { showTimePicker() },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = "Час: $time",
                        color = FitnessColors.Cyan
                    )
                }

                if (
                    trip.startDate.isNotBlank() &&
                    trip.endDate.isNotBlank()
                ) {

                    Text(
                        text = "Період подорожі: " +
                                "${trip.startDate} — ${trip.endDate}",
                        color = FitnessColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }

                if (!validDate) {

                    Text(
                        text = "Дата має входити в період подорожі.",
                        color = FitnessColors.Pink,
                        fontSize = 12.sp
                    )
                }
            }

            RouteEditorSection(
                title = "ЗАПЛАНОВАНИЙ БЮДЖЕТ"
            ) {

                Box {

                    OutlinedButton(
                        onClick = {
                            categoryExpanded = true
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(
                            text = category.label(),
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

                        BudgetCategory.entries.forEach { item ->

                            DropdownMenuItem(
                                text = {
                                    Text(item.label())
                                },

                                onClick = {
                                    categoryName = item.name
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                RouteEditorField(
                    value = costText,

                    onValueChange = { value ->

                        costText = value.filter {
                            it.isDigit() ||
                                    it == '.' ||
                                    it == ','
                        }
                    },

                    label = "Запланована вартість",
                    placeholder = "0",
                    keyboardType = KeyboardType.Decimal,
                    enabled = !isSaving
                )

                Text(
                    text = "Валюта: ${trip.currency}",
                    color = FitnessColors.Green,
                    fontSize = 13.sp
                )

                if (!validCost) {

                    Text(
                        text = "Вкажіть коректну суму.",
                        color = FitnessColors.Pink,
                        fontSize = 12.sp
                    )
                }

                if (
                    estimatedCost != null &&
                    estimatedCost.isFinite() &&
                    estimatedCost > trip.budget
                ) {

                    Text(
                        text = "Вартість цієї точки перевищує " +
                                "загальний бюджет подорожі.",
                        color = FitnessColors.Pink,
                        fontSize = 13.sp
                    )
                }
            }

            RouteEditorSection(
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
                        Text(
                            "Адреса, бронювання, важливі деталі..."
                        )
                    },

                    enabled = !isSaving,

                    modifier = Modifier.fillMaxWidth(),

                    minLines = 3,
                    maxLines = 6,

                    shape = RoundedCornerShape(16.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = FitnessColors.Green,
                        unfocusedBorderColor =
                            FitnessColors.SurfaceElevated,
                        focusedLabelColor = FitnessColors.Green,
                        unfocusedLabelColor =
                            FitnessColors.TextSecondary,
                        cursorColor = FitnessColors.Green
                    )
                )
            }

            Button(
                onClick = {

                    if (isValid && estimatedCost != null) {

                        onSave(
                            title.trim(),
                            country.trim(),
                            city.trim(),
                            date,
                            time,
                            pointType,
                            category,
                            estimatedCost,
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
                            "Додати до маршруту →"
                        },

                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RouteEditorSection(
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
private fun RouteEditorField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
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

        enabled = enabled,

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
            unfocusedBorderColor =
                FitnessColors.SurfaceElevated,
            focusedLabelColor = FitnessColors.Green,
            unfocusedLabelColor =
                FitnessColors.TextSecondary,
            cursorColor = FitnessColors.Green
        )
    )
}