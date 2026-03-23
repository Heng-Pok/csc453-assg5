package lexer;

class LexTable {
   public static int[][] NEXTSTATE = new int[100][];
   public static boolean[] ACCEPT = new boolean[100];
   public static int[] TOKEN = new int[100];
   public static boolean[][] ADVANCE = new boolean[100][];

   static int position;
   static StringBuilder value = new StringBuilder();

   static {
      int N = 30;

      // ============================================================
      // ACCEPT and TOKEN tables (36 accepting states)
      // ============================================================
      ACCEPT[1]  = true; TOKEN[1]  = Token.PLUS;
      ACCEPT[3]  = true; TOKEN[3]  = Token.STAR;
      ACCEPT[4]  = true; TOKEN[4]  = Token.SLASH;
      ACCEPT[5]  = true; TOKEN[5]  = Token.PERCENT;
      ACCEPT[7]  = true; TOKEN[7]  = Token.BANG;
      ACCEPT[8]  = true; TOKEN[8]  = Token.COMMA;
      ACCEPT[9]  = true; TOKEN[9]  = Token.LBRACK;
      ACCEPT[10] = true; TOKEN[10] = Token.RBRACK;
      ACCEPT[12] = true; TOKEN[12] = Token.RPAREN;
      ACCEPT[14] = true; TOKEN[14] = Token.SEMICOLON;
      ACCEPT[15] = true; TOKEN[15] = Token.CARET;
      ACCEPT[16] = true; TOKEN[16] = Token.ATCHAR;
      ACCEPT[17] = true; TOKEN[17] = Token.BACKQUOTE;
      ACCEPT[18] = true; TOKEN[18] = Token.EQ;
      ACCEPT[21] = true; TOKEN[21] = Token.NE;
      ACCEPT[26] = true; TOKEN[26] = Token.EOF;
      ACCEPT[27] = true; TOKEN[27] = Token.ERROR_ILLEGAL_CHARACTER;
      ACCEPT[29] = true; TOKEN[29] = Token.MINUS;
      ACCEPT[30] = true; TOKEN[30] = Token.COLONEQ;
      ACCEPT[31] = true; TOKEN[31] = Token.COLON;
      ACCEPT[33] = true; TOKEN[33] = Token.LPAREN;
      ACCEPT[35] = true; TOKEN[35] = Token.ERROR_UNTERMINATED_COMMENT;
      ACCEPT[37] = true; TOKEN[37] = Token.PERIOD;
      ACCEPT[39] = true; TOKEN[39] = Token.REALLIT;
      ACCEPT[42] = true; TOKEN[42] = Token.ERROR_REALLIT;
      ACCEPT[43] = true; TOKEN[43] = Token.INTLIT;
      ACCEPT[44] = true; TOKEN[44] = Token.GE;
      ACCEPT[45] = true; TOKEN[45] = Token.GT;
      ACCEPT[46] = true; TOKEN[46] = Token.LE;
      ACCEPT[47] = true; TOKEN[47] = Token.LT;
      ACCEPT[48] = true; TOKEN[48] = Token.IDENT;
      ACCEPT[50] = true; TOKEN[50] = Token.STRINGLIT;
      ACCEPT[51] = true; TOKEN[51] = Token.ERROR_UNTERMINATED_STRING;
      ACCEPT[53] = true; TOKEN[53] = Token.CHARLIT;
      ACCEPT[54] = true; TOKEN[54] = Token.ERROR_EMPTY_CHAR;
      ACCEPT[55] = true; TOKEN[55] = Token.ERROR_UNTERMINATED_CHAR;

      // ============================================================
      // NEXTSTATE and ADVANCE tables (20 non-accepting states)
      // ============================================================

      // --- State 0: START ---
      NEXTSTATE[0] = new int[N];
      ADVANCE[0]   = new boolean[N];
      NEXTSTATE[0][Char.WHITESPACE]  = 0;   ADVANCE[0][Char.WHITESPACE]  = true;
      NEXTSTATE[0][Char.PLUS]        = 1;   ADVANCE[0][Char.PLUS]        = true;
      NEXTSTATE[0][Char.DASH]        = 2;   ADVANCE[0][Char.DASH]        = true;
      NEXTSTATE[0][Char.STAR]        = 3;   ADVANCE[0][Char.STAR]        = true;
      NEXTSTATE[0][Char.SLASH]       = 4;   ADVANCE[0][Char.SLASH]       = true;
      NEXTSTATE[0][Char.PERCENT]     = 5;   ADVANCE[0][Char.PERCENT]     = true;
      NEXTSTATE[0][Char.COLON]       = 6;   ADVANCE[0][Char.COLON]       = true;
      NEXTSTATE[0][Char.BANG]        = 7;   ADVANCE[0][Char.BANG]        = true;
      NEXTSTATE[0][Char.COMMA]       = 8;   ADVANCE[0][Char.COMMA]       = true;
      NEXTSTATE[0][Char.LBRACK]      = 9;   ADVANCE[0][Char.LBRACK]      = true;
      NEXTSTATE[0][Char.RBRACK]      = 10;  ADVANCE[0][Char.RBRACK]      = true;
      NEXTSTATE[0][Char.LPAREN]      = 11;  ADVANCE[0][Char.LPAREN]      = true;
      NEXTSTATE[0][Char.RPAREN]      = 12;  ADVANCE[0][Char.RPAREN]      = true;
      NEXTSTATE[0][Char.PERIOD]      = 13;  ADVANCE[0][Char.PERIOD]      = true;
      NEXTSTATE[0][Char.SEMICOLON]   = 14;  ADVANCE[0][Char.SEMICOLON]   = true;
      NEXTSTATE[0][Char.CARET]       = 15;  ADVANCE[0][Char.CARET]       = true;
      NEXTSTATE[0][Char.ATCHAR]      = 16;  ADVANCE[0][Char.ATCHAR]      = true;
      NEXTSTATE[0][Char.BACKQUOTE]   = 17;  ADVANCE[0][Char.BACKQUOTE]   = true;
      NEXTSTATE[0][Char.EQ]          = 18;  ADVANCE[0][Char.EQ]          = true;
      NEXTSTATE[0][Char.GT]          = 19;  ADVANCE[0][Char.GT]          = true;
      NEXTSTATE[0][Char.LT]          = 20;  ADVANCE[0][Char.LT]         = true;
      NEXTSTATE[0][Char.HASH]        = 21;  ADVANCE[0][Char.HASH]        = true;
      NEXTSTATE[0][Char.LETTER]      = 22;  ADVANCE[0][Char.LETTER]      = true;
      NEXTSTATE[0][Char.DIGIT]       = 23;  ADVANCE[0][Char.DIGIT]       = true;
      NEXTSTATE[0][Char.NEWLINE]     = 0;   ADVANCE[0][Char.NEWLINE]     = true;
      NEXTSTATE[0][Char.DOUBLEQUOTE] = 24;  ADVANCE[0][Char.DOUBLEQUOTE] = true;
      NEXTSTATE[0][Char.SINGLEQUOTE] = 25;  ADVANCE[0][Char.SINGLEQUOTE] = true;
      NEXTSTATE[0][Char.Ee]          = 22;  ADVANCE[0][Char.Ee]          = true;
      NEXTSTATE[0][Char.EOF]         = 26;  ADVANCE[0][Char.EOF]         = false;
      NEXTSTATE[0][Char.ILLEGAL]     = 27;  ADVANCE[0][Char.ILLEGAL]     = true;

      // --- State 2: Seen '-' (MINUS or line comment) ---
      NEXTSTATE[2] = new int[N];
      ADVANCE[2]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[2], 29);  // default: accept MINUS, no advance
      NEXTSTATE[2][Char.DASH] = 28;  ADVANCE[2][Char.DASH] = true;

