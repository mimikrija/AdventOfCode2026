fun main() {
    
    val rawInput = readInput("Day01")
    
    val numberFrequencies =
        rawInput
            .map { it.toInt() }
            .groupingBy { it }
            .eachCount()
            .map { it.value to it.key }
            .sortedBy { it.first }
            .map { it.second }


    // multiply 3 most frequent numbers
    val part1 = numberFrequencies
        .takeLast(3)
        .reduce { acc, i -> acc * i }
            
    // multiply 3 least frequent numbers   
    val part2 = numberFrequencies
        .take(3)
        .reduce { acc, i -> acc * i }
    
    
    println("Part 1: $part1")    
    println("Part 2: $part2")

    assert(part1 == 57062816)
    assert(part2 == 163021374)
}
