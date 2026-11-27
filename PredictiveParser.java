import java.util.*;

public class PredictiveParser {
     
    private static final String END_MARKER = "$";


    private List<Token> tokens;
    private int pos = 0;

    private Stack<String> stack = new Stack<>();
    private Map<String, Map<String, List<String>>> parsingTable = new HashMap<>();
    private List<String> actions = new ArrayList<>();

    public PredictiveParser(List<Token> tokens) {
        this.tokens = tokens;
        buildParsingTable();
    }
//parser

    public void parse() {
        stack.push(END_MARKER);
        stack.push("Program");

        Token current = getCurrentToken();

        while (!stack.isEmpty()) {
            String top = stack.peek();
            String currentSymbol = tokenToSymbol(current);

            // ACCEPT
            if (top.equals(END_MARKER) && currentSymbol.equals(END_MARKER)) {
                System.out.println("Parsing successful.\n");
                System.out.println("Parser Actions:");
                for (String s : actions)
                    System.out.println("  " + s);
                return;
            }

            // TERMINAL MATCH
            if (isTerminal(top)) {
                if (top.equals(currentSymbol)) {
                    actions.add("Match: " + currentSymbol);
                    stack.pop();
                    advance();
                    current = getCurrentToken();
                } else {
                    syntaxError(top, current);
                    return;
                }
            }

            // NON-TERMINAL — look up table
            else {
                Map<String, List<String>> row = parsingTable.get(top);

                if (row == null || !row.containsKey(currentSymbol)) {
                    syntaxError(top, current);
                    return;
                }

                List<String> production = row.get(currentSymbol);
                stack.pop();

                actions.add(top + " -> " + String.join(" ", production));

                // Push RHS in reverse (skip if epsilon)
                if (!(production.size() == 1 && production.get(0).equals("ε"))) {
                    for (int i = production.size() - 1; i >= 0; i--) {
                        stack.push(production.get(i));
                    }
                }
            }
        }
    }
//parsing table
private void buildParsingTable() {

    // Program -> StmtList
    addRuleForAll("Program",
        new String[]{"KEYWORD_int","KEYWORD_float","KEYWORD_bool",
                     "IDENTIFIER","KEYWORD_print","KEYWORD_if",
                     "KEYWORD_while","KEYWORD_return","LBRACE","$"},
        Arrays.asList("StmtList"));

    buildStmtListRules();
    buildStmtRules();
    buildBlockRules();
    buildDeclRules();
    buildTypeRules();
    buildAssignRules();
    buildPrintRules();
    buildIfRules();
    buildWhileRules();
    buildReturnRules();
    buildExprRules();
    buildTermRules();
    buildFactorRules();
    buildBoolExprRules();
    buildBoolTermRules();
    buildBoolFactRules();
    buildComparisonRules();
    buildRelOpRules();
}

// llm generated helper functions to reduce boilerplate in building the parsing table
private void addRule(String nt, String terminal, List<String> production) {
    parsingTable
        .computeIfAbsent(nt, k -> new HashMap<>())
        .put(terminal, production);
}

// Add same production for multiple terminals at once
private void addRuleForAll(String nt, String[] terminals, List<String> production) {
    for (String t : terminals)
        addRule(nt, t, production);
}

// Add epsilon production for multiple terminals at once
private void addEpsilonForAll(String nt, String[] terminals) {
    for (String t : terminals)
        addRule(nt, t, Arrays.asList("ε"));
}

// LLM table builder functions for each non-terminal

private void buildStmtListRules() {
    // StmtList -> Stmt StmtList
    addRuleForAll("StmtList",
        new String[]{"KEYWORD_int","KEYWORD_float","KEYWORD_bool",
                     "IDENTIFIER","KEYWORD_print","KEYWORD_if",
                     "KEYWORD_while","KEYWORD_return","LBRACE"},
        Arrays.asList("Stmt", "StmtList"));

    // StmtList -> ε
    addEpsilonForAll("StmtList", new String[]{"RBRACE", "$"});
}

private void buildStmtRules() {
    addRule("Stmt", "KEYWORD_int",    Arrays.asList("Decl"));
    addRule("Stmt", "KEYWORD_float",  Arrays.asList("Decl"));
    addRule("Stmt", "KEYWORD_bool",   Arrays.asList("Decl"));
    addRule("Stmt", "IDENTIFIER",     Arrays.asList("Assign"));
    addRule("Stmt", "KEYWORD_print",  Arrays.asList("PrintStmt"));
    addRule("Stmt", "KEYWORD_if",     Arrays.asList("IfStmt"));
    addRule("Stmt", "KEYWORD_while",  Arrays.asList("WhileStmt"));
    addRule("Stmt", "KEYWORD_return", Arrays.asList("ReturnStmt"));
    addRule("Stmt", "LBRACE",         Arrays.asList("Block"));
}

private void buildBlockRules() {
    // Block -> { StmtList }
    addRule("Block", "LBRACE",
        Arrays.asList("LBRACE", "StmtList", "RBRACE"));
}

private void buildDeclRules() {
    // Decl -> Type IDENTIFIER = Expr ;
    List<String> declProd = Arrays.asList(
        "Type", "IDENTIFIER", "OP_ASSIGN", "Expr", "SEMICOLON");

    addRuleForAll("Decl",
        new String[]{"KEYWORD_int", "KEYWORD_float", "KEYWORD_bool"},
        declProd);
}

private void buildTypeRules() {
    addRule("Type", "KEYWORD_int",   Arrays.asList("KEYWORD_int"));
    addRule("Type", "KEYWORD_float", Arrays.asList("KEYWORD_float"));
    addRule("Type", "KEYWORD_bool",  Arrays.asList("KEYWORD_bool"));
}

private void buildAssignRules() {
    // Assign -> IDENTIFIER = Expr ;
    addRule("Assign", "IDENTIFIER",
        Arrays.asList("IDENTIFIER", "OP_ASSIGN", "Expr", "SEMICOLON"));
}

private void buildPrintRules() {
    // PrintStmt -> print ( Expr ) ;
    addRule("PrintStmt", "KEYWORD_print",
        Arrays.asList("KEYWORD_print", "LPAREN", "Expr", "RPAREN", "SEMICOLON"));
}

private void buildIfRules() {
    // IfStmt -> if ( BoolExpr ) Block ElsePart
    addRule("IfStmt", "KEYWORD_if",
        Arrays.asList("KEYWORD_if", "LPAREN", "BoolExpr",
                      "RPAREN", "Block", "ElsePart"));

    // ElsePart -> else Block | ε
    addRule("ElsePart", "KEYWORD_else",
        Arrays.asList("KEYWORD_else", "Block"));

    addEpsilonForAll("ElsePart", new String[]{
        "KEYWORD_int","KEYWORD_float","KEYWORD_bool",
        "IDENTIFIER","KEYWORD_print","KEYWORD_if",
        "KEYWORD_while","KEYWORD_return","LBRACE","RBRACE","$"
    });
}

private void buildWhileRules() {
    // WhileStmt -> while ( BoolExpr ) Block
    addRule("WhileStmt", "KEYWORD_while",
        Arrays.asList("KEYWORD_while", "LPAREN", "BoolExpr", "RPAREN", "Block"));
}

private void buildReturnRules() {
    // ReturnStmt -> return Expr ;
    addRule("ReturnStmt", "KEYWORD_return",
        Arrays.asList("KEYWORD_return", "Expr", "SEMICOLON"));
}

private void buildExprRules() {
    String[] exprStarters = {
        "IDENTIFIER","NUMBER","FLOAT","STRING",
        "KEYWORD_true","KEYWORD_false","LPAREN"
    };

    // Expr -> Term Expr'
    addRuleForAll("Expr", exprStarters, Arrays.asList("Term", "Expr'"));

    // Expr' -> + Term Expr' | - Term Expr' | ε
    addRule("Expr'", "OP_PLUS",  Arrays.asList("OP_PLUS",  "Term", "Expr'"));
    addRule("Expr'", "OP_MINUS", Arrays.asList("OP_MINUS", "Term", "Expr'"));
    addEpsilonForAll("Expr'", new String[]{
        "RPAREN","SEMICOLON","OP_LT","OP_LTE","OP_GT",
        "OP_GTE","OP_EQ","OP_NEQ","RBRACE","OP_OR","OP_AND","$"
    });
}

private void buildTermRules() {
    String[] exprStarters = {
        "IDENTIFIER","NUMBER","FLOAT","STRING",
        "KEYWORD_true","KEYWORD_false","LPAREN"
    };

    // Term -> Factor Term'
    addRuleForAll("Term", exprStarters, Arrays.asList("Factor", "Term'"));

    // Term' -> * Factor Term' | / Factor Term' | % Factor Term' | ε
    addRule("Term'", "OP_MUL", Arrays.asList("OP_MUL", "Factor", "Term'"));
    addRule("Term'", "OP_DIV", Arrays.asList("OP_DIV", "Factor", "Term'"));
    addRule("Term'", "OP_MOD", Arrays.asList("OP_MOD", "Factor", "Term'"));
    addEpsilonForAll("Term'", new String[]{
        "OP_PLUS","OP_MINUS","RPAREN","SEMICOLON","OP_LT","OP_LTE",
        "OP_GT","OP_GTE","OP_EQ","OP_NEQ","RBRACE","OP_OR","OP_AND","$"
    });
}

private void buildFactorRules() {
    addRule("Factor", "IDENTIFIER",    Arrays.asList("IDENTIFIER"));
    addRule("Factor", "NUMBER",        Arrays.asList("NUMBER"));
    addRule("Factor", "FLOAT",         Arrays.asList("FLOAT"));
    addRule("Factor", "STRING",        Arrays.asList("STRING"));
    addRule("Factor", "KEYWORD_true",  Arrays.asList("KEYWORD_true"));
    addRule("Factor", "KEYWORD_false", Arrays.asList("KEYWORD_false"));
    addRule("Factor", "LPAREN",
        Arrays.asList("LPAREN", "Expr", "RPAREN"));
}

private void buildBoolExprRules() {
    String[] boolStarters = {
        "OP_NOT","IDENTIFIER","NUMBER","FLOAT","STRING",
        "KEYWORD_true","KEYWORD_false","LPAREN"
    };

    // BoolExpr -> BoolTerm BoolExpr'
    addRuleForAll("BoolExpr", boolStarters,
        Arrays.asList("BoolTerm", "BoolExpr'"));

    // BoolExpr' -> || BoolTerm BoolExpr' | ε
    addRule("BoolExpr'", "OP_OR",
        Arrays.asList("OP_OR", "BoolTerm", "BoolExpr'"));
    addEpsilonForAll("BoolExpr'",
        new String[]{"RPAREN","SEMICOLON","RBRACE","$"});
}

private void buildBoolTermRules() {
    String[] boolStarters = {
        "OP_NOT","IDENTIFIER","NUMBER","FLOAT","STRING",
        "KEYWORD_true","KEYWORD_false","LPAREN"
    };

    // BoolTerm -> BoolFact BoolTerm'
    addRuleForAll("BoolTerm", boolStarters,
        Arrays.asList("BoolFact", "BoolTerm'"));

    // BoolTerm' -> && BoolFact BoolTerm' | ε
    addRule("BoolTerm'", "OP_AND",
        Arrays.asList("OP_AND", "BoolFact", "BoolTerm'"));
    addEpsilonForAll("BoolTerm'",
        new String[]{"OP_OR","RPAREN","SEMICOLON","RBRACE","$"});
}

private void buildBoolFactRules() {
    // BoolFact -> ! BoolFact
    addRule("BoolFact", "OP_NOT", Arrays.asList("OP_NOT", "BoolFact"));

    // BoolFact -> Comparison
    addRuleForAll("BoolFact",
        new String[]{"IDENTIFIER","NUMBER","FLOAT","STRING",
                     "KEYWORD_true","KEYWORD_false","LPAREN"},
        Arrays.asList("Comparison"));
}

private void buildComparisonRules() {
    String[] exprStarters = {
        "IDENTIFIER","NUMBER","FLOAT","STRING",
        "KEYWORD_true","KEYWORD_false","LPAREN"
    };

    // Comparison -> Expr Comparison'
    addRuleForAll("Comparison", exprStarters,
        Arrays.asList("Expr", "Comparison'"));

    // Comparison' -> RelOp Expr | ε
    addRuleForAll("Comparison'",
        new String[]{"OP_LT","OP_LTE","OP_GT","OP_GTE","OP_EQ","OP_NEQ"},
        Arrays.asList("RelOp", "Expr"));
    addEpsilonForAll("Comparison'",
        new String[]{"OP_AND","OP_OR","RPAREN","SEMICOLON","RBRACE","$"});
}

private void buildRelOpRules() {
    for (String op : new String[]{"OP_LT","OP_LTE","OP_GT","OP_GTE","OP_EQ","OP_NEQ"})
        addRule("RelOp", op, Arrays.asList(op));
}
 // parsing table originally
    

