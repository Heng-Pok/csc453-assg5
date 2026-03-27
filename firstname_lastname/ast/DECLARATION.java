package ast;

import sym.SyTab;

public class DECLARATION extends AST {
   public String ident;          // Input Attribute

   public SyTab idsIn;

   public String typeName;

   public GraphvizData graphvizData() {
      return new GraphvizData(
             new String[][] {
                {"position",position+""},
                {"ident",ident}
             },
             new AST[] {},
             Graphviz.declShape,
             Graphviz.declColor);
   }

    public DECLARATION(String ident, int position) {
	super(position);
        this.ident = ident;
    }
}

