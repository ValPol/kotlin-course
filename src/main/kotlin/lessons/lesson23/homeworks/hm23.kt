package lessons.lesson23.homeworks

fun main() {
    // --- Блок 1: среднее арифметическое чётных чисел ---

    println("=== Среднее арифметическое чётных чисел ===")

    check("averageOfEvensTyped [1..6]", { averageOfEvensTyped(listOf(1, 2, 3, 4, 5, 6)) }) // 3.0
    check("averageOfEvensTyped [1,3,5]", { averageOfEvensTyped(listOf(1, 3, 5)) })         // 0.0
    check("averageOfEvensTyped []", { averageOfEvensTyped(emptyList()) })                 // ошибка
    check("averageOfEvensNoType [10,20]", { averageOfEvensNoType(listOf(10, 20)) })       // 15.0


    // --- Блок 2: сумма цифр числа ---

    println("\n=== Сумма цифр числа ===")

    check("digitSumTyped 12345", { digitSumTyped(12345) })       // 15
    check("digitSumTyped 907", { digitSumTyped(907) })           // 16
    check("digitSumTyped 7", { digitSumTyped(7) })                // 7
    check("digitSumNoType 999999", { digitSumNoType(999999) })   // 54
    check("digitSumTyped -5", { digitSumTyped(-5) })              // ошибка
    check("digitSumTyped 0", { digitSumTyped(0) })               // ошибка


    // --- Блок 3: дубликаты в списке ---

    println("\n=== Дубликаты в списке ===")

    check("duplicates [1,2,2,3,3,3,4]", { listOf(1, 2, 2, 3, 3, 3, 4).findDuplicatesTyped() }) // [2, 3]
    check("duplicates [1,2,3]", { listOf(1, 2, 3).findDuplicatesTyped() })                     // []
    check("duplicates []", { emptyList<Int>().findDuplicatesTyped() })                         // []
    check("duplicates [5,5,5,5]", { listOf(5, 5, 5, 5).findDuplicatesAnon() })                 // [5]
}

// --- Вспомогательная функция для проверки ---

fun check(tag: String, block: () -> Any?) {
    try {
        println("$tag → ${block()}")
    } catch (e: IllegalArgumentException) {
        println("$tag → ошибка: ${e.message}")
    }
}

// --- 1. Среднее арифметическое чётных чисел ---

fun averageOfEvens(numbers: List<Int>): Double {
    require(numbers.isNotEmpty()) { "Список не должен быть пустым" }
    val evens = numbers.filter { it % 2 == 0 }
    return if (evens.isEmpty()) 0.0 else evens.average()
}

val averageOfEvensAnon = fun(numbers: List<Int>): Double {
    require(numbers.isNotEmpty()) { "Список не должен быть пустым" }
    val evens = numbers.filter { it % 2 == 0 }
    return if (evens.isEmpty()) 0.0 else evens.average()
}

val averageOfEvensTyped: (List<Int>) -> Double = { numbers ->
    require(numbers.isNotEmpty()) { "Список не должен быть пустым" }
    val evens = numbers.filter { it % 2 == 0 }
    if (evens.isEmpty()) 0.0 else evens.average()
}

val averageOfEvensNoType = { numbers: List<Int> ->
    val evens = numbers.filter { it % 2 == 0 }
    if (evens.isEmpty()) 0.0 else evens.average()
}


// --- 2. Сумма цифр числа ---

fun digitSum(number: Long): Int {
    require(number > 0) { "Число должно быть больше нуля" }
    return number.toString().sumOf { it.digitToInt() }
}

val digitSumAnon = fun(number: Long): Int {
    require(number > 0) { "Число должно быть больше нуля" }
    return number.toString().sumOf { it.digitToInt() }
}

val digitSumTyped: (Long) -> Int = { number ->
    require(number > 0) { "Число должно быть больше нуля" }
    number.toString().sumOf { it.digitToInt() }
}

val digitSumNoType = { number: Long ->
    number.toString().sumOf { it.digitToInt() }
}


// --- 3. Дубликаты: функция-расширение и варианты ---

fun List<Int>.findDuplicates(): Set<Int> =
    groupingBy { it }.eachCount().filterValues { it > 1 }.keys

val findDuplicatesAnon = fun List<Int>.(): Set<Int> =
    groupingBy { it }.eachCount().filterValues { it > 1 }.keys

val findDuplicatesTyped: List<Int>.() -> Set<Int> = {
    groupingBy { it }.eachCount().filterValues { it > 1 }.keys
}
