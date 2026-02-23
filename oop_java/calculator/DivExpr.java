/*
 * ============================================================================
 * DivExpr.java — Concrete division expression (Polymorphism + Encapsulation)
 * ============================================================================
 * Encapsulates the division-by-zero guard inside the class itself, rather
 * than relying on external code to check before calling.
 */
package calculator;

public class DivExpr extends BinaryExpr {

    public DivExpr(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    protected long applyOperator(long leftVal, long rightVal) {
        if (rightVal == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return leftVal / rightVal;
    }

    @Override
    protected String operatorSymbol() {
        return "/";
    }
}
