package parser;

import java.lang.*;
import java.util.ArrayList;

import ast.ACTUAL;
import ast.ACTUALNULL;
import ast.ARRAYDECL;
import ast.ASSIGN;
import ast.BINARY;
import ast.CHARLIT;
import ast.CONSTDECL;
import ast.DECLARATION;
import ast.DECLNULL;
import ast.PROGRAM;
import ast.READ;
import ast.REALLIT;
import ast.RECORDDECL;
import ast.REPEAT;
import ast.STATEMENT;
import ast.STATNULL;
import ast.STATS;
import ast.STRINGLIT;
import ast.UNARY;
import ast.VARDECL;
import ast.VARREF;
import ast.WHILE;
import ast.WRITE;
import ast.WRITELN;
import ast.DECLS;
import ast.DESIGNATOR;
import ast.DESNULL;
import ast.EXIT;
import ast.EXPRESSION;
import ast.FIELDDECL;
import ast.FIELDREF;
import ast.FORMALDECL;
import ast.IF1;
import ast.IF2;
import ast.INDEX;
import ast.INTLIT;
import ast.LITERAL;
import ast.LOOP;
import ast.PROCCALL;
import ast.PROCDECL;
import lexer.Token;

import java.beans.Expression;
import java.io.*;

public class Parse {

   lexer.Lex scanner; 
   lexer.Token current;
   String parseTraceFileName;

   public Parse(lexer.Lex s, String t) {
      scanner = s;
      parseTraceFileName = t;
      current = scanner.nextToken();
      openTraceFile();
   };

   /********************************************************/
   /*                        Tracing                       */
   /********************************************************/
   int level = 0;
   BufferedWriter traceFile;

   void openTraceFile () {
      if (parseTraceFileName != null) {
         try {
            File file = new File(parseTraceFileName);
            traceFile = new BufferedWriter(new FileWriter(file));
         } catch (IOException e) {
            System.out.println(e.getMessage());
            System.exit(0);
         }
      }
   }

   void closeTraceFile () {
      if (traceFile != null) {
         try {
            traceFile.close();
         } catch (IOException e) {
            System.out.println(e.getMessage());
            System.exit(0);
         }
      }
   }

   void TRACE(String x, String e, String y, boolean args) {
      if (traceFile != null) {
         try {
            for(int i=0; i<level; i++) {
               traceFile.write("   ");
            };
            traceFile.write(x + e); 
            if (args) {
               traceFile.write( 
                  " token=\"" + lexer.Token.token2string(current.getKind()) + "\"" +
                  " line=\"" + current.getPosition() + "\"");
            };
            traceFile.write(y); 
            traceFile.newLine();
         } catch (IOException ex) {
            System.out.println(ex.getMessage());
            System.exit(0);
         }
      }
   }

   void ENTER(String e) {
      TRACE("<", e, ">", true);
      level++;
   }

   void EXIT(String e) {
      level--;
      TRACE("</", e, ">", false);
   }

   void MATCH() {
     TRACE("<", "MATCH", "/>", true);
   }

   /********************************************************/
   /*                        Matching                      */
   /********************************************************/
   boolean lookahead(int tok) {
        return current.getKind() == tok;
   }

   boolean lookahead(lexer.TokenSet toks) {
      return toks.member(current);
   }

   void match(int expected) {
      match(new lexer.TokenSet(expected));
   }

   void match(lexer.TokenSet expected) {
      if (lookahead(expected)) {
         lexer.Token next = scanner.nextToken();
         MATCH();
         current = next;
      } else 
         error(expected);
   }

   void error(lexer.TokenSet expected) {
      String err = "<SYNTAX_ERROR " +
                   "pos=\"" + current.getPosition() + "\" " +
                   "\n   expected=\"" + expected.toString(false) + "\" " +
                   "\n   found=\"" + lexer.Token.token2stringPrint(current.getKind()) + "\"/>";
      closeTraceFile();
      System.out.println(err);
      System.exit(0);
   }

   /********************************************************/
   /*                FIRST and FOLLOW sets                 */
   /********************************************************/

   // -------------------------- FIRST -----------------------------------------
   lexer.TokenSet program_FIRST                 = new lexer.TokenSet(new int[]{Token.PROGRAM});
   lexer.TokenSet decl_list_FIRST               = new lexer.TokenSet(new int[]{Token.CONST, Token.VAR, Token.TYPE, Token.PROCEDURE, Token.EPSILON});
   lexer.TokenSet declaration_FIRST             = new lexer.TokenSet(new int[]{Token.CONST, Token.VAR, Token.TYPE, Token.PROCEDURE});
   lexer.TokenSet block_FIRST                   = new lexer.TokenSet(new int[]{Token.BEGIN});
   
