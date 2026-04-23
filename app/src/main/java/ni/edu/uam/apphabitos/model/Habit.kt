package ni.edu.uam.apphabitos.model

enum class HabitCategory(val label: String) {
    SALUD("Salud"),
    ESTUDIO("Estudio"),
    TRABAJO("Trabajo")
}

data class Habit(
    val title: String,
    val goal: String,
    val category: HabitCategory,
    val completed: Boolean = false
)