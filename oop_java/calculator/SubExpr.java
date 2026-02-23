/*
 * ============================================================================
 * SubExpr.java — Concrete subtraction expression (Polymorphism)
 * ============================================================================
 */
package calculator;

public class SubExpr extends BinaryExpr {

    public SubExpr(Expression left, Expression right) {
        super(left, right);
    }

    @Override
    protected long applyOperator(long leftVal, long rightVal) {
        return leftVal - rightVal;
    }

    @Override
    protected String operatorSymbol() {
        return "-";
    }
}