    // private void buildParsingTable() {

    //     // ===========================
    //     // Program -> StmtList
    //     // ===========================
    //     addRule("Program", "KEYWORD_int",    Arrays.asList("StmtList"));
    //     addRule("Program", "KEYWORD_float",  Arrays.asList("StmtList"));
    //     addRule("Program", "KEYWORD_bool",   Arrays.asList("StmtList"));
    //     addRule("Program", "IDENTIFIER",     Arrays.asList("StmtList"));
    //     addRule("Program", "KEYWORD_print",  Arrays.asList("StmtList"));
    //     addRule("Program", "KEYWORD_if",     Arrays.asList("StmtList"));
    //     addRule("Program", "KEYWORD_while",  Arrays.asList("StmtList"));
    //     addRule("Program", "KEYWORD_return", Arrays.asList("StmtList"));
    //     addRule("Program", "LBRACE",         Arrays.asList("StmtList"));
    //     addRule("Program", END_MARKER,       Arrays.asList("StmtList"));

    //     // ===========================
    //     // StmtList -> Stmt StmtList | ε
    //     // ===========================
    //     addRule("StmtList", "KEYWORD_int",    Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "KEYWORD_float",  Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "KEYWORD_bool",   Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "IDENTIFIER",     Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "KEYWORD_print",  Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "KEYWORD_if",     Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "KEYWORD_while",  Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "KEYWORD_return", Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "LBRACE",         Arrays.asList("Stmt", "StmtList"));
    //     addRule("StmtList", "RBRACE",         Arrays.asList("ε"));
    //     addRule("StmtList", END_MARKER,              Arrays.asList("ε"));

