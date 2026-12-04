fun main() {
    val barCodes = readInput("Day04")

    
    val part1 = barCodes
        .sumOf {  findMinimum(it)}
    
    
    
    println("Part 1: $part1")

    assert(part1 == 8039)
    

}


private fun minInstructions(code: String): Int {
    if (code.isEmpty()) return 1
    for (size in 1..code.length) {
        val chunks = code.chunked(size)
        if (chunks.toSet().size == 1) return size
        if (chunks.toSet().size == 2 && chunks.dropLast(1).toSet().size == 1 && chunks.first().indexOf(chunks.last())==0) return size

        }
    
    return code.length
}

private fun findMinimum(code: String): Int {
    if (code.toSet().size == 1) return 1
    if (code.toSet().size == 2 && '?' in code) return 1
   return permutation(code, code.toSet() - '?', emptySet()).minOf { minInstructions(it) }

}

private fun permutation(code: String, letters: Set<Char>, permutations: Set<String>): Set<String> {
    if ('?' !in code) {
        //println(permutations + code)
        return permutations + code
    }
    return letters.flatMap { letter ->
            permutation(code.replaceFirst('?', letter), letters, permutations)
        }
        .toSet()
    
}