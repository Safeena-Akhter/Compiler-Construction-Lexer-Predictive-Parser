import java.util.*;
import java.io.*;
public class Lexer {
    private String input;
    private int pos;
    private int line;

    private List<Token> tokens = new ArrayList<>();

    private Set<String> keywords = new HashSet<>(Arrays.asList(
            "if", "else", "while", "return",
            "int", "float", "bool",
            "true", "false", "print"
    ));

    private static String[] operators = {
            "==", "!=", "<=", ">=", "&&", "||",
            "+", "-", "*", "/", "%", "<", ">", "=", "!"
    };

    static {
        Arrays.sort(operators, (a, b) -> b.length() - a.length()); // longest first
    }

    private static char[] delimiters = {'(', ')', '{', '}', ';', ','};

    public Lexer(String input) {
        this.input = input;
        this.pos = 0;
        this.line = 1;
    }

    private char peek() {
        if (pos < input.length()) return input.charAt(pos);
        return '\0';
    }

    private char advance() {
        char current = peek();
        pos++;
        if (current == '\n') line++;
        return current;
    }

    private boolean isDelimiter(char c) {
        for (char d : delimiters) {
            if (c == d) return true;
        }
        return false;
    }
      private TokenType getDelimiterType(char c) {
              switch (c) {
        case '(': return TokenType.LPAREN;
        case ')': return TokenType.RPAREN;
        case '{': return TokenType.LBRACE;
        case '}': return TokenType.RBRACE;
        case ';': return TokenType.SEMICOLON;
        case ',': return TokenType.COMMA;
        default: return TokenType.INVALID_CHAR;
                }
            }
               private TokenType getOperatorType(String op) {
        switch (op) {
        case "+": return TokenType.OP_PLUS;
        case "-": return TokenType.OP_MINUS;
        case "*": return TokenType.OP_MUL;
        case "/": return TokenType.OP_DIV;
        case "%": return TokenType.OP_MOD;

        case "==": return TokenType.OP_EQ;
        case "!=": return TokenType.OP_NEQ;
        case "<": return TokenType.OP_LT;
        case ">": return TokenType.OP_GT;
        case "<=": return TokenType.OP_LTE;
        case ">=": return TokenType.OP_GTE;

        case "&&": return TokenType.OP_AND;
        case "||": return TokenType.OP_OR;
        case "!": return TokenType.OP_NOT;

        case "=": return TokenType.OP_ASSIGN;

        default: return TokenType.INVALID_CHAR;
         }
              } 
    public List<Token> tokenize() {
        while (pos < input.length()) {
            char current = peek();

     
            if (Character.isWhitespace(current)) {
                advance();
                continue;
            }

      
            if (input.startsWith("//", pos)) {
                while (peek() != '\n' && peek() != '\0') {
                    advance();
                }
                continue;
            }
           //original multi-comments

            if (input.startsWith("/*", pos)) {
                advance(); advance();
                while (!input.startsWith("*/", pos)) {
                    if (peek() == '\0') {
                        tokens.add(new Token(TokenType.UNCLOSED_COMMENT, "Unterminated comment", line));
                        return tokens;
                    }
                    advance();
                }
                advance(); advance();
                continue;
            }


            //LLM GENERATED NESTED COMMENTS SUPPORT
//             if (input.startsWith("/*", pos)) {
//     int nested = 1; // track nesting
//     advance(); advance(); // skip initial /*
    
//     while (nested > 0) {
//         if (peek() == '\0') {
//             tokens.add(new Token(TokenType.UNCLOSED_COMMENT, "Unterminated comment", line));
//             return tokens;
//         }
//         // Check for nested start
//         if (input.startsWith("/*", pos)) {
//             nested++;
//             advance(); advance();
//         }
//         // Check for comment end
//         else if (input.startsWith("*/", pos)) {
//             nested--;
//             advance(); advance();
//         }
//         else {
//             advance();
//         }
//     }
//     continue;
// }

            // STRINGS 
            if (current == '"') {
                int startLine = line;
                advance();
                StringBuilder value = new StringBuilder();
                while (peek() != '"' && peek() != '\0') {
                    if (peek() == '\\') {
                        value.append(advance());
                        if (peek() != '\0') {
                            value.append(advance());
                        }
                    } else {
                        value.append(advance());
                    }
                }
                 //LLM SUGGESTION for string
        //          while (peek() != '"' && peek() != '\0') {
        //     if (peek() == '\\') {
        //     advance(); // skip the backslash
        //     char next = peek();
        //     if (next == 'n' || next == 't' || next == '"' || next == '\\') {
        //         value.append('\\').append(advance());
        //         } else {
        //         tokens.add(new Token(TokenType.INVALID_ESCAPE, "Invalid escape sequence", line));
        //         advance();
        //        }
        //     } else {
        //     value.append(advance());
        //       }
        //    }

                if (peek() == '"') {
                    advance();
                    tokens.add(new Token(TokenType.STRING, value.toString(), startLine));
                } else {
                    tokens.add(new Token(TokenType.UNCLOSED_STRING, "Unterminated string", startLine));
                }
                continue;
            }

            // -------- NUMERIC LITERALS --------
            // float
            // original
            // if (Character.isDigit(current) || current == '.') {
            //     int start = pos;
            //     boolean hasDot = false;

            //     if (current == '.') {
            //         hasDot = true;
            //         advance();
            //         if (!Character.isDigit(peek())) {
            //             tokens.add(new Token(TokenType.INVALID_CHAR, ".", line));
            //             continue;
            //         }
            //     }

            //     while (Character.isDigit(peek())) {
            //         advance();
            //     }

            //     if (peek() == '.') {
            //         if (hasDot) {
            //             tokens.add(new Token(TokenType.ERROR, input.substring(start, pos + 1), line));
            //             advance();
            //             continue;
            //         }
            //         hasDot = true;
            //         advance();
            //         while (Character.isDigit(peek())) {
            //             advance();
            //         }
            //     }

            //     String number = input.substring(start, pos);
            //     if (hasDot) {
            //         tokens.add(new Token(TokenType.FLOAT, number, line));
            //     } else {
            //         tokens.add(new Token(TokenType.INTEGER, number, line));
            //     }
            //     continue;
            // }
            if (Character.isDigit(current) || current == '.') {
                int start = pos;
                int dotCount = 0;
                boolean error = false;

                while (pos < input.length() && (Character.isDigit(peek()) || peek() == '.')) {
                    if (peek() == '.') {
                        dotCount++;
                        if (dotCount > 1) {
                            error = true; // multiple dots → ERROR
                        }
                    }
                    advance();
                }

                String number = input.substring(start, pos);

                if (error || number.equals(".")) {
                    tokens.add(new Token(TokenType.INVALID_CHAR, number, line));
                } else if (dotCount == 1) {
                    tokens.add(new Token(TokenType.FLOAT, number, line));
                } else {
                    tokens.add(new Token(TokenType.INTEGER, number, line));
                }
                continue;
            }

            // IDENTIFIERS / KEYWORDS 
            if (Character.isLetter(current)) {
                int start = pos;
                while (Character.isLetterOrDigit(peek()) || peek() == '_') {
                    advance();
                }
                String word = input.substring(start, pos);

                if (keywords.contains(word)) {
                    tokens.add(new Token(TokenType.KEYWORD, word, line));
                } else {
                    tokens.add(new Token(TokenType.IDENTIFIER, word, line));
                }
                continue;
            }

            //  OPERATORS (Longest Match) 
         
            boolean matched = false;
            for (String op : operators) {
                   if (input.startsWith(op, pos)) {
                          tokens.add(new Token(getOperatorType(op), op, line));
                          pos += op.length();
                          matched = true;
                         break;
                   }
                   }
            if (matched) continue;


        

            // DELIMITERS
            if (isDelimiter(current)) {
             tokens.add(new Token(getDelimiterType(current), String.valueOf(current), line));
                advance();
                continue;
            }
         
            // if (isDelimiter(current)) {
            //     tokens.add(new Token(TokenType.DELIMITER, String.valueOf(current), line));
            //     advance();
            //     continue;
            // }

            // -------- UNKNOWN / ERROR --------
            tokens.add(new Token(TokenType.INVALID_CHAR, String.valueOf(current), line));
            advance();
        }

        return tokens;
    }
}
