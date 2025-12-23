package com.journaltop.journaltop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.journaltop.journaltop.ui.theme.AppTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlin.time.ExperimentalTime

@Composable
fun App() {
    var authenticated by remember { mutableStateOf(false) }
    AppTheme {
        if (!authenticated) {
            LoginScreen(onLoginSuccess = { authenticated = true })
        } else {
            MainScreen()
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text("Логин") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onLoginSuccess) {
            Text("Войти!")
        }
    }
}

@Composable
fun MainScreen() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Расписание", "Оценки")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> ScheduleScreen()
            1 -> GradesScreen()
        }
    }
}

// Форматирование даты: "Вт, 23 дек"
fun formatDay(date: LocalDate): String {
    val day = date.day
    val month = when (date.month) {
        Month.JANUARY -> "янв"
        Month.FEBRUARY -> "фев"
        Month.MARCH    -> "мар"
        Month.APRIL -> "апр"
        Month.MAY -> "май"
        Month.JUNE -> "июн"
        Month.JULY -> "июл"
        Month.AUGUST -> "авг"
        Month.SEPTEMBER -> "сен"
        Month.OCTOBER -> "окт"
        Month.NOVEMBER -> "ноя"
        Month.DECEMBER -> "дек"
    }
    val weekday = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "Пн"
        DayOfWeek.TUESDAY -> "Вт"
        DayOfWeek.WEDNESDAY -> "Ср"
        DayOfWeek.THURSDAY -> "Чт"
        DayOfWeek.FRIDAY -> "Пт"
        DayOfWeek.SATURDAY -> "Сб"
        DayOfWeek.SUNDAY -> "Вс"
    }
    return "$weekday, $day $month"
}

@OptIn(ExperimentalTime::class)
@Composable
fun ScheduleScreen() {
    val today = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    var displayedDate by remember { mutableStateOf(today) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Панель навигации по дням
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { displayedDate = displayedDate.minus(kotlinx.datetime.Period(days = 1)) },
                modifier = Modifier.width(60.dp)
            ) {
                Text("←")
            }

            Text(
                text = formatDay(displayedDate),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = { displayedDate = displayedDate.plus(kotlinx.datetime.Period(days = 1)) },
                modifier = Modifier.width(60.dp)
            ) {
                Text("→")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Уроки
        val lessons = listOf("Алгебра", "Литература", "Биология", "Английский")
        val baseColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)

        lessons.forEachIndexed { index, lesson ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        color = baseColor.copy(alpha = (baseColor.alpha + index * 0.08f).coerceAtMost(0.4f))
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${index + 1}. $lesson",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (index < lessons.lastIndex) Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
fun GradesScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Оценки", style = MaterialTheme.typography.headlineMedium)
    }
}