    //     // ===========================
    //     // Stmt
    //     // ===========================
    //     addRule("Stmt", "KEYWORD_int",    Arrays.asList("Decl"));
    //     addRule("Stmt", "KEYWORD_float",  Arrays.asList("Decl"));
    //     addRule("Stmt", "KEYWORD_bool",   Arrays.asList("Decl"));
    //     addRule("Stmt", "IDENTIFIER",     Arrays.asList("Assign"));
    //     addRule("Stmt", "KEYWORD_print",  Arrays.asList("PrintStmt"));
    //     addRule("Stmt", "KEYWORD_if",     Arrays.asList("IfStmt"));
    //     addRule("Stmt", "KEYWORD_while",  Arrays.asList("WhileStmt"));
    //     addRule("Stmt", "KEYWORD_return", Arrays.asList("ReturnStmt"));
    //     addRule("Stmt", "LBRACE",         Arrays.asList("Block"));

    //     // ===========================
    //     // Block -> { StmtList }
    //     // ===========================
    //     addRule("Block", "LBRACE",
    //             Arrays.asList("LBRACE", "StmtList", "RBRACE"));

    //     // ===========================
    //     // Decl -> Type IDENTIFIER = Expr ;
    //     // ===========================
    //     addRule("Decl", "KEYWORD_int",
    //             Arrays.asList("Type", "IDENTIFIER", "OP_ASSIGN", "Expr", "SEMICOLON"));
    //     addRule("Decl", "KEYWORD_float",
    //             Arrays.asList("Type", "IDENTIFIER", "OP_ASSIGN", "Expr", "SEMICOLON"));
    //     addRule("Decl", "KEYWORD_bool",
    //             Arrays.asList("Type", "IDENTIFIER", "OP_ASSIGN", "Expr", "SEMICOLON"));

