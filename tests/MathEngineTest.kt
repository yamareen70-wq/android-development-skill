package skill.template
import org.junit.Test
import org.junit.Assert.*
class MathEngineTest {
 @Test fun precision(){assertEquals("0.3",MathEngine.evaluate("0.1+0.2").toPlainString())}
 @Test fun powers(){assertEquals("512",MathEngine.evaluate("2^3^2").toPlainString());assertEquals("-4",MathEngine.evaluate("-2^2").toPlainString())}
 @Test fun root(){assertEquals(0,MathEngine.evaluate("sqrt(9)").compareTo(java.math.BigDecimal("3")))}
 @Test fun trig(){assertEquals(1.0,MathEngine.evaluate("sin(90)",degrees=true).toDouble(),1e-12)}
 @Test fun division(){ failure("1/0", MathError.DIVISION_BY_ZERO) }
 @Test fun invalid(){ failure("2+", MathError.INVALID_INPUT) }
 @Test fun fractionalPower(){ failure("2^0.5", MathError.NON_INTEGER_EXPONENT) }
 @Test fun undefinedTangent(){ failure("tan(90)", MathError.DOMAIN, true) }
 @Test fun exactQuadrants(){assertEquals(0,MathEngine.evaluate("sin(180)",degrees=true).signum())}
 private fun failure(input:String, code:MathError, degrees:Boolean=false){try { MathEngine.evaluate(input,degrees=degrees); fail() } catch(e:MathFailure){assertEquals(code,e.code)}}
}
