package com.example.db

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.db.ui.theme.DiaryColors
import com.example.db.ui.theme.DiaryTextStyles
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDiaryScreen(dao: WorkoutDao) {
    val scope = rememberCoroutineScope()

    val exercises by dao.getAllExercises().collectAsState(initial = emptyList())
    val workouts by dao.getAllWorkouts().collectAsState(initial = emptyList())
    var selectedWorkout by remember { mutableStateOf<WorkoutEntity?>(null) }

    LaunchedEffect(workouts) {
        if (selectedWorkout == null || workouts.none { it.id == selectedWorkout?.id }) {
            selectedWorkout = workouts.firstOrNull()
        }
    }

    val sets by remember(selectedWorkout) {
        selectedWorkout?.let { dao.getSetsForWorkout(it.id) } ?: flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    LaunchedEffect(exercises.isEmpty()) {
        if (exercises.isEmpty()) {
            dao.insertExercise(ExerciseEntity(name = "Жим лёжа", muscleGroup = "Грудь"))
            dao.insertExercise(ExerciseEntity(name = "Приседания", muscleGroup = "Ноги"))
            dao.insertExercise(ExerciseEntity(name = "Подтягивания", muscleGroup = "Спина"))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Дневник тренировок (Room)",
                        style = DiaryTextStyles.ScreenTitle,
                        color = DiaryColors.TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DiaryColors.Background)
            )
        },
        containerColor = DiaryColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DiaryColors.Background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            val title = "Тренировка #${workouts.size + 1}"
                            val newId = dao.insertWorkout(
                                WorkoutEntity(date = "2026-12-14", notes = title)
                            )
                            selectedWorkout = WorkoutEntity(id = newId, date = "2026-12-14", notes = title)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiaryColors.Primary,
                        contentColor = DiaryColors.OnPrimary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Тренировка", style = DiaryTextStyles.ButtonLabel)
                }

                Button(
                    onClick = {
                        val workout = selectedWorkout ?: return@Button
                        val exercise = exercises.randomOrNull() ?: return@Button
                        scope.launch {
                            dao.insertSet(
                                WorkoutSetEntity(
                                    workoutId = workout.id,
                                    exerciseId = exercise.id,
                                    weight = (40..100 step 5).toList().random().toDouble(),
                                    reps = (8..12).random()
                                )
                            )
                        }
                    },
                    enabled = selectedWorkout != null && exercises.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiaryColors.Primary,
                        contentColor = DiaryColors.OnPrimary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Подход", style = DiaryTextStyles.ButtonLabel)
                }
            }

            Text(
                text = "Тренировки (${workouts.size}):",
                style = DiaryTextStyles.SectionHeader,
                color = DiaryColors.TextPrimary
            )

            workouts.forEach { workout ->
                val isSelected = workout.id == selectedWorkout?.id
                Card(
                    onClick = { selectedWorkout = workout },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DiaryColors.CardSelected else DiaryColors.CardDefault
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${workout.date} — ${workout.notes ?: "Без заметки"}",
                                style = DiaryTextStyles.CardTitle,
                                color = DiaryColors.TextPrimary
                            )
                            Text(
                                text = "ID: ${workout.id}",
                                style = DiaryTextStyles.CardSubtitle,
                                color = DiaryColors.TextSecondary
                            )
                        }
                        TextButton(onClick = {
                            scope.launch { dao.deleteWorkout(workout) }
                        }) {
                            Text(
                                text = "Удалить",
                                style = DiaryTextStyles.ButtonLabel,
                                color = DiaryColors.DeleteText
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = DiaryColors.Divider)

            Text(
                text = selectedWorkout?.let { "Подходы для тренировки #${it.id}:" } ?: "Выберите или создайте тренировку",
                style = DiaryTextStyles.SectionHeader,
                color = DiaryColors.TextPrimary
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(sets) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DiaryColors.CardDefault),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = item.exerciseName,
                                    style = DiaryTextStyles.CardTitle,
                                    color = DiaryColors.TextPrimary
                                )
                                Text(
                                    text = item.muscleGroup,
                                    style = DiaryTextStyles.CardSubtitle,
                                    color = DiaryColors.TextSecondary
                                )
                            }
                            Text(
                                text = "${item.weight} кг × ${item.reps} повт.",
                                style = DiaryTextStyles.AccentValue,
                                color = DiaryColors.Primary
                            )
                        }
                    }
                }
            }
        }
    }
}
