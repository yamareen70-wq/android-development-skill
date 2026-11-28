# Precision math engine
- Keep evaluation in pure Kotlin independent of Android UI. Use BigDecimal constructed from decimal strings, not binary floating point. Define MathContext, rounding, precision and formatting explicitly. Use compareTo for numeric equality when scale differs.
- Tokenize input, parse into an AST with documented precedence and associativity, validate syntax, evaluate only supported operations. Never execute user expressions as code. Define unary minus, exponentiation, percent, parentheses and implicit multiplication semantics.
- Handle division by zero, nonterminating division, invalid domains, huge exponents and resource limits. Use structured errors. For transcendental functions use a verified numerical library or explicitly documented approximation; BigDecimal alone does not provide arbitrary-precision trig.
- Keep internal values separate from localized display; support degree/radian modes where relevant. Run expensive computation off the main thread, with cancellation.
- Test 0.1+0.2, 1/3, zero division, nested parentheses, negative exponents, precedence, malformed input and extreme values. Graph discontinuities without connecting across invalid samples.
