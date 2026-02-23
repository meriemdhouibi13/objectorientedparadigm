"""
============================================================================
OOP Calculator Parser in Python
============================================================================
Re-implements the same calculator from the procedural C / Rust version using
full object-oriented design in Python.

KEY OOP CONCEPTS DEMONSTRATED:
  • Abstraction     — Expression is an abstract base class (ABC); callers
                       interact with the Expression interface only.
  • Encapsulation   — Internal fields use the _ prefix convention (Python's
                       "protected"); Tokenizer and Parser expose only the
                       public API they need.
  • Inheritance     — NumberExpr and BinaryExpr extend Expression;
                       AddExpr/SubExpr/MulExpr/DivExpr extend BinaryExpr.
  • Polymorphism    — evaluate() is overridden in every concrete subclass.
                       Calling expr.evaluate() dispatches to the correct
                       implementation at run-time (dynamic dispatch).

Grammar:
  Expression → Term (('+' | '-') Term)*
  Term       → Factor (('*' | '/') Factor)*
  Factor     → NUMBER | '(' Expression ')'
============================================================================
"""

from abc import ABC, abstractmethod
from enum import Enum, auto
from typing import Optional


# ===========================================================================
#  TOKEN
# ===========================================================================

class TokenType(Enum):
    """Enumeration of all token kinds."""
    NUMBER  = auto()
    PLUS    = auto()
    MINUS   = auto()
    STAR    = auto()
    SLASH   = auto()
    LPAREN  = auto()
    RPAREN  = auto()
    EOF     = auto()


class Token:
    """
    Encapsulated token representation.

    Fields are name-mangled with a leading underscore to signal they are
    private, and are accessed exclusively through properties (encapsulation).
    """

    def __init__(self, token_type: TokenType, value: int = 0):
        self._type = token_type
        self._value = value

    @property
    def type(self) -> TokenType:
        return self._type

    @property
    def value(self) -> int:
        return self._value

    def __repr__(self) -> str:
        if self._type == TokenType.NUMBER:
            return f"NUMBER({self._value})"
        return self._type.name


# ===========================================================================
#  TOKENIZER  (encapsulated lexer)
# ===========================================================================

class Tokenizer:
    """
    Breaks an input string into a stream of Tokens.

    All internal state (_input, _pos) is private. The only public method
    is next_token() — enforcing encapsulation.
    """

    def __init__(self, text: str):
        self._input = text
        self._pos = 0

    # ---- private helpers ----

    def _has_more(self) -> bool:
        return self._pos < len(self._input)

    def _current(self) -> str:
        return self._input[self._pos]

    def _advance(self) -> None:
        self._pos += 1

    def _skip_whitespace(self) -> None:
        while self._has_more() and self._current().isspace():
            self._advance()

    def _read_number(self) -> int:
        start = self._pos
        while self._has_more() and self._current().isdigit():
            self._advance()
        return int(self._input[start:self._pos])

    # ---- public interface ----

    def next_token(self) -> Token:
        """Return the next token from the input stream."""
        self._skip_whitespace()

        if not self._has_more():
            return Token(TokenType.EOF)

        ch = self._current()

        if ch.isdigit():
            return Token(TokenType.NUMBER, self._read_number())

        self._advance()
        mapping = {
            '+': TokenType.PLUS,
            '-': TokenType.MINUS,
            '*': TokenType.STAR,
            '/': TokenType.SLASH,
            '(': TokenType.LPAREN,
            ')': TokenType.RPAREN,
        }
        if ch in mapping:
            return Token(mapping[ch])

        raise RuntimeError(f"Unexpected character: '{ch}'")


# ===========================================================================
#  EXPRESSION HIERARCHY  (Abstraction + Inheritance + Polymorphism)
# ===========================================================================

class Expression(ABC):
    """
    Abstract base class for all expression nodes.

    Defines the INTERFACE that every expression must support. Client code
    only ever handles Expression references, never concrete types — this is
    *abstraction*. The correct evaluate() method is chosen at run-time via
    *dynamic dispatch* (polymorphism).
    """

    @abstractmethod
    def evaluate(self) -> int:
        """Evaluate the expression tree and return the integer result."""
        ...

    @abstractmethod
    def __str__(self) -> str:
        """Return a human-readable representation of the expression."""
        ...


class NumberExpr(Expression):
    """
    Leaf node — wraps a single numeric value.
    Demonstrates encapsulation (private _value) and polymorphism (overrides
    evaluate).
    """

    def __init__(self, value: int):
        self._value = value

    def evaluate(self) -> int:
        return self._value

    def __str__(self) -> str:
        return str(self._value)


class BinaryExpr(Expression, ABC):
    """
    Abstract intermediate class for all binary operations.

    Captures the shared structure (left operand, right operand) and
    provides a template for evaluation.  Concrete subclasses only need
    to implement _apply_operator() — a classic Template Method pattern.

    KEY OOP CONCEPTS:
      • Inheritance  — extends Expression
      • Encapsulation — _left and _right are protected
      • Template Method — evaluate() delegates to _apply_operator()
    """

    def __init__(self, left: Expression, right: Expression):
        self._left = left
        self._right = right

    @abstractmethod
    def _apply_operator(self, left_val: int, right_val: int) -> int:
        """Subclasses define the actual operation (+, -, *, /)."""
        ...

    @abstractmethod
    def _operator_symbol(self) -> str:
        """Return the operator symbol for display."""
        ...

    def evaluate(self) -> int:
        """
        Template method: evaluate both children, then dispatch to
        _apply_operator() — the concrete subclass decides what to compute.
        """
        left_val = self._left.evaluate()
        right_val = self._right.evaluate()
        return self._apply_operator(left_val, right_val)

    def __str__(self) -> str:
        return f"({self._left} {self._operator_symbol()} {self._right})"


