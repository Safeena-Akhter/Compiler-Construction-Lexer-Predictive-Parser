import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("input.txt"));
            StringBuilder input = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                input.append(line).append('\n');
            }
            reader.close();

        //lexer
            Lexer lexer = new Lexer(input.toString());
            List<Token> tokens = lexer.tokenize();

           
            tokens.add(new Token(TokenType.EOF, "$", tokens.isEmpty() ? 1 : tokens.get(tokens.size() - 1).line));

        //parser
            PredictiveParser parser = new PredictiveParser(tokens);
            parser.parse();

        } catch (IOException e) {
            System.err.println("Could not open input.txt!");
            e.printStackTrace();
        }
    }
}