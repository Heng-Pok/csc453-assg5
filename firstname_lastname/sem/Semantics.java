package sem;
import java.lang.*;
import java.lang.reflect.Type;
import ast.*;
import sym.*;
import aux.Error;

import lexer.Token;

import java.io.*;

public class Semantics {

   /********************************************************/
   /*                        Tracing                       */
   /********************************************************/
   static int level = 0;
   static BufferedWriter traceFile;

   static void openTraceFile (String traceFileName) {
      if (traceFileName != null) {
         try {
            File file = new File(traceFileName);
            traceFile = new BufferedWriter(new FileWriter(file));
         } catch (IOException e) {
            System.out.println(e.getMessage());
            System.exit(0);
         }
      }
   }

   static void closeTraceFile () {
      if (traceFile != null) {
         try {
            traceFile.close();
         } catch (IOException e) {
            System.out.println(e.getMessage());
            System.exit(0);
         }
      }
   }

   static void TRACE(String x, ast.AST e, String y, boolean args) {
      if (traceFile != null) {
         try {
            for(int i=0; i<level; i++) {
               traceFile.write("   ");
            };
            traceFile.write(x + e.getClass().getSimpleName()); 
            traceFile.write(y); 
            traceFile.newLine();
         } catch (IOException ex) {
            System.out.println(ex.getMessage());
            System.exit(0);
         }
      }
   }

   static void ENTER(ast.AST e) {
      TRACE("<", e, ">", true);
      level++;
   }

   static void EXIT(ast.AST e) {
      level--;
      TRACE("</", e, ">", false);
   }

/********************************************************/
/*                        Semantics                     */
/********************************************************/

   public Semantics(String traceFileName) {
      openTraceFile(traceFileName);
   }

   public static void SemanticAnalysis(ast.AST E) {
      if (E instanceof ast.PROGRAM) {
         PROGRAM((ast.PROGRAM) E); 
      } else {
         closeTraceFile();
         aux.Error.Internal("SemanticAnalysis", "Node " + E.getClass().getName() + " unexpected.");
      };
   }

   public static void PROGRAM(ast.PROGRAM E) {
      ENTER(E);
      E.decls.idsIn = new SyTab();
      Env env = new Env(Standard.SyTab());
      // System.out.println("program: env= " + env.toString());
      E.decls.env = env;
      decls(E.decls);
      System.out.println("Collected symbols: " + E.decls.idsOut.toString());

      Env env1 = env.cons(E.decls.idsOut);
      E.stats.env = env1; 

      stats(E.stats);
      EXIT(E);
   }

   /********************************************************/
   /*                        DECLARATIONS                   */
   /********************************************************/

    /******************************************************************************/
    /* Recursively walk a sequence a declarations. DECLNULL indicates the end of  */
    /* the sequence.                                                              */
    /******************************************************************************/
   public static void decls(DECLS node) {
      if (node instanceof DECLNULL) {
         node.idsOut = node.idsIn;
      } else {
         node.left.env = node.right.env = node.env;
         
         // left node handling
         node.left.idsIn = node.idsIn;       // inherit from above
         Symbol sy = decl(node.left);     // declare

         // right node (or right subtree) handling
         node.right.idsIn = (sy!=null) ? node.idsIn.insert(sy) : node.idsIn;  // inherit down
         node.right.env = node.env;    // inherit standard env down to the right
         decls(node.right);
         node.idsOut = node.right.idsOut;    // synthesize
      }
   }

   public static Symbol decl (DECLARATION node){
      if (node.idsIn.locateByName(node.ident) != null) {
         Error.SemId(node.position, "Multiple declaration", node.ident); 
      }

      Symbol sy =  null;
      node.env = node.env.cons(node.idsIn);     // Heng's thought: env contains only standard types originally and so we do this in case we need to add in TypeSys like ARRAY
      //System.out.println("decl: env=" + node.env.toString());

      if (node instanceof VARDECL) { 
         sy = varDecl((VARDECL)node);              //returns a var symbol
      } else if (node instanceof CONSTDECL) {
         sy = constDecl((CONSTDECL)node);          // returns a const symbol
      } else if (node instanceof ARRAYDECL) {
         sy = arrayDecl((ARRAYDECL)node);          // returns a type symbol
      } else if (node instanceof RECORDDECL){
         sy = recordDecl((RECORDDECL) node);       // returns a type symbol
      } else if (node instanceof PROCDECL){
         sy = procedureDecl((PROCDECL) node);}     // returns a procedure symbol


      return sy;
   }

   private static Symbol procedureDecl(PROCDECL node) {
      node.formals.idsIn = new SyTab();
      Env env = new Env(Standard.SyTab());
      node.formals.env = node.decls.env = env;
      formals(node.formals);
      //System.out.println("procedure " + node.ident + ": env= " + env.toString());
      node.decls.idsIn = node.formals.idsOut;
      decls(node.decls);
      System.out.println("Collected symbols inside procedure " + node.ident + ": " + node.decls.idsOut.toString());

      Env env1 = env.cons(node.decls.idsOut);
      node.stats.env = env1; 

      stats(node.stats);
      
      return new ProcedureSy(node.ident, node.position, level);
   }

