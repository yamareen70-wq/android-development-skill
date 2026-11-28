package skill.template
import java.math.BigDecimal
import java.math.MathContext
object MathEngine {
    fun evaluate(input: String, mc: MathContext = MathContext.DECIMAL128): BigDecimal {
        require(input.length <= 512) { "Expression too long" }
        val parser = Parser(input, mc)
        val value = parser.expr(0)
        parser.skip()
        require(parser.i == input.length) { "Unexpected token" }
        return value
    }
    private class Parser(val s: String, val mc: MathContext) {
        var i = 0
        fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun take(c: Char): Boolean { skip(); if (i < s.length && s[i] == c) { i++; return true }; return false }
        fun expr(depth: Int): BigDecimal {
            require(depth <= 64) { "Expression too deep" }
            var v = term(depth)
            while (true) v = when {
                take('+') -> v.add(term(depth), mc)
                take('-') -> v.subtract(term(depth), mc)
                else -> return v
            }
        }
        fun term(depth: Int): BigDecimal {
            var v = unary(depth)
            while (true) v = when {
                take('*') -> v.multiply(unary(depth), mc)
                take('/') -> v.divide(unary(depth), mc)
                else -> return v
            }
        }
        fun unary(depth: Int): BigDecimal {
            require(depth <= 64) { "Expression too deep" }
            if (take('+')) return unary(depth + 1)
            if (take('-')) return unary(depth + 1).negate(mc)
            if (take('(')) { val v = expr(depth + 1); require(take(')')) { "Missing )" }; return v }
            skip()
            val start = i
            while (i < s.length && (s[i] in '0'..'9' || s[i] == '.')) i++
            require(i > start) { "Expected number" }
            return s.substring(start, i).toBigDecimal(mc)
        }
    }
}
