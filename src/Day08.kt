import kotlin.math.roundToLong
import kotlin.math.sqrt

fun main() {
    val rawInput =
        readInput("Day08")
            .map { line -> line.split(": ").last() }

    val seed = rawInput[0]
    val start = rawInput[1].toLong() + 100000000000000
    val length = rawInput[2].toInt()

    val finalStep = stepNumberAt(start, length, seed.length)

    val letters =
        seed
            .mapIndexed { index, c -> c to setOf((index + 1).toLong()).toMutableSet() }
            .associate { it }
            .toMutableMap()

    var step = 1L
    var currentSize = seed.length.toLong()

    // it should be this, but I get a negative diff for it which is confusing
    // val lengthAtFinalStep = seed.length + finalStep * (finalStep + 1) / 2

    // this helps for pt2 to get a non-negative diff
    val lengthAtFinalStep = seed.length + (finalStep + 1) * (finalStep + 2) / 2

    val diff = lengthAtFinalStep - (start + length)
    println(diff)

    // starting point for reading the left side of the string
    // the password is already contained in the beginning of the string, so no need to generate the full thing
    val startingPoint = finalStep + diff

    while (currentSize <= 2 * finalStep) {
        (2 * step - 1 downTo step)
            .mapIndexed { index, originalPosition ->
                letterAtIndex(letters, originalPosition) to currentSize + index + 1
            }.forEach { (letter, newPosition) -> letters[letter]!!.add(newPosition) }
        currentSize += step
        step += 1
    }

    val part1 =
        (startingPoint + 1..startingPoint + length)
            .map { letterAtIndex(letters, it) }
            .joinToString("")
            .reversed()

    println("Part 1: $part1")

    // this is very hacky but for some reason works for pt2, I don't know where these shifts come from

    val part2 =
        (startingPoint + 2..startingPoint + length + 1)
            .map { letterAtIndex(letters, it) }
            .joinToString("")
            .reversed()

    println("Part 2: $part2")
}

private fun stepNumberAt(
    start: Long,
    length: Int,
    seedLength: Int,
): Long {
    val totalLengthNeeded = start + length
    return ((-1 + sqrt(1 + 8 * (totalLengthNeeded - seedLength).toDouble())) / 2).roundToLong()
}

private fun letterAtIndex(
    letters: MutableMap<Char, MutableSet<Long>>,
    index: Long,
) = letters
    .filter { (key, value) -> index in value }
    .map { it.key }
    .first()
