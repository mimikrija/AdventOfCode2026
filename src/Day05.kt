

fun main() {
    val operations = readInput("Day05").first().split(" ")

    val part1 = solve(operations)

    println("Part 1: $part1")

    val part2 = solve(operations, true)

    println("Part 2: $part2")

    assert(part1 == 21037)
    assert(part2 == 40146633)
}

private fun solve(
    operations: List<String>,
    part2: Boolean = false,
): Int {
    val solutions = setOf(0).toMutableSet()
    var counter = 0
    while (true) {
        counter++
        val newSolutions =
            solutions
                .flatMap { solution ->
                    operations.map { operation ->
                        operate(solution, operation)
                    }
                }.filter { it <= 9999 }
                .toSet()
        if (newSolutions.all { it in solutions }) {
            return solutions.sum()
        }
        solutions += newSolutions
        if (counter == 3 && !part2) {
            return solutions.sum()
        }
    }
}

private fun operate(
    number: Int,
    operation: String,
): Int =
    when (operation) {
        "[1->9]" -> {
            number.toString().replace("1", "9").toInt()
        }

        "[0->9]" -> {
            number.toString().replace("0", "9").toInt()
        }

        "[*6]" -> {
            number * 6
        }

        "[*9]" -> {
            number * 9
        }

        "[/2]" -> {
            number / 2
        }

        "[6]" -> {
            (number.toString() + "6").toInt()
        }

        "[3]" -> {
            (number.toString() + "3").toInt()
        }

        "[oct]" -> {
            number.toString(8).toInt()
        }

        "[bksp]" -> {
            if (number <= 9) 0 else number.toString().dropLast(1).toInt()
        }

        else -> {
            0
        }
    }
