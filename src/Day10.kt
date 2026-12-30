import kotlin.collections.emptySet

val DIRECTIONS =
    mapOf(
        "L" to Coordinate(-1, 0),
        "R" to Coordinate(1, 0),
        "U" to Coordinate(0, -1),
        "D" to Coordinate(0, 1),
    )

fun main() {
    val maps =
        readInputNoLines("Day10")
            .split(Regex("""\r?\n\r?\n"""))

    val robotRegions = maps.map { it.lines().parseRobotMap() }

    robotRegions.forEach { (map, robots) ->
        val minimum = visitMap(robots, map)
        println(minimum)
    }

//    println("Part 1: $part1")
//    println("Part 2: $part2")
//
//    assert(part1 == 57062816)
//    assert(part2 == 163021374)
}

private fun List<String>.parseRobotMap(): Pair<RobotMap, Configuration> {
    val wholeMap =
        this
            .flatMapIndexed { row, line ->
                line
                    .mapIndexed { column, letter -> Coordinate(column, row) to letter.toString() }
            }

    val robots =
        wholeMap
            .filter { it.second == "@" }
            .map { Robot(visited = listOf(it.first)) }
            .toList()

    return RobotMap(
        crystals =
            wholeMap
                .filter { it.second == "#" }
                .map { it.first }
                .toSet(),
        shelters =
            wholeMap
                .filter { it.second == "S" }
                .map { it.first }
                .toSet(),
        paths =
            wholeMap
                .filter { it.second in "@." }
                .map { it.first }
                .toSet(),
    ) to Configuration(robots)
}

private fun visitMap(
    robots: Configuration,
    map: RobotMap,
): Int {
    val solutions = emptyList<Int>().toMutableList()
    val robotPositions = ArrayDeque(listOf(robots))
    while (robotPositions.isNotEmpty()) {
        val current = robotPositions.removeFirst()
        // As many times as you need to, you can send any single robot an instruction to move up, down, left, or right
        current.robots.forEach { robot ->
            for (direction in DIRECTIONS.values) {
                // no backtracking?
                if (robot.current + direction !in robot.visited && robot.current !in map.shelters) {
                    val newConfiguration =
                        current
                            .copy(robots = current.robots - robot + robot.update(direction))
                    if (newConfiguration.isValid(map)) robotPositions.add(newConfiguration)
                    if (newConfiguration.isFinal(map)) solutions.add(newConfiguration.robots.sumOf { it.visited.size })
                }
            }
        }
        if (solutions.isNotEmpty()) println(solutions)
    }

    return solutions.min()
}

data class RobotMap(
    val crystals: Set<Coordinate>,
    val shelters: Set<Coordinate>,
    val paths: Set<Coordinate>,
)

data class Robot(
    val visited: List<Coordinate>,
) {
    val current get(): Coordinate = visited.last()

    fun update(direction: Coordinate): Robot {
        val newPosition = current + direction
        return this.copy(visited = visited + newPosition)
    }
}

data class Configuration(
    val robots: List<Robot>,
) {
    val allCurrent get(): Set<Coordinate> = robots.map { it.current }.toSet()

    fun isValid(map: RobotMap): Boolean {
        // no robots allowed on same position
        if (allCurrent.size != robots.size) return false

        // no robots allowed on crystals
        if (allCurrent.any { it in map.crystals }) return false

        // all robots need to be either on path or in shelter
        return allCurrent.all { it in map.paths || it in map.shelters }

        // question: is backtracking allowed? we handle that in the movement itself?
    }

    fun isFinal(map: RobotMap): Boolean = allCurrent - map.shelters == emptySet<Coordinate>()
}