# ---- Concrete operator classes (polymorphism: each overrides _apply_operator) ----

class AddExpr(BinaryExpr):
    """Addition expression."""

    def _apply_operator(self, left_val: int, right_val: int) -> int:
        return left_val + right_val

    def _operator_symbol(self) -> str:
        return "+"


class SubExpr(BinaryExpr):
    """Subtraction expression."""

    def _apply_operator(self, left_val: int, right_val: int) -> int:
        return left_val - right_val

    def _operator_symbol(self) -> str:
        return "-"


class MulExpr(BinaryExpr):
    """Multiplication expression."""

    def _apply_operator(self, left_val: int, right_val: int) -> int:
        return left_val * right_val

    def _operator_symbol(self) -> str:
        return "*"


class DivExpr(BinaryExpr):
    """
    Division expression.
    Encapsulates the division-by-zero guard inside the class itself.
    """

    def _apply_operator(self, left_val: int, right_val: int) -> int:
        if right_val == 0:
            raise ZeroDivisionError("Division by zero")
        return left_val // right_val

    def _operator_symbol(self) -> str:
        return "/"


# ===========================================================================
#  PARSER  (encapsulated recursive-descent parser)
# ===========================================================================

class Parser:
    """
    Recursive-descent parser that builds an Expression tree from a string.

    All internal state is private. The only public interface is the class
    method parse(), enforcing encapsulation.
    """

    def __init__(self, text: str):
        self._tokenizer = Tokenizer(text)
        self._current_token = self._tokenizer.next_token()

    def _advance(self) -> None:
        self._current_token = self._tokenizer.next_token()

    # ---- Recursive-descent grammar rules ----

    def _parse_expression(self) -> Expression:
        """Expression → Term (('+' | '-') Term)*"""
        left = self._parse_term()

        while self._current_token.type in (TokenType.PLUS, TokenType.MINUS):
            op = self._current_token.type
            self._advance()
            right = self._parse_term()
            left = AddExpr(left, right) if op == TokenType.PLUS else SubExpr(left, right)

        return left

    def _parse_term(self) -> Expression:
        """Term → Factor (('*' | '/') Factor)*"""
        left = self._parse_factor()

        while self._current_token.type in (TokenType.STAR, TokenType.SLASH):
            op = self._current_token.type
            self._advance()
            right = self._parse_factor()
            left = MulExpr(left, right) if op == TokenType.STAR else DivExpr(left, right)

        return left

    def _parse_factor(self) -> Expression:
        """Factor → NUMBER | '(' Expression ')'"""
        if self._current_token.type == TokenType.NUMBER:
            val = self._current_token.value
            self._advance()
            return NumberExpr(val)

        if self._current_token.type == TokenType.LPAREN:
            self._advance()  # skip '('
            expr = self._parse_expression()
            if self._current_token.type != TokenType.RPAREN:
                raise RuntimeError(f"Expected ')', found {self._current_token}")
            self._advance()  # skip ')'
            return expr

        raise RuntimeError(f"Expected number or '(', found {self._current_token}")

    # ---- Public API ----

    @classmethod
    def parse(cls, text: str) -> Expression:
        """
        Parse the input string and return an Expression tree.
        This is the sole public entry point (encapsulation).
        """
        parser = cls(text)
        expr = parser._parse_expression()
        if parser._current_token.type != TokenType.EOF:
            raise RuntimeError(f"Unexpected token: {parser._current_token}")
        return expr


# ===========================================================================
#  MAIN — test driver & polymorphism demonstration
# ===========================================================================

def main():
    print("=== OOP Calculator (Python) ===\n")

    tests = [
        "42",
        "2 + 3",
        "2 + 3 * 4",
        "(2 + 3) * 4",
        "100 / (2 + 3)",
        "(10 + 20) * (30 - 40)",
    ]

    for text in tests:
        print(f"Input:  {text}")
        try:
            # Parser.parse() returns an Expression — we don't know or care
            # whether it's a NumberExpr, AddExpr, MulExpr, etc.
            expr = Parser.parse(text)

            # evaluate() is dispatched polymorphically at run-time
            result = expr.evaluate()
            print(f"Tree:   {expr}")
            print(f"Result: {result}")
        except Exception as e:
            print(f"Error:  {e}")
        print()

    # --- Demonstrate polymorphism directly ---
    print("=== Polymorphism Demo ===\n")

    expressions: list[Expression] = [
        NumberExpr(7),
        AddExpr(NumberExpr(3), NumberExpr(4)),
        MulExpr(NumberExpr(5), NumberExpr(6)),
        SubExpr(NumberExpr(10), NumberExpr(3)),
        DivExpr(NumberExpr(20), NumberExpr(4)),
    ]

    # Same method call on different concrete types — polymorphism!
    for expr in expressions:
        class_name = type(expr).__name__
        print(f"{class_name:12s}:  {expr}  =  {expr.evaluate()}")


if __name__ == "__main__":
    main()
