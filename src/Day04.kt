fun main() {
    val barCodes = readInput("Day04")

    val part1 =
        barCodes
            .sumOf { minNumberOfInstructions(it) }

    println("Part 1: $part1")

    val part2 = minNumberOfInstructions(barCodes.joinToString(separator = ""))

    println("Part 2: $part2")

    assert(part1 == 8039)
    assert(part2 == 1765)
}

private fun minNumberOfInstructions(barcode: String): Int {
    for (chunkSize in 1..barcode.length) {
        val chunks = barcode.chunked(chunkSize)
        val uniqueLettersPerChunkPosition =
            (0 until chunkSize)
                .map { pos ->
                    chunks
                        .map { chunk -> if (chunk.length > pos) chunk[pos] else '?' }
                        .toSet()
                }

        // all chunks have the same letter or ? on the same position
        if (uniqueLettersPerChunkPosition
                .map { (it - '?').size }
                .all { it <= 1 }
        ) {
            return chunkSize
        }
    }

    // barcode has no repeating pattern
    return barcode.length
}
