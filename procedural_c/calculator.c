/*
 * ============================================================================
 * Procedural Calculator Parser in C
 * ============================================================================
 * This is a procedural implementation of an arithmetic expression parser and
 * evaluator. It uses structs, enums, and functions — no classes, no
 * inheritance, no polymorphism. All logic is handled through explicit switch
 * statements and function calls.
 *
 * Grammar:
 *   Expression → Term (('+' | '-') Term)*
 *   Term       → Factor (('*' | '/') Factor)*
 *   Factor     → NUMBER | '(' Expression ')'
 * ============================================================================
 */

#include <stdio.h>
#include <stdlib.h>
#include <ctype.h>
#include <string.h>

/* --------------------------------------------------------------------------
 * Token types — plain enum (no methods, no behaviour)
 * -------------------------------------------------------------------------- */
typedef enum {
    TOKEN_NUMBER,
    TOKEN_PLUS,
    TOKEN_MINUS,
    TOKEN_STAR,
    TOKEN_SLASH,
    TOKEN_LPAREN,
    TOKEN_RPAREN,
    TOKEN_EOF,
    TOKEN_ERROR
} TokenType;

/* --------------------------------------------------------------------------
 * Token — a simple tagged struct
 * -------------------------------------------------------------------------- */
typedef struct {
    TokenType type;
    long      value;   /* only meaningful when type == TOKEN_NUMBER */
} Token;

/* --------------------------------------------------------------------------
 * Tokenizer state — all fields are publicly accessible (no encapsulation)
 * -------------------------------------------------------------------------- */
typedef struct {
    const char *input;
    int         pos;
    int         length;
} Tokenizer;

/* --------------------------------------------------------------------------
 * Expression tree node types
 * -------------------------------------------------------------------------- */
typedef enum {
    EXPR_NUMBER,
    EXPR_BINARY_OP
} ExprType;

typedef enum {
    OP_ADD,
    OP_SUB,
    OP_MUL,
    OP_DIV
} Operator;

/* --------------------------------------------------------------------------
 * Expression node — a tagged union (no virtual dispatch, must switch on type)
 * -------------------------------------------------------------------------- */
typedef struct Expr {
    ExprType type;
    union {
        long number;                         /* EXPR_NUMBER  */
        struct {                             /* EXPR_BINARY_OP */
            Operator     op;
            struct Expr *left;
            struct Expr *right;
        } binary;
    } data;
} Expr;

/* ========================================================================== */
/*  TOKENIZER FUNCTIONS                                                       */
/* ========================================================================== */

void tokenizer_init(Tokenizer *t, const char *input) {
    t->input  = input;
    t->pos    = 0;
    t->length = (int)strlen(input);
}

static void tokenizer_skip_whitespace(Tokenizer *t) {
    while (t->pos < t->length && isspace((unsigned char)t->input[t->pos])) {
        t->pos++;
    }
}

Token tokenizer_next_token(Tokenizer *t) {
    Token tok;
    tokenizer_skip_whitespace(t);

    if (t->pos >= t->length) {
        tok.type  = TOKEN_EOF;
        tok.value = 0;
        return tok;
    }

    char ch = t->input[t->pos];

    if (isdigit((unsigned char)ch)) {
        long num = 0;
        while (t->pos < t->length && isdigit((unsigned char)t->input[t->pos])) {
            num = num * 10 + (t->input[t->pos] - '0');
            t->pos++;
        }
        tok.type  = TOKEN_NUMBER;
        tok.value = num;
        return tok;
    }

    t->pos++;
    tok.value = 0;
    switch (ch) {
        case '+': tok.type = TOKEN_PLUS;   break;
        case '-': tok.type = TOKEN_MINUS;  break;
        case '*': tok.type = TOKEN_STAR;   break;
        case '/': tok.type = TOKEN_SLASH;  break;
        case '(': tok.type = TOKEN_LPAREN; break;
        case ')': tok.type = TOKEN_RPAREN; break;
        default:
            fprintf(stderr, "Unexpected character: '%c'\n", ch);
            tok.type = TOKEN_ERROR;
            break;
    }
    return tok;
}

/* ========================================================================== */
/*  EXPRESSION TREE CONSTRUCTION (manual memory management)                   */
/* ========================================================================== */

Expr *expr_number(long value) {
    Expr *e     = (Expr *)malloc(sizeof(Expr));
    e->type          = EXPR_NUMBER;
    e->data.number   = value;
    return e;
}

Expr *expr_binary(Operator op, Expr *left, Expr *right) {
    Expr *e             = (Expr *)malloc(sizeof(Expr));
    e->type             = EXPR_BINARY_OP;
    e->data.binary.op   = op;
    e->data.binary.left  = left;
    e->data.binary.right = right;
    return e;
}

void expr_free(Expr *e) {
    if (!e) return;
    if (e->type == EXPR_BINARY_OP) {
        expr_free(e->data.binary.left);
        expr_free(e->data.binary.right);
    }
    free(e);
}