   private static void formals(DECLS node) {
      if (node instanceof DECLNULL) {
         node.idsOut = node.idsIn;
      } else {
         node.left.env = node.right.env = node.env;
      
         // left node handling
         node.left.idsIn = node.idsIn;       // inherit from above
         Symbol sy = formal(node.left);       // declare

         // right node (or right subtree) handling
         node.right.idsIn = (sy!=null) ? node.idsIn.insert(sy) : node.idsIn;  // inherit down
         node.right.env = node.env;                                           // inherit standard env down to the right
         formals(node.right);
         node.idsOut = node.right.idsOut;    // synthesize
      }

   }

   private static Symbol formal(DECLARATION node) {
      // TODO Auto-generated method stub
      if (node.idsIn.locateByName(node.ident) != null) {
         Error.SemId(node.position, "Multiple declaration", node.ident); 
      }

      Symbol sy =  null;
      node.env = node.env.cons(node.idsIn);
      //System.out.println("formalDecl: env=" + node.env.toString());
      if (node instanceof FORMALDECL)
         sy = formalDecl((FORMALDECL) node);
      
      return sy;
   }

   private static Symbol formalDecl(FORMALDECL node) {
      Symbol sy = null;
      Symbol tp = node.env.locateByName(node.typeName);

      if (tp == null) {
         Error.SemId(node.position, "Identifier not declared", node.typeName);
      } else if (! (tp instanceof TypeSy)) {
         Error.SemId(node.position, "Type identifier expected", node.typeName); 
      } else {
         sy = new FormalSy(node.ident, node.position, level);
      };

      return sy;   
   }

   private static Symbol recordDecl(RECORDDECL node) {
      // TODO Auto-generated method stub
      node.fields.idsIn = new SyTab();
      node.fields.env = new Env(Standard.SyTab());

      fields(node.fields);

      System.out.println("Field Decls's declsOut=" + node.fields.idsOut.toString());

      Symbol sy = new RecordType(node.ident, node.position, level);

      return sy;
   }

   private static void fields(DECLS node) {
      if (node instanceof DECLNULL) {
         node.idsOut = node.idsIn;
      } else {
         node.left.env = node.right.env = node.env;
      
         // left node handling
         node.left.idsIn = node.idsIn;       // inherit from above
         Symbol sy = field(node.left);       // declare
         
         // right node (or right subtree) handling
         node.right.idsIn = (sy!=null) ? node.idsIn.insert(sy) : node.idsIn;  // inherit down
         node.right.env = node.env;                                           // inherit standard env down to the right
         fields(node.right);
         node.idsOut = node.right.idsOut;    // synthesize
      }
   }

   private static Symbol field (DECLARATION node){

      if (node.idsIn.locateByName(node.ident) != null) {
         Error.SemId(node.position, "Multiple declaration", node.ident); 
      }

      Symbol sy =  null;
      node.env = node.env.cons(node.idsIn);
      
      if (node instanceof FIELDDECL)
         sy = fieldDecl((FIELDDECL) node);
      
      return sy;

   }

   private static Symbol fieldDecl(FIELDDECL node) {
      Symbol sy = null;
      Symbol tp = node.env.locateByName(node.typeName);

      if (tp == null) {
         Error.SemId(node.position, "Identifier not declared", node.typeName);
      } else if (! (tp instanceof TypeSy)) {
         Error.SemId(node.position, "Type identifier expected", node.typeName); 
      } else {
         sy = new FieldSy(node.ident, node.position, level);
      };

      return sy;
   }

   private static Symbol arrayDecl(ARRAYDECL node) {
      // TODO Auto-generated method stub
      return null;
   }

   private static Symbol constDecl(CONSTDECL node) {
      // TODO Auto-generated method stub
      return null;
   }

   private static Symbol varDecl(VARDECL node) {
      Symbol sy = null;

      Symbol tp = node.env.locateByName(node.typeName);
      if (tp == null) {
         Error.SemId(node.position, "Identifier not declared", node.typeName);
      } else if (! (tp instanceof TypeSy)) {
         Error.SemId(node.position, "Type identifier expected", node.typeName); 
      } else {
         sy = new VariableSy (node.ident, (TypeSy)tp, node.position, level);
      };

      return sy;
   }


























   /********************************************************/
   /*                STATEMENTS & EXPRESSIONS               */
   /********************************************************/
   public static void stats(STATS stats){

   }


   /******************************************************************************/
   /* ︎isArithmeticType(T) returns true if T is a type you can                    */
   /* perform arithmetic on.                                                     */
   /******************************************************************************/
   public static boolean isArithmeticType (TypeSy T) {
     return isIntType(T) || isRealType(T);
   }

