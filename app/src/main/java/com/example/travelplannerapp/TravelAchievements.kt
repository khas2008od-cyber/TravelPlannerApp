package com.example.travelplannerapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelplannerapp.ui.theme.FitnessColors
import kotlin.math.roundToInt

private val AchievementPurple = Color(0xFFBF5AF2)

@Composable
fun TravelAchievements(
    trips: List<Trip>,
    modifier: Modifier = Modifier
) {
    val completedTrips = trips.filter {
        it.status == TripStatus.COMPLETED
    }

    val countries = completedTrips
        .map { it.destination.country.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .distinct()
        .size

    val totalTrips = trips.size

    // Враховуємо лише завершені подорожі.
    val totalSaved = completedTrips.sumOf { trip ->
        val spent = trip.expenses.sumOf { it.amount }
        (trip.budget - spent).coerceAtLeast(0.0)
    }

    val totalBudget = completedTrips.sumOf { it.budget }
    val totalSpent = completedTrips.sumOf { trip ->
        trip.expenses.sumOf { it.amount }
    }

    val travelStyle = when {
        completedTrips.isEmpty() ->
            "Майбутній дослідник"

        totalBudget > 0 && totalSpent <= totalBudget * 0.8 ->
            "Майстер бюджету"

        totalBudget > 0 && totalSpent <= totalBudget ->
            "Розумний мандрівник"

        else ->
            "Любитель пригод"
    }

    val styleDescription = when (travelStyle) {
        "Майбутній дослідник" ->
            "Твої найцікавіші подорожі ще попереду."

        "Майстер бюджету" ->
            "Ти витрачаєш менше запланованого та зберігаєш запас коштів."

        "Розумний мандрівник" ->
            "Ти добре плануєш витрати та вкладаєшся у свій бюджет."

        else ->
            "Твої подорожі насичені враженнями. Переглянь витрати, щоб краще планувати бюджет."
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        Text(
            text = "Твої досягнення",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Твоя історія подорожей у цифрах",
            fontSize = 13.sp,
            color = FitnessColors.TextSecondary
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            AchievementCard(
                title = "КРАЇНИ",
                value = countries.toString(),
                subtitle = "Завершені",
                color = FitnessColors.Cyan,
                modifier = Modifier.weight(1f)
            )

            AchievementCard(
                title = "ПОЇЗДКИ",
                value = totalTrips.toString(),
                subtitle = "Усього",
                color = FitnessColors.Green,
                modifier = Modifier.weight(1f)
            )

            AchievementCard(
                title = "ЕКОНОМІЯ",
                value = "${totalSaved.roundToInt()} €",
                subtitle = "За планом",
                color = AchievementPurple,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                AchievementPurple,
                                RoundedCornerShape(50)
                            )
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = "ТВІЙ СТИЛЬ ПОДОРОЖЕЙ",
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = FitnessColors.TextSecondary
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = travelStyle,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = AchievementPurple
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = styleDescription,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun AchievementCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(135.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = FitnessColors.Surface
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = title,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Bold,
                color = FitnessColors.TextSecondary,
                maxLines = 1
            )

            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = FitnessColors.TextSecondary
            )
        }
    }
}