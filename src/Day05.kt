fun main() {
    val operations = readInput("Day05").first().split(" ")
    
    val operationCombinationsSingle = operations.map{listOf(it)}
    
    val operationCombinationsDouble = 
        operations.flatMap { first -> 
            operations.map {second -> listOf(first, second)}
        }
    
    val operationCombinationsTriple = 
        operationCombinationsDouble.flatMap { firstAndSecond ->
            operations.map { third -> firstAndSecond + third}
        }
    
    val allOperationsToTest = operationCombinationsSingle + operationCombinationsDouble + operationCombinationsTriple
    
    
    val part1 = allOperationsToTest.map { operations -> operate(operations) }
        .toSet()
        .sum()
    
    println("Part1: $part1")
    

}
    

private fun operate(operations: List<String>): Int {
    var number = 0
    operations.forEach { operation ->
         number = when (operation) {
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
            else -> 0

        }
    }
    return number
}