   lexer.TokenSet expression_FIRST              = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet add_expr_FIRST                = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet add_tail_FIRST                = new lexer.TokenSet(new int[]{Token.PLUS, Token.MINUS, Token.EPSILON});
   lexer.TokenSet add_op_FIRST                  = new lexer.TokenSet(new int[]{Token.PLUS, Token.MINUS});
   lexer.TokenSet mul_expr_FIRST                = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet mul_tail_FIRST                = new lexer.TokenSet(new int[]{Token.STAR, Token.SLASH, Token.PERCENT, Token.EPSILON});
   lexer.TokenSet mul_op_FIRST                  = new lexer.TokenSet(new int[]{Token.STAR, Token.SLASH, Token.PERCENT});
   lexer.TokenSet andor_expr_FIRST              = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet andor_tail_FIRST              = new lexer.TokenSet(new int[]{Token.AND, Token.OR, Token.EPSILON});
   lexer.TokenSet andor_op_FIRST                = new lexer.TokenSet(new int[]{Token.AND, Token.OR});
   lexer.TokenSet rel_expr_FIRST                = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet rel_tail_FIRST                = new lexer.TokenSet(new int[]{Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ, Token.EPSILON});
   lexer.TokenSet rel_op_FIRST                  = new lexer.TokenSet(new int[]{Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ});
   lexer.TokenSet unary_expr_FIRST              = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet unary_op_FIRST                = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT});
   lexer.TokenSet primary_FIRST                 = new lexer.TokenSet(new int[]{Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet literal_FIRST                 = new lexer.TokenSet(new int[]{Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   
   lexer.TokenSet collection_FIRST              = new lexer.TokenSet(new int[]{Token.ARRAY, Token.RECORD});
   lexer.TokenSet field_list_op_FIRST           = new lexer.TokenSet(new int[]{Token.IDENT, Token.EPSILON});
   lexer.TokenSet field_list_FIRST              = new lexer.TokenSet(new int[]{Token.IDENT});
   lexer.TokenSet field_list_prime_FIRST        = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.EPSILON});
   lexer.TokenSet field_FIRST                   = new lexer.TokenSet(new int[]{Token.IDENT});
   
   lexer.TokenSet procedure_FIRST               = new lexer.TokenSet(new int[]{Token.PROCEDURE});
   lexer.TokenSet formal_list_opt               = new lexer.TokenSet(new int[]{Token.VAR, Token.IDENT, Token.EPSILON});
   lexer.TokenSet formal_list_FIRST             = new lexer.TokenSet(new int[]{Token.VAR, Token.IDENT});
   lexer.TokenSet formal_list_prime_FIRST       = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.EPSILON});
   lexer.TokenSet formal_param                  = new lexer.TokenSet(new int[]{Token.VAR, Token.IDENT});
   lexer.TokenSet var_op_FIRST                  = new lexer.TokenSet(new int[]{Token.VAR, Token.EPSILON});

   lexer.TokenSet stat_seq_FIRST                = new lexer.TokenSet(new int[]{Token.IDENT, Token.IF, Token.WHILE, Token.REPEAT, Token.LOOP, Token.EXIT, Token.WRITE, Token.WRITELN, Token.READ, Token.EPSILON});
   lexer.TokenSet statement_FIRST               = new lexer.TokenSet(new int[]{Token.IDENT, Token.IF, Token.WHILE, Token.REPEAT, Token.LOOP, Token.EXIT, Token.WRITE, Token.WRITELN, Token.READ});
   lexer.TokenSet designator_FIRST              = new lexer.TokenSet(new int[]{Token.IDENT});
   lexer.TokenSet designator_tail_FIRST         = new lexer.TokenSet(new int[]{Token.LBRACK, Token.PERIOD, Token.EPSILON});
   lexer.TokenSet designator_tail_prime_FIRST   = new lexer.TokenSet(new int[]{Token.LBRACK, Token.PERIOD});
   lexer.TokenSet after_designator_FIRST        = new lexer.TokenSet(new int[]{Token.COLONEQ, Token.LPAREN});
   lexer.TokenSet if_tail_FIRST                 = new lexer.TokenSet(new int[]{Token.ELSE, Token.EPSILON});
   lexer.TokenSet actual_list_opt_FIRST         = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT, Token.EPSILON});
   lexer.TokenSet actual_list_FIRST             = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet actual_list_prime_FIRST       = new lexer.TokenSet(new int[]{Token.COMMA, Token.EPSILON});

   // ------------------------------------------ FOLLOW -------------------------------------------------
   lexer.TokenSet program_FOLLOW                = new lexer.TokenSet(new int[]{Token.EOF});
   lexer.TokenSet decl_list_FOLLOW              = new lexer.TokenSet(new int[]{Token.BEGIN});
   lexer.TokenSet block_FOLLOW                  = new lexer.TokenSet(new int[]{Token.PERIOD, Token.COMMA});
   lexer.TokenSet declaration_FOLLOW            = new lexer.TokenSet(new int[]{Token.SEMICOLON});
   
   lexer.TokenSet expression_FOLLOW             = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA});
   lexer.TokenSet collection_FOLLOW             = new lexer.TokenSet(new int[]{Token.SEMICOLON});
   lexer.TokenSet procedure_FOLLOW              = new lexer.TokenSet(new int[]{Token.SEMICOLON});
   lexer.TokenSet add_expr_FOLLOW               = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA});
   lexer.TokenSet add_tail_FOLLOW               = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA});
   lexer.TokenSet mul_expr_FOLLOW               = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS});
   lexer.TokenSet add_op_FOLLOW                 = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet mul_tail_FOLLOW               = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS});
   lexer.TokenSet andor_expr_FOLLOW             = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT});
   lexer.TokenSet mul_op_FOLLOW                 = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet andor_tail_FOLLOW             = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT});
   lexer.TokenSet rel_expr_FOLLOW               = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR});
   lexer.TokenSet andor_op_FOLLOW               = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet rel_tail_FOLLOW               = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR});
   lexer.TokenSet unary_expr_FOLLOW             = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR, Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ});   
   lexer.TokenSet rel_op_FOLLOW                 = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});
   lexer.TokenSet unary_op_FOLLOW               = new lexer.TokenSet(new int[]{Token.MINUS, Token.NOT, Token.TRUNC, Token.FLOAT, Token.LPAREN, Token.IDENT, Token.INTLIT, Token.REALLIT, Token.STRINGLIT, Token.CHARLIT});

   lexer.TokenSet primary_FOLLOW                = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR, Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ});   
   lexer.TokenSet literal_FOLLOW                = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR, Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ});   
   lexer.TokenSet designator_FOLLOW             = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.LPAREN, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR, Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ, Token.COLONEQ});   
   lexer.TokenSet designator_tail_FOLLOW        = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.LPAREN, Token.RPAREN, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR, Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ, Token.COLONEQ});   
   lexer.TokenSet designator_tail_prime_FOLLOW  = new lexer.TokenSet(new int[]{Token.SEMICOLON, Token.LPAREN, Token.RPAREN, Token.LBRACK, Token.RBRACK, Token.OF, Token.THEN, Token.DO, Token.COMMA, Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH, Token.PERCENT, Token.AND, Token.OR, Token.LT, Token.LE, Token.NE, Token.GT, Token.GE, Token.EQ, Token.COLONEQ});   
   lexer.TokenSet after_designator_FOLLOW       = new lexer.TokenSet(new int[]{Token.SEMICOLON}); 

   lexer.TokenSet field_list_opt_FOLLOW         = new lexer.TokenSet(new int[]{Token.RBRACK});
   lexer.TokenSet field_list_FOLLOW             = new lexer.TokenSet(new int[]{Token.RBRACK});
   lexer.TokenSet field_list_prime_FOLLOW       = new lexer.TokenSet(new int[]{Token.RBRACK});
   lexer.TokenSet field_FOLLOW                  = new lexer.TokenSet(new int[]{Token.RBRACK, Token.SEMICOLON}); 
   lexer.TokenSet formal_list_opt_FOLLOW        = new lexer.TokenSet(new int[]{Token.RPAREN});
   lexer.TokenSet formal_list_FOLLOW            = new lexer.TokenSet(new int[]{Token.RPAREN});
   lexer.TokenSet formal_list_prime_FOLLOW      = new lexer.TokenSet(new int[]{Token.RPAREN});
   lexer.TokenSet formal_param_FOLLOW           = new lexer.TokenSet(new int[]{Token.RPAREN, Token.SEMICOLON}); 
   lexer.TokenSet var_opt_FOLLOW                = new lexer.TokenSet(new int[]{Token.IDENT}); 

   lexer.TokenSet stat_seq_FOLLOW               = new lexer.TokenSet(new int[]{Token.ELSE, Token.ENDDO, Token.UNTIL, Token.ENDLOOP, Token.ENDIF, Token.END}); 
   lexer.TokenSet statement_FOLLOW              = new lexer.TokenSet(new int[]{Token.SEMICOLON}); 
   lexer.TokenSet if_tail_FOLLOW                = new lexer.TokenSet(new int[]{Token.ENDIF}); 

   lexer.TokenSet actual_list_opt_FOLLOW        = new lexer.TokenSet(new int[]{Token.RPAREN});
   lexer.TokenSet actual_list_FOLLOW            = new lexer.TokenSet(new int[]{Token.RPAREN});
   lexer.TokenSet actual_list_prime_FOLLOW      = new lexer.TokenSet(new int[]{Token.RPAREN});


   /********************************************************/
   /*                      Program                         */
   /********************************************************/
   PROGRAM program;

   public PROGRAM program () {
      // treat this as a main for the parser
      if (!lookahead(program_FIRST))
         return program;
      
      ENTER("PROGRAM"); 
      int pos = current.getPosition();
      match(program_FIRST);

      // TODOs: The meat of the parser, the content.
         
      // TODO 1: program declaration's IDENT
      String progIdent = current.getValue();
      match(lexer.Token.IDENT);
      match(lexer.Token.SEMICOLON);      

      //TODO 2: handle declarations which usually happen before the main block
      // 2.1 ENTER the decls element
      ENTER("decls");
      DECLS currentDecl;
      if ( lookahead(decl_list_FIRST) ) {
         currentDecl = decl_list();
      } else{
         currentDecl = new DECLNULL(current.getPosition());
      }

      EXIT("decls"); // exit decls block

      program = new PROGRAM(progIdent, currentDecl, block(), pos);

      //TODO 4: handle period sign at the end of the prpgram
      match(block_FOLLOW);
      match(program_FOLLOW);
      EXIT("PROGRAM");
      //System.out.println(program.toString(level));
      closeTraceFile();
      return program;
   }



   /********************************************************/
   /*                      Statements                      */
   /********************************************************/

 STATS block(){
      ENTER("block");
      match(Token.BEGIN);
      STATS stats = stat_seq();
      match(Token.END);
      EXIT("block");
      return stats;
   }

   private STATS stat_seq(){
      // DONE: match all the stats and build a linked STATS list
      // pattern: { <stat> ; } terminated by STATNULL
      // NOTE: pos is captured AFTER stat() returns (at the semicolon token) so
      //       the STATS node position matches the expected test output format.
      ENTER("stat_seq");
      STATS result;
      if (lookahead(statement_FIRST)) {
         STATEMENT stmt = stat();
         int pos = current.getPosition(); // position of the semicolon after the statement
         match(Token.SEMICOLON);
         STATS rest = stat_seq();
         result = new STATS(stmt, rest, pos);
      } else {
         int pos = current.getPosition(); // position of the terminator (END/ELSE/ENDIF/etc.)
         result = new STATNULL(pos);
      }
      EXIT("stat_seq");
      return result;
   }

   private STATEMENT stat(){
      /**
       * stat() ::=
         * pattern 1a:   <des> ‘:=’ <expr>                    (assignment)
         * pattern 1b:   <des> ‘(‘ [<actual_list>] ‘)’        (proc call)
         * pattern 2:    IF <expr> THEN <stat_seq> {ELSE <stat_seq>} ENDIF
         * pattern 3:    WHILE <expr> DO <stat_seq> ENDDO
         * pattern 4:    REPEAT <stat_seq> UNTIL <expr>
         * pattern 5:    LOOP <stat_seq> ENDLOOP
         * pattern 6:    EXIT
         * pattern 7:    WRITE <expr> | WRITELN
         * pattern 8:    READ <des>
       *  */
      ENTER("stat");
      int pos = current.getPosition();
      STATEMENT result;

      if (lookahead(Token.IDENT)) {
         // Both assignment and proc call start with a designator.
         // Parse it, then disambiguate on the following token.
         // NOTE: des() currently returns void; using DESNULL placeholder.
         des();
         DESIGNATOR d = new DESNULL(pos); // placeholder until des() returns DESIGNATOR
         if (lookahead(Token.COLONEQ)) {
            // pattern 1a: assignment  des ‘:=’ expr
            match(Token.COLONEQ);
            EXPRESSION e = expr();
            result = new ASSIGN(d, e, pos);
         } else if (lookahead(Token.LPAREN)) {
            // pattern 1b: proc call  des ‘(‘ [actual_list] ‘)’
            match(Token.LPAREN);
            ACTUAL actuals;
            if (lookahead(actual_list_FIRST)) {
               actuals = actual_list();
            } else {
               actuals = new ACTUALNULL(current.getPosition());
            }
            match(Token.RPAREN);
            result = new PROCCALL(d, actuals, pos);
         } else {
            error(after_designator_FIRST);
            result = null;
         }
      } else if (lookahead(Token.IF)) {
         match(Token.IF);
         EXPRESSION cond = expr();
         match(Token.THEN);
         STATS thenStats = stat_seq();
         if (lookahead(Token.ELSE)) {
            match(Token.ELSE);
            STATS elseStats = stat_seq();
            match(Token.ENDIF);
            result = new IF2(cond, thenStats, elseStats, pos);
         } else {
            match(Token.ENDIF);
            result = new IF1(cond, thenStats, pos);
         }
      } else if (lookahead(Token.WHILE)) {
         match(Token.WHILE);
         EXPRESSION cond = expr();
         match(Token.DO);
         STATS body = stat_seq();
         match(Token.ENDDO);
         result = new WHILE(cond, body, pos);
      } else if (lookahead(Token.REPEAT)) {
         match(Token.REPEAT);
         STATS body = stat_seq();
         match(Token.UNTIL);
         EXPRESSION cond = expr();
         result = new REPEAT(cond, body, pos);
      } else if (lookahead(Token.LOOP)) {
         match(Token.LOOP);
         STATS body = stat_seq();
         match(Token.ENDLOOP);
         result = new LOOP(body, pos);
      } else if (lookahead(Token.EXIT)) {
         match(Token.EXIT);
         result = new EXIT(pos);
      } else if (lookahead(Token.WRITE)) {
         match(Token.WRITE);
         EXPRESSION e = expr();
         result = new WRITE(e, pos);
      } else if (lookahead(Token.WRITELN)) {
         match(Token.WRITELN);
         result = new WRITELN(pos);
      } else if (lookahead(Token.READ)) {
         match(Token.READ);
         // NOTE: des() currently returns void; using DESNULL placeholder.
         des();
         DESIGNATOR d = new DESNULL(pos); // placeholder until des() returns DESIGNATOR
         result = new READ(d, pos);
      } else {
         error(statement_FIRST);
         result = null;
      }
      EXIT("stat");
      return result;
   }

   private ACTUAL actual_list() {
      // ⟨actual_list⟩ ::= ⟨expression⟩ { ',' ⟨expression⟩ }  →  linked ACTUAL list
      ENTER("actual_list");
      int pos = current.getPosition();
      EXPRESSION e = expr();
      ACTUAL rest;
      if (lookahead(Token.COMMA)) {
         match(Token.COMMA);
         rest = actual_list();
      } else {
         rest = new ACTUALNULL(current.getPosition());
      }
      ACTUAL result = new ACTUAL(e, rest, pos);
      EXIT("actual_list");
      return result;
   }

   /********************************************************/
   /*                     Declarations                     */
   /********************************************************/
   private DECLS decl_list(){
      //TODO: match declaration list
      // Pattern: { <decl> ; }
      // while we're in the decl_list
      DECLS currentDecl = new DECLS(current.getPosition());
      DECLS theDecls = currentDecl;
      boolean nullLineUpdate = true;

      while (lookahead(decl_list_FIRST)){
         int pos = current.getPosition();
         currentDecl.right = new DECLS(pos);
         currentDecl = currentDecl.right;
         decl(currentDecl);
         match(lexer.Token.SEMICOLON);
         nullLineUpdate = false;
      }

      // if we're out of it
      if (lookahead(decl_list_FOLLOW)){

         currentDecl.right = new DECLNULL(current.getPosition());
         // if (theDecls.left == null)
         //    System.out.println("yes!");
         theDecls = theDecls.right;
         theDecls.position = current.getPosition() - 1;
         return theDecls;
      }
      error(decl_list_FOLLOW);
      return null;
   }

   private void decl(DECLS currentDecl){
      //TODO : match each declaration using the one of the following patterns:
      // decl ::=
         // pattern 1: CONST <IDENT> : <IDENT> = <expr>
         // pattern 2: VAR <IDENT> : <IDENT>
         // pattern 3: TYPE <IDENT> = ARRAY <expr> OF <IDENT>
         // pattern 4: TYPE <IDENT> = RECORD '[' [<field_list>] ']'
         //                                       ::= ⟨field⟩                    { ‘;’ ⟨field⟩ }
         //                                              ::= ⟨ident⟩ ‘:’ ⟨ident⟩ 
         // pattern 5: PROCEDURE <IDENT> '(' [<formal_list>] ')';
         //                                   ::= ⟨formal param⟩                     { ‘;’ ⟨formal param⟩ }
         //                                           ::= [‘VAR’] ⟨ident⟩ ‘:’ ⟨ident⟩
         switch (current.getKind()) {
            case Token.CONST     -> constDecl(currentDecl);
            case Token.VAR       -> varDecl  (currentDecl);
            case Token.TYPE      -> typeDecl (currentDecl);
            case Token.PROCEDURE -> procedureDecl(currentDecl);
            default              -> error(declaration_FIRST);
         }

         if (!lookahead(declaration_FOLLOW)) error(declaration_FOLLOW);
   }

   //================================= formal_list ==================================================

   private DECLS formal_list (){
      DECLS curr_formal = new DECLS(current.getPosition());
      DECLS head = curr_formal;

      if (lookahead(formal_list_FIRST)){
         curr_formal.left = formal_param();
         curr_formal.right = formal_list_prime();
      } else{
         head = new DECLNULL(current.getPosition());
      }

      if (!lookahead(formal_list_FOLLOW)) error(formal_list_FOLLOW);
      return head;
   }

   private FORMALDECL formal_param(){
      int pos = current.getPosition();
      boolean isVal = var_op();
      String ident = current.getValue();
      match(Token.IDENT);
      match(Token.COLON);
      String type = current.getValue();
      match(Token.IDENT);

      if (!lookahead(formal_param_FOLLOW)) error(formal_param_FOLLOW);

      // if formal param is of type VAL
      if (isVal){
         return new FORMALDECL(ident, type, "VAL", pos);
      } else { // if VAR
         return new FORMALDECL(ident, type, "VAR", pos);
      }
   }

   private boolean var_op(){
      boolean isVal = true;
      if (lookahead(var_op_FIRST)){
         match(Token.VAR);
         isVal = false;
      }
      if (!lookahead(var_opt_FOLLOW)) error(var_opt_FOLLOW);
      return isVal;
   }

   private DECLS formal_list_prime(){
      DECLS curr_tail = new DECLS(current.getPosition());
      DECLS tail = curr_tail;
      while (lookahead(formal_list_prime_FIRST)){
         match(Token.SEMICOLON);
         curr_tail.right = new DECLS(current.getPosition());
         curr_tail = curr_tail.right;
         curr_tail.left = formal_param();
      }
      curr_tail.right = new DECLNULL(current.getPosition());
      if (!lookahead(formal_list_prime_FOLLOW)) error(formal_list_prime_FOLLOW);
      
      return tail.right;
   }

   //================================== decl ============================================
   
   private void typeDecl(DECLS currentDecl) {
      // pattern 3: TYPE <IDENT> = ARRAY <expr> OF <IDENT>
      // pattern 4: TYPE <IDENT> = RECORD '[' [<field_list>] ']'
      //                                       ::= ⟨field⟩                    { ‘;’ ⟨field⟩ }
      //                                              ::= ⟨ident⟩ ‘:’ ⟨ident⟩ 
      int pos = current.getPosition();
      match(Token.TYPE);
      String name = current.getValue();
      match(Token.IDENT);
      match(Token.EQ);
      if (lookahead(Token.ARRAY)){
         match(Token.ARRAY);
         currentDecl.left = new ARRAYDECL(name, expr(), null, pos);
         match(Token.OF);
         String type = current.getValue();
         ((ARRAYDECL) currentDecl.left).typeName = type;
         match(Token.IDENT);
      } else if (lookahead(Token.RECORD)){
         match(Token.RECORD);
         match(Token.LBRACK);
         ENTER("field_list");
         DECLS fields = field_list();
         currentDecl.left = new RECORDDECL(name, fields, pos);
         EXIT("field_list");
         match(Token.RBRACK);
      } else {
         error(collection_FIRST);
      }
   }

   private void varDecl(DECLS currentDecl) {
      // pattern 2: VAR <IDENT> : <IDENT>
      int pos = current.getPosition();
      match(Token.VAR);
      String ident = current.getValue();
      match(Token.IDENT);
      match(Token.COLON);
      String type = current.getValue();
      match(Token.IDENT);
      currentDecl.left = new VARDECL(ident, type, pos);
   }

   private void constDecl(DECLS currentDecl) {
      // pattern 1: CONST <IDENT> : <IDENT> = <expr>
      int pos = current.getPosition();
      match(Token.CONST);
      String ident = current.getValue();
      match(Token.IDENT);
      match(Token.COLON);
      String type = current.getValue();
      match(Token.IDENT);
      match(Token.EQ);
      currentDecl.left = new CONSTDECL(ident, type, expr(), pos);
   }

   private void procedureDecl(DECLS currentDecl) {
      match(Token.PROCEDURE);

      String ident = current.getValue();
      int pos = current.getPosition();

      match(Token.IDENT);
      match(Token.LPAREN);
      ENTER("formal_list");

      DECLS formals = formal_list();

      EXIT("formal_list");
      match(Token.RPAREN);
      match(Token.SEMICOLON);

      DECLS decls = new DECLS(current.getPosition());
      decls = decl_list();
      if (decls instanceof DECLNULL)
         decls.position += 1;
      currentDecl.left = new PROCDECL(ident, formals, decls, block(), pos);
   }

   //=============================== field_list ==================================

   private DECLS field_list() {
      // TODO Auto-generated method stub
      DECLS curr_field_decl = new DECLS(current.getPosition());
      DECLS head = curr_field_decl;

      if (lookahead(field_list_FIRST)){
         curr_field_decl.left = field();
         curr_field_decl.right = field_list_prime();
      } else {
         head = new DECLNULL(current.getPosition());
      }

      if (!lookahead(field_list_FOLLOW)) error(field_list_FOLLOW);
      return head;
   }

   private DECLS field_list_prime() {
      DECLS curr_tail = new DECLS(current.getPosition());
      DECLS tail = curr_tail;
      while (lookahead(field_list_prime_FIRST)){
         match(Token.SEMICOLON);
         curr_tail.right = new DECLS(current.getPosition());
         curr_tail = curr_tail.right;
         curr_tail.left = field();
      }
      curr_tail.right = new DECLNULL(current.getPosition());
      if (!lookahead(field_list_prime_FOLLOW)) error(field_list_prime_FOLLOW);
      
      return tail.right;
   }

   private FIELDDECL field(){
      int pos = current.getPosition();
      String name = current.getValue();
      match(Token.IDENT);
      match(Token.COLON);
      String type = current.getValue();
      match(Token.IDENT);
      
      if (!lookahead(field_FOLLOW)) error(field_FOLLOW);

      return new FIELDDECL(name, type, pos);
   }

   /********************************************************/
   /*                     Expressions                      */
   /********************************************************/
   private EXPRESSION expr(){
      //TODO: match each expr using one of the following patterns:
      if (!lookahead(expression_FIRST))
         error(expression_FIRST);

      ENTER("expression");

      // FIRST(EXPRESSION)  : ["-", " 'NOT' ", " 'TRUNC' ", " 'FLOAT' ", "(", "ident", "intlit", "reallit", "stringlit", "charlit"]
      // FOLLOW(EXPRESSION) : [";", ")", "]", " 'OF' ", " 'THEN' ", " 'DO' ", ","]
      // Grammar
         // "EXPRESSION"        :  ["ADD_EXPR"],
         // "ADD_EXPR"          :  ["MUL_EXPR", "ADD_TAIL"],
         // "ADD_TAIL"          :  ["ADD_OP", "MUL_EXPR", "ADD_TAIL",          "|", 
         //                         "epsilon"],
         // "ADD_OP"            :   [ "+", "|", "-"],
         // "MUL_EXPR"          :   [ "ANDOR_EXPR", "MUL_TAIL"],
         // "MUL_TAIL"          :   [ "MUL_OP", "ANDOR_EXPR", "MUL_TAIL",        "|", 
         //                            "epsilon"],
         // "MUL_OP"            :   [ "*", "|", "/", "|", "%"],
         
         // "ANDOR_EXPR"        :   [ "REL_EXPR", "ANDOR_TAIL"],
         // "ANDOR_TAIL"        :   [ "ANDOR_OP", "REL_EXPR", "ANDOR_TAIL",    "|", 
         //                            "epsilon"],
         // "ANDOR_OP"          :   [ "'AND'", "|", "'OR'"],
         // "REL_EXPR"          :   [ "UNARY_EXPR", "REL_TAIL"],
         // "REL_TAIL"          :   [ "REL_OP", "UNARY_EXPR", "REL_TAIL",      "|", 
         //                            "epsilon"],
         // "REL_OP"            :   [ "'<'", "|", "'<='", "|", "'#'", "|", "'>'", "|", "'>='", "|", "'='"],
         // "UNARY_EXPR"        :   [ "UNARY_OP", "UNARY_EXPR", "|", 
         //                            "PRIMARY"],
         // "UNARY_OP"          :   [ "-", "|", "NOT", "|", "TRUNC", "|", "FLOAT"],
         // "PRIMARY"           :   [ "(", "EXPRESSION", ")",       "|", 
         //                            "LITERAL",                   "|",
         //                            "DESIGNATOR"],
      
      EXPRESSION expr_head = add_expr();

      /*

         ⟨expr⟩ ::= ⟨expr⟩                   ⟨bin operator⟩          ⟨expr⟩   |
                                             1.  ‘+’     |          
                                             1.  ‘−’     |            
                                             2.  ‘∗’     |              
                                             2.  ‘/’     |             
                                             2.  ‘%’     | 
                                             3.  ‘AND’   | 
                                             3.  ‘OR’    | 
                                             4.  ‘<’     | 
                                             4.  ‘<=’    | 
                                             4.  ‘=’     |
                                             4.  ‘#’     | 
                                             4.  ‘>=’    |
                                             4.  ‘>’

         ⟨expr⟩ ::= ⟨unary operator⟩ '(' ⟨expr⟩ ')'  |
                  5. ‘−’      | 
                  5. ‘NOT’    | 
                  5. ‘TRUNC’  | 
                  5. ‘FLOAT’
                                       ⟨INTLIT⟩    | 
                                       ⟨CHARLIT⟩   |
                                       ⟨REALLIT⟩   |
                                       ⟨STRINGLIT⟩ | 
                                       ⟨des⟩       |
      */
     
      EXIT("expression");
      if (!lookahead(expression_FOLLOW)) error(expression_FOLLOW);

      return expr_head;
   }
   private EXPRESSION add_expr() {
      if (!lookahead(add_expr_FIRST)) error(add_expr_FIRST);
      
      EXPRESSION expr1 = mul_expr();
      EXPRESSION expr2 = add_tail(expr1);
      

      if (!lookahead(add_expr_FOLLOW)) error(add_expr_FOLLOW);

      return expr2 == null ? expr1 : expr2;
   }

   private EXPRESSION add_tail(EXPRESSION LH) {
      boolean tail_needed = true;
      if (!lookahead(add_tail_FIRST))
         tail_needed = false;
      while (lookahead(add_tail_FIRST)){
         int sign = current.getKind();
         match(add_op_FIRST);
         int pos = current.getPosition();
         if (!lookahead(add_op_FOLLOW)) error(add_op_FOLLOW);
         EXPRESSION RH = mul_expr();
         LH = new BINARY(sign, LH, RH, pos);
      }

      if (!lookahead(add_tail_FOLLOW)) error(add_tail_FOLLOW);

      return tail_needed ? LH : null;
   }

   private EXPRESSION mul_expr() {
      // TODO Auto-generated method stub
      if (!lookahead(mul_expr_FIRST)) error(mul_expr_FIRST);

      ENTER("term");

      EXPRESSION expr1 = andor_expr();
      EXPRESSION expr2 = mul_tail(expr1);

      EXIT("term");

      if (!lookahead(mul_expr_FOLLOW)) error(mul_expr_FOLLOW);

      return expr2 == null ? expr1 : expr2;
   }

   private EXPRESSION mul_tail(EXPRESSION LH) {
      boolean tail_needed = true;
      if (!lookahead(mul_tail_FIRST))
         tail_needed = false;
     
      while(lookahead(mul_tail_FIRST)){
         int sign = current.getKind();
         match(mul_op_FIRST);
         int pos = current.getPosition();
         if (!lookahead(mul_op_FOLLOW)) error(mul_op_FOLLOW);
         EXPRESSION RH = andor_expr();
         LH = new BINARY(sign, LH, RH, pos);
      }

      if (!lookahead(mul_tail_FOLLOW)) error(mul_tail_FOLLOW);

      return tail_needed ? LH : null;
   }

   private EXPRESSION andor_expr() {
      // TODO Auto-generated method stub
      if (!lookahead(andor_expr_FIRST)) error(andor_expr_FIRST);

      ENTER("logical");

      EXPRESSION expr1 = rel_expr();
      EXPRESSION expr2 = andor_tail(expr1);

      EXIT("logical");

      if (!lookahead(andor_expr_FOLLOW)) error(andor_expr_FOLLOW);

      return expr2 == null ? expr1 : expr2;
   }

   private EXPRESSION andor_tail(EXPRESSION LH) {
      boolean tail_needed = true;
      if (!lookahead(andor_tail_FIRST))
         tail_needed = false;

      while(lookahead(andor_tail_FIRST)){
         int sign = current.getKind();
         match(andor_op_FIRST);
         int pos = current.getPosition();
         if (!lookahead(andor_op_FOLLOW)) error(andor_op_FOLLOW);
         EXPRESSION RH = rel_expr();
         LH = new BINARY(sign, LH, RH, pos);
      }

      if (!lookahead(andor_tail_FOLLOW)) error(andor_tail_FOLLOW);

      return tail_needed ? LH : null;
   }

   private EXPRESSION rel_expr() {
      // TODO Auto-generated method stub
      if (!lookahead(rel_expr_FIRST)) error(rel_expr_FIRST);

      ENTER("relational");
      EXPRESSION expr1 = unary_expr();
      EXPRESSION expr2 = rel_tail(expr1);
      EXIT("relational");

      if (!lookahead(rel_expr_FOLLOW)) error(rel_expr_FOLLOW);

      return expr2 == null ? expr1 : expr2;
   }

   private EXPRESSION rel_tail(EXPRESSION LH) {
      // TODO Auto-generated method stub
      boolean tail_needed = true;
      if (!lookahead(rel_tail_FIRST))
         tail_needed = false;
      while (lookahead(rel_tail_FIRST)) {
         int sign = current.getKind();
         match(rel_op_FIRST);
         int pos = current.getPosition();
         if (!lookahead(rel_op_FOLLOW)) error(rel_op_FOLLOW);
         EXPRESSION RH = unary_expr();
         LH = new BINARY(sign, LH, RH, pos);
      }

      if (!lookahead(rel_tail_FOLLOW)) error(rel_tail_FOLLOW);

      return tail_needed ? LH : null;
   }

   private EXPRESSION unary_expr() {
      // TODO Auto-generated method stub
      if (!lookahead(unary_expr_FIRST)) error(unary_expr_FIRST);

      ENTER("factor");
      EXPRESSION expr = new EXPRESSION(current.getPosition());

      if (lookahead(primary_FIRST)) {expr = primary();}

      else{
         // consume all unary operators
         UNARY curr = new UNARY(current.getPosition());
         UNARY top = curr;
         while (lookahead(unary_op_FIRST)){
            int op = current.getKind();
            match(unary_op_FIRST);
            int pos = current.getPosition();
            if (!lookahead(unary_op_FOLLOW)) error(unary_op_FOLLOW);
            curr.left = new UNARY(op, null, pos);
            curr = (UNARY) curr.left;
         }
         
         top = (UNARY) top.left;
         curr.left = unary_expr();
         expr = top;
      }

      EXIT("factor");

      if (!lookahead(unary_expr_FOLLOW)) error(unary_expr_FOLLOW);

      return expr;
   }

   private EXPRESSION primary(){
      EXPRESSION expr = new EXPRESSION(current.getPosition());
      if (lookahead(Token.LPAREN)){
         match(Token.LPAREN);
         expr = expr();
         match(Token.RPAREN);
      } else if (lookahead(literal_FIRST)){
         expr = literal();
      } else if (lookahead(designator_FIRST))
         expr = des();
      else{
         error(primary_FIRST);
      }
      return expr;
   }

   private LITERAL literal(){
      // first: ["intlit", "reallit", "stringlit", "charlit"],
      // follow: [";", ")", "]", " 'OF' ", " 'THEN' ", " 'DO' ", ",", "+", "-", "*", "/", "%", " 'AND' ", " 'OR' ", "<", "<=", "#", ">", ">=", "="],
      LITERAL lit = new LITERAL(current.getValue(), current.getPosition());
      switch (current.getKind()){
         case Token.STRINGLIT:
            lit = new STRINGLIT(current.getValue(), current.getPosition());
            break;
         case Token.CHARLIT:
            lit = new CHARLIT(current.getValue(), current.getPosition());
            break;
         case Token.INTLIT:
            lit = new INTLIT(current.getValue(), current.getPosition());
            break;
         case Token.REALLIT:
            lit = new REALLIT(current.getValue(), current.getPosition());
            break;
         default:
            error(literal_FIRST);
            break;
      }
      match(literal_FIRST);
      if (!lookahead(literal_FOLLOW)) error(literal_FOLLOW);

      return lit;
   }

   /********************************************************/
   /*                     Designator                       */
   /********************************************************/
   private VARREF des(){
       //TODO: match each designator using the following pattern(s):
      // check FIRST of designator
      VARREF des_root = new VARREF("", null, current.getPosition());
      if (lookahead(designator_FIRST)){
         ENTER("designator");
         des_root.ident = current.getValue();
         match(designator_FIRST);      // match(IDENT)
      }
      DESIGNATOR tail = new DESIGNATOR(des_root.position);
      DESIGNATOR tail_first = tail;
      if (!lookahead(designator_tail_FIRST))
         tail_first = new DESNULL(current.getPosition());
      // recurse the tail if needed
      else{
         while (lookahead(designator_tail_FIRST)){
            // INDEX
            if (lookahead(Token.LBRACK))  {
               match(Token.LBRACK);
               tail.next = new INDEX(expr(), new DESNULL(current.getPosition()), current.getPosition());
               match(Token.RBRACK);
            } // FIELD
            else if (lookahead(Token.PERIOD)){
               match(Token.PERIOD);
               tail.next = new FIELDREF (current.getValue(), new DESNULL(current.getPosition()), current.getPosition());
               match(Token.IDENT);
            }
            tail = tail.next;
         }
         tail_first = tail_first.next;
      }

      des_root.next = tail_first;
      
      EXIT("designator");
      if (!lookahead(designator_FOLLOW)){
         //System.out.println("HERE!!");
         error(designator_FOLLOW);
      }
       /*
         ⟨designator⟩   ::= ⟨ident⟩ { ⟨designator'⟩ }
         ⟨designator'⟩  ::= ‘[’ ⟨expr⟩ ‘]’ | 
                        ::=  ‘.’ ⟨ident⟩
       */
      return des_root;
   }

   /********************************************************/
   /*                     Main                             */
   /********************************************************/

   public static void main (String args[]) throws IOException{
      // main for the whole pipeline, not just the parser

      // read source file
      if (args[0] == null) {
          throw new IOException("Missing input file");
      };
      String traceFile = null;
      if (args[1] != null) {
          traceFile = args[1];
      };
 
      // lexer init
      lexer.Lex scanner = new lexer.Lex(args[0]);
      // init the parser with the lexer
      parser.Parse parser = new parser.Parse(scanner,traceFile);
      parser.program(); // where the parsing actually starts

   }
}
