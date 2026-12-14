package lessons.lesson26.homeworks// ==================== Задание 1 ====================

enum class TestStatus {
    PASSED,
    BROKEN,
    FAILED
}

enum class RealEstateType(val title: String) {
    APARTMENT("Квартира"),
    HOUSE("Дом"),
    STUDIO("Студия"),
    ROOM("Комната"),
    TOWNHOUSE("Таунхаус"),
    PENTHOUSE("Пентхаус"),
    COTTAGE("Коттедж"),
    DUPLEX("Дуплекс")
}

// расстояние — в а.е., масса — в массах Земли (Земля = 1.0)
enum class Planet(val distanceFromSunAu: Double, val mass: Double) {
    MERCURY(0.39, 0.055),
    VENUS(0.72, 0.815),
    EARTH(1.0, 1.0),
    MARS(1.52, 0.107),
    JUPITER(5.20, 317.8),
    SATURN(9.58, 95.2),
    URANUS(19.20, 14.5),
    NEPTUNE(30.05, 17.1)
}

// ==================== Задание 2 ====================

fun printRealEstateTitles() {
    RealEstateType.entries
        .sortedBy { it.name.length }
        .forEach { println(it.title) }
}

// ==================== Задание 3 ====================

fun checkTestStatus(testBody: () -> Unit): TestStatus = try {
    testBody()
    TestStatus.PASSED
} catch (e: AssertionError) {
    TestStatus.FAILED
} catch (e: Throwable) {
    TestStatus.BROKEN
}

// ==================== Задание 4 ====================

fun findPlanet(filter: (Planet) -> Boolean): Planet =
    Planet.entries.firstOrNull(filter)
        ?: throw NoSuchElementException("Планета, подходящая под фильтр, не найдена")

// ==================== Доп. задание 1: Светофор ====================

enum class TerminalColor(val value: String) {
    RED_COLOR("\u001B[31m"),
    YELLOW_COLOR("\u001B[33m"),
    GREEN_COLOR("\u001B[32m"),
    RESET_COLOR("\u001B[0m")
}

const val LIGHT_SYMBOL = "\u21CF"


fun showSignal(signal: TrafficLightSignal, altDuration: Long? = null) {
    print("\r" + signal.color.value + LIGHT_SYMBOL + TerminalColor.RESET_COLOR.value)
    Thread.sleep(altDuration ?: signal.duration)
}

fun clear() {
    print("\r    ")
    Thread.sleep(300)
}

enum class TrafficLightSignal(
    val color: TerminalColor,
    val duration: Long,
    val blinkTimes: Int? = null
) {
    RED(TerminalColor.RED_COLOR, 4000),
    YELLOW(TerminalColor.YELLOW_COLOR, 2000),
    GREEN(TerminalColor.GREEN_COLOR, 3000, blinkTimes = 4)
}

fun runTrafficLight() {
    val signals = TrafficLightSignal.entries
    while (true) {
        signals.forEach { signal ->
            if (signal.blinkTimes == null) {
                showSignal(signal)
                clear()
            } else {
                repeat(signal.blinkTimes) {
                    showSignal(signal, 300)
                    clear()
                }
            }
        }
    }
}

// ==================== Доп. задание 2: Кофе ====================

enum class CoffeeType(val cost: Double, val coffeeBase: String, val recommendedSugar: Int, val hasMilk: Boolean = false) {
    ESPRESSO(2.50, "Espresso", 0),
    LATTE(3.00, "Latte", 2, true),
    CAPPUCCINO(2.75, "Cappuccino", 1, true),
    AMERICANO(2.25, "Americano", 0),
    NESCAFE(1.00, "Nescafe classic", 1);   // напиток для QA
    fun description() = "The $coffeeBase ${if (hasMilk) "with" else "without"} milk costs \$$cost and is best with $recommendedSugar spoons of sugar."
}

enum class CharacterTypes(val drink: CoffeeType) {
    CTO(CoffeeType.ESPRESSO),
    UX_UI(CoffeeType.LATTE),
    CRM(CoffeeType.CAPPUCCINO),
    GAME_DEV(CoffeeType.LATTE),
    TEAM_LEAD(CoffeeType.ESPRESSO),
    BACKEND_DEV(CoffeeType.AMERICANO),
    PM(CoffeeType.CAPPUCCINO),
    SYSADMIN(CoffeeType.AMERICANO),
    QA(CoffeeType.NESCAFE)
}

fun recommendCoffee(type: CharacterTypes): CoffeeType = type.drink

// ==================== Main ====================

fun main() {
    // Задание 2
    println("--- Недвижимость по возрастанию длины названия enum ---")
    printRealEstateTitles()
    println()

    // Задание 3
    println("--- Статусы тестов ---")
    println("Без исключений:    " + checkTestStatus { })
    println("AssertionError:    " + checkTestStatus { assert(false) { "oops" } })
    println("Другое исключение: " + checkTestStatus { error("crash") })
    println()

    // Задание 4
    println("--- Поиск планет ---")
    println("Ближе 5 а.е.:             " + findPlanet { it.distanceFromSunAu < 5.0 })
    println("Массивнее 100 масс Земли: " + findPlanet { it.mass > 100.0 })
    try {
        findPlanet { it.distanceFromSunAu > 100.0 }
    } catch (e: NoSuchElementException) {
        println("Фильтр без совпадений:    ${e.message}")
    }
    println()

    // Доп. задание 2
    println("--- Кофе для сотрудников ---")
    CharacterTypes.entries.forEach { type ->
        println("${type.name.padEnd(12)} -> ${recommendCoffee(type).coffeeBase}")
    }
    println()

    //Светофор
    runTrafficLight()
}