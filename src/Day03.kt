data class Coordinate(val x: Int, val y: Int) {
    operator fun plus(other: Coordinate) = Coordinate(x + other.x, y + other.y)
    fun distanceTo(other: Coordinate) = Coordinate(other.x - x, other.y - y)
}

fun main() {
    val coordinates = readInput("Day03")
        .flatMapIndexed { row, line ->
            line
                .mapIndexed { column, letter -> Coordinate(column, row) to letter.toString() }
        }
        .filter { it.second == "#"}
        .map { it.first }
        .toSet()

    
    val part1 = squareCount(coordinates)
    val part2 = squareCount(coordinates, rotated = true)

    println("Part 1: $part1")
    println("Part 2: $part2")

    assert(part1 == 357)
    assert(part2 == 1588)
    

}



private fun squareCount(coordinates: Set<Coordinate>, rotated: Boolean = false): Int {
    val remaining = coordinates.toMutableSet()
    return coordinates.sumOf { first -> 
        remaining
            .remove(first)
        remaining
            .count { second ->
                val line = first.distanceTo(second)

                // early exit for non-rotated case
                if (!rotated && (line.x != 0 ) && (line.y != 0)) return@count false

                val third = Coordinate(second.x - line.y, second.y + line.x)
                val fourth = Coordinate(third.x - line.x, third.y - line.y)

                third in remaining && fourth in remaining
            }
    }

}