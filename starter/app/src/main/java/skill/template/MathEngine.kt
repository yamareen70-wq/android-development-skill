package skill.template
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.*
object MathEngine {
    fun evaluate(input: String, mc: MathContext = MathContext.DECIMAL128, degrees: Boolean = false): BigDecimal {
        require(input.length in 1..512)
        val p = Parser(input, mc, degrees)
        val result = p.expr(0)
        p.skip()
        require(p.i == input.length) { "Unexpected token" }
        return result
    }
    private class Parser(val s: String, val mc: MathContext, val degrees: Boolean) {
        var i = 0
        fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun take(c: Char): Boolean { skip(); if (i < s.length && s[i] == c) { i++; return true }; return false }
        fun guard(d: Int) { require(d <= 64) { "Expression too deep" } }
        fun expr(d: Int): BigDecimal {
            guard(d)
            var v = term(d)
            while (true) v = when {
                take('+') -> v.add(term(d), mc)
                take('-') -> v.subtract(term(d), mc)
                else -> return v
            }
        }
        fun term(d: Int): BigDecimal {
            var v = unary(d)
            while (true) v = when {
                take('*') -> v.multiply(unary(d), mc)
                take('/') -> v.divide(unary(d), mc)
                else -> return v
            }
        }
        fun unary(d: Int): BigDecimal {
            guard(d)
            if (take('+')) return unary(d+1)
            if (take('-')) return unary(d+1).negate(mc)
            val base = atom(d)
            if (!take('^')) return base
            val exp = unary(d+1).intValueExact()
            require(exp in -1000..1000) { "Exponent out of range" }
            return if (exp >= 0) base.pow(exp, mc) else BigDecimal.ONE.divide(base.pow(-exp, mc), mc)
        }
        fun atom(d: Int): BigDecimal {
            guard(d)
            if (take('(')) { val v = expr(d+1); require(take(')')); return v }
            skip()
            val start = i
            if (i < s.length && s[i].isLetter()) {
                while (i < s.length && s[i].isLetter()) i++
                val name = s.substring(start,i).lowercase(java.util.Locale.ROOT)
                if (name == "pi") return BigDecimal("3.141592653589793238462643383279503", mc)
                if (name == "e") return BigDecimal("2.718281828459045235360287471352662", mc)
                require(take('(')); val x = expr(d+1); require(take(')'))
                if (name == "abs") return x.abs(mc)
                if (name == "sqrt") return x.sqrtCompat(mc)
                val n = x.toDouble()
                val angle = if (degrees) Math.toRadians(n) else n
                val y = when(name) {
                    "sin" -> sin(angle); "cos" -> cos(angle); "tan" -> tan(angle)
                    "ln" -> ln(n); "log" -> log10(n)
                    else -> throw IllegalArgumentException("Unknown function")
                }
                require(y.isFinite()) { "Domain error" }
                return BigDecimal.valueOf(y).round(mc)
            }
            while (i < s.length && (s[i] in '0'..'9' || s[i] == '.')) i++
            require(i > start) { "Expected number" }
            return s.substring(start,i).toBigDecimal(mc)
        }
    }
    private fun BigDecimal.sqrtCompat(mc: MathContext): BigDecimal {
        require(signum() >= 0) { "Domain error" }
        if (signum() == 0) return BigDecimal.ZERO
        require(mc.precision in 1..1000)
        val work = MathContext(mc.precision + 8, mc.roundingMode)
        var x = BigDecimal.ONE.scaleByPowerOfTen(Math.floorDiv(precision()-scale(),2))
        repeat(mc.precision + 20) {
            val next = x.add(divide(x,work),work).divide(BigDecimal("2"),work)
            if (next.compareTo(x) == 0) return next.round(mc)
            x = next
        }
        return x.round(mc)
    }
}
