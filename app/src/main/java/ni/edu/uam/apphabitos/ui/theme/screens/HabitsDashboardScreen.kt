package ni.edu.uam.apphabitos.ui.theme.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ni.edu.uam.apphabitos.model.Habit
import ni.edu.uam.apphabitos.model.HabitCategory
import ni.edu.uam.apphabitos.ui.theme.AppHabitosTheme
import ni.edu.uam.apphabitos.ui.theme.HealthColor
import ni.edu.uam.apphabitos.ui.theme.StudyColor
import ni.edu.uam.apphabitos.ui.theme.WorkColor
import kotlin.math.roundToInt

@Composable
fun HabitsDashboardScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    val habits = remember { mutableStateListOf<Habit>() }

    var nameInput by remember { mutableStateOf("") }
    var savedName by remember { mutableStateOf("") }

    var showHabitForm by remember { mutableStateOf(false) }
    var habitTitleInput by remember { mutableStateOf("") }
    var habitGoalInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(HabitCategory.SALUD) }

    val completedCount = habits.count { it.completed }
    val progress = if (habits.isEmpty()) 0f else completedCount.toFloat() / habits.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        label = "progress_animation"
    )

    val days = listOf("L", "M", "X", "J", "V", "S", "D")
    val completedDays = (animatedProgress * 7).roundToInt().coerceIn(0, 7)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                HeaderSection(
                    displayName = savedName,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode
                )
            }

            item {
                NameSection(
                    nameInput = nameInput,
                    onNameChange = { nameInput = it },
                    onSaveName = {
                        if (nameInput.trim().isNotEmpty()) {
                            savedName = nameInput.trim()
                        }
                    }
                )
            }

            item {
                ProgressCard(
                    progress = animatedProgress,
                    completedCount = completedCount,
                    totalHabits = habits.size
                )
            }

            item {
                AddHabitSection(
                    isVisible = showHabitForm,
                    habitTitle = habitTitleInput,
                    onHabitTitleChange = { habitTitleInput = it },
                    habitGoal = habitGoalInput,
                    onHabitGoalChange = { habitGoalInput = it },
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    onAddHabit = {
                        val title = habitTitleInput.trim()
                        val goal = habitGoalInput.trim()

                        if (title.isNotEmpty()) {
                            habits.add(
                                Habit(
                                    title = title,
                                    goal = if (goal.isEmpty()) "Sin meta definida" else goal,
                                    category = selectedCategory,
                                    completed = false
                                )
                            )
                            habitTitleInput = ""
                            habitGoalInput = ""
                            selectedCategory = HabitCategory.SALUD
                            showHabitForm = false
                        }
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tus hábitos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    TextButton(onClick = { showHabitForm = !showHabitForm }) {
                        Text(if (showHabitForm) "Cerrar" else "Agregar")
                    }
                }
            }

            if (habits.isEmpty()) {
                item {
                    EmptyHabitsCard(
                        onShowForm = {
                            showHabitForm = true
                        }
                    )
                }
            } else {
                itemsIndexed(habits) { index, habit ->
                    HabitRow(
                        habit = habit,
                        onCheckedChange = { checked ->
                            habits[index] = habit.copy(completed = checked)
                        },
                        onDelete = {
                            habits.removeAt(index)
                        }
                    )
                }
            }

            item {
                WeeklySummary(
                    days = days,
                    completedDays = completedDays
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiary)
                .clickable {
                    showHabitForm = !showHabitForm
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun HeaderSection(
    displayName: String,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = if (displayName.isBlank()) "Bienvenido 👋" else "Hola, $displayName 👋",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Personaliza tu dashboard y organiza tus hábitos diarios",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "🔔",
                fontSize = 26.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDarkMode) "Oscuro" else "Claro",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(6.dp))

                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onToggleDarkMode() }
                )
            }
        }
    }
}

@Composable
fun NameSection(
    nameInput: String,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = "Tu nombre",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = onNameChange,
                label = { Text("Escribe tu nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSaveName,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar nombre")
            }
        }
    }
}

@Composable
fun ProgressCard(
    progress: Float,
    completedCount: Int,
    totalHabits: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = "Progreso de hoy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${(progress * 100).roundToInt()}%",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$completedCount de $totalHabits hábitos completos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
fun AddHabitSection(
    isVisible: Boolean,
    habitTitle: String,
    onHabitTitleChange: (String) -> Unit,
    habitGoal: String,
    onHabitGoalChange: (String) -> Unit,
    selectedCategory: HabitCategory,
    onCategorySelected: (HabitCategory) -> Unit,
    onAddHabit: () -> Unit
) {
    if (!isVisible) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = "Agregar hábito",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = habitTitle,
                onValueChange = onHabitTitleChange,
                label = { Text("Nombre del hábito") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = habitGoal,
                onValueChange = onHabitGoalChange,
                label = { Text("Meta u hora") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Categoría",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            CategorySelector(
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onAddHabit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar hábito")
            }
        }
    }
}

@Composable
fun CategorySelector(
    selectedCategory: HabitCategory,
    onCategorySelected: (HabitCategory) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitCategory.entries.forEach { category ->
            val color = when (category) {
                HabitCategory.SALUD -> HealthColor
                HabitCategory.ESTUDIO -> StudyColor
                HabitCategory.TRABAJO -> WorkColor
            }

            val isSelected = selectedCategory == category

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSelected) color.copy(alpha = 0.55f)
                        else color.copy(alpha = 0.20f)
                    )
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = category.label,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun EmptyHabitsCard(
    onShowForm: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Aún no has agregado hábitos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Presiona el botón Agregar o el botón + para crear tu primer hábito",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = onShowForm) {
                Text("Agregar primer hábito")
            }
        }
    }
}

@Composable
fun HabitRow(
    habit: Habit,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val animatedBackground by animateColorAsState(
        targetValue = if (habit.completed) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "habit_background"
    )

    val animatedTextColor by animateColorAsState(
        targetValue = if (habit.completed) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "habit_text"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(animatedBackground)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = habit.completed,
            onCheckedChange = onCheckedChange
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = animatedTextColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = habit.goal,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            CategoryChip(category = habit.category)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = if (habit.completed) "Hecho" else "Pendiente",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (habit.completed) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                }
            )

            TextButton(onClick = onDelete) {
                Text("Eliminar")
            }
        }
    }
}

@Composable
fun CategoryChip(category: HabitCategory) {
    val chipColor = when (category) {
        HabitCategory.SALUD -> HealthColor
        HabitCategory.ESTUDIO -> StudyColor
        HabitCategory.TRABAJO -> WorkColor
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(chipColor.copy(alpha = 0.25f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = category.label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun WeeklySummary(
    days: List<String>,
    completedDays: Int
) {
    Column {
        Text(
            text = "Resumen semanal",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEachIndexed { index, day ->
                val completed = index < completedDays

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (completed) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HabitsDashboardScreenPreview() {
    AppHabitosTheme {
        Surface {
            HabitsDashboardScreen(
                isDarkMode = false,
                onToggleDarkMode = {}
            )
        }
    }
}