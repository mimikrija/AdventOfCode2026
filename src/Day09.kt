import Above
import Right


val ABOVE = Coordinate(-1, 0)
val RIGHT = Coordinate(1, 0)
val LEFT = Coordinate(0, -1)
val BELOW = Coordinate(0, 1)

fun main() {
    val coordinates =
        readInput("Day09")
            .flatMapIndexed { row, line ->
                line
                    .mapIndexed { column, letter -> Coordinate(column, row) to letter.toString() }
            }.associate { it }

    val unsolved =
        ArrayDeque(
            coordinates
                .filterValues { it == "." }
                .map { it.key },
        )

    val fixed =
        coordinates
            .filterValues { it != "." }
            .map { (coordinate, letter) ->
                when (letter) {
                    "L" -> Tile(coordinate, setOf(ABOVE, RIGHT))
                    "J" -> Tile(coordinate, setOf(ABOVE, LEFT))
                    "F" -> Tile(coordinate, setOf(BELOW, RIGHT))
                    "7" -> Tile(coordinate, setOf(BELOW, LEFT))
                    "|" -> Tile(coordinate, setOf(ABOVE, BELOW))
                    "-" -> Tile(coordinate, setOf(LEFT, RIGHT))
                    else -> Tile(coordinate, emptySet()) // "#"
                }
            }.toSet()
    // F connects to the tile below it and the tile to the right.
    // 7 connects to the tile below it and the tile to the left.
    // L connects to the tile above it and the tile to the right.
    // J connects to the tile above it and the tile to the left.

    val solved = emptySet<Tile>().toMutableSet()

    var previousSize = solved.size + 1
    while (previousSize != solved.size) {
        previousSize = solved.size
        val current = unsolved.removeFirst()

        val left =
            (fixed + solved)
                .firstOrNull { current + LEFT == it.coordinate }
                ?.open
                ?.any { it == RIGHT }

        val right =
            (fixed + solved)
                .firstOrNull { current + RIGHT == it.coordinate }
                ?.open
                ?.any { it == LEFT }

        val above =
            (fixed + solved)
                .firstOrNull { current + ABOVE == it.coordinate }
                ?.open
                ?.any { it == BELOW }

        val below =
            (fixed + solved)
                .firstOrNull { current + BELOW == it.coordinate }
                ?.open
                ?.any { it == ABOVE }

        when {
            left != null && right != null &&
                (left && right)
            -> solved.add(Tile(current, setOf(LEFT, RIGHT)))

            left != null && above != null &&
                (left && above)
            -> solved.add(Tile(current, setOf(LEFT, ABOVE)))

            left != null && below != null &&
                (left && below)
            -> solved.add(Tile(current, setOf(LEFT, BELOW)))

            right != null && above != null &&
                (right && above)
            -> solved.add(Tile(current, setOf(RIGHT, ABOVE)))

            right != null && below != null &&
                (right && below)
            -> solved.add(Tile(current, setOf(RIGHT, BELOW)))

            above != null && below != null &&
                (above && below)
            -> solved.add(Tile(current, setOf(ABOVE, BELOW)))

            else -> unsolved.addLast(current)
        }
        println(solved.size)
    }

    println(solved.size)
}

//    println("Part 1: $part1")
//    println("Part 2: $part2")
//
//    assert(part1 == 357)
//    assert(part2 == 1588)

data class Tile(
    val coordinate: Coordinate,
    val open: Set<Coordinate>,
)

interface Position {
    val offset: Coordinate
  //  val possibleNeighbours: Set<String>
}

data class Left ( val possibleNeighbours : Set<String>): Position {
    override val offset = Coordinate(-1, 0)
}

data class Right( val possibleNeighbours : Set<String>) : Position {
    override val offset = Coordinate(1, 0)
}

data class Below( val possibleNeighbours : Set<String>) : Position {
    override val offset = Coordinate(0, 1) }

data class Above( val possibleNeighbours : Set<String>) : Position {
    override val offset = Coordinate(0, -1) }

data class PossibleNeighbours(
    val left: Left? = null,
    val right: Right? = null,
    val above: Above? = null,
    val below: Below? = null,
) : Iterable<Position> by listOfNotNull(left, right, above, below)

// You’re thinking of Kotlin interface delegation: : Iterable<T> by listOf(...). The example is DummyOuterConnections in ElementFamiliesFixtures.kt:112. It exposes .top, .bottom, .left, and .right as named properties and delegates iteration to a list of those same values.
//For your Position example, if each side is optional:
//data class Positions(
//    val left: Left? = null,
//    val right: Right? = null,
//    val top: Top? = null,
//    val bottom: Bottom? = null,
//) : Iterable<Position> by listOfNotNull(left, right, top, bottom)
//Now positions.left gives you the named value (or null), and positions.forEach { ... } visits only the sides you supplied. If all four are required, make the properties non-nullable and use listOf, just like the fixture.

private fun setInitialNeighbours(
    current: Coordinate, 
    allCoordinates: List<Coordinate>,
    tiles: MutableMap<Coordinate, PossibleNeighbours>
): Unit {
    val neighbours = tiles[current]!!
    val newNeighbours = neighbours.map { direction ->
        if (current + direction.offset in allCoordinates) {
            setOf("")
        }
    }
}
val allDirections = setOf("-", "|", "F", "J", "L", "7")

val initialNeighbours = mapOf(
    "." to PossibleNeighbours(
        left = Left(possibleNeighbours = allDirections),
        right = Right(possibleNeighbours = allDirections),
        above = Above(possibleNeighbours = allDirections),
        below = Below(possibleNeighbours = allDirections)),
    "#" to PossibleNeighbours(
        left = Left(possibleNeighbours = setOf("|", "7", "J")),
        right = Right(possibleNeighbours = setOf("|", "F", "L")),
        above = Above(possibleNeighbours = setOf("-", "L", "J")),
        below = Below(possibleNeighbours = setOf("-", "7", "F")),
    ),
    "7" to PossibleNeighbours(
        left = Left(possibleNeighbours = setOf("-", "L", "F")),
        right = Right(possibleNeighbours = setOf("|", "F", "L")),
    )
}