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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplannerapp.ui.theme.FitnessColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(
    onBack: () -> Unit,
    onCreateTrip: (
        name: String,
        country: String,
        city: String,
        startDate: String,
        endDate: String,
        currency: String,
        budget: Double
    ) -> Unit,
    template: Trip? = null
) {
    val context = LocalContext.current

    var name by rememberSaveable(template?.id) {
        mutableStateOf(
            if (template != null) {
                "Подорож до ${template.destination.city}"
            } else {
                ""
            }
        )
    }

    var country by rememberSaveable(template?.id) {
        mutableStateOf(template?.destination?.country ?: "")
    }

    var city by rememberSaveable(template?.id) {
        mutableStateOf(template?.destination?.city ?: "")
    }

    var startDate by rememberSaveable(template?.id) {
        mutableStateOf("")
    }

    var endDate by rememberSaveable(template?.id) {
        mutableStateOf("")
    }

    var currency by rememberSaveable(template?.id) {
        mutableStateOf(template?.currency ?: "EUR")
    }

    var budgetText by rememberSaveable(template?.id) {
        mutableStateOf(
            template?.budget?.let {
                if (it % 1.0 == 0.0) {
                    it.toLong().toString()
                } else {
                    it.toString()
                }
            } ?: ""
        )
    }

    var currencyExpanded by remember {
        mutableStateOf(false)
    }

    val budget = budgetText
        .replace(',', '.')
        .toDoubleOrNull()

    val datesValid = remember(startDate, endDate) {
        try {
            startDate.isNotBlank() &&
                    endDate.isNotBlank() &&
                    !LocalDate.parse(endDate)
                        .isBefore(LocalDate.parse(startDate))
        } catch (_: Exception) {
            false
        }
    }

    val isValid =
        name.isNotBlank() &&
                country.isNotBlank() &&
                city.isNotBlank() &&
                datesValid &&
                budget != null &&
                budget > 0.0 &&
                budget.isFinite()

    fun showDatePicker(
        currentValue: String,
        onSelected: (String) -> Unit
    ) {
        val initialDate = try {
            LocalDate.parse(currentValue)
        } catch (_: Exception) {
            LocalDate.now()
        }

        DatePickerDialog(
            context,
            { _, year, month, day ->

                val selectedDate = LocalDate.of(
                    year,
                    month + 1,
                    day
                )

                onSelected(
                    selectedDate.format(
                        DateTimeFormatter.ISO_LOCAL_DATE
                    )
                )
            },
            initialDate.year,
            initialDate.monthValue - 1,
            initialDate.dayOfMonth
        ).show()
    }

    Scaffold(
        containerColor = FitnessColors.Background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (template != null) {
                            "Нова подорож із шаблону"
                        } else {
                            "Нова подорож"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {
                    TextButton(onClick = onBack) {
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
                text = if (template != null) {
                    "ТВОЯ НОВА ПРИГОДА"
                } else {
                    "ПЛАНУЙ СВОЮ ПРИГОДУ"
                },
                color = FitnessColors.Green,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = if (template != null) {
                    "Зроби її своєю"
                } else {
                    "Куди вирушаємо?"
                },
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (template != null) {
                    "Ми заповнили основну інформацію. " +
                            "Обери дати та налаштуй бюджет під себе."
                } else {
                    "Вкажи напрямок, дати та бюджет. " +
                            "Детальний маршрут можна буде створити пізніше."
                },
                color = FitnessColors.TextSecondary,
                fontSize = 14.sp
            )

            if (template != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                            text = "ОБРАНИЙ НАПРЯМОК",
                            color = FitnessColors.Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = template.destination.city,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = template.destination.country,
                            color = FitnessColors.TextSecondary,
                            fontSize = 14.sp
                        )

                        Text(
                            text = "Приклад бюджету: " +
                                    "${template.budget.toInt()} " +
                                    template.currency.currencySymbol(),
                            color = FitnessColors.Green,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            CreateTripSection("ОСНОВНА ІНФОРМАЦІЯ") {

                CreateTripTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Назва подорожі",
                    placeholder = "Наприклад, Літня Європа"
                )

                CreateTripTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = "Країна",
                    placeholder = "Наприклад, Італія"
                )

                CreateTripTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = "Місто",
                    placeholder = "Наприклад, Рим"
                )
            }

            CreateTripSection("ДАТИ ПОДОРОЖІ") {

                OutlinedButton(
                    onClick = {
                        showDatePicker(startDate) {
                            startDate = it
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = if (startDate.isBlank()) {
                            "Обрати дату початку"
                        } else {
                            "Початок: $startDate"
                        },
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = {
                        showDatePicker(endDate) {
                            endDate = it
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = if (endDate.isBlank()) {
                            "Обрати дату завершення"
                        } else {
                            "Завершення: $endDate"
                        },
                        color = Color.White
                    )
                }

                if (
                    startDate.isNotBlank() &&
                    endDate.isNotBlank() &&
                    !datesValid
                ) {

                    Text(
                        text = "Дата завершення не може бути раніше початку.",
                        color = FitnessColors.Pink,
                        fontSize = 13.sp
                    )
                }
            }

            CreateTripSection("БЮДЖЕТ ПОДОРОЖІ") {

                Text(
                    text = "Валюта",
                    color = FitnessColors.TextSecondary,
                    fontSize = 13.sp
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            currencyExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = currency,
                            color = FitnessColors.Green,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = "⌄",
                            color = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = currencyExpanded,
                        onDismissRequest = {
                            currencyExpanded = false
                        }
                    ) {

                        listOf(
                            "EUR",
                            "USD",
                            "UAH"
                        ).forEach { option ->

                            DropdownMenuItem(
                                text = {
                                    Text(option)
                                },

                                onClick = {
                                    currency = option
                                    currencyExpanded = false
                                }
                            )
                        }
                    }
                }

                CreateTripTextField(
                    value = budgetText,

                    onValueChange = { newValue ->
                        budgetText = newValue.filter {
                            it.isDigit() ||
                                    it == '.' ||
                                    it == ','
                        }
                    },

                    label = "Загальний бюджет",
                    placeholder = "Наприклад, 1500",
                    keyboardType = KeyboardType.Decimal
                )

                Text(
                    text = "Це загальний ліміт витрат. " +
                            "Планові суми за категоріями будуть " +
                            "розраховані з точок маршруту.",
                    color = FitnessColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = {

                    if (isValid && budget != null) {

                        onCreateTrip(
                            name.trim(),
                            country.trim(),
                            city.trim(),
                            startDate,
                            endDate,
                            currency,
                            budget
                        )
                    }
                },

                enabled = isValid,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),

                shape = RoundedCornerShape(20.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = FitnessColors.Green,
                    contentColor = Color.Black
                )
            ) {

                Text(
                    text = if (template != null) {
                        "Створити власну подорож →"
                    } else {
                        "Створити подорож →"
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CreateTripSection(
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
private fun CreateTripTextField(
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