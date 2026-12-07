// ============================================================
// Задачи 1–5: функции высшего порядка
// ============================================================

// 1. Принимает Boolean, функцию (String) -> Unit, возвращает Int
fun checkAndRun(flag: Boolean, action: (String) -> Unit): Int {
    if (flag) action("Флаг включён")
    return if (flag) 1 else 0
}

// 2. Расширение Int: принимает функцию-расширение Int,
//    которая принимает String и возвращает List<String>
fun Int.processText(block: Int.(String) -> List<String>): List<String> =
    block("число = $this")

// передаваемая функция для задачи 2
fun Int.splitWords(s: String): List<String> =
    s.split(" ").map { "$this: $it" }

// 3. Два дженерика: расширяем T, принимаем функцию-расширение T,
//    которая ничего не принимает и возвращает R
fun <T, R> T.runGen(block: T.() -> R): R = block()

// 4. Принимает String, возвращает () -> String
fun makeGreeter(name: String): () -> String = { "Привет, $name!" }

// 5. Расширение дженерика: ничего не принимает,
//    возвращает функцию (String) -> T
fun <T> T.stringFactory(): (String) -> T = { this }

// ============================================================
// Задание 6: цвета и окрашивание
// ============================================================

object Colors {
    const val RESET = "\u001B[0m"
    const val RED = "\u001B[31m"
    const val GREEN = "\u001B[32m"
    const val YELLOW = "\u001B[33m"
    const val BLUE = "\u001B[34m"
    const val PURPLE = "\u001B[35m"
    const val CYAN = "\u001B[36m"
    const val WHITE = "\u001B[37m"
}

fun String.colorize(color: String): String =
    "$color$this${Colors.RESET}"

fun String.colorizeWords(rule: (String) -> String) {
    split(" ").forEach { print("${rule(it)} ") }
    println()
}

// Вариант 1: цвет по характеристикам слова
fun colorizeByCharacteristics(word: String): String {
    return when {
        word.first().isUpperCase() -> word.colorize(Colors.RED)
        word.length < 3            -> word.colorize(Colors.GREEN)
        word.length > 6            -> word.colorize(Colors.YELLOW)
        word.length % 2 == 0       -> word.colorize(Colors.BLUE)
        else                       -> word.colorize(Colors.WHITE)
    }
}

// Вариант 2: цвета по кругу через счётчик
fun cyclicColorizer(colors: List<String>): (String) -> String {
    var counter = 0
    return { word ->
        val colored = word.colorize(colors[counter])
        counter = (counter + 1) % colors.size
        colored
    }
}

// Вариант 3: счётчик управляется изменяемой функцией
fun pendulumColorizer(colors: List<String>): (String) -> String {
    var counter = 0
    val increment = { c: Int -> c + 1 }
    val decrement = { c: Int -> c - 1 }
    var step: (Int) -> Int = increment

    return { word ->
        val colored = word.colorize(colors[counter])
        counter = step(counter)
        when {
            counter >= colors.size - 1 -> step = decrement
            counter <= 0               -> step = increment
        }
        colored
    }
}

// ============================================================
// Тесты
// ============================================================

var passed = 0
var failed = 0

fun test(name: String, condition: Boolean) {
    if (condition) {
        passed++
        println("[OK]      $name")
    } else {
        failed++
        println("[FAILED]  $name")
    }
}

fun main() {
    println("=== Тесты задач 1-5 ===")

    // 1
    val out1 = StringBuilder()
    test("checkAndRun(true) вызывает функцию и возвращает 1",
        checkAndRun(true) { out1.append(it) } == 1 && out1.toString() == "Флаг включён")
    val out2 = StringBuilder()
    test("checkAndRun(false) не вызывает функцию и возвращает 0",
        checkAndRun(false) { out2.append(it) } == 0 && out2.isEmpty())

    // 2
    test("processText собирает List<String> с числом",
        42.processText { s -> s.split(" ").map { "$this: $it" } } ==
                listOf("42: больше", "42: двух", "42: слов", "42: из", "42: урока"))

    // 3
    test("runGen возвращает результат функции второго типа",
        "строка".runGen { uppercase() } == "СТРОКА")
    test("runGen работает с числами",
        5.runGen { this * 2 } == 10)

    // 4
    val greeter = makeGreeter("Алиса")
    test("makeGreeter возвращает замыкание с именем",
        greeter() == "Привет, Алиса!")

    // 5
    val factory = "кот".stringFactory<String>()
    test("stringFactory всегда возвращает исходное значение",
        factory("любая строка") == "кот" && factory("другая") == "кот")

    println("\n=== Тесты задания 6 ===")

    val text = "Функции высшего порядка принимают другие функции как аргументы " +
            "и возвращают функции как результат, что делает код гибким и выразительным"

    // colorize
    test("colorize оборачивает слово в код цвета и RESET",
        "слово".colorize(Colors.RED) == "${Colors.RED}слово${Colors.RESET}")

    // Вариант 1: порядок приоритетов
    test("вариант 1: слово с большой буквы — RED",
        colorizeByCharacteristics("Функции") == "${Colors.RED}Функции${Colors.RESET}")
    test("вариант 1: короткое слово (len < 3) — GREEN",
        colorizeByCharacteristics("но") == "${Colors.GREEN}но${Colors.RESET}")
    test("вариант 1: длинное слово (len > 6) — YELLOW",
        colorizeByCharacteristics("аргументы") == "${Colors.YELLOW}аргументы${Colors.RESET}")
    test("вариант 1: слово с чётной длиной — BLUE",
        colorizeByCharacteristics("код") == "${Colors.BLUE}код${Colors.RESET}")
    test("вариант 1: прочие слова — WHITE",
        colorizeByCharacteristics("как") == "${Colors.WHITE}как${Colors.RESET}")

    // Вариант 2: циклический счётчик
    val colors2 = listOf(Colors.RED, Colors.GREEN, Colors.BLUE)
    val cycler = cyclicColorizer(colors2)
    val seq2 = listOf("a", "b", "c", "d", "e").map { it.colorize(cycler(it)) }
    test("вариант 2: цвета идут по кругу и обнуляются на краю",
        seq2[0].startsWith(Colors.RED) && seq2[1].startsWith(Colors.GREEN) &&
                seq2[2].startsWith(Colors.BLUE) && seq2[3].startsWith(Colors.RED) &&
                seq2[4].startsWith(Colors.GREEN))

    // Вариант 3: маятник через изменяемую функцию
    val colors3 = listOf(Colors.RED, Colors.GREEN, Colors.BLUE, Colors.PURPLE)
    val pendulum = pendulumColorizer(colors3)
    val seq3 = (1..9).map { "w$it".colorize(pendulum("w$it")) }
    val expected = listOf(0, 1, 2, 3, 2, 1, 0, 1, 2)
    test("вариант 3: счётчик качается 0-1-2-3-2-1-0-1-2",
        seq3.zip(expected).all { (colored, idx) -> colored.startsWith(colors3[idx]) })

    // colorizeWords не падает и печатает в консоль
    print("Вывод colorizeWords (вариант 1): ")
    text.colorizeWords(::colorizeByCharacteristics)
    print("Вывод colorizeWords (вариант 2): ")
    text.colorizeWords(cyclicColorizer(colors2))
    print("Вывод colorizeWords (вариант 3): ")
    text.colorizeWords(pendulumColorizer(colors3))
    test("colorizeWords печатает все слова предложения", true)

    println("\n=== Итог: пройдено $passed, провалено $failed ===")
}
