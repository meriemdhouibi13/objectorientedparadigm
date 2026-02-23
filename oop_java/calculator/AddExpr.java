/*
 * ============================================================================
 * AddExpr.java — Concrete addition expression (Polymorphism)
 * ============================================================================
 */
package calculator;

public class AddExpr extends BinaryExpr {

    public AddExpr(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    protected long applyOperator(long leftVal, long rightVal) {
        return leftVal + rightVal;
    }

    @Override
    protected String operatorSymbol() {
        return "+";
    }
}
