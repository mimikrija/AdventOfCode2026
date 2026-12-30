import java.math.BigInteger
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = Path("src/$name.txt").readText().trim().lines()

fun readInputNoLines(name: String) = Path("src/$name.txt").readText()

/**
 * Converts string to md5 hash.
 */
fun String.md5() =
    BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
        .toString(16)
        .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

data class Coordinate(
    val x: Int,
    val y: Int,
) {
    operator fun plus(other: Coordinate) = Coordinate(x + other.x, y + other.y)

    operator fun div(other: Int) = Coordinate(x / other, y / other)

    operator fun times(other: Int) = Coordinate(other * x, other * y)

    fun distanceTo(other: Coordinate) = Coordinate(other.x - x, other.y - y)
}