      // --- State 6: Seen ':' (COLON or COLONEQ) ---
      NEXTSTATE[6] = new int[N];
      ADVANCE[6]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[6], 31);  // default: accept COLON, no advance
      NEXTSTATE[6][Char.EQ] = 30;  ADVANCE[6][Char.EQ] = true;

      // --- State 11: Seen '(' (LPAREN or structured comment) ---
      NEXTSTATE[11] = new int[N];
      ADVANCE[11]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[11], 33);  // default: accept LPAREN, no advance
      NEXTSTATE[11][Char.STAR] = 32;  ADVANCE[11][Char.STAR] = true;

      // --- State 13: Seen '.' (PERIOD or start of real) ---
      NEXTSTATE[13] = new int[N];
      ADVANCE[13]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[13], 37);  // default: accept PERIOD, no advance
      NEXTSTATE[13][Char.DIGIT] = 36;  ADVANCE[13][Char.DIGIT] = true;

      // --- State 19: Seen '>' (GT or GE) ---
      NEXTSTATE[19] = new int[N];
      ADVANCE[19]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[19], 45);  // default: accept GT, no advance
      NEXTSTATE[19][Char.EQ] = 44;  ADVANCE[19][Char.EQ] = true;

      // --- State 20: Seen '<' (LT or LE) ---
      NEXTSTATE[20] = new int[N];
      ADVANCE[20]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[20], 47);  // default: accept LT, no advance
      NEXTSTATE[20][Char.EQ] = 46;  ADVANCE[20][Char.EQ] = true;

      // --- State 22: In identifier ---
      NEXTSTATE[22] = new int[N];
      ADVANCE[22]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[22], 48);  // default: accept IDENT, no advance
      NEXTSTATE[22][Char.LETTER] = 22;  ADVANCE[22][Char.LETTER] = true;
      NEXTSTATE[22][Char.DIGIT]  = 22;  ADVANCE[22][Char.DIGIT]  = true;
      NEXTSTATE[22][Char.Ee]     = 22;  ADVANCE[22][Char.Ee]     = true;

      // --- State 23: In integer literal ---
      NEXTSTATE[23] = new int[N];
      ADVANCE[23]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[23], 43);  // default: accept INTLIT, no advance
      NEXTSTATE[23][Char.DIGIT]  = 23;  ADVANCE[23][Char.DIGIT]  = true;
      NEXTSTATE[23][Char.PERIOD] = 49;  ADVANCE[23][Char.PERIOD] = true;

      // --- State 24: Inside string literal ---
      NEXTSTATE[24] = new int[N];
      ADVANCE[24]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[24], 24);       // default: stay in string
      java.util.Arrays.fill(ADVANCE[24], true);        // default: advance
      NEXTSTATE[24][Char.DOUBLEQUOTE] = 50;            // closing " -> accept STRINGLIT
      NEXTSTATE[24][Char.NEWLINE]     = 51;  ADVANCE[24][Char.NEWLINE] = false;
      NEXTSTATE[24][Char.EOF]         = 51;  ADVANCE[24][Char.EOF]     = false;

      // --- State 25: Seen opening single quote ---
      NEXTSTATE[25] = new int[N];
      ADVANCE[25]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[25], 52);       // default: got one char
      java.util.Arrays.fill(ADVANCE[25], true);        // default: advance
      NEXTSTATE[25][Char.SINGLEQUOTE] = 54;            // '' -> ERROR_EMPTY_CHAR
      NEXTSTATE[25][Char.NEWLINE]     = 55;  ADVANCE[25][Char.NEWLINE] = false;
      NEXTSTATE[25][Char.EOF]         = 55;  ADVANCE[25][Char.EOF]     = false;

      // --- State 28: Inside line comment ---
      NEXTSTATE[28] = new int[N];
      ADVANCE[28]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[28], 28);       // default: stay in comment
      java.util.Arrays.fill(ADVANCE[28], true);        // default: advance
      NEXTSTATE[28][Char.NEWLINE] = 0;                 // newline ends comment -> back to start
      NEXTSTATE[28][Char.EOF]     = 26;  ADVANCE[28][Char.EOF] = false;

      // --- State 32: Inside structured comment body ---
      NEXTSTATE[32] = new int[N];
      ADVANCE[32]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[32], 32);       // default: stay in comment
      java.util.Arrays.fill(ADVANCE[32], true);        // default: advance
      NEXTSTATE[32][Char.STAR] = 34;                   // might be start of '*)'
      NEXTSTATE[32][Char.EOF]  = 35;  ADVANCE[32][Char.EOF] = false;

      // --- State 34: Seen '*' inside structured comment ---
      NEXTSTATE[34] = new int[N];
      ADVANCE[34]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[34], 32);       // default: false alarm, back to body
      java.util.Arrays.fill(ADVANCE[34], true);        // default: advance
      NEXTSTATE[34][Char.RPAREN] = 0;                  // '*)' closes comment -> start
      NEXTSTATE[34][Char.STAR]   = 34;                 // consecutive '*'s
      NEXTSTATE[34][Char.EOF]    = 35;  ADVANCE[34][Char.EOF] = false;

      // --- State 36: In fractional digits after '.' ---
      NEXTSTATE[36] = new int[N];
      ADVANCE[36]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[36], 39);  // default: accept REALLIT, no advance
      NEXTSTATE[36][Char.DIGIT] = 36;  ADVANCE[36][Char.DIGIT] = true;
      NEXTSTATE[36][Char.Ee]    = 38;  ADVANCE[36][Char.Ee]    = true;

      // --- State 38: Seen E/e in real literal ---
      NEXTSTATE[38] = new int[N];
      ADVANCE[38]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[38], 42);  // default: ERROR_REALLIT, no advance
      NEXTSTATE[38][Char.DIGIT] = 41;  ADVANCE[38][Char.DIGIT] = true;
      NEXTSTATE[38][Char.PLUS]  = 40;  ADVANCE[38][Char.PLUS]  = true;
      NEXTSTATE[38][Char.DASH]  = 40;  ADVANCE[38][Char.DASH]  = true;

      // --- State 40: Seen sign after E/e ---
      NEXTSTATE[40] = new int[N];
      ADVANCE[40]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[40], 42);  // default: ERROR_REALLIT
      java.util.Arrays.fill(ADVANCE[40], true); // default: advance
      NEXTSTATE[40][Char.DIGIT] = 41;
      NEXTSTATE[40][Char.EOF]   = 26; ADVANCE[40][Char.EOF] = false; // dont advance on EOF

      // --- State 41: In exponent digits ---
      NEXTSTATE[41] = new int[N];
      ADVANCE[41]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[41], 39);  // default: accept REALLIT, no advance
      NEXTSTATE[41][Char.DIGIT] = 41;  ADVANCE[41][Char.DIGIT] = true;

      // --- State 49: Seen 'digit+.' ---
      NEXTSTATE[49] = new int[N];
      ADVANCE[49]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[49], 39);  // default: accept REALLIT, no advance
      NEXTSTATE[49][Char.DIGIT] = 36;  ADVANCE[49][Char.DIGIT] = true;
      NEXTSTATE[49][Char.Ee]    = 38;  ADVANCE[49][Char.Ee]    = true;

      // --- State 52: Seen one character after opening quote ---
      NEXTSTATE[52] = new int[N];
      ADVANCE[52]   = new boolean[N];
      java.util.Arrays.fill(NEXTSTATE[52], 55);  // default: ERROR_UNTERMINATED_CHAR, no advance
      NEXTSTATE[52][Char.SINGLEQUOTE] = 53;  ADVANCE[52][Char.SINGLEQUOTE] = true;
   }

   static int tokenStart() {
      return position;
   }

   static String tokenValue() {
      return value.toString();
   }
}