    //     // ===========================
    //     // Type
    //     // ===========================
    //     addRule("Type", "KEYWORD_int",   Arrays.asList("KEYWORD_int"));
    //     addRule("Type", "KEYWORD_float", Arrays.asList("KEYWORD_float"));
    //     addRule("Type", "KEYWORD_bool",  Arrays.asList("KEYWORD_bool"));

    //     // ===========================
    //     // Assign -> IDENTIFIER = Expr ;
    //     // ===========================
    //     addRule("Assign", "IDENTIFIER",
    //             Arrays.asList("IDENTIFIER", "OP_ASSIGN", "Expr", "SEMICOLON"));

    //     // ===========================
    //     // PrintStmt -> print ( Expr ) ;
    //     // ===========================
    //     addRule("PrintStmt", "KEYWORD_print",
    //             Arrays.asList("KEYWORD_print", "LPAREN", "Expr", "RPAREN", "SEMICOLON"));

    //     // ===========================
    //     // IfStmt -> if ( BoolExpr ) Block ElsePart
    //     // ===========================
    //     addRule("IfStmt", "KEYWORD_if",
    //             Arrays.asList("KEYWORD_if", "LPAREN", "BoolExpr", "RPAREN",
    //                           "Block", "ElsePart"));

    //     // ===========================
    //     // ElsePart -> else Block | ε
    //     // Follow(ElsePart) = Follow(IfStmt) = {KEYWORD_int, KEYWORD_float,
    //     //   KEYWORD_bool, IDENTIFIER, KEYWORD_print, KEYWORD_if,
    //     //   KEYWORD_while, KEYWORD_return, LBRACE, RBRACE, $}
    //     // ===========================
    //     addRule("ElsePart", "KEYWORD_else",
    //             Arrays.asList("KEYWORD_else", "Block"));
    //     addRule("ElsePart", "KEYWORD_int",    Arrays.asList("ε"));
    //     addRule("ElsePart", "KEYWORD_float",  Arrays.asList("ε"));
    //     addRule("ElsePart", "KEYWORD_bool",   Arrays.asList("ε"));
    //     addRule("ElsePart", "IDENTIFIER",     Arrays.asList("ε"));
    //     addRule("ElsePart", "KEYWORD_print",  Arrays.asList("ε"));
    //     addRule("ElsePart", "KEYWORD_if",     Arrays.asList("ε"));
    //     addRule("ElsePart", "KEYWORD_while",  Arrays.asList("ε"));
    //     addRule("ElsePart", "KEYWORD_return", Arrays.asList("ε"));
    //     addRule("ElsePart", "LBRACE",         Arrays.asList("ε"));
    //     addRule("ElsePart", "RBRACE",         Arrays.asList("ε"));
    //     addRule("ElsePart", END_MARKER,              Arrays.asList("ε"));

