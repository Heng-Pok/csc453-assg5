package lexer;

import java.lang.*;
import java.io.*;

public class Lex {
   Input input;

   public Lex(String filename) throws IOException {
      input = new Input(filename);
   }

   public Token nextToken () {
      // AKA "interpret" method shown in class. It just returns a token instead of a boolean.
      int state = 0;
      LexTable.value = new StringBuilder();
      int currentChar = input.current();
      int charClass = Char.classify(currentChar);
      int currCommentStartLine = -1;
      while (charClass == Char.WHITESPACE){
         input.advance();
         currentChar = input.current();
         charClass = Char.classify(currentChar);
      }
      int currLine = input.position();
      // System.out.println("current line: " + currLine);
      // System.out.println("current char: " + charClass);
      while (!LexTable.ACCEPT[state]) {
         int newState = LexTable.NEXTSTATE[state][charClass];
         if (LexTable.ADVANCE[state][charClass]) {
            LexTable.value.append((char)currentChar);
            if (LexTable.value.toString().equals("(*"))
               currCommentStartLine = input.position();
            input.advance();
            currentChar = input.current();
            charClass = Char.classify(currentChar);
         }
         state = newState;
         if (state == 0) {
             currLine = input.position();
             LexTable.value = new StringBuilder();
         }
      }


      // token value encountered
      String val = LexTable.value.toString();
      val = val.replaceAll("^[ \t]+|[ \t]+$", "");
      // number of leading newline chars in the token value
      int numOfNewLines = (int) val.chars().filter(ch -> ch == '\n').count();
      // if we see at least 2 leading newline chars, update currLine
      if (numOfNewLines >= 2)
         currLine += numOfNewLines - 1;
      // trim unwanted leading and trailing chars
      val = val.replaceAll("\\r\\n|\\r|\\n|\"|\'", "");
      val = val.replaceAll("^[ \t]+|[ \t]+$", "");

      // Will tokenize the token based on the domain we were in
      // If IDENT:
      if (LexTable.TOKEN[state] == Token.IDENT){
         if (Token.keywords.get(val) == null){
            return new Token(Token.IDENT, currLine, val);
         } else {
            int kind = Token.keyword(val);
            return new Token(kind, currLine, "");
         }
      }
      // IF LITERALS
      else if (LexTable.TOKEN[state] == Token.REALLIT ||
               LexTable.TOKEN[state] == Token.INTLIT ||
               LexTable.TOKEN[state] == Token.STRINGLIT ||
               LexTable.TOKEN[state] == Token.CHARLIT){
         return new Token (LexTable.TOKEN[state], currLine, val);
      }
      else if (LexTable.TOKEN[state] == Token.EOF) {
          currLine = input.position();
          return new Token(Token.EOF, currLine, "");
      }
      // ILLEGAL COMMENTS
      else if (LexTable.TOKEN[state] == Token.ERROR_UNTERMINATED_COMMENT){
         return new Token(Token.ERROR_UNTERMINATED_COMMENT, currCommentStartLine, "");
      }
      // IF ERRORS && EOF:
      else {
         return new Token (LexTable.TOKEN[state], currLine, "");
      }
   }

   public static void main (String args[]) throws IOException{
      Lex scanner = new Lex(args[0]);
      System.out.println("<block>");
      while(true) {
         Token token = scanner.nextToken();
         System.out.println("   " + token.toString());
         if (token.kind == Token.EOF) break;
      }
      System.out.println("</block>");
   }

}
