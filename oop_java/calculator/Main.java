/*
 * ============================================================================
 * Main.java — Entry point & demonstration of polymorphism
 * ============================================================================
 * Notice that main() never checks the *concrete* type of an Expression.
 * It simply calls expr.evaluate(), and the JVM dispatches to the correct
 * overridden method at run-time. This is dynamic dispatch / polymorphism.
 */
package calculator;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== OOP Calculator (Java) ===\n");

        String[] tests = {
            "42",
            "2 + 3",
            "2 + 3 * 4",
            "(2 + 3) * 4",
            "100 / (2 + 3)",
            "(10 + 20) * (30 - 40)",
        };

        for (String input : tests) {
            System.out.println("Input:  " + input);
            try {
                // Parse returns an Expression — we don't know or care
                // whether it's a NumberExpr, AddExpr, MulExpr, etc.
                Expression expr = Parser.parse(input);

                // evaluate() is dispatched polymorphically
                long result = expr.evaluate();
                System.out.println("Tree:   " + expr);
                System.out.println("Result: " + result);
            } catch (Exception e) {
                System.out.println("Error:  " + e.getMessage());
            }
            System.out.println();
        }

        /* --- Demonstrate polymorphism directly --- */
        System.out.println("=== Polymorphism Demo ===\n");
        Expression[] expressions = {
            new NumberExpr(7),
            new AddExpr(new NumberExpr(3), new NumberExpr(4)),
            new MulExpr(new NumberExpr(5), new NumberExpr(6)),
            new SubExpr(new NumberExpr(10), new NumberExpr(3)),
            new DivExpr(new NumberExpr(20), new NumberExpr(4)),
        };

        // Same method call on different concrete types — polymorphism!
        for (Expression expr : expressions) {
            System.out.println(expr.getClass().getSimpleName()
                + ":  " + expr + "  =  " + expr.evaluate());
        }
    }
}