/* ========================================================================== */
/*  EVALUATION — explicit switch on node type (no polymorphism)               */
/* ========================================================================== */

int evaluate(const Expr *e, long *result) {
    if (!e) return 0;

    switch (e->type) {
        case EXPR_NUMBER:
            *result = e->data.number;
            return 1;

        case EXPR_BINARY_OP: {
            long left_val, right_val;
            if (!evaluate(e->data.binary.left, &left_val))  return 0;
            if (!evaluate(e->data.binary.right, &right_val)) return 0;

            switch (e->data.binary.op) {
                case OP_ADD: *result = left_val + right_val; break;
                case OP_SUB: *result = left_val - right_val; break;
                case OP_MUL: *result = left_val * right_val; break;
                case OP_DIV:
                    if (right_val == 0) {
                        fprintf(stderr, "Error: Division by zero\n");
                        return 0;
                    }
                    *result = left_val / right_val;
                    break;
            }
            return 1;
        }
    }
    return 0;
}

/* ========================================================================== */
/*  PARSER STATE — another plain struct with exposed internals                */
/* ========================================================================== */

typedef struct {
    Tokenizer tokenizer;
    Token     current_token;
} Parser;

/* Forward declarations */
static Expr *parse_expression(Parser *p);
static Expr *parse_term(Parser *p);
static Expr *parse_factor(Parser *p);

void parser_init(Parser *p, const char *input) {
    tokenizer_init(&p->tokenizer, input);
    p->current_token = tokenizer_next_token(&p->tokenizer);
}

static void parser_advance(Parser *p) {
    p->current_token = tokenizer_next_token(&p->tokenizer);
}

/* Expression → Term (('+' | '-') Term)* */
static Expr *parse_expression(Parser *p) {
    Expr *left = parse_term(p);
    if (!left) return NULL;

    while (p->current_token.type == TOKEN_PLUS ||
           p->current_token.type == TOKEN_MINUS) {
        Operator op = (p->current_token.type == TOKEN_PLUS) ? OP_ADD : OP_SUB;
        parser_advance(p);
        Expr *right = parse_term(p);
        if (!right) { expr_free(left); return NULL; }
        left = expr_binary(op, left, right);
    }
    return left;
}

/* Term → Factor (('*' | '/') Factor)* */
static Expr *parse_term(Parser *p) {
    Expr *left = parse_factor(p);
    if (!left) return NULL;

    while (p->current_token.type == TOKEN_STAR ||
           p->current_token.type == TOKEN_SLASH) {
        Operator op = (p->current_token.type == TOKEN_STAR) ? OP_MUL : OP_DIV;
        parser_advance(p);
        Expr *right = parse_factor(p);
        if (!right) { expr_free(left); return NULL; }
        left = expr_binary(op, left, right);
    }
    return left;
}

/* Factor → NUMBER | '(' Expression ')' */
static Expr *parse_factor(Parser *p) {
    if (p->current_token.type == TOKEN_NUMBER) {
        long val = p->current_token.value;
        parser_advance(p);
        return expr_number(val);
    }

    if (p->current_token.type == TOKEN_LPAREN) {
        parser_advance(p);  /* skip '(' */
        Expr *expr = parse_expression(p);
        if (!expr) return NULL;
        if (p->current_token.type != TOKEN_RPAREN) {
            fprintf(stderr, "Expected ')'\n");
            expr_free(expr);
            return NULL;
        }
        parser_advance(p);  /* skip ')' */
        return expr;
    }

    fprintf(stderr, "Expected number or '('\n");
    return NULL;
}

/* ========================================================================== */
/*  PUBLIC PARSE FUNCTION                                                     */
/* ========================================================================== */

Expr *parse(const char *input) {
    Parser p;
    parser_init(&p, input);

    Expr *expr = parse_expression(&p);
    if (expr && p.current_token.type != TOKEN_EOF) {
        fprintf(stderr, "Unexpected token after expression\n");
        expr_free(expr);
        return NULL;
    }
    return expr;
}

/* ========================================================================== */
/*  MAIN — test driver                                                        */
/* ========================================================================== */

int main(void) {
    printf("=== Procedural Calculator (C) ===\n\n");

    const char *tests[] = {
        "42",
        "2 + 3",
        "2 + 3 * 4",
        "(2 + 3) * 4",
        "100 / (2 + 3)",
        "(10 + 20) * (30 - 40)",
        NULL
    };

    for (int i = 0; tests[i] != NULL; i++) {
        printf("Input:  %s\n", tests[i]);
        Expr *ast = parse(tests[i]);
        if (ast) {
            long result;
            if (evaluate(ast, &result)) {
                printf("Result: %ld\n", result);
            } else {
                printf("Evaluation error\n");
            }
            expr_free(ast);
        } else {
            printf("Parse error\n");
        }
        printf("\n");
    }

    return 0;
}
