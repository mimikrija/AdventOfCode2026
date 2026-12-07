fun main() {
    val grid =
        readInput("Day06").associate {
            val line = it.split("-")
            line.first() to
                line
                    .last()
                    .split(",")
                    .toSet()
        }

    val allIDs = grid.flatMap { setOf(listOf(it.key) + it.value).flatten().toSet() }.toSet()

    val edges =
        allIDs
            .map { id ->
                val allValues = grid.getOrDefault(id, emptySet<String>())
                val additionalValues =
                    grid
                        .mapNotNull { entry -> if (id in entry.value) entry.key else null }
                        .toSet()
                id to allValues + additionalValues
            }.associate { it }

    val paths = emptyMap<String, Map<String, String>>().toMutableMap()

    val pairs =
        edges.keys.map { idLeft ->
            paths[idLeft] = paths(idLeft, edges)
            idLeft to
                edges.keys
                    .maxOf { idRight ->
                        shortestPath(idLeft, idRight, paths[idLeft]!!).size
                    }
        }

    val part1 = pairs.minBy { it.second }.first

    val corners = edges.filter { it.value.size == 2 }.keys.toList()

    val cornerA = corners.first()

    val cornerC = corners.maxBy { shortestPath(it, cornerA, paths[it]!!).size }

    val (cornerB, cornerD) = corners - cornerC - cornerA

    val side = shortestPath(cornerA, cornerB, paths[cornerA]!!).size

    val coordinates =
        mutableMapOf(
            cornerA to Coordinate(0, 0),
            cornerB to Coordinate(0, side),
            cornerC to Coordinate(side, side),
            cornerD to Coordinate(side, 0),
        )

    val leftColumn = shortestPath(cornerA, cornerB, paths[cornerA]!!)
    val rightColumn = shortestPath(cornerD, cornerC, paths[cornerD]!!)

    leftColumn.mapIndexed { index, point -> coordinates[point] = coordinates[cornerA]!! + Coordinate(0, 1) * (index + 1) }
    rightColumn.mapIndexed { index, point -> coordinates[point] = coordinates[cornerD]!! + Coordinate(0, 1) * (index + 1) }

    leftColumn.zip(rightColumn) { leftPoint, rightPoint ->
        shortestPath(leftPoint, rightPoint, paths[leftPoint]!!)
            .mapIndexed { index, point ->
                if (point !in coordinates) {
                    coordinates[point] = coordinates[leftPoint]!! +
                        Coordinate(1, 0) * (index + 1)
                }
            }
    }

    val actual1 = Coordinate(47, 30)
    val actual2 = Coordinate(29, 59)
    val actual3 = Coordinate(56, 35)
    // was I just lucky with my choice of corners?

    val distance = actual1 + coordinates["1"]!! * (-1)

    val part2 = coordinates["2026"]!! + distance

    println("Part 1: $part1")
    println("Part 2: $part2")
}

private fun paths(
    start: String,
    edges: Map<String, Set<String>>,
): Map<String, String> {
    val frontier = ArrayDeque<String>()
    frontier.add(start)
    val cameFrom = emptyMap<String, String>().toMutableMap()

    while (frontier.isNotEmpty()) {
        val current = frontier.removeFirst()
        edges[current]!!.forEach { neighbour ->
            if (neighbour !in cameFrom) {
                frontier.add(neighbour)
                cameFrom[neighbour] = current
            }
        }
    }
    return cameFrom
}

private fun shortestPath(
    start: String,
    goal: String,
    cameFrom: Map<String, String>,
): List<String> {
    var current = goal
    val path = emptyList<String>().toMutableList()
    while (current != start) {
        path += current
        current = cameFrom[current]!!
    }
    return path
}
