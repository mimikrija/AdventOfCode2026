import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.text.first
import kotlin.text.last
import kotlin.text.windowed

const val WAYPOINTS = "roygbv"

fun main() {
    val rawInput = readInput("Day02")[0]

    val unsortedTransitions = "r$rawInput"

    val part1 = calculateTotal(unsortedTransitions)

    val sortedTransitions =
        "r" +
            rawInput
                .toList()
                .sortedBy { char -> ("r" + WAYPOINTS.drop(1).reversed()).indexOf(char) }
                .joinToString("")

    val part2 = calculateTotal(sortedTransitions)

    println("Part1: $part1")
    println("Part2: $part2")

    assert(part1 == 3415)
    assert(part2 == 5467)
}

private fun calculateDistance(
    transition: Pair<Char, Char>,
    waypoints: String = WAYPOINTS,
): Int {
    val (first, second) = transition
    val distance = waypoints.indexOf(second) - waypoints.indexOf(first)
    if (distance <= 0) return distance + waypoints.length
    return distance
}

private fun calculateTotal(transitions: CharSequence) =
    transitions
        .windowed(2)
        .map { it.first() to it.last() }
        .groupingBy { it }
        .eachCount()
        .map { (transition, count) -> count * calculateDistance(transition) }
        .sum()