    //     // ===========================
    //     // WhileStmt -> while ( BoolExpr ) Block
    //     // ===========================
    //     addRule("WhileStmt", "KEYWORD_while",
    //             Arrays.asList("KEYWORD_while", "LPAREN", "BoolExpr", "RPAREN", "Block"));

    //     // ===========================
    //     // ReturnStmt -> return Expr ;
    //     // ===========================
    //     addRule("ReturnStmt", "KEYWORD_return",
    //             Arrays.asList("KEYWORD_return", "Expr", "SEMICOLON"));

    //     // ===========================
    //     // Expr -> Term Expr'
    //     // ===========================
    //     addRule("Expr", "IDENTIFIER",    Arrays.asList("Term", "Expr'"));
    //     addRule("Expr", "NUMBER",        Arrays.asList("Term", "Expr'"));
    //     addRule("Expr", "FLOAT",         Arrays.asList("Term", "Expr'"));
    //     addRule("Expr", "STRING",        Arrays.asList("Term", "Expr'"));
    //     addRule("Expr", "KEYWORD_true",  Arrays.asList("Term", "Expr'"));
    //     addRule("Expr", "KEYWORD_false", Arrays.asList("Term", "Expr'"));
    //     addRule("Expr", "LPAREN",        Arrays.asList("Term", "Expr'"));

    //     // ===========================
    //     // Expr' -> + Term Expr' | - Term Expr' | ε
    //     // Follow(Expr'): RPAREN, SEMICOLON, OP_LT, OP_LTE, OP_GT, OP_GTE,
    //     //                OP_EQ, OP_NEQ, RBRACE, OP_OR, OP_AND, $
    //     // ===========================
    //     addRule("Expr'", "OP_PLUS",  Arrays.asList("OP_PLUS",  "Term", "Expr'"));
    //     addRule("Expr'", "OP_MINUS", Arrays.asList("OP_MINUS", "Term", "Expr'"));
    //     addRule("Expr'", "RPAREN",   Arrays.asList("ε"));
    //     addRule("Expr'", "SEMICOLON",Arrays.asList("ε"));
    //     addRule("Expr'", "OP_LT",    Arrays.asList("ε"));
    //     addRule("Expr'", "OP_LTE",   Arrays.asList("ε"));
    //     addRule("Expr'", "OP_GT",    Arrays.asList("ε"));
    //     addRule("Expr'", "OP_GTE",   Arrays.asList("ε"));
    //     addRule("Expr'", "OP_EQ",    Arrays.asList("ε"));
    //     addRule("Expr'", "OP_NEQ",   Arrays.asList("ε"));
    //     addRule("Expr'", "RBRACE",   Arrays.asList("ε"));
    //     addRule("Expr'", "OP_OR",    Arrays.asList("ε"));
    //     addRule("Expr'", "OP_AND",   Arrays.asList("ε"));
    //     addRule("Expr'", END_MARKER,        Arrays.asList("ε"));