   public static boolean isIntType (TypeSy T){
      return ( T.GetName().equals( Standard.IntType.GetName() ) );
   }

   public static boolean isRealType (TypeSy T){
      return ( T.GetName().equals( Standard.RealType.GetName() ) );
   }

   public static boolean isCharType (TypeSy T){
      return ( T.GetName().equals( Standard.CharType.GetName() ) );
   }

   public static boolean isBoolType (TypeSy T){
      return ( T.GetName().equals( Standard.BoolType.GetName() ) );
   }

   public static boolean areSameType (TypeSy L, TypeSy R){
      return ( L.GetName().equals( R.GetName() ) );
   }

   /******************************************************************************/
   /* resultType(op,L,R) returns the resulting type when we apply the            */
   /* operator op (binary) to the types L and R.                                          */
   /******************************************************************************/
   public static TypeSy resultType (int op, TypeSy L, TypeSy R) {
      TypeSy result = Standard.NoType;

      /* BEGIN TASK_1 */
      if ( ( L.GetName().equals( R.GetName() ) ) ){

         switch (op) {
            case Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH:
               if ( isArithmeticType(L) ) 
                  result = new TypeSy(L.GetName(), L.GetPos(), level);
               else Error.Sem(L.GetPos(), "Numeric type expected");
               break;

            case Token.PERCENT:
               if ( isIntType(L) ){
                  result = new TypeSy(L.GetName(), L.GetPos(), level);
               } else
                  Error.Sem(L.GetPos(), "Integer type expected");
               break;

            case Token.LT, Token.LE, Token.GT, Token.GE, Token.EQ, Token.NE:
               if ( (isArithmeticType(L) || isCharType(L) ) )
                  result = new EnumType("BOOLEAN", L.GetPos(), level);
               else Error.Sem(L.GetPos(), "Scalar or reference type expected");

               break;

            case Token.AND, Token.OR:
               if ( isBoolType(L) )
                  result = new EnumType("BOOLEAN", L.GetPos(), level);
               else
                  Error.Sem(L.GetPos(), "Boolean type expected");
               break;

            default:
               Error.Sem(L.GetPos(), "Unknown Operator");
               break;
         }
      } else
         Error.Sem(L.GetPos(), "Type missmatch");

      /* END TASK_1 */
      return result;
   }

   /******************************************************************************/
   /* resultType(op,R) returns the resulting type when we apply the            */
   /* operator op (unary) to the type R.                                          */
   /******************************************************************************/
   public static TypeSy resultType (int op, TypeSy R) {
      TypeSy result = Standard.NoType;

      /* BEGIN TASK_1 */
      switch (op) {

         case Token.NOT:
            if ( isBoolType(R) )
               result = new EnumType(Standard.BoolType.GetName(), R.GetPos(), level);
            else 
               Error.Sem(R.GetPos(), "Boolean type expected");
            break;

         case Token.MINUS:
            if ( isArithmeticType(R) ){
               result = new TypeSy(R.GetName(), R.GetPos(), level);
            } else
               Error.Sem(R.GetPos(), "Numeric type expected");
            break;

         case Token.TRUNC:
            if (isRealType(R))
               result = new TypeSy(R.GetName(), R.GetPos(), level);
            else 
               Error.Sem(R.GetPos(), "Real type expected");
            break;

         case Token.FLOAT:
            if (isIntType(R))
               result = new TypeSy(R.GetName(), R.GetPos(), level);
            else 
               Error.Sem(R.GetPos(), "Integer type expected");
            break;

         default:
            Error.Sem(R.GetPos(), "Unknown Operator");
            break;
      }

      /* END TASK_1 */
      return result;
   }

   /******************************************************************************/
   /* ︎areAssignmentCompatible(L,R) returns true if a value of type R             */
   /* can be assigned to a variable of type L.                                   */
   /******************************************************************************/
   public static boolean areAssignmentCompatible(TypeSy L, TypeSy R){
      boolean result = true;
      /* BEGIN TASK_2 */
      if ( !( isArithmeticType(L) || isCharType(L) || isBoolType(L)) || 
            !( isArithmeticType(R) || isCharType(R) || isBoolType(R))){
         Error.Sem(L.GetPos(), "Scalar type expected");
         return false;
      } 
      if ( ! areSameType(L, R) ){
         Error.Sem(L.GetPos(), "Type missmatch in assignment statement");
         return false;
      }
      /* END TASK_2 */
      return result;
   }

   public static void main (String args[]) throws IOException{
      if (args[0] == null) {
          throw new IOException("Missing input file");
      };

      String traceFile = null;
      if (args.length >= 2) {
          traceFile = args[1];
      };

      lexer.Lex scanner = new lexer.Lex(args[0]);
      parser.Parse parser = new parser.Parse(scanner,null);
      ast.PROGRAM ast = parser.program();
      sem.Semantics sem = new sem.Semantics(traceFile);
      sem.SemanticAnalysis(ast);

   }

}  
