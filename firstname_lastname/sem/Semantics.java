package sem;
import java.lang.*;
import java.lang.reflect.Type;
import ast.*;
import aux.Error;

import lexer.Token;
import sym.ArrayType;
import sym.ConstSy;
import sym.EnumType;
import sym.Env;
import sym.ProcedureSy;
import sym.RecordType;
import sym.Standard;
import sym.SyTab;
import sym.Symbol;
import sym.TypeSy;
import sym.VariableSy;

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
      E.decls.env = env;
      decls(E.decls);

      Env env1 = env.cons(E.decls.idsOut);
      E.stats.env = env1;

      stats(E.stats);
      EXIT(E);
   }

   /********************************************************/
   /*                        DECLARATIONS                   */
   /********************************************************/

   public static void decls(DECLS n) {
       if (n instanceof DECLNULL) {
          n.idsOut = n.idsIn;
       } else {
         n.left.env = n.right.env = n.env;

         n.left.idsIn = n.idsIn;
         Symbol sy = decl(n.left);

         n.right.idsIn = (sy!=null) ? n.idsIn.insert(sy) : n.idsIn;
         n.right.env = n.env;
         decls(n.right);
         n.idsOut = n.right.idsOut;
       }
    }

   public static Symbol decl (DECLARATION declaration){
      return new Symbol("null", level, level);
   }

   private static void procedureDecl(DECLS node) {
      // TODO Auto-generated method stub
   }

   private static void recordDecl(DECLS node) {
      // TODO Auto-generated method stub
   }

   private static void arrayDecl(DECLS node) {
      // TODO Auto-generated method stub
   }

   private static void constDecl(DECLS node) {
      // TODO Auto-generated method stub
   }

   private static void varDecl(DECLS node) {
      // TODO Auto-generated method stub
   }


   /********************************************************/
   /*                STATEMENTS & EXPRESSIONS               */
   /********************************************************/

   public static void stats(STATS n) {
      stats(n, false);
   }

   private static void stats(STATS n, boolean inLoop) {
      if (n instanceof STATNULL) return;
      n.left.env = n.env;
      n.right.env = n.env;
      stat(n.left, inLoop);
      stats(n.right, inLoop);
   }

   private static void stat(STATEMENT s, boolean inLoop) {
      if (s instanceof ASSIGN) {
         ASSIGN a = (ASSIGN) s;
         // Check if LHS is a constant (can't assign to constant)
         if (a.left instanceof VARREF) {
            VARREF v = (VARREF) a.left;
            Symbol sy = s.env.locateByName(v.ident);
            if (sy instanceof ConstSy) {
               Error.Sem(s.position, "Can't assign to a constant or expression.");
               return;
            }
         }
         TypeSy L = desig(a.left, s.env);
         TypeSy R = expr(a.right, s.env);
         if (!L.GetName().equals(Standard.NoType.GetName()) &&
             !R.GetName().equals(Standard.NoType.GetName())) {
            areAssignmentCompatible(L, R);
         }

      } else if (s instanceof IF2) {
         IF2 i = (IF2) s;
         TypeSy condType = expr(i.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected");
         }
         i.then_.env = s.env;
         i.else_.env = s.env;
         stats(i.then_, inLoop);
         stats(i.else_, inLoop);

      } else if (s instanceof IF1) {
         IF1 i = (IF1) s;
         TypeSy condType = expr(i.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected");
         }
         i.then_.env = s.env;
         stats(i.then_, inLoop);

      } else if (s instanceof WHILE) {
         WHILE w = (WHILE) s;
         TypeSy condType = expr(w.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected");
         }
         w.stats.env = s.env;
         stats(w.stats, inLoop);

      } else if (s instanceof REPEAT) {
         REPEAT r = (REPEAT) s;
         r.stats.env = s.env;
         stats(r.stats, inLoop);
         TypeSy condType = expr(r.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected");
         }

      } else if (s instanceof WRITE) {
         WRITE w = (WRITE) s;
         TypeSy t = expr(w.expr, s.env);
         if (!t.GetName().equals(Standard.NoType.GetName()) &&
             !isIntType(t) && !isRealType(t) && !isCharType(t) && !isStringType(t)) {
            Error.Sem(s.position, "INTEGER, REAL, CHAR, STRING type expected");
         }

      } else if (s instanceof WRITELN) {
         // no type check needed

      } else if (s instanceof READ) {
         READ r = (READ) s;
         // Check L-value (not a constant)
         if (r.des instanceof VARREF) {
            VARREF v = (VARREF) r.des;
            Symbol sy = s.env.locateByName(v.ident);
            if (sy instanceof ConstSy) {
               Error.Sem(s.position, "Can't read to a constant.");
               return;
            }
         }
         TypeSy t = desig(r.des, s.env);
         if (!t.GetName().equals(Standard.NoType.GetName()) &&
             !isIntType(t) && !isRealType(t) && !isCharType(t)) {
            Error.Sem(s.position, "INTEGER, REAL, CHAR type expected");
         }

      } else if (s instanceof PROCCALL) {
         PROCCALL pc = (PROCCALL) s;
         // For now: look up procedure identifier and verify it's a ProcedureSy
         // Actuals checking deferred until Person 1's PROCDECL is complete
         if (pc.des instanceof VARREF) {
            VARREF v = (VARREF) pc.des;
            Symbol sy = s.env.locateByName(v.ident);
            if (sy == null) {
               Error.Sem(s.position, "Identifier not declared");
            } else if (!(sy instanceof ProcedureSy)) {
               Error.Sem(s.position, "Procedure identifier expected");
            }
         }

      } else if (s instanceof LOOP) {
         LOOP lo = (LOOP) s;
         lo.stats.env = s.env;
         stats(lo.stats, true);

      } else if (s instanceof ast.EXIT) {
         if (!inLoop) {
            Error.Sem(s.position, "EXIT only within LOOP ");
         }
      }
   }

   /******************************************************************************/
   /* expr(e, env) returns the synthesized type of expression e.                 */
   /* Returns Standard.NoType on error to suppress cascading errors.             */
   /******************************************************************************/
   public static TypeSy expr(EXPRESSION e, Env env) {
      if (e instanceof INTLIT) {
         return Standard.IntType;

      } else if (e instanceof REALLIT) {
         return Standard.RealType;

      } else if (e instanceof CHARLIT) {
         return Standard.CharType;

      } else if (e instanceof STRINGLIT) {
         return Standard.StringType;

      } else if (e instanceof BINARY) {
         BINARY b = (BINARY) e;
         TypeSy L = expr(b.left, env);
         TypeSy R = expr(b.right, env);
         if (L.GetName().equals(Standard.NoType.GetName()) ||
             R.GetName().equals(Standard.NoType.GetName())) {
            return Standard.NoType;
         }
         return resultType(b.op, L, R);

      } else if (e instanceof UNARY) {
         UNARY u = (UNARY) e;
         TypeSy R = expr(u.left, env);
         if (R.GetName().equals(Standard.NoType.GetName())) {
            return Standard.NoType;
         }
         return resultType(u.op, R);

      } else if (e instanceof DESIGNATOR) {
         return desig((DESIGNATOR) e, env);

      } else {
         Error.Sem(e.position, "Expression expected");
         return Standard.NoType;
      }
   }

   /******************************************************************************/
   /* desig(d, env) evaluates a designator chain, returning its type.            */
   /* Chain: VARREF -> (INDEX | FIELDREF)* -> DESNULL                            */
   /******************************************************************************/
   private static TypeSy desig(DESIGNATOR d, Env env) {
      if (d instanceof VARREF) {
         VARREF v = (VARREF) d;
         Symbol sy = env.locateByName(v.ident);
         if (sy == null) {
            Error.SemId(v.position, "Identifier not declared", v.ident);
            return Standard.NoType;
         }
         if (sy instanceof VariableSy) {
            return walkDesigChain(v.next, ((VariableSy) sy).GetType(), env);
         }
         Error.SemId(v.position, "Variable expected", v.ident);
         return Standard.NoType;
      }
      return Standard.NoType;
   }

   /******************************************************************************/
   /* walkDesigChain threads through INDEX/FIELDREF nodes given a starting type. */
   /******************************************************************************/
   private static TypeSy walkDesigChain(DESIGNATOR d, TypeSy currentType, Env env) {
      if (d instanceof DESNULL) {
         return currentType;

      } else if (d instanceof INDEX) {
         INDEX idx = (INDEX) d;
         if (!(currentType instanceof ArrayType)) {
            Error.Sem(idx.position, "Array variable expected");
            return Standard.NoType;
         }
         TypeSy idxType = expr(idx.index, env);
         if (!idxType.GetName().equals(Standard.NoType.GetName()) && !isIntType(idxType)) {
            Error.Sem(idx.position, "Integer type expected");
         }
         return walkDesigChain(idx.next, ((ArrayType) currentType).GetArrayElementType(), env);

      } else if (d instanceof FIELDREF) {
         FIELDREF fr = (FIELDREF) d;
         if (!(currentType instanceof RecordType)) {
            Error.Sem(fr.position, "Record variable expected");
            return Standard.NoType;
         }
         Symbol field = ((RecordType) currentType).GetFields().locateByName(fr.ident);
         if (field == null) {
            Error.SemId(fr.position, "Field identifier not declared", fr.ident);
            return Standard.NoType;
         }
         return walkDesigChain(fr.next, ((VariableSy) field).GetType(), env);

      }
      return Standard.NoType;
   }

   /******************************************************************************/
   /* isArithmeticType(T) returns true if T is a type you can                    */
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

   public static boolean isStringType (TypeSy T){
      return ( T.GetName().equals( Standard.StringType.GetName() ) );
   }

   public static boolean areSameType (TypeSy L, TypeSy R){
      return ( L.GetName().equals( R.GetName() ) );
   }

   /******************************************************************************/
   /* resultType(op,L,R) returns the resulting type when we apply the            */
   /* operator op (binary) to the types L and R.                                 */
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
   /* resultType(op,R) returns the resulting type when we apply the              */
   /* operator op (unary) to the type R.                                         */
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
               result = new TypeSy(Standard.IntType.GetName(), R.GetPos(), level);
            else
               Error.Sem(R.GetPos(), "Real type expected");
            break;

         case Token.FLOAT:
            if (isIntType(R))
               result = new TypeSy(Standard.RealType.GetName(), R.GetPos(), level);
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
   /* areAssignmentCompatible(L,R) returns true if a value of type R             */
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
         Error.Sem(L.GetPos(), "Type missmatch in assignment statement.");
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
