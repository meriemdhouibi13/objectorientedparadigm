/*
 * ============================================================================
 * Tokenizer.java — Encapsulated lexer
 * ============================================================================
 * All internal state (input characters, position) is private. The only public
 * method is nextToken(), enforcing encapsulation.
 */
package calculator;

public class Tokenizer {

    /* ---- Private state ---- */
    private final char[] input;
    private int pos;

    /* ---- Constructor ---- */
    public Tokenizer(String input) {
        this.input = input.toCharArray();
        this.pos   = 0;
    }

    /* ---- Private helpers ---- */
    private boolean hasMore() {
        return pos < input.length;
    }

    private char current() {
        return input[pos];
    }

    private void advance() {
        pos++;
    }

    private void skipWhitespace() {
        while (hasMore() && Character.isWhitespace(current())) {
            advance();
        }
    }

    private long readNumber() {
        long num = 0;
        while (hasMore() && Character.isDigit(current())) {
            num = num * 10 + (current() - '0');
            advance();
        }
        return num;
    }

    /* ---- Public interface ---- */
    public Token nextToken() {
        skipWhitespace();

        if (!hasMore()) {
            return new Token(Token.Type.EOF);
        }

        char ch = current();

        if (Character.isDigit(ch)) {
            return new Token(Token.Type.NUMBER, readNumber());
        }

        advance();
        switch (ch) {
            case '+': return new Token(Token.Type.PLUS);
            case '-': return new Token(Token.Type.MINUS);
            case '*': return new Token(Token.Type.STAR);
            case '/': return new Token(Token.Type.SLASH);
            case '(': return new Token(Token.Type.LPAREN);
            case ')': return new Token(Token.Type.RPAREN);
            default:
                throw new RuntimeException("Unexpected character: '" + ch + "'");
        }
    }
}
