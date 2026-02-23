/*
 * ============================================================================
 * NumberExpr.java — Leaf node (Encapsulation)
 * ============================================================================
 * Encapsulates a single numeric value. The value is private and immutable.
 */
package calculator;

public class NumberExpr extends Expression {

    private final long value;

    public NumberExpr(long value) {
        this.value = value;
    }

    /** Polymorphic override — simply returns the stored value. */
    @Override
    public long evaluate() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
