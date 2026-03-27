package aux;

import java.util.ArrayList;
import java.util.Collections;

public class Error {

   private static ArrayList<String> errors = new ArrayList<>();

   static {
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
         Collections.sort(errors);
         for (String msg : errors) {
            System.out.println(msg);
         }
      }));
   }

   public static void Internal(String Proc, String Msg) {
      System.err.println("INTERNAL ERROR in " + Proc + ": " + Msg);
      System.exit(1);
   }

   public static int SemanticCount() {
      return errors.size();
   }

   public static void Sem(int Pos, String Msg) {
      errors.add("<SEMANTIC_ERROR pos=\"" + Pos + "\" message=\"" + Msg + "\"/>");
   }

   public static void SemId(int Pos, String Msg, String Id) {
      errors.add("<SEMANTIC_ERROR pos=\"" + Pos + "\" message=\"" + Msg + "\" argument=\"" + Id + "\"/>");
   }

}
