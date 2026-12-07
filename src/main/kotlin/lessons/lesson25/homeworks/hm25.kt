// ============================================================
// Задание 1: timeTracker — измерение времени выполнения функции
// ============================================================

fun <T> timeTracker(block: () -> T): Long {
    val start = System.currentTimeMillis()
    block()
    return System.currentTimeMillis() - start
}

// ============================================================
// Классы для заданий со scope-функциями
// ============================================================

class Person(val name: String, val age: Int) {
    var email: String = ""

    fun printInfo() {
        with(this) {
            println(
                """
                |─────────────────────────
                | Персон: $name
                | Возраст: $age
                | Почта:  ${email.ifEmpty { "не указана" }}
                |─────────────────────────
                """.trimMargin()
            )
        }
    }
}

class Employee(val name: String, val age: Int, val position: String) {
    var email: String = ""
    var department: String = "General"

    override fun toString(): String =
        "Employee(name='$name', age=$age, position='$position', " +
                "email='${email.ifEmpty { "-" }}', department='$department')"
}

// ============================================================
// Задание 2: apply — инициализация объекта Employee
// ============================================================

val developer = Employee("Анна", 28, "Developer").apply {
    email = "anna@company.com"
    department = "IT"
}

// ============================================================
// Задание 3: with для красивой печати + also для логирования
// ============================================================

val marie = Person("Мария", 34).also {
    it.email = "maria@company.com"
    it.printInfo()
}

// ============================================================
// Задание 4: with — преобразование Person в Employee
// ============================================================

fun personToEmployeeWith(person: Person, position: String): Employee =
    with(person) {
        Employee(name, age, position).apply { email = this@with.email }
    }

// ============================================================
// Задание 5: run — то же преобразование
// ============================================================

fun personToEmployeeRun(person: Person, position: String): Employee =
    person.run {
        Employee(name, age, position).apply { email = this@run.email }
    }

// ============================================================
// Задание 6: let — безопасное преобразование nullable Person
// ============================================================

fun Person?.toEmployee(position: String): Employee? =
    this?.let { Employee(it.name, it.age, position).apply { email = it.email } }

// ============================================================
// Main
// ============================================================

fun main() {
    println("=== Задание 1: timeTracker ===")

    val myFunction = {
        val list = List(2_000_000) { (0..10_000).random() }
        list.sorted()
    }

    try {
        val durationMs = timeTracker(myFunction)
        println("Время выполнения: $durationMs мс")
    } catch (e: OutOfMemoryError) {
        println("Не хватило памяти. Уменьшите размер списка до 1_000_000.")
    }

    println("\n=== Задание 2: apply ===")
    println(developer)

    println("\n=== Задание 3: with + also ===")
    // Печать уже произошла при создании marie выше,
    // повторим для наглядности:
    marie.printInfo()

    println("\n=== Задания 4 и 5: with и run ===")
    val person = Person("Игорь", 41).apply { email = "igor@company.com" }
    println(personToEmployeeWith(person, "Team Lead"))
    println(personToEmployeeRun(person, "Team Lead"))

    println("\n=== Задание 6: let ===")
    println(person.toEmployee("QA"))
    val nobody: Person? = null
    println("Результат для null: ${nobody.toEmployee("QA")}")
}
