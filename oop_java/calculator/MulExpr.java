/*
 * ============================================================================
 * MulExpr.java — Concrete multiplication expression (Polymorphism)
 * ============================================================================
 */
package calculator;

public class MulExpr extends BinaryExpr {

    public MulExpr(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    protected long applyOperator(long leftVal, long rightVal) {
        return leftVal * rightVal;
    }

    @Override
    protected String operatorSymbol() {
        return "*";
    }
}
