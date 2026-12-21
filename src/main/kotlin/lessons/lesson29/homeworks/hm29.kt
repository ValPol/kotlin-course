import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File

data class Employee(
    val name: String,
    val isEmployed: Boolean,
    val birthDate: String,
    val position: CharacterTypes,
    val subordinates: List<Employee> = emptyList()
)

enum class CharacterTypes {
    CTO, UX_UI, CRM, FRONTEND_DEV, TEAM_LEAD, BACKEND_DEV, PM, SYSADMIN, QA
}

// Вспомогательная функция, чтобы не повторять одни и те же поля
private fun employee(
    name: String,
    position: CharacterTypes,
    birthDate: String = "1990-01-01",
    isEmployed: Boolean = true,
    subordinates: List<Employee> = emptyList()
): Employee = Employee(name, isEmployed, birthDate, position, subordinates)

val frontendTeamLead = employee(
    name = "Alice",
    position = CharacterTypes.TEAM_LEAD,
    birthDate = "1990-03-12",
    subordinates = listOf(
        employee("Bob", CharacterTypes.UX_UI, "1995-06-21"),
        employee("Charlie", CharacterTypes.FRONTEND_DEV, "1993-11-02"),
        employee("Diana", CharacterTypes.QA, "1996-01-17")
    )
)

val backendTeamLead = employee(
    name = "Ethan",
    position = CharacterTypes.TEAM_LEAD,
    birthDate = "1988-09-08",
    subordinates = listOf(
        employee("Frank", CharacterTypes.BACKEND_DEV, "1992-04-30"),
        employee("Grace", CharacterTypes.BACKEND_DEV, "1994-07-14"),
        employee("Helen", CharacterTypes.QA, "1991-12-05"),
        employee("Ivan", CharacterTypes.SYSADMIN, "1989-02-19")
    )
)

val projectManager = employee(
    name = "Michael",
    position = CharacterTypes.PM,
    birthDate = "1987-05-10",
    subordinates = listOf(frontendTeamLead, backendTeamLead)
)

val crmManager = employee(
    name = "Sophia",
    position = CharacterTypes.CRM,
    birthDate = "1991-08-23"
)

val cto = employee(
    name = "Oliver",
    position = CharacterTypes.CTO,
    birthDate = "1985-01-01",
    subordinates = listOf(projectManager, crmManager)
)

fun serializeCtoToFile() {
    val gson = GsonBuilder().setPrettyPrinting().create()
    val jsonText = gson.toJson(cto)
    File("structure.json").writeText(jsonText)
    println("CTO успешно сериализован и сохранён в structure.json")
}

fun readCtoAndPrintReport() {
    val gson = Gson()
    val json = File("structure.json").readText()

    val restoredCto = gson.fromJson(json, Employee::class.java)
    println("Десериализованный объект CTO: $restoredCto")

    val allEmployees = collectAllEmployees(restoredCto)
    val groupedByPosition = allEmployees.groupBy { it.position }

    println("\nОтчёт по должностям:")
    groupedByPosition.forEach { (position, employees) ->
        val names = employees.joinToString(", ") { it.name }
        println("$position: $names")
    }
}

// Рекурсивно собирает всех сотрудников в плоский список:
// сам сотрудник + все его подчинённые (и их подчинённые, и так далее)
fun collectAllEmployees(employee: Employee): List<Employee> {
    return listOf(employee) + employee.subordinates.flatMap { collectAllEmployees(it) }
}

fun main() {
    serializeCtoToFile()
    readCtoAndPrintReport()
}