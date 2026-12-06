package com.example.travelplannerapp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplannerapp.ui.theme.FitnessColors
import kotlin.math.roundToInt

private val NeonPurple = Color(0xFFBF5AF2)

private data class ExpenseCategoryPreview(
    val name: String,
    val percentage: Float,
    val color: Color
)

private val previewCategories = listOf(
    ExpenseCategoryPreview(
        "Транспорт",
        0.20f,
        FitnessColors.Pink
    ),
    ExpenseCategoryPreview(
        "Житло та харчування",
        0.70f,
        FitnessColors.Green
    ),
    ExpenseCategoryPreview(
        "Екскурсії",
        0.10f,
        FitnessColors.Cyan
    )
)

@Composable
fun DashboardExtras(
    trips: List<Trip>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {

        DashboardSectionTitle(
            title = "Активність",
            subtitle = "Фінансовий огляд подорожей"
        )

        FinancialActivityCard(trips)

        CategoryPreviewCard()

        DashboardSectionTitle(
            title = "Відкривай світ",
            subtitle = "Цікаві факти про країни"
        )

        CountryFactsSection()
    }
}

@Composable
private fun DashboardSectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = FitnessColors.TextSecondary
        )
    }
}

@Composable
private fun FinancialActivityCard(
    trips: List<Trip>
) {
    val totalBudget = trips.sumOf { it.budget }
    val totalSpent = trips.sumOf { trip ->
        trip.expenses.sumOf { it.amount }
    }

    val remaining = totalBudget - totalSpent

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ФІНАНСОВА АКТИВНІСТЬ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = FitnessColors.TextSecondary
                )

                Text(
                    text = "●",
                    fontSize = 20.sp,
                    color = NeonPurple
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "${totalSpent.roundToInt()} €",
                fontSize = 43.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Витрачено за всі подорожі",
                fontSize = 13.sp,
                color = FitnessColors.TextSecondary
            )

            Spacer(Modifier.height(22.dp))

            val progress = if (totalBudget > 0) {
                (totalSpent / totalBudget)
                    .toFloat()
                    .coerceIn(0f, 1f)
            } else {
                0f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        FitnessColors.SurfaceElevated,
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    FitnessColors.Pink,
                                    NeonPurple
                                )
                            ),
                            RoundedCornerShape(20.dp)
                        )
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FinancialValue(
                    label = "Загальний бюджет",
                    value = "${totalBudget.roundToInt()} €",
                    color = Color.White
                )

                FinancialValue(
                    label = "Залишок",
                    value = "${remaining.roundToInt()} €",
                    color = if (remaining < 0) {
                        FitnessColors.Pink
                    } else {
                        FitnessColors.Green
                    }
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Дані всіх збережених подорожей",
                fontSize = 11.sp,
                color = FitnessColors.TextSecondary
            )
        }
    }
}

@Composable
private fun FinancialValue(
    label: String,
    value: String,
    color: Color
) {
    Column {
        Text(
            text = label,
            fontSize = 11.sp,
            color = FitnessColors.TextSecondary
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun CategoryPreviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {

            Text(
                text = "Структура витрат",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = "Демо-розподіл за категоріями",
                fontSize = 12.sp,
                color = FitnessColors.TextSecondary
            )

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(17.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                previewCategories.forEach { category ->

                    Box(
                        modifier = Modifier
                            .weight(category.percentage)
                            .fillMaxHeight()
                            .background(
                                category.color,
                                RoundedCornerShape(6.dp)
                            )
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            previewCategories.forEach { category ->

                CategoryRow(category)

                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun CategoryRow(
    category: ExpenseCategoryPreview
) {
    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(11.dp)
                    .background(
                        category.color,
                        RoundedCornerShape(4.dp)
                    )
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = category.name,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                color = Color.White
            )

            Text(
                text = "${(category.percentage * 100).roundToInt()}%",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = category.color
            )
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(
                    FitnessColors.SurfaceElevated,
                    RoundedCornerShape(10.dp)
                )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth(category.percentage)
                    .fillMaxHeight()
                    .background(
                        category.color,
                        RoundedCornerShape(10.dp)
                    )
            )
        }
    }
}

private data class CountryFact(
    val country: String,
    val city: String,
    val fact: String,
    val colors: List<Color>,
    val accent: Color
)

private val countryFacts = listOf(
    CountryFact(
        country = "ФРАНЦІЯ",
        city = "Paris",
        fact = "Лувр спочатку був середньовічною фортецею.",
        colors = listOf(
            Color(0xFF341B54),
            Color(0xFF111025),
            Color(0xFF08070E)
        ),
        accent = NeonPurple
    ),
    CountryFact(
        country = "ІТАЛІЯ",
        city = "Rome",
        fact = "Купол Пантеону зберігся з часів Стародавнього Риму.",
        colors = listOf(
            Color(0xFF533123),
            Color(0xFF271824),
            Color(0xFF100D13)
        ),
        accent = FitnessColors.Orange
    ),
    CountryFact(
        country = "ЧЕХІЯ",
        city = "Prague",
        fact = "Празький астрономічний годинник встановили у 1410 році.",
        colors = listOf(
            Color(0xFF123E46),
            Color(0xFF10212D),
            Color(0xFF080F19)
        ),
        accent = FitnessColors.Cyan
    )
)

@Composable
private fun CountryFactsSection() {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(end = 20.dp)
    ) {
        items(countryFacts) { fact ->
            CountryFactCard(fact)
        }
    }
}

@Composable
private fun CountryFactCard(
    fact: CountryFact
) {
    Box(
        modifier = Modifier
            .width(265.dp)
            .height(235.dp)
            .background(
                brush = Brush.linearGradient(fact.colors),
                shape = RoundedCornerShape(26.dp)
            )
    ) {

        // Декоративна абстрактна композиція
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val cx = size.width * 0.76f
            val cy = size.height * 0.36f
            val radius = size.width * 0.28f

            drawCircle(
                color = fact.accent.copy(alpha = 0.13f),
                radius = radius * 1.45f,
                center = Offset(cx, cy)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        fact.accent.copy(alpha = 0.85f),
                        fact.accent.copy(alpha = 0.1f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )

            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = radius * 0.75f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )

            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = radius * 1.12f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )

            drawRect(
                color = fact.accent.copy(alpha = 0.13f),
                topLeft = Offset(
                    size.width * 0.08f,
                    size.height * 0.67f
                ),
                size = Size(
                    size.width * 0.85f,
                    2.dp.toPx()
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = fact.country,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.75f)
            )

            Column {

                Text(
                    text = fact.city,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(9.dp))

                Text(
                    text = fact.fact,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}