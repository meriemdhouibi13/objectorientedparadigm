/*
 * ============================================================================
 * Expression.java — Abstract base class (Abstraction + Polymorphism)
 * ============================================================================
 * This is the ROOT of the inheritance hierarchy for all expression nodes.
 *
 * KEY OOP CONCEPTS DEMONSTRATED:
 *   • Abstraction  — clients work with the Expression type without knowing
 *                     whether it is a NumberExpr, AddExpr, etc.
 *   • Polymorphism — evaluate() is declared abstract here and overridden in
 *                     every concrete subclass, so the caller can simply write
 *                     expr.evaluate() and the correct version is dispatched
 *                     at run-time (dynamic dispatch / virtual method call).
 */
package calculator;

public abstract class Expression {

    /**
     * Evaluate this expression and return its numeric result.
     * Each subclass provides its own implementation (polymorphism).
     */
    public abstract long evaluate();

    /**
     * Return a human-readable representation of the expression tree.
     * Also overridden polymorphically in each subclass.
     */
    @Override
    public abstract String toString();
}
