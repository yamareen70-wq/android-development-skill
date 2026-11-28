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
        require(p.i == input.length) { "Unexpected token" } // technical-literal: diagnostic
        return result
    }
    private class Parser(val s: String, val mc: MathContext, val degrees: Boolean) {
        var i = 0
        fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun take(c: Char): Boolean { skip(); if (i < s.length && s[i] == c) { i++; return true }; return false }
        fun guard(d: Int) { require(d <= 64) { "Expression too deep" } } // technical-literal: diagnostic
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
                take('/') -> v.divide(unary(d), mc) // technical-literal: math-syntax
                else -> return v
            }
        }
        fun unary(d: Int): BigDecimal {
            guard(d)
            if (take('+')) return unary(d+1) // technical-literal: math-syntax
            if (take('-')) return unary(d+1).negate(mc) // technical-literal: math-syntax
            val base = atom(d)
            if (!take('^')) return base // technical-literal: math-syntax
            val exp = unary(d+1).intValueExact()
            require(exp in -1000..1000) { "Exponent out of range" } // technical-literal: diagnostic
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
                val angle = if (degrees) Math.toRadians(n) else n
                val y = when(name) {
                    "sin" -> sin(angle); "cos" -> cos(angle); "tan" -> tan(angle) // technical-literal: math-syntax
                    "ln" -> ln(n); "log" -> log10(n) // technical-literal: math-syntax
                    else -> throw IllegalArgumentException("Unknown function") // technical-literal: diagnostic
                }
                require(y.isFinite()) { "Domain error" } // technical-literal: diagnostic
                return BigDecimal.valueOf(y).round(mc)
            }
            while (i < s.length && (s[i] in '0'..'9' || s[i] == '.')) i++ // technical-literal: math-syntax
            require(i > start) { "Expected number" } // technical-literal: diagnostic
            return s.substring(start,i).toBigDecimal(mc)
        }
    }
    private fun BigDecimal.sqrtCompat(mc: MathContext): BigDecimal {
        require(signum() >= 0) { "Domain error" } // technical-literal: diagnostic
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
