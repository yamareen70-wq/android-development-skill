package skill.template
import org.junit.Test
import org.junit.Assert.*
class MathEngineTest {
 @Test fun precision(){assertEquals("0.3",MathEngine.evaluate("0.1+0.2").toPlainString())}
 @Test fun powers(){assertEquals("512",MathEngine.evaluate("2^3^2").toPlainString());assertEquals("-4",MathEngine.evaluate("-2^2").toPlainString())}
 @Test fun root(){assertEquals(0,MathEngine.evaluate("sqrt(9)").compareTo(java.math.BigDecimal("3")))}
 @Test fun trig(){assertEquals(1.0,MathEngine.evaluate("sin(90)",degrees=true).toDouble(),1e-12)}
 @Test(expected=ArithmeticException::class) fun division(){MathEngine.evaluate("1/0")}
 @Test(expected=IllegalArgumentException::class) fun invalid(){MathEngine.evaluate("2+")}
}
