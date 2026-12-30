import java.util.LinkedList

fun main() {
    val instructions =
        readInput("Day07")
            .map { line -> line.split(" is ") }
            .map { it.first() to it.last() }
            .associate { it }

    val instructions2 =
        readInput("Day07")
            .map { line -> line.split(" is ") }
            .mapNotNull {
                val label = it.first()
                val rest = it.last()

                val labels = Regex("[A-Z]+").findAll(rest).map { it.value }.toList()
                val coordinate =
                    Regex("[-]?[0-9]+")
                        .findAll(rest)
                        .map { it.value.toInt() }
                        .toList()
                        .toCoordinate()

                when {
                    "at" in rest -> At(label, coordinate!!)
                    "from" in rest -> From(label, coordinate!!, Location(labels.first()))
                    "between" in rest -> Between(label, Location(labels.first()), Location(labels.last()))
                    else -> null
                } // s Instruction
            }

    val stack =
        ArrayDeque(
            instructions2 +
                instructions2
                    .filterIsInstance<From>()
                    .map { from ->
                        From(label = from.other.label, distance = (from.distance) * (-1), other = Location(label = from.label))
                    } +
                instructions2
                    .filterIsInstance<Between>()
                    .flatMap { between ->
                        listOf(
                            BetweenInverse(between.left.label, Location(between.label), right = Location(between.right.label)),
                            BetweenInverse(between.right.label, Location(between.label), right = Location(between.left.label)),
                        )
                    },
        )

    val solved =
        instructions2
            .filterIsInstance<At>()
            .associate { it.label to it.coordinate }
            .toMutableMap()

    println(solved)
    stack.forEach { println(it) }
    return

    while (stack.isNotEmpty()) {
        val current = stack.removeFirst()
        if (current.label in solved) continue
        when (current) {
            is At -> {
                solved[current.label] = current.coordinate
            }

            is From -> {
                if (current.other.label in solved.keys) {
                    solved[current.label] = current.copy(other = Location(current.other.label, solved[current.other.label]!!)).execute()
                } else {
                    stack.add(current)
                }
            }

            is Between -> {
                if (current.left.label in solved.keys && current.right.label in solved.keys) {
                    solved[current.label] =
                        current
                            .copy(
                                left = Location(current.left.label, solved[current.left.label]!!),
                                right = Location(current.right.label, solved[current.right.label]!!),
                            ).execute()
                } else {
                    stack.add(current)
                }
            }

            is BetweenInverse -> {
                if (current.left.label in solved.keys && current.right.label in solved.keys) {
                    solved[current.label] =
                        current
                            .copy(
                                left = Location(current.left.label, solved[current.left.label]!!),
                                right = Location(current.right.label, solved[current.right.label]!!),
                            ).execute()
                } else {
                    stack.add(current)
                }
            }
        }

        println("${solved.size}, ${stack.size}")

        if ("X" in solved) {
            println("${solved["X"]}, stack size ${stack.size}, solutions size ${solved.size}")
            break
        }
    }
}

data class Location(
    val label: String,
    val position: Coordinate? = null,
)

sealed interface Instruction {
    val label: String

    fun execute(): Coordinate
}

data class At(
    override val label: String,
    val coordinate: Coordinate,
) : Instruction {
    override fun execute() = coordinate
}

data class Between(
    override val label: String,
    val left: Location,
    val right: Location,
) : Instruction {
    override fun execute() = (left.position!! + right.position!!) / 2
}

data class BetweenInverse(
    override val label: String,
    val left: Location,
    val right: Location,
) : Instruction {
    override fun execute() = left.position!! * 2 + right.position!! / (-2)
}

data class From(
    override val label: String,
    val distance: Coordinate,
    val other: Location,
) : Instruction {
    override fun execute() = other.position!! + distance
}

private fun List<Int>.toCoordinate(): Coordinate? =
    if (isEmpty()) {
        null
    } else {
        Coordinate(this.first(), this.last())
    }