    //     // ===========================
    //     // Term -> Factor Term'
    //     // ===========================
    //     addRule("Term", "IDENTIFIER",    Arrays.asList("Factor", "Term'"));
    //     addRule("Term", "NUMBER",        Arrays.asList("Factor", "Term'"));
    //     addRule("Term", "FLOAT",         Arrays.asList("Factor", "Term'"));
    //     addRule("Term", "STRING",        Arrays.asList("Factor", "Term'"));
    //     addRule("Term", "KEYWORD_true",  Arrays.asList("Factor", "Term'"));
    //     addRule("Term", "KEYWORD_false", Arrays.asList("Factor", "Term'"));
    //     addRule("Term", "LPAREN",        Arrays.asList("Factor", "Term'"));

    //     // ===========================
    //     // Term' -> * Factor Term' | / Factor Term' | % Factor Term' | ε
    //     // Follow(Term'): OP_PLUS, OP_MINUS, RPAREN, SEMICOLON, OP_LT, OP_LTE,
    //     //               OP_GT, OP_GTE, OP_EQ, OP_NEQ, RBRACE, OP_OR, OP_AND, $
    //     // ===========================
    //     addRule("Term'", "OP_MUL", Arrays.asList("OP_MUL", "Factor", "Term'"));
    //     addRule("Term'", "OP_DIV", Arrays.asList("OP_DIV", "Factor", "Term'"));
    //     addRule("Term'", "OP_MOD", Arrays.asList("OP_MOD", "Factor", "Term'"));
    //     addRule("Term'", "OP_PLUS",   Arrays.asList("ε"));
    //     addRule("Term'", "OP_MINUS",  Arrays.asList("ε"));
    //     addRule("Term'", "RPAREN",    Arrays.asList("ε"));
    //     addRule("Term'", "SEMICOLON", Arrays.asList("ε"));
    //     addRule("Term'", "OP_LT",     Arrays.asList("ε"));
    //     addRule("Term'", "OP_LTE",    Arrays.asList("ε"));
    //     addRule("Term'", "OP_GT",     Arrays.asList("ε"));
    //     addRule("Term'", "OP_GTE",    Arrays.asList("ε"));
    //     addRule("Term'", "OP_EQ",     Arrays.asList("ε"));
    //     addRule("Term'", "OP_NEQ",    Arrays.asList("ε"));
    //     addRule("Term'", "RBRACE",    Arrays.asList("ε"));
    //     addRule("Term'", "OP_OR",     Arrays.asList("ε"));
    //     addRule("Term'", "OP_AND",    Arrays.asList("ε"));
    //     addRule("Term'", END_MARKER,         Arrays.asList("ε"));

    //     // ===========================
    //     // Factor
    //     // ===========================
    //     addRule("Factor", "IDENTIFIER",    Arrays.asList("IDENTIFIER"));
    //     addRule("Factor", "NUMBER",        Arrays.asList("NUMBER"));
    //     addRule("Factor", "FLOAT",         Arrays.asList("FLOAT"));
    //     addRule("Factor", "STRING",        Arrays.asList("STRING"));
    //     addRule("Factor", "KEYWORD_true",  Arrays.asList("KEYWORD_true"));
    //     addRule("Factor", "KEYWORD_false", Arrays.asList("KEYWORD_false"));
    //     addRule("Factor", "LPAREN",
    //             Arrays.asList("LPAREN", "Expr", "RPAREN"));

    //     // ===========================
    //     // BoolExpr -> BoolTerm BoolExpr'
    //     // ===========================
    //     addRule("BoolExpr", "OP_NOT",        Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "IDENTIFIER",    Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "NUMBER",        Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "FLOAT",         Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "STRING",        Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "KEYWORD_true",  Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "KEYWORD_false", Arrays.asList("BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr", "LPAREN",        Arrays.asList("BoolTerm", "BoolExpr'"));

