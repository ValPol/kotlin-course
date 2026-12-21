import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.Temporal

// Эталонные даты для определения поколений
private val boomerStart = LocalDate.of(1946, 1, 1)
private val boomerEnd = LocalDate.of(1964, 12, 31)
private val zoomerStart = LocalDate.of(1997, 1, 1)
private val zoomerEnd = LocalDate.of(2012, 12, 31)

fun main() {
    // 1. Текущая метка времени (Instant)
    val currentInstant = Instant.now()
    println(currentInstant)

    // 2. Дата рождения для расчёта возраста
    val birthDate = LocalDate.of(1983, 10, 2)

    // 3. Период между датой рождения и сегодня; выводим количество лет
    val agePeriod = Period.between(birthDate, LocalDate.now())
    println("Полных лет: ${agePeriod.years}")

    // 4. Базовые дата и время для демонстрации форматирования
    val targetDate = LocalDate.of(2025, 4, 5)
    val targetTime = LocalTime.of(15, 45, 12)

    printFormatted(targetDate)
    printFormatted(targetTime)
    printFormatted(LocalDateTime.of(targetDate, targetTime))
    printFormatted(ZonedDateTime.of(targetDate, targetTime, ZoneId.of("Europe/Amsterdam")))
    printFormatted(OffsetDateTime.of(LocalDateTime.of(targetDate, targetTime), ZoneOffset.of("+03")))

    // Проверка поколения для конкретной даты
    LocalDate.of(2013, 12, 30).identifyGeneration()

    // 5. Даты для сравнения с учётом високосного года
    val feb25th2023 = LocalDate.of(2023, 2, 25)
    val feb25th2024 = LocalDate.of(2024, 2, 25)

    val monthDayFormatter = DateTimeFormatter.ofPattern("MM-dd")
    println(feb25th2023.plusDays(10).format(monthDayFormatter))
    println(feb25th2024.plusDays(10).format(monthDayFormatter))
}

fun printFormatted(arg: Temporal) {
    val pattern = when (arg) {
        is LocalDate -> "dd-MM-yyyy"
        is LocalTime -> "HH:mm:ss"
        is LocalDateTime -> "dd-MM-yyyy HH:mm:ss"
        is ZonedDateTime -> "dd-MM-yyyy HH:mm:ss z"
        is OffsetDateTime -> "dd-MM-yyyy HH:mm:ss ZZZ"
        else -> throw IllegalArgumentException("Неизвестный тип данных: ${arg::class.simpleName}")
    }

    DateTimeFormatter.ofPattern(pattern).format(arg).also { formatted ->
        println(formatted)
    }
}

fun LocalDate.identifyGeneration() {
    when (this) {
        in boomerStart..boomerEnd -> println("Это бумер!")
        in zoomerStart..zoomerEnd -> println("Это зумер!")
        else -> println("Это обычный человек")
    }
}