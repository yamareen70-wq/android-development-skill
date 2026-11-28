package skill.template
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.*
enum class MathError { INVALID_INPUT, LIMIT, NON_INTEGER_EXPONENT, DIVISION_BY_ZERO, DOMAIN, UNKNOWN_FUNCTION, ARITHMETIC }
class MathFailure(val code: MathError) : IllegalArgumentException()
object MathEngine {
    fun evaluate(input: String, mc: MathContext = MathContext.DECIMAL128, degrees: Boolean = false): BigDecimal {
        if (input.length !in 1..512 || mc.precision !in 1..1000) throw MathFailure(MathError.LIMIT)
        val p = Parser(input, mc, degrees)
        val result = try { p.expr(0) } catch (e: MathFailure) { throw e } catch (e: ArithmeticException) { throw MathFailure(MathError.ARITHMETIC) } catch (e: IllegalArgumentException) { throw MathFailure(MathError.INVALID_INPUT) }
        p.skip()
        if (p.i != input.length) throw MathFailure(MathError.INVALID_INPUT)
        return result
    }
    private class Parser(val s: String, val mc: MathContext, val degrees: Boolean) {
        var i = 0
        fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun take(c: Char): Boolean { skip(); if (i < s.length && s[i] == c) { i++; return true }; return false }
        fun guard(d: Int) { if (d > 64) throw MathFailure(MathError.LIMIT) }
        fun expr(d: Int): BigDecimal {
            guard(d)
            var v = term(d)
            while (true) v = when {
                take('+') -> v.add(term(d), mc) // technical-literal: math-syntax
                take('-') -> v.subtract(term(d), mc) // technical-literal: math-syntax
                else -> return v
            }
        }
        fun term(d: Int): BigDecimal {
            var v = unary(d)
            while (true) v = when {
                take('*') -> v.multiply(unary(d), mc) // technical-literal: math-syntax
                take('/') -> { val divisor = unary(d); if (divisor.signum() == 0) throw MathFailure(MathError.DIVISION_BY_ZERO); v.divide(divisor, mc) } // technical-literal: math-syntax
                else -> return v
            }
        }
        fun unary(d: Int): BigDecimal {
            guard(d)
            if (take('+')) return unary(d+1) // technical-literal: math-syntax
            if (take('-')) return unary(d+1).negate(mc) // technical-literal: math-syntax
            val base = atom(d)
            if (!take('^')) return base // technical-literal: math-syntax
            val exponent = unary(d+1).stripTrailingZeros()
            if (exponent.scale() > 0) throw MathFailure(MathError.NON_INTEGER_EXPONENT)
            if (exponent.abs() > BigDecimal.valueOf(1000)) throw MathFailure(MathError.LIMIT)
            val exp = exponent.intValueExact()
            if (base.signum() == 0 && exp < 0) throw MathFailure(MathError.DIVISION_BY_ZERO)
            return if (exp >= 0) base.pow(exp, mc) else BigDecimal.ONE.divide(base.pow(-exp, mc), mc)
        }
        fun atom(d: Int): BigDecimal {
            guard(d)
            if (take('(')) { val v = expr(d+1); require(take(')')); return v } // technical-literal: math-syntax
            skip()
            val start = i
            if (i < s.length && s[i].isLetter()) {
                while (i < s.length && s[i].isLetter()) i++
                val name = s.substring(start,i).lowercase(java.util.Locale.ROOT)
                if (name == "pi") return BigDecimal("3.141592653589793238462643383279503", mc) // technical-literal: math-syntax
                if (name == "e") return BigDecimal("2.718281828459045235360287471352662", mc) // technical-literal: math-syntax
                require(take('(')); val x = expr(d+1); require(take(')')) // technical-literal: math-syntax
                if (name == "abs") return x.abs(mc) // technical-literal: math-syntax
                if (name == "sqrt") return x.sqrtCompat(mc) // technical-literal: math-syntax
                val n = x.toDouble()
                val reduced = if (degrees) x.remainder(BigDecimal.valueOf(360)) else null
                val angle = if (reduced != null) Math.toRadians(reduced.toDouble()) else n
                val quadrant = if (reduced != null && reduced.remainder(BigDecimal.valueOf(90)).signum() == 0) ((reduced.divideToIntegralValue(BigDecimal.valueOf(90)).toInt() % 4) + 4) % 4 else null
                val y = when(name) {
                    "sin" -> when(quadrant) { 0, 2 -> 0.0; 1 -> 1.0; 3 -> -1.0; else -> sin(angle) } // technical-literal: math-syntax
                    "cos" -> when(quadrant) { 1, 3 -> 0.0; 0 -> 1.0; 2 -> -1.0; else -> cos(angle) } // technical-literal: math-syntax
                    "tan" -> when(quadrant) { 1, 3 -> throw MathFailure(MathError.DOMAIN); 0, 2 -> 0.0; else -> tan(angle) } // technical-literal: math-syntax
                    "ln" -> ln(n); "log" -> log10(n) // technical-literal: math-syntax
                    else -> throw MathFailure(MathError.UNKNOWN_FUNCTION)
                }
                if (!y.isFinite()) throw MathFailure(MathError.DOMAIN)
                return BigDecimal.valueOf(y).round(mc)
            }
            while (i < s.length && (s[i] in '0'..'9' || s[i] == '.')) i++ // technical-literal: math-syntax
            if (i <= start) throw MathFailure(MathError.INVALID_INPUT)
            return s.substring(start,i).toBigDecimal(mc)
        }
    }
    private fun BigDecimal.sqrtCompat(mc: MathContext): BigDecimal {
        if (signum() < 0) throw MathFailure(MathError.DOMAIN)
        if (signum() == 0) return BigDecimal.ZERO
        require(mc.precision in 1..1000)
        val work = MathContext(mc.precision + 8, mc.roundingMode)
        var x = BigDecimal.ONE.scaleByPowerOfTen(Math.floorDiv(precision()-scale(),2))
        repeat(mc.precision + 20) {
            val next = x.add(divide(x,work),work).divide(BigDecimal("2"),work) // technical-literal: math-syntax
            if (next.compareTo(x) == 0) return next.round(mc)
            x = next
        }
        return x.round(mc)
    }
}
