/*
 * ============================================================================
 * Parser.java — Recursive-descent parser (Encapsulation)
 * ============================================================================
 * The parser's internal state (tokenizer, current token) is fully private.
 * Clients interact only through the static parse() factory method.
 */
package calculator;

public class Parser {

    /* ---- Private state ---- */
    private final Tokenizer tokenizer;
    private Token currentToken;

    /* ---- Private constructor — use the static parse() method ---- */
    private Parser(String input) {
        this.tokenizer    = new Tokenizer(input);
        this.currentToken = tokenizer.nextToken();
    }

    private void advance() {
        currentToken = tokenizer.nextToken();
    }

    /* ---- Recursive-descent rules ---- */

    /** Expression → Term (('+' | '-') Term)* */
    private Expression parseExpression() {
        Expression left = parseTerm();

        while (currentToken.getType() == Token.Type.PLUS ||
               currentToken.getType() == Token.Type.MINUS) {
            Token.Type op = currentToken.getType();
            advance();
            Expression right = parseTerm();
            left = (op == Token.Type.PLUS)
                    ? new AddExpr(left, right)
                    : new SubExpr(left, right);
        }
        return left;
    }

    /** Term → Factor (('*' | '/') Factor)* */
    private Expression parseTerm() {
        Expression left = parseFactor();

        while (currentToken.getType() == Token.Type.STAR ||
               currentToken.getType() == Token.Type.SLASH) {
            Token.Type op = currentToken.getType();
            advance();
            Expression right = parseFactor();
            left = (op == Token.Type.STAR)
                    ? new MulExpr(left, right)
                    : new DivExpr(left, right);
        }
        return left;
    }

    /** Factor → NUMBER | '(' Expression ')' */
    private Expression parseFactor() {
        if (currentToken.getType() == Token.Type.NUMBER) {
            long val = currentToken.getValue();
            advance();
            return new NumberExpr(val);
        }

        if (currentToken.getType() == Token.Type.LPAREN) {
            advance();  // skip '('
            Expression expr = parseExpression();
            if (currentToken.getType() != Token.Type.RPAREN) {
                throw new RuntimeException("Expected ')', found " + currentToken);
            }
            advance();  // skip ')'
            return expr;
        }

        throw new RuntimeException("Expected number or '(', found " + currentToken);
    }

    /* ---- Public API ---- */

    /**
     * Parse the given input string and return an Expression tree.
     * This is the sole public entry point (encapsulation of parser internals).
     */
    public static Expression parse(String input) {
        Parser p = new Parser(input);
        Expression expr = p.parseExpression();
        if (p.currentToken.getType() != Token.Type.EOF) {
            throw new RuntimeException("Unexpected token: " + p.currentToken);
        }
        return expr;
    }
}
