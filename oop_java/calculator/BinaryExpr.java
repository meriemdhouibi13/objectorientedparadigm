/*
 * ============================================================================
 * BinaryExpr.java — Abstract intermediate class (Inheritance)
 * ============================================================================
 * Captures the shared structure of all binary operations: a left operand and
 * a right operand. Concrete subclasses (AddExpr, SubExpr, MulExpr, DivExpr)
 * only need to implement the actual computation.
 *
 * KEY OOP CONCEPTS DEMONSTRATED:
 *   • Inheritance    — inherits from Expression.
 *   • Encapsulation  — left and right are protected (accessible to subclasses
 *                       but hidden from outside code).
 *   • Template Method — evaluate() calls the abstract applyOperator() hook,
 *                       letting subclasses define only the operation.
 */
package calculator;

public abstract class BinaryExpr extends Expression {

    /* Protected so subclasses can access, but external code cannot */
    protected final Expression left;
    protected final Expression right;

    protected BinaryExpr(Expression left, Expression right) {
        this.left  = left;
        this.right = right;
    }

    /** Subclasses implement this to define +, -, *, / behaviour. */
    protected abstract long applyOperator(long leftVal, long rightVal);

    /** Returns the symbol for display ("+", "-", etc.). */
    protected abstract String operatorSymbol();

    /**
     * Template method: evaluate both children, then delegate to
     * applyOperator() — the concrete subclass decides what to compute.
     * This is dynamic dispatch (polymorphism) at work.
     */
    @Override
    public long evaluate() {
        long leftVal  = left.evaluate();
        long rightVal = right.evaluate();
        return applyOperator(leftVal, rightVal);
    }

    @Override
    public String toString() {
        return "(" + left + " " + operatorSymbol() + " " + right + ")";
    }
}
