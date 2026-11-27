public enum TokenType {
    KEYWORD,
    IDENTIFIER,
    INTEGER,
    FLOAT,
    STRING,

    OP_PLUS,
    OP_MINUS,
    OP_MUL,
    OP_DIV,
    OP_MOD,

    OP_EQ,
    OP_NEQ,
    OP_LT,
    OP_GT,
    OP_LTE,
    OP_GTE,

    OP_AND,
    OP_OR,
    OP_NOT,

    OP_ASSIGN,

    LPAREN,
    RPAREN,
    LBRACE,
    RBRACE,
    SEMICOLON,
    COMMA,

    INVALID_CHAR,
    INVALID_NUMBER,
    UNCLOSED_STRING,
    UNCLOSED_COMMENT,
    INVALID_ESCAPE,
    EOF,
}