    //     // ===========================
    //     // BoolExpr' -> || BoolTerm BoolExpr' | ε
    //     // Follow(BoolExpr'): RPAREN, SEMICOLON, RBRACE, $
    //     // ===========================
    //     addRule("BoolExpr'", "OP_OR",    Arrays.asList("OP_OR", "BoolTerm", "BoolExpr'"));
    //     addRule("BoolExpr'", "RPAREN",   Arrays.asList("ε"));
    //     addRule("BoolExpr'", "SEMICOLON",Arrays.asList("ε"));
    //     addRule("BoolExpr'", "RBRACE",   Arrays.asList("ε"));
    //     addRule("BoolExpr'", END_MARKER,        Arrays.asList("ε"));

    //     // ===========================
    //     // BoolTerm -> BoolFact BoolTerm'
    //     // ===========================
    //     addRule("BoolTerm", "OP_NOT",        Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "IDENTIFIER",    Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "NUMBER",        Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "FLOAT",         Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "STRING",        Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "KEYWORD_true",  Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "KEYWORD_false", Arrays.asList("BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm", "LPAREN",        Arrays.asList("BoolFact", "BoolTerm'"));

    //     // ===========================
    //     // BoolTerm' -> && BoolFact BoolTerm' | ε
    //     // Follow(BoolTerm'): OP_OR, RPAREN, SEMICOLON, RBRACE, $
    //     // ===========================
    //     addRule("BoolTerm'", "OP_AND",   Arrays.asList("OP_AND", "BoolFact", "BoolTerm'"));
    //     addRule("BoolTerm'", "OP_OR",    Arrays.asList("ε"));
    //     addRule("BoolTerm'", "RPAREN",   Arrays.asList("ε"));
    //     addRule("BoolTerm'", "SEMICOLON",Arrays.asList("ε"));
    //     addRule("BoolTerm'", "RBRACE",   Arrays.asList("ε"));
    //     addRule("BoolTerm'", END_MARKER,        Arrays.asList("ε"));

    //     // ===========================
    //     // BoolFact -> ! BoolFact | Comparison
    //     // ===========================
    //     addRule("BoolFact", "OP_NOT",        Arrays.asList("OP_NOT", "BoolFact"));
    //     addRule("BoolFact", "IDENTIFIER",    Arrays.asList("Comparison"));
    //     addRule("BoolFact", "NUMBER",        Arrays.asList("Comparison"));
    //     addRule("BoolFact", "FLOAT",         Arrays.asList("Comparison"));
    //     addRule("BoolFact", "STRING",        Arrays.asList("Comparison"));
    //     addRule("BoolFact", "KEYWORD_true",  Arrays.asList("Comparison"));
    //     addRule("BoolFact", "KEYWORD_false", Arrays.asList("Comparison"));
    //     addRule("BoolFact", "LPAREN",        Arrays.asList("Comparison"));

    //     // ===========================
    //     // Comparison -> Expr Comparison'
    //     // ===========================
    //     addRule("Comparison", "IDENTIFIER",    Arrays.asList("Expr", "Comparison'"));
    //     addRule("Comparison", "NUMBER",        Arrays.asList("Expr", "Comparison'"));
    //     addRule("Comparison", "FLOAT",         Arrays.asList("Expr", "Comparison'"));
    //     addRule("Comparison", "STRING",        Arrays.asList("Expr", "Comparison'"));
    //     addRule("Comparison", "KEYWORD_true",  Arrays.asList("Expr", "Comparison'"));
    //     addRule("Comparison", "KEYWORD_false", Arrays.asList("Expr", "Comparison'"));
    //     addRule("Comparison", "LPAREN",        Arrays.asList("Expr", "Comparison'"));

    //     // ===========================
    //     // Comparison' -> RelOp Expr | ε
    //     // Follow(Comparison'): OP_AND, OP_OR, RPAREN, SEMICOLON, RBRACE, $
    //     // ===========================
    //     addRule("Comparison'", "OP_LT",    Arrays.asList("RelOp", "Expr"));
    //     addRule("Comparison'", "OP_LTE",   Arrays.asList("RelOp", "Expr"));
    //     addRule("Comparison'", "OP_GT",    Arrays.asList("RelOp", "Expr"));
    //     addRule("Comparison'", "OP_GTE",   Arrays.asList("RelOp", "Expr"));
    //     addRule("Comparison'", "OP_EQ",    Arrays.asList("RelOp", "Expr"));
    //     addRule("Comparison'", "OP_NEQ",   Arrays.asList("RelOp", "Expr"));
    //     addRule("Comparison'", "OP_AND",   Arrays.asList("ε"));
    //     addRule("Comparison'", "OP_OR",    Arrays.asList("ε"));
    //     addRule("Comparison'", "RPAREN",   Arrays.asList("ε"));
    //     addRule("Comparison'", "SEMICOLON",Arrays.asList("ε"));
    //     addRule("Comparison'", "RBRACE",   Arrays.asList("ε"));
    //     addRule("Comparison'", END_MARKER,        Arrays.asList("ε"));

