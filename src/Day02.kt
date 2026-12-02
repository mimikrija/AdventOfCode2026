import java.util.Collections

fun main() {
    
    val rawInput = readInput("Day02")[0].toCharArray().toList()
    println("rawInput: $rawInput")
    
    val waypoints = ("roygbv").toCharArray().toMutableList()
    
    
    var total = 0
    var stack = ArrayDeque(rawInput)
    while (stack.isNotEmpty()) {
        val nextColor = stack.removeFirst()
        total += goToNextColor(nextColor, waypoints)
        //println("nextColor: $nextColor, waypoints: $waypoints, $total")
    }
    
    
    
    println("total: $total")
    
    // part 2
    
    val part2 = rawInput.groupingBy { it }.eachCount().map{ it.key to it.value }.toMap()
    println("part2: $part2")
    

    
    
    val part2input = ("r"+ "oygbv".reversed())
        .map { it.toString().repeat(part2[it]?:0) }
        .joinToString("")
    println("part2 input: $part2input")

    total = 0
    stack = ArrayDeque(part2input.toCharArray().toList())
    val waypoints2 = ("roygbv").toCharArray().toMutableList()
    while (stack.isNotEmpty()) {
        val nextColor = stack.removeFirst()
        total += goToNextColor(nextColor, waypoints2)
        //println("nextColor: $nextColor, waypoints: $waypoints2, $total")
    }
    
    
    
    println("total: $total")
    
//    println("Part 1: $part1")    
//    println("Part 2: $part2")
//
//    assert(part1 == 57062816)
//    assert(part2 == 163021374)
}
fun goToNextColor(color: Char, waypoints: MutableList<Char>): Int {
    var count = 0
    while (true){
            Collections.rotate(waypoints, -1)
            count++
        if (waypoints[0] == color) break
        }
    return count
    }
