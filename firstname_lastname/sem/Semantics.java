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
      E.decls.env = env;
      decls(E.decls);
      //System.out.println("Collected symbols: " + E.decls.idsOut.toString());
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
      Env env = node.env;  // use outer env so procedure body sees outer scope
      node.formals.env = node.decls.env = env;
      formals(node.formals);
      node.decls.idsIn = node.formals.idsOut;
      decls(node.decls);

      Env env1 = env.cons(node.decls.idsOut);
      node.stats.env = env1;

      stats(node.stats);

      ProcedureSy proc = new ProcedureSy(node.ident, node.position, level);
      proc.SetProcFormals(node.formals.idsOut);
      return proc;
   }

   private static void formals(DECLS node) {
      formalsHelper(node, 0);
   }

   private static void formalsHelper(DECLS node, int count) {
      if (node instanceof DECLNULL) {
         node.idsOut = node.idsIn;
      } else {
         node.left.env = node.right.env = node.env;

         node.left.idsIn = node.idsIn;
         Symbol sy = formal(node.left);
         if (sy instanceof FormalSy) ((FormalSy) sy).SetFormalNumber(count);

         node.right.idsIn = (sy != null) ? node.idsIn.insert(sy) : node.idsIn;
         node.right.env = node.env;
         formalsHelper(node.right, count + 1);
         node.idsOut = node.right.idsOut;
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
         //System.out.println("inside formal decl....");
         Error.SemId(node.position, "Identifier not declared", node.typeName);
      } else if (! (tp instanceof TypeSy)) {
         Error.SemId(node.position, "Type identifier expected", node.typeName); 
      } else {
         FormalSy fsy = new FormalSy(node.ident, node.position, level);
         fsy.SetType((TypeSy) tp);
         fsy.SetFormalMode(node.mode);
         sy = fsy;
      };

      return sy;
   }

   private static Symbol recordDecl(RECORDDECL node) {
      // TODO Auto-generated method stub
      node.fields.idsIn = new SyTab();
      node.fields.env = node.env;

      fields(node.fields);

      Symbol sy = new RecordType(node.ident, node.position, level);
      ((RecordType)sy).Fields = node.fields.idsOut;
      ((RecordType)sy).SetFieldSize(((RecordType)sy).Fields.count());
      //System.out.println(sy);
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
         //System.out.println("inside field decl...");
         Error.SemId(node.position, "Identifier not declared", node.typeName);
      } else if (! (tp instanceof TypeSy)) {
         Error.SemId(node.position, "Type identifier expected", node.typeName); 
      } else {
         FieldSy fsy = new FieldSy(node.ident, node.position, level);
         fsy.SetType((TypeSy) tp);
         sy = fsy;
      };

      return sy;
   }

   private static Symbol arrayDecl(ARRAYDECL node) {
      Symbol elementType = node.env.locateByName(node.typeName);
      Symbol exprType = expr(node.count, node.env);
      Symbol sy = null;

      if ( elementType == null ) {
         Error.SemId(node.position, "Identifier not declared", node.typeName);
      } else if (! (elementType instanceof TypeSy) ){
         Error.SemId(node.position, "Type identifier expected", node.typeName);
      } else if ( ! isIntType((TypeSy) exprType) ){
         Error.Sem(node.position, "Integer expression expected");
      } else if ( !isConst(node.count, node.env) ){
         Error.Sem(node.position, "Constant expression expected");
      } else {
         sy = new ArrayType(node.ident, node.position, level);
         ((ArrayType)sy).SetArrayElementType((TypeSy) elementType);
         INTLIT countIntlit = (INTLIT) node.count; 
         ((ArrayType)sy).SetArrayCount(Integer.parseInt(countIntlit.literal));
      }
      //System.out.println(sy);
      return sy;
   }

   private static Symbol constDecl(CONSTDECL node) {
      TypeSy exprType = expr(node.expr, node.env);
      Symbol tp = node.env.locateByName(node.typeName);
      ConstSy sy = null;

      if (tp == null) {
         Error.SemId(node.position, "Identifier not declared", node.typeName);
         return sy;
      }

      if (! (tp instanceof TypeSy)) {
         Error.SemId(node.position, "Type identifier expected", node.typeName);
         return sy;
      }

      if (
            (node.typeName.equals("INTEGER")) ||
            (node.typeName.equals("REAL"))    ||
            (node.typeName.equals("CHAR"))    ||
            (node.typeName.equals("BOOLEAN"))
         ) {
         sy = new ConstSy(node.ident, node.position, level);
         sy.Type = (TypeSy) tp;
      } else {
         Error.Sem(node.position, "Scalar type expected");
         return sy;
      }

      if (exprType != null && !exprType.GetName().equals("$NOTYPE")) {
         TypeSy type = (TypeSy) tp;

         if (!areSameType(type, exprType)) {
            Error.Sem(node.position, "Wrong expression type");
            return sy;
         }

         if (!isBoolType(exprType) && !isConst(node.expr, node.env)) {
            Error.Sem(node.position, "Constant expression expected");
         } else if (isConst(node.expr, node.env)) {
            // Evaluate constant expression to detect runtime errors (div-by-zero, illegal op)
            Value v = evalConst(node.expr, node.env);
            if (v instanceof ErrorValue)
               Error.Sem(node.position, ((ErrorValue) v).msg);
            else if (v != null)
               sy.SetConstantValue(v);
         }
      }

      return sy;
   }

   private static Value evalConst(EXPRESSION e, Env env) {
      if (e instanceof INTLIT)
         return new IntValue(Integer.parseInt(((INTLIT) e).literal));
      if (e instanceof REALLIT)
         return new RealValue(Float.parseFloat(((REALLIT) e).literal));
      if (e instanceof CHARLIT) {
         String s = ((CHARLIT) e).literal;
         return new CharValue(s.charAt(0));
      }
      if (e instanceof BINARY) {
         BINARY b = (BINARY) e;
         Value L = evalConst(b.left, env);
         Value R = evalConst(b.right, env);
         if (L == null || R == null) return null;
         if (L instanceof IntValue && R instanceof IntValue)
            return IntValue.binaryEval(b.op, (IntValue) L, (IntValue) R, b.position);
         if (L instanceof RealValue && R instanceof RealValue)
            return RealValue.binaryEval(b.op, (RealValue) L, (RealValue) R, b.position);
         if (L instanceof CharValue && R instanceof CharValue)
            return CharValue.binaryEval(b.op, (CharValue) L, (CharValue) R, b.position);
         if (L instanceof BoolValue && R instanceof BoolValue)
            return BoolValue.binaryEval(b.op, (BoolValue) L, (BoolValue) R, b.position);
         return null;
      }
      if (e instanceof UNARY) {
         UNARY u = (UNARY) e;
         Value R = evalConst(u.left, env);
         if (R == null) return null;
         if (R instanceof IntValue) return IntValue.unaryEval(u.op, (IntValue) R, u.position);
         if (R instanceof RealValue) return RealValue.unaryEval(u.op, (RealValue) R, u.position);
         if (R instanceof BoolValue) return BoolValue.unaryEval(u.op, (BoolValue) R, u.position);
         return null;
      }
      if (e instanceof DESIGNATOR) {
         VARREF v = (VARREF) e;
         Symbol sy = env.locateByName(v.ident);
         if (sy instanceof EnumSy)
            return new BoolValue(((EnumSy) sy).GetEnumValue() != 0);
         if (sy instanceof ConstSy) return ((ConstSy) sy).GetConstantValue();
      }
      return null;
   }

   private static Symbol varDecl(VARDECL node) {
      Symbol sy = null;

      Symbol tp = node.env.locateByName(node.typeName);
      if (tp == null) {
         //System.out.println("inside var decl...");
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
            areAssignmentCompatible(L, R, s.position);
         }

      } else if (s instanceof IF2) {
         IF2 i = (IF2) s;
         TypeSy condType = expr(i.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected ");
         }
         i.then_.env = s.env;
         i.else_.env = s.env;
         stats(i.then_, inLoop);
         stats(i.else_, inLoop);

      } else if (s instanceof IF1) {
         IF1 i = (IF1) s;
         TypeSy condType = expr(i.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected ");
         }
         i.then_.env = s.env;
         stats(i.then_, inLoop);

      } else if (s instanceof WHILE) {
         WHILE w = (WHILE) s;
         TypeSy condType = expr(w.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected ");
         }
         w.stats.env = s.env;
         stats(w.stats, inLoop);

      } else if (s instanceof REPEAT) {
         REPEAT r = (REPEAT) s;
         r.stats.env = s.env;
         stats(r.stats, inLoop);
         TypeSy condType = expr(r.expr, s.env);
         if (!condType.GetName().equals(Standard.NoType.GetName()) && !isBoolType(condType)) {
            Error.Sem(s.position, "Boolean type expected ");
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
         if (pc.des instanceof VARREF) {
            VARREF v = (VARREF) pc.des;
            Symbol sy = s.env.locateByName(v.ident);
            if (sy == null) {
               Error.SemId(s.position, "Identifier not declared", v.ident);
            } else if (!(sy instanceof ProcedureSy)) {
               Error.Sem(s.position, "Procedure identifier expected");
            } else {
               ProcedureSy proc = (ProcedureSy) sy;
               // Count actuals
               int actualCount = 0;
               ACTUAL cur = pc.actuals;
               while (!(cur instanceof ACTUALNULL)) { actualCount++; cur = cur.nextActual; }
               int formalCount = proc.GetProcFormals().count();

               if (actualCount < formalCount) {
                  Error.Sem(s.position, "Too few actual parameters.");
               } else if (actualCount > formalCount) {
                  Error.Sem(s.position, "Too many actual parameters.");
               } else {
                  cur = pc.actuals;
                  for (int i = 0; i < actualCount; i++) {
                     FormalSy fm = ProcedureSy.GetFormalParam(proc.GetProcFormals(), i);
                     if (fm != null) {
                        TypeSy actualType = expr(cur.expr, s.env);
                        TypeSy formalType = fm.GetType();
                        if (formalType != null && actualType != null &&
                            !actualType.GetName().equals(Standard.NoType.GetName())) {
                           if (!areSameType(formalType, actualType))
                              Error.Sem(s.position, "Actual/formal parameter type missmatch.");
                        }
                        if ("VAR".equals(fm.GetFormalMode()) && !(cur.expr instanceof VARREF))
                           Error.Sem(s.position, "VAR formal parameter requires variable actual.");
                     }
                     cur = cur.nextActual;
                  }
               }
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
         return resultType(b.op, L, R, b.position);

      } else if (e instanceof UNARY) {
         UNARY u = (UNARY) e;
         TypeSy R = expr(u.left, env);
         if (R.GetName().equals(Standard.NoType.GetName())) {
            return Standard.NoType;
         }
         return resultType(u.op, R, u.position);

      } else if (e instanceof DESIGNATOR) {
         return desig((DESIGNATOR) e, env);

      } else {
         Error.Sem(e.position, "Expression expected");
         return Standard.NoType;
      }
   }

   public static boolean isConst (EXPRESSION e, Env env) {
      if (e instanceof INTLIT) {
         return true;

      } else if (e instanceof REALLIT) {
         return true;

      } else if (e instanceof CHARLIT) {
         return true;

      } else if (e instanceof STRINGLIT) {
         return true;

      } else if (e instanceof BINARY) {
         BINARY b = (BINARY) e;
         boolean L = isConst(b.left, env);
         boolean R = isConst(b.right, env);

         return L && R;

      } else if (e instanceof UNARY) {
         UNARY u = (UNARY) e;
         boolean R = isConst(u.left, env);
         return R;

      } else if (e instanceof DESIGNATOR){
         VARREF v = (VARREF) e;
         Symbol sy = env.locateByName(v.ident);
         if (sy instanceof ConstSy){
            return true;
         }
      }
      return false;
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
            //System.out.println("inside designator...");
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
   public static TypeSy resultType (int op, TypeSy L, TypeSy R, int pos) {
      TypeSy result = Standard.NoType;

      switch (op) {
         case Token.PLUS, Token.MINUS, Token.STAR, Token.SLASH: {
            boolean Lnum = isArithmeticType(L), Rnum = isArithmeticType(R);
            if (!Lnum) Error.Sem(pos, "Numeric type expected");
            if (!Rnum) Error.Sem(pos, "Numeric type expected");
            if (Lnum && Rnum) {
               if (areSameType(L, R)) result = new TypeSy(L.GetName(), pos, level);
               else Error.Sem(pos, "Type missmatch");
            }
            break;
         }
         case Token.PERCENT: {
            if (!isIntType(L)) Error.Sem(pos, "Integer type expected");
            if (!isIntType(R)) Error.Sem(pos, "Integer type expected");
            if (isIntType(L) && isIntType(R)) result = new TypeSy(L.GetName(), pos, level);
            break;
         }
         case Token.LT, Token.LE, Token.GT, Token.GE, Token.EQ, Token.NE: {
            boolean Ls = isArithmeticType(L) || isCharType(L);
            boolean Rs = isArithmeticType(R) || isCharType(R);
            if (!Ls) Error.Sem(pos, "Scalar or reference type expected");
            if (!Rs) Error.Sem(pos, "Scalar or reference type expected");
            if (Ls && Rs) {
               if (areSameType(L, R)) result = new EnumType("BOOLEAN", pos, level);
               else Error.Sem(pos, "Type missmatch");
            }
            break;
         }
         case Token.AND, Token.OR: {
            if (!isBoolType(L)) Error.Sem(pos, "Boolean type expected");
            if (!isBoolType(R)) Error.Sem(pos, "Boolean type expected");
            if (isBoolType(L) && isBoolType(R)) result = new EnumType("BOOLEAN", pos, level);
            break;
         }
         default:
            Error.Sem(pos, "Unknown Operator");
            break;
      }

      return result;
   }

   /******************************************************************************/
   /* resultType(op,R) returns the resulting type when we apply the              */
   /* operator op (unary) to the type R.                                         */
   /******************************************************************************/
   public static TypeSy resultType (int op, TypeSy R, int pos) {
      TypeSy result = Standard.NoType;

      /* BEGIN TASK_1 */
      switch (op) {

         case Token.NOT:
            if ( isBoolType(R) )
               result = new EnumType(Standard.BoolType.GetName(), pos, level);
            else
               Error.Sem(pos, "Boolean type expected");
            break;

         case Token.MINUS:
            if ( isArithmeticType(R) ){
               result = new TypeSy(R.GetName(), pos, level);
            } else
               Error.Sem(pos, "Numeric type expected");
            break;

         case Token.TRUNC:
            if (isRealType(R))
               result = new TypeSy(Standard.IntType.GetName(), pos, level);
            else
               Error.Sem(pos, "Real type expected");
            break;

         case Token.FLOAT:
            if (isIntType(R))
               result = new TypeSy(Standard.RealType.GetName(), pos, level);
            else
               Error.Sem(pos, "Integer type expected");
            break;

         default:
            Error.Sem(pos, "Unknown Operator");
            break;
      }

      /* END TASK_1 */
      return result;
   }

   /******************************************************************************/
   /* areAssignmentCompatible(L,R) returns true if a value of type R             */
   /* can be assigned to a variable of type L.                                   */
   /******************************************************************************/
   public static boolean areAssignmentCompatible(TypeSy L, TypeSy R, int pos){
      boolean result = true;
      /* BEGIN TASK_2 */
      if ( !( isArithmeticType(L) || isCharType(L) || isBoolType(L)) ||
            !( isArithmeticType(R) || isCharType(R) || isBoolType(R))){
         Error.Sem(pos, "Scalar type expected");
         return false;
      }
      if ( ! areSameType(L, R) ){
         Error.Sem(pos, "Type missmatch in assignment statement.");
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

      if (ast == null)
         return;

      sem.SemanticAnalysis(ast);

   }

}
