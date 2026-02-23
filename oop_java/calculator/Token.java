/*
 * ============================================================================
 * Token.java — Encapsulated token representation
 * ============================================================================
 * Demonstrates encapsulation: all fields are private, accessed only through
 * getters. The TokenType enum is a nested type.
 */
package calculator;

public class Token {

    /* ---- Nested enum for token kinds ---- */
    public enum Type {
        NUMBER, PLUS, MINUS, STAR, SLASH, LPAREN, RPAREN, EOF
    }

    /* ---- Private state (encapsulation) ---- */
    private final Type type;
    private final long value;   // meaningful only when type == NUMBER

    /* ---- Constructors ---- */
    public Token(Type type) {
        this(type, 0);
    }

    public Token(Type type, long value) {
        this.type  = type;
        this.value = value;
    }

    /* ---- Public accessors ---- */
    public Type getType()  { return type;  }
    public long getValue() { return value; }

    @Override
    public String toString() {
        if (type == Type.NUMBER) return "NUMBER(" + value + ")";
        return type.name();
    }
}
