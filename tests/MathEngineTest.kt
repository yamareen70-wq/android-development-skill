package skill.template
import org.junit.Test
import org.junit.Assert.*
class MathEngineTest {
    @Test fun precision() { assertEquals("0.3", MathEngine.evaluate("0.1+0.2").toPlainString()) }
    @Test fun precedence() { assertEquals("14", MathEngine.evaluate("2+3*4").toPlainString()) }
    @Test fun parentheses() { assertEquals("-20", MathEngine.evaluate("-(2+3)*4").toPlainString()) }
    @Test(expected = ArithmeticException::class) fun zeroDivision() { MathEngine.evaluate("1/0") }
    @Test(expected = IllegalArgumentException::class) fun invalid() { MathEngine.evaluate("2+foo") }
}
