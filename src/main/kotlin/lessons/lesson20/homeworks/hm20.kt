// ============ Задание 11: своё исключение от AssertionError ============
class CustomAssertionError(message: String) : AssertionError(message)

// ============ Задание 12: своё исключение от RuntimeException =========
class CustomIndexException(e: IndexOutOfBoundsException) :
    RuntimeException("Произошёл выход за границы коллекции!", e)


// ============ Задание 10: функция с nullable аргументом ================
fun inspectValue(value: Any?) {
    try {
        // 1) NullPointerException
        val text = value!!.toString()

        // 2) IndexOutOfBoundsException
        println("Шестой символ: ${text[5]}")

        // 3) ClassCastException
        val number = value as Int

        // 4) IllegalArgumentException
        require(number > 0) { "число должно быть положительным" }

        // 5) NumberFormatException
        val parsed = text.toInt()

        // 6) IllegalStateException
        check(parsed % 2 == 0) { "число должно быть чётным" }
    } catch (e: Throwable) {
        when (e) {
            is NullPointerException      -> println("Поймали: NullPointerException")
            is IndexOutOfBoundsException -> println("Поймали: IndexOutOfBoundsException")
            is ClassCastException        -> println("Поймали: ClassCastException")
            is IllegalArgumentException  -> println("Поймали: IllegalArgumentException")
            is NumberFormatException    -> println("Поймали: NumberFormatException")
            is IllegalStateException    -> println("Поймали: IllegalStateException")
            else -> println("Поймали что-то непредвиденное: ${e::class.simpleName}")
        }
        throw e // прекращаем работу программы
    }
    println("Переданный аргумент фантастически хорош!")
}

fun recursive(): Int = recursive() + 1 // для StackOverflowError в задании 9


// ============================ ОДИН MAIN ================================
fun main() {
    println("========== Задание 9 ==========")

    // NullPointerException
    try {
        val name: String? = null
        name!!.length
    } catch (e: NullPointerException) {
        println("Поймали NullPointerException: ${e.message}")
    }

    // IndexOutOfBoundsException
    try {
        val list = listOf(1, 2, 3)
        list[10]
    } catch (e: IndexOutOfBoundsException) {
        println("Поймали IndexOutOfBoundsException: ${e.message}")
    }

    // ClassCastException
    try {
        val value: Any = "это строка"
        value as Int
    } catch (e: ClassCastException) {
        println("Поймали ClassCastException: ${e.message}")
    }

    // IllegalArgumentException
    try {
        require(5 > 10) { "5 не может быть больше 10" }
    } catch (e: IllegalArgumentException) {
        println("Поймали IllegalArgumentException: ${e.message}")
    }

    // NumberFormatException
    try {
        "не число".toInt()
    } catch (e: NumberFormatException) {
        println("Поймали NumberFormatException: ${e.message}")
    }

    // IllegalStateException
    try {
        val isInitialized = false
        check(isInitialized) { "объект не инициализирован" }
    } catch (e: IllegalStateException) {
        println("Поймали IllegalStateException: ${e.message}")
    }

    // OutOfMemoryError
    try {
        val chunks = mutableListOf<IntArray>()
        while (true) {
            chunks.add(IntArray(10_000_000))
        }
    } catch (e: OutOfMemoryError) {
        println("Поймали OutOfMemoryError: ${e.message}")
    }

    // StackOverflowError
    try {
        recursive()
    } catch (e: StackOverflowError) {
        println("Поймали StackOverflowError: ${e.message}")
    }

    println("\n========== Задание 10 ==========")

    // inspectValue сама перебрасывает исключение наверх (throw e),
    // поэтому каждый вызов дополнительно гасим, чтобы main дошёл до конца
    val samples: List<Any?> = listOf(null, "привет", 3.14, -7, 123455, 123456)
    for (sample in samples) {
        print("Аргумент $sample -> ")
        try {
            inspectValue(sample)
        } catch (e: Throwable) {
            println("   (исключение погашено, программа продолжает работу)")
        }
    }

    println("\n========== Задание 11 ==========")
    try {
        throw CustomAssertionError("Это моё собственное исключение!")
    } catch (e: CustomAssertionError) {
        println("Поймали CustomAssertionError: ${e.message}")
        // без try-catch main просто упал бы с трассировкой стека
    }

    println("\n========== Задание 12 ==========")
    try {
        val list = listOf(1, 2, 3)
        list[15] // спровоцировали IndexOutOfBoundsException
    } catch (e: IndexOutOfBoundsException) {
        println("Поймали IndexOutOfBoundsException: ${e.message}")
        throw CustomIndexException(e) // выбрасываем свой тип
    }
}