    //     // ===========================
    //     // RelOp
    //     // ===========================
    //     addRule("RelOp", "OP_LT",  Arrays.asList("OP_LT"));
    //     addRule("RelOp", "OP_LTE", Arrays.asList("OP_LTE"));
    //     addRule("RelOp", "OP_GT",  Arrays.asList("OP_GT"));
    //     addRule("RelOp", "OP_GTE", Arrays.asList("OP_GTE"));
    //     addRule("RelOp", "OP_EQ",  Arrays.asList("OP_EQ"));
    //     addRule("RelOp", "OP_NEQ", Arrays.asList("OP_NEQ"));
    // }

    
    // HELPER: ADD RULE
    

    // private void addRule(String nonTerminal, String terminal,
    //                      List<String> production) {
    //     parsingTable
    //             .computeIfAbsent(nonTerminal, k -> new HashMap<>())
    //             .put(terminal, production);
    // }

    // ==========================
    // TOKEN → SYMBOL
    // ==========================

    private String tokenToSymbol(Token token) {
        switch (token.type) {
            case IDENTIFIER: return "IDENTIFIER";
            case INTEGER:    return "NUMBER";
            case FLOAT:      return "FLOAT";
            case STRING:     return "STRING";
            case OP_ASSIGN:  return "OP_ASSIGN";
            case OP_PLUS:    return "OP_PLUS";
            case OP_MINUS:   return "OP_MINUS";
            case OP_MUL:     return "OP_MUL";
            case OP_DIV:     return "OP_DIV";
            case OP_MOD:     return "OP_MOD";
            case OP_LT:      return "OP_LT";
            case OP_LTE:     return "OP_LTE";
            case OP_GT:      return "OP_GT";
            case OP_GTE:     return "OP_GTE";
            case OP_EQ:      return "OP_EQ";
            case OP_NEQ:     return "OP_NEQ";
            case OP_AND:     return "OP_AND";
            case OP_OR:      return "OP_OR";
            case OP_NOT:     return "OP_NOT";
            case LPAREN:     return "LPAREN";
            case RPAREN:     return "RPAREN";
            case LBRACE:     return "LBRACE";
            case RBRACE:     return "RBRACE";
            case SEMICOLON:  return "SEMICOLON";
            case EOF:        return "$";
            case KEYWORD:
                switch (token.value) {
                    case "int":    return "KEYWORD_int";
                    case "float":  return "KEYWORD_float";
                    case "bool":   return "KEYWORD_bool";
                    case "print":  return "KEYWORD_print";
                    case "if":     return "KEYWORD_if";
                    case "else":   return "KEYWORD_else";
                    case "while":  return "KEYWORD_while";
                    case "return": return "KEYWORD_return";
                    case "true":   return "KEYWORD_true";
                    case "false":  return "KEYWORD_false";
                }
        }
        return "INVALID";
    }

    //Terminal check
    private boolean isTerminal(String symbol) {
        return !parsingTable.containsKey(symbol);
    }


    // CURRENT TOKEN
   private Token getCurrentToken() {
    if (pos < tokens.size())
        return tokens.get(pos);
    return new Token(TokenType.EOF, "$", -1);
     }

    
    private void advance() {
        pos++;
    }

  
    // original: SYNTAX ERROR

    // private void syntaxError(String expected, Token found) {
    //     System.out.println(
    //         "Syntax Error at line " + found.line
    //         + ": Expected [" + expected + "]"
    //         + " but found '" + found.value + "'"
    //         + " (" + found.type + ")"
    //     );
    // }

    //LLM GENERATED:
    private void syntaxError(String expected, Token found) {
    System.out.println("\nSyntax Error at line " + found.line +
        ": Expected [" + expected + "], but found '" + found.value + "' (" + found.type + ")");
    System.out.println("Parser stack (top → bottom): " + stack);
    System.out.print("Remaining input tokens: ");
    for (int i = pos; i < tokens.size(); i++) {
        System.out.print(tokenToSymbol(tokens.get(i)) + " ");
    }
    System.out.println();
    }
}