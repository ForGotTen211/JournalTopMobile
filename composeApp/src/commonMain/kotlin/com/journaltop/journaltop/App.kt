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
import kotlinx.datetime.*
import kotlin.time.Duration.Companion.days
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
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface // ← исправлено!
                        )
                    }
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

fun formatDay(date: LocalDateTime): String {
    val day = date.day
    val month = when (date.month) {
        Month.JANUARY -> "янв"
        Month.FEBRUARY -> "фев"
        Month.MARCH -> "мар"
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

fun LocalDateTime.toLocalDate(): LocalDate =
    LocalDate(year, monthNumber, dayOfMonth)

@OptIn(ExperimentalTime::class)
@Composable
fun ScheduleScreen() {
    val today = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    var displayedDate by remember { mutableStateOf(today) }

    val lessonBackgroundColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    displayedDate = (displayedDate.toInstant(TimeZone.currentSystemDefault()) - 1.days)
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                },
                modifier = Modifier.width(72.dp)
            ) {
                Text("<-")
            }

            Text(
                text = formatDay(displayedDate),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = {
                    displayedDate = (displayedDate.toInstant(TimeZone.currentSystemDefault()) + 1.days)
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                },
                modifier = Modifier.width(72.dp)
            ) {
                Text("->")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val lessons = listOf("Алгебра", "Литература", "Биология", "Английский")

        lessons.forEachIndexed { index, lesson ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(color = lessonBackgroundColor)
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

val sampleGrades = mapOf(
    LocalDate(2025, 12, 20) to listOf("Физкультура: 5"),
    LocalDate(2025, 12, 22) to listOf("Алгебра: 5", "Литература: 4"),
    LocalDate(2025, 12, 23) to listOf("Биология: 5", "Английский: 4", "Физика: 3"),
    LocalDate(2025, 12, 24) to listOf("История: 5", "География: 4"),
)

@OptIn(ExperimentalTime::class)
@Composable
fun GradesScreen() {
    val todayInstant = kotlin.time.Clock.System.now()
    val timeZone = TimeZone.currentSystemDefault()
    val todayLocalDateTime = todayInstant.toLocalDateTime(timeZone)
    val todayLocalDate = todayLocalDateTime.toLocalDate()

    var displayedDate by remember { mutableStateOf(todayLocalDateTime) }
    val displayedLocalDate = displayedDate.toLocalDate()

    val canGoForward = displayedLocalDate < todayLocalDate

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    displayedDate = (displayedDate.toInstant(timeZone) - 1.days)
                        .toLocalDateTime(timeZone)
                },
                modifier = Modifier.width(72.dp)
            ) {
                Text("<-")
            }

            Text(
                text = formatDay(displayedDate),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = {
                    if (canGoForward) {
                        displayedDate = (displayedDate.toInstant(timeZone) + 1.days)
                            .toLocalDateTime(timeZone)
                    }
                },
                enabled = canGoForward,
                modifier = Modifier.width(72.dp)
            ) {
                Text("->")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val gradesForDay = sampleGrades[displayedLocalDate] ?: emptyList()

        if (gradesForDay.isEmpty()) {
            Text(
                text = "Оценок нет",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        } else {
            gradesForDay.forEachIndexed { index, grade ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = grade,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (index < gradesForDay.lastIndex) Spacer(Modifier.height(6.dp))
            }
        }
    }
}