// XtOs32: asmparser2's examples/BasicInterpreter/BasicInterpreter.ino,
// adapted: what the sketch gave the script (the Serial Monitor, the math
// functions, number formatting, the demo programs) is now written in the
// script itself, on XtOs32's readKey(), printf(), millis(), sin(), log(),
// atan2() and loadFile(). The 8 demo programs of demos.h are the files
// demo1.bas ... demo8.bas next to this script (LOAD 3 reads demo3.bas: edit
// them, or add demo9.bas). The interpreter itself is unchanged.
//
//      run basic/basic.sc      (or, in basic/: run basic.sc)
//
//   > LOAD 3            (the Mandelbrot set)      > RUN
//   > 10 FOR I = 1 TO 3
//   > 20 PRINT I, SQR(I)
//   > 30 NEXT
//   > RUN
//   > PRINT 2 ^ 10
//
// HELP lists the language. Esc (or !) stops a running program and cancels
// a line being typed; BYE leaves; Ctrl+C stops the script at once.
//
// How it works: RUN compiles the program to a bytecode in code[] (one
// recursive descent parser, statement() and expr()), resolves the line
// numbers, then runs it on a stack machine (execute()). A float is the only
// number, as in the first BASICs; strings have 79 characters at most.

// ---------------------------------------------------------------- what the sketch gave

int pendingKey = 0;           // a key breakKey() looked at, not yet read

void emitChar(int c)
{
   printf("%c", c);
}

// the next key typed, waiting for it (Esc: as Ctrl-C was on the serial line)
int readChar()
{
   int c = pendingKey;
   pendingKey = 0;
   while (c == 0)
   {
      delay(2);
      c = readKey();
   }
   if (c == 27)
      return 3;
   return c;
}

// 1 if Esc or ! was typed while a program runs; another key stays for readChar()
int breakKey()
{
   if (pendingKey == 0)
      pendingKey = readKey();
   if (pendingKey == 27 || pendingKey == 3 || pendingKey == '!')
   {
      pendingKey = 0;
      return 1;
   }
   return 0;
}

// the digits of v (v >= 0) at out[at...]; where they end
int putDigits(char *out, int at, int v)
{
   char d[12];
   int n = 0;
   if (v == 0)
   {
      d[0] = '0';
      n = 1;
   }
   while (v > 0)
   {
      d[n] = '0' + v % 10;
      v = v / 10;
      n++;
   }
   while (n > 0)
   {
      n--;
      out[at] = d[n];
      at++;
   }
   return at;
}

// as C's "%d" for a whole number below 10 million, otherwise "%.6g"
void formatNumber(float x, char *out)
{
   int at = 0;
   if (x < 0.0)
   {
      out[at] = '-';
      at++;
      x = 0.0 - x;
   }
   int whole = 0;
   if (x < 10000000.0)
      whole = (int)(x);
   float back = whole;
   if (x < 10000000.0 && x == back)
   {
      at = putDigits(out, at, whole);
      out[at] = 0;
      return;
   }
   if (x != x || x > 3.4e38)
   {
      out[at] = 'i';
      out[at + 1] = 'n';
      out[at + 2] = 'f';
      out[at + 3] = 0;
      return;
   }
   // six significant digits: m (100000 to 999999) times 10^(e - 5)
   int e = 0;
   float a = x;
   while (a >= 10.0)
   {
      a = a / 10.0;
      e++;
   }
   while (a < 1.0)
   {
      a = a * 10.0;
      e--;
   }
   int m = (int)(a * 100000.0 + 0.5);
   if (m >= 1000000)
   {
      m = m / 10;
      e++;
   }
   char d[8];
   for (int i = 5; i >= 0; i--)
   {
      d[i] = '0' + m % 10;
      m = m / 10;
   }
   int last = 5;                 // the last digit that is not a trailing 0
   while (last > 0 && d[last] == '0')
      last--;
   if (e < -4 || e >= 6)
   {
      out[at] = d[0];
      at++;
      if (last > 0)
      {
         out[at] = '.';
         at++;
         for (int i = 1; i <= last; i++)
         {
            out[at] = d[i];
            at++;
         }
      }
      out[at] = 'e';
      at++;
      if (e < 0)
      {
         out[at] = '-';
         e = 0 - e;
      }
      else
         out[at] = '+';
      at++;
      if (e < 10)
      {
         out[at] = '0';
         at++;
      }
      at = putDigits(out, at, e);
      out[at] = 0;
      return;
   }
   if (e < 0)
   {
      out[at] = '0';
      out[at + 1] = '.';
      at += 2;
      for (int i = -1; i > e; i--)
      {
         out[at] = '0';
         at++;
      }
      for (int i = 0; i <= last; i++)
      {
         out[at] = d[i];
         at++;
      }
      out[at] = 0;
      return;
   }
   for (int i = 0; i <= e || i <= last; i++)
   {
      if (i == e + 1)
      {
         out[at] = '.';
         at++;
      }
      out[at] = d[i];
      at++;
   }
   out[at] = 0;
}

float timer()
{
   return millis() / 1000.0;
}

// e to the x: 2^k times a series for the rest (|r| <= 0.35)
float expOf(float x)
{
   if (x > 88.0)
      x = 88.0;
   if (x < -87.0)
      return 0.0;
   int k;
   if (x < 0.0)
      k = (int)(x * 1.442695 - 0.5);
   else
      k = (int)(x * 1.442695 + 0.5);
   float r = x - k * 0.6931472;
   float term = 1.0;
   float sum = 1.0;
   for (int i = 1; i < 12; i++)
   {
      term = term * r / i;
      sum = sum + term;
   }
   while (k > 0)
   {
      sum = sum * 2.0;
      k--;
   }
   while (k < 0)
   {
      sum = sum * 0.5;
      k++;
   }
   return sum;
}

float sqrtOf(float x)
{
   if (x <= 0.0)
      return 0.0;
   float g = expOf(0.5 * log(x));
   for (int i = 0; i < 3; i++)
      g = 0.5 * (g + x / g);
   return g;
}

// SIN COS TAN ATN EXP LOG SQR, in that order
float mathFunction(int f, float x)
{
   if (f == 0)
      return sin(x);
   if (f == 1)
      return sin(x + 1.5707964);
   if (f == 2)
      return sin(x) / sin(x + 1.5707964);
   if (f == 3)
      return atan2(x, 1.0);
   if (f == 4)
      return expOf(x);
   if (f == 5)
      return log(x);
   return sqrtOf(x);
}

float power(float x, float y)
{
   int n = 0;
   if (y > -100000.0 && y < 100000.0)
      n = (int)(y);
   float back = n;
   if (back == y)
   {
      // a whole power: by squaring (a negative x is fine)
      bool negative = n < 0;
      if (negative)
         n = 0 - n;
      float result = 1.0;
      float b = x;
      while (n > 0)
      {
         if (n % 2 == 1)
            result = result * b;
         b = b * b;
         n = n / 2;
      }
      if (negative)
         return 1.0 / result;
      return result;
   }
   if (x <= 0.0)
      return 0.0;
   return expOf(y * log(x));
}

// the demo programs: demo<n>.bas, next to the script
uint8_t demoText[4096];
int demoSize = 0;
char demoName[16];

// character i of demo program n (from 1), 0 at its end or if there is none
int demoChar(int n, int i)
{
   if (i == 0)
   {
      // read again at each LOAD: an edited file is seen
      demoSize = 0;
      if (n < 1 || n > 99)
         return 0;
      int k = 0;
      demoName[0] = 'd'; demoName[1] = 'e'; demoName[2] = 'm'; demoName[3] = 'o';
      k = putDigits(demoName, 4, n);
      demoName[k] = '.'; demoName[k + 1] = 'b'; demoName[k + 2] = 'a'; demoName[k + 3] = 's';
      demoName[k + 4] = 0;
      int got = loadFile(demoName, demoText, 4095);
      if (got > 0)
         demoSize = got;
   }
   if (i < 0 || i >= demoSize)
      return 0;
   int c = demoText[i];
   if (c == 13)
      return ' ';             // a file saved with CR LF: its lines end at the LF
   return c;
}

// ---------------------------------------------------------------- memory

const int SRC_SIZE = 8192;
const int MAX_LINES = 300;
const int CODE_SIZE = 4096;
const int MAX_CONSTS = 128;
const int MAX_SYMS = 100;
const int MAX_STRINGS = 24;   // string variables
const int STR = 80;           // bytes a string takes
const int POOL = 3000;        // elements of all the arrays together
const int MAX_FIX = 300;
const int MAX_LOOPS = 40;     // FOR statements in a program
const int MAX_DATA = 256;
const int STACK = 48;
const int STRING_STACK = 8;
const int MAX_GOSUB = 64;

// the program's text: the lines one after the other, each ended by a 0
char src[SRC_SIZE];
int srcEnd = 0;
int lineNo[MAX_LINES];
int lineAt[MAX_LINES];
int nLines = 0;
int lineCode[MAX_LINES];      // where each line's bytecode starts
char input[128];              // the line being typed

int code[CODE_SIZE];
int pc;
float consts[MAX_CONSTS];
int nConsts;

// variables: their name as a number (see nameCode())
uint32_t symCode[MAX_SYMS];
int symKind[MAX_SYMS];        // 0 number, 1 string, 2 array
float symVal[MAX_SYMS];
int symAt[MAX_SYMS];          // a string's number, an array's first element
int symD1[MAX_SYMS];          // an array's sizes, 0 if it has none yet
int symD2[MAX_SYMS];
int nSyms;
int nStrings;
char strVar[MAX_STRINGS * STR];
float pool[POOL];
int poolEnd;

float st[STACK];              // the numbers being computed
int sp;
char sst[STRING_STACK * STR]; // the strings
int ssp;
int gosub[MAX_GOSUB];
int gsp;
float loopLimit[MAX_LOOPS];
float loopStep[MAX_LOOPS];
int nLoops;

int fixAt[MAX_FIX];           // bytecodes waiting for a line's address
int fixLine[MAX_FIX];
int nFix;
int dataAt[MAX_DATA];         // the DATA items, in src
int nData;
int dataNext;

// the loops open while compiling: FOR and WHILE
int openKind[16];             // 1 FOR, 2 WHILE
int openSym[16];
int openLoop[16];
int openBody[16];
int openExit[16];
int nOpen;

int p;                        // where the compiler reads, in src
char *error;
bool failed;
int column;
uint32_t seed = 12345;
int wordEnd;
int lastKey;

// ---------------------------------------------------------------- output

void out(int c)
{
   emitChar(c);
   if (c == 10)
      column = 0;
   else
      column++;
}

void print(char *s)
{
   for (int i = 0; s[i] != 0; i++)
      out(s[i]);
}

void newLine()
{
   out(13);
   out(10);
   column = 0;
}

// a line
void say(char *s)
{
   print(s);
   newLine();
}

void printInt(int n)
{
   if (n < 0)
   {
      out('-');
      n = 0 - n;
   }
   if (n >= 10)
      printInt(n / 10);
   out('0' + n % 10);
}

void fail(char *message)
{
   if (!failed)
      error = message;
   failed = true;
}

// ---------------------------------------------------------------- strings

int length(char *s)
{
   int n = 0;
   while (s[n] != 0)
      n++;
   return n;
}

void copy(char *d, char *s)
{
   int i = 0;
   while (s[i] != 0 && i < STR - 1)
   {
      d[i] = s[i];
      i++;
   }
   d[i] = 0;
}

// the characters from..from+n-1 of s, in place
void slice(char *s, int start, int n)
{
   int len = length(s);
   if (start < 0)
      start = 0;
   if (start > len)
      start = len;
   if (n > len - start)
      n = len - start;
   if (n < 0)
      n = 0;
   for (int i = 0; i < n; i++)
      s[i] = s[start + i];
   s[n] = 0;
}

void append(char *d, char *s)
{
   int n = length(d);
   int i = 0;
   while (s[i] != 0 && n < STR - 1)
   {
      d[n] = s[i];
      n++;
      i++;
   }
   d[n] = 0;
}

// below 0, 0 or above 0, as a is before b, the same or after
int compare(char *a, char *b)
{
   int i = 0;
   while (a[i] != 0 && a[i] == b[i])
      i++;
   return a[i] - b[i];
}

bool isDigit(int c)
{
   return c >= '0' && c <= '9';
}

int upper(int c)
{
   if (c >= 'a' && c <= 'z')
      return c - 32;
   return c;
}

bool isLetter(int c)
{
   int u = upper(c);
   return u >= 'A' && u <= 'Z';
}

// the number at the start of s; numberEnd: the characters it took
int numberEnd;
float toNumber(char *s)
{
   int i = 0;
   float x = 0;
   bool minus = false;
   while (s[i] == ' ')
      i++;
   if (s[i] == '-')
   {
      minus = true;
      i++;
   }
   else if (s[i] == '+')
      i++;
   while (isDigit(s[i]))
   {
      x = x * 10.0 + (float)(s[i] - '0');
      i++;
   }
   if (s[i] == '.')
   {
      i++;
      float scale = 1.0;
      while (isDigit(s[i]))
      {
         x = x * 10.0 + (float)(s[i] - '0');
         scale = scale * 10.0;
         i++;
      }
      x = x / scale;
   }
   if ((s[i] == 'e' || s[i] == 'E') && (isDigit(s[i + 1]) || ((s[i + 1] == '-' || s[i + 1] == '+') && isDigit(s[i + 2]))))
   {
      i++;
      bool down = false;
      if (s[i] == '-')
         down = true;
      if (!isDigit(s[i]))
         i++;
      int e = 0;
      while (isDigit(s[i]))
      {
         e = e * 10 + (s[i] - '0');
         i++;
      }
      while (e > 0)
      {
         if (down)
            x = x / 10.0;
         else
            x = x * 10.0;
         e--;
      }
   }
   numberEnd = i;
   if (minus)
      return 0.0 - x;
   return x;
}

// the largest integer not above x
int floorOf(float x)
{
   int i = (int)(x);
   if ((float)(i) > x)
      i--;
   return i;
}

// ---------------------------------------------------------------- reading the program's text

void spaces()
{
   while (src[p] == ' ')
      p++;
}

// whether the word w is next: wordEnd is after it
bool wordIs(char *w)
{
   spaces();
   int i = 0;
   while (w[i] != 0)
   {
      if (upper(src[p + i]) != w[i])
         return false;
      i++;
   }
   if (isLetter(src[p + i]) || isDigit(src[p + i]) || src[p + i] == '$')
      return false;
   wordEnd = p + i;
   return true;
}

bool word(char *w)
{
   if (!wordIs(w))
      return false;
   p = wordEnd;
   return true;
}

bool next(int c)
{
   spaces();
   if (src[p] != c)
      return false;
   p++;
   return true;
}

void expect(int c, char *message)
{
   if (!next(c))
      fail(message);
}

bool endOfStatement()
{
   spaces();
   return src[p] == 0 || src[p] == ':' || wordIs("ELSE");
}

// the name at p as a number: 6 characters, in base 37
uint32_t nameCode()
{
   uint32_t c = 0;
   int n = 0;
   while (isLetter(src[p]) || isDigit(src[p]))
   {
      int u = upper(src[p]);
      int v = 0;
      if (isDigit(u))
         v = u - '0' + 27;
      else
         v = u - 'A' + 1;
      if (n < 6)
         c = c * 37 + v;
      n++;
      p++;
   }
   return c;
}

// the variable of this name and kind, made if it is new
int symbol(uint32_t name, int kind)
{
   for (int i = 0; i < nSyms; i++)
   {
      if (symCode[i] == name && symKind[i] == kind)
         return i;
   }
   if (nSyms == MAX_SYMS)
   {
      fail("too many variables");
      return 0;
   }
   int s = nSyms;
   symCode[s] = name;
   symKind[s] = kind;
   symVal[s] = 0.0;
   symD1[s] = 0;
   symD2[s] = 0;
   symAt[s] = 0;
   if (kind == 1)
   {
      if (nStrings == MAX_STRINGS)
      {
         fail("too many string variables");
         return 0;
      }
      symAt[s] = nStrings * STR;
      strVar[symAt[s]] = 0;
      nStrings++;
   }
   nSyms++;
   return s;
}

// ---------------------------------------------------------------- the compiler

enum Op {
   // the most frequent, tested first by execute()
   VAR, INT, STORE, ADD, SUB, MUL, LOAD1, NUM,
   JZ, LT, GT, EQ, LE, GE, NE, JMP,
   NEXT, STORE1, DIV, MOD, FOR, AND, OR, NEG,
   LOAD2, STORE2, GOSUB, RETURN, POW, NOT, FUNC, DIM,
   PNUM, PSTR, PNL, PTAB, PZONE, END, ON, RAND,
   SLIT, SVAR, SSTORE, SADD, SCMP, SFUNC, INNUM, INSTR,
   RDNUM, RDSTR, RESTORE, CLS
};

// functions of a number, then of a string (in FUNC and SFUNC)
enum Function {
   F_SIN, F_COS, F_TAN, F_ATN, F_EXP, F_LOG, F_SQR, F_ABS, F_INT, F_SGN, F_RND, F_TIMER,
   S_LEN, S_ASC, S_VAL, S_CHR, S_STR, S_LEFT, S_RIGHT, S_MID
};

void gen(int v)
{
   if (pc >= CODE_SIZE)
   {
      fail("program too long");
      return;
   }
   code[pc] = v;
   pc++;
}

void gen2(int op, int a)
{
   gen(op);
   gen(a);
}

void genNumber(float x)
{
   int k = (int)(x);
   if ((float)(k) == x)
   {
      gen2(INT, k);
      return;
   }
   for (int i = 0; i < nConsts; i++)
   {
      if (consts[i] == x)
      {
         gen2(NUM, i);
         return;
      }
   }
   if (nConsts == MAX_CONSTS)
   {
      fail("too many constants");
      return;
   }
   consts[nConsts] = x;
   gen2(NUM, nConsts);
   nConsts++;
}

int expr(int level);
int depth;

void number()
{
   if (expr(1) == 1)
      fail("a number is expected");
}

void text()
{
   if (expr(1) == 0)
      fail("a string is expected");
}

// f(number)
void call1(int f)
{
   expect('(', "( expected");
   number();
   expect(')', ") expected");
   gen2(FUNC, f);
}

// f(string)
void callText(int f)
{
   expect('(', "( expected");
   text();
   expect(')', ") expected");
   gen2(SFUNC, f);
}

// the indexes of an array, how many
int indexes()
{
   int n = 1;
   number();
   if (next(','))
   {
      number();
      n = 2;
   }
   expect(')', ") expected");
   return n;
}

// a number, string, variable or function; its type, 0 number, 1 string
int primary()
{
   spaces();
   int c = src[p];
   if (isDigit(c) || c == '.')
   {
      float x = toNumber(&src[p]);
      p += numberEnd;
      genNumber(x);
      return 0;
   }
   if (c == '(')
   {
      p++;
      int type = expr(1);
      expect(')', ") expected");
      return type;
   }
   if (c == 34)               // a string in quotes
   {
      p++;
      gen2(SLIT, p);
      while (src[p] != 34 && src[p] != 0)
         p++;
      if (src[p] == 34)
         p++;
      return 1;
   }
   if (!isLetter(c))
   {
      fail("syntax error");
      return 0;
   }
   if (word("SIN")) { call1(F_SIN); return 0; }
   if (word("COS")) { call1(F_COS); return 0; }
   if (word("TAN")) { call1(F_TAN); return 0; }
   if (word("ATN")) { call1(F_ATN); return 0; }
   if (word("EXP")) { call1(F_EXP); return 0; }
   if (word("LOG")) { call1(F_LOG); return 0; }
   if (word("SQR")) { call1(F_SQR); return 0; }
   if (word("ABS")) { call1(F_ABS); return 0; }
   if (word("INT")) { call1(F_INT); return 0; }
   if (word("SGN")) { call1(F_SGN); return 0; }
   if (word("RND")) { call1(F_RND); return 0; }
   if (word("TIMER")) { gen2(FUNC, F_TIMER); return 0; }
   if (word("LEN")) { callText(S_LEN); return 0; }
   if (word("ASC")) { callText(S_ASC); return 0; }
   if (word("VAL")) { callText(S_VAL); return 0; }
   if (word("CHR$") || word("STR$"))
   {
      int f = upper(src[p - 4]) == 'C' ? S_CHR : S_STR;
      expect('(', "( expected");
      number();
      expect(')', ") expected");
      gen2(SFUNC, f);
      return 1;
   }
   if (word("LEFT$") || word("RIGHT$") || word("MID$"))
   {
      int f = S_MID;
      if (upper(src[p - 2]) == 'T')
         f = upper(src[p - 3]) == 'F' ? S_LEFT : S_RIGHT;
      expect('(', "( expected");
      text();
      expect(',', ", expected");
      number();
      if (f == S_MID)
      {
         if (next(','))
            number();
         else
            gen2(INT, STR);
      }
      expect(')', ") expected");
      gen2(SFUNC, f);
      return 1;
   }
   uint32_t name = nameCode();
   if (src[p] == '$')
   {
      p++;
      gen2(SVAR, symAt[symbol(name, 1)]);
      return 1;
   }
   if (next('('))
   {
      int n = indexes();
      gen2(n == 1 ? LOAD1 : LOAD2, symbol(name, 2));
      return 0;
   }
   gen2(VAR, symbol(name, 0));
   return 0;
}

// An expression whose operators bind at least as `level`: 1 OR, 2 AND,
// 3 NOT, 4 comparisons, 5 + -, 6 MOD, 7 * /, 8 minus sign, 9 ^
int expr(int level)
{
   int type = 0;
   depth++;
   if (depth > 20)            // the script's own stack is not endless
      fail("expression too long");
   if (failed)
      return 0;
   spaces();
   if (src[p] == '-')
   {
      p++;
      if (expr(8) == 1)
         fail("a number is expected");
      gen(NEG);
   }
   else if (word("NOT"))
   {
      if (expr(3) == 1)
         fail("a number is expected");
      gen(NOT);
   }
   else
      type = primary();
   while (!failed)
   {
      spaces();
      int c = src[p];
      int c2 = 0;
      if (c != 0)
         c2 = src[p + 1];
      int op = -1;
      int prec = 0;
      int size = 1;
      if (c == '+') { op = ADD; prec = 5; }
      else if (c == '-') { op = SUB; prec = 5; }
      else if (c == '*') { op = MUL; prec = 7; }
      else if (c == '/') { op = DIV; prec = 7; }
      else if (c == '^') { op = POW; prec = 9; }
      else if (c == '=') { op = EQ; prec = 4; }
      else if (c == '<')
      {
         op = LT;
         prec = 4;
         if (c2 == '=') { op = LE; size = 2; }
         if (c2 == '>') { op = NE; size = 2; }
      }
      else if (c == '>')
      {
         op = GT;
         prec = 4;
         if (c2 == '=') { op = GE; size = 2; }
      }
      else if (wordIs("AND")) { op = AND; prec = 2; size = 3; }
      else if (wordIs("OR")) { op = OR; prec = 1; size = 2; }
      else if (wordIs("MOD")) { op = MOD; prec = 6; size = 3; }
      if (op < 0 || prec < level)
      {
         depth--;
         return type;
      }
      p += size;
      int right = expr(prec + 1);
      if (right != type)
         fail("a number and a string together");
      if (type == 0)
         gen(op);
      else if (op == ADD)
         gen(SADD);
      else if (prec == 4)
      {
         // the strings' order, compared with 0
         gen(SCMP);
         gen2(INT, 0);
         gen(op);
         type = 0;
      }
      else
         fail("not for strings");
   }
   depth--;
   return type;
}

// a line number: its address goes in the next bytecode once known
void lineTarget()
{
   spaces();
   if (!isDigit(src[p]))
   {
      fail("a line number is expected");
      return;
   }
   if (nFix == MAX_FIX)
   {
      fail("too many jumps");
      return;
   }
   int n = (int)(toNumber(&src[p]));
   p += numberEnd;
   fixAt[nFix] = pc;
   fixLine[nFix] = n;
   nFix++;
   gen(0);
}

// a variable to store in; its indexes are computed first. storeOp is how.
int storeOp;
int storeArg;
int target()
{
   spaces();
   if (!isLetter(src[p]))
   {
      fail("a variable is expected");
      return 0;
   }
   uint32_t name = nameCode();
   if (src[p] == '$')
   {
      p++;
      storeOp = SSTORE;
      storeArg = symAt[symbol(name, 1)];
      return 1;
   }
   if (next('('))
   {
      int n = indexes();
      storeOp = n == 1 ? STORE1 : STORE2;
      storeArg = symbol(name, 2);
      return 0;
   }
   storeOp = STORE;
   storeArg = symbol(name, 0);
   return 0;
}

void assignment()
{
   int type = target();
   int op = storeOp;
   int arg = storeArg;
   if (failed)
      return;
   expect('=', "syntax error");
   if (expr(1) != type)
      fail("a number and a string together");
   gen2(op, arg);
}

void printStatement()
{
   bool line = true;
   while (!failed && !endOfStatement())
   {
      line = true;
      if (next(';'))
         line = false;
      else if (next(','))
      {
         gen(PZONE);
         line = false;
      }
      else if (word("TAB"))
      {
         expect('(', "( expected");
         number();
         expect(')', ") expected");
         gen(PTAB);
         line = false;
      }
      else if (expr(1) == 1)
         gen(PSTR);
      else
         gen(PNUM);
   }
   if (line)
      gen(PNL);
}

void inputStatement()
{
   spaces();
   if (src[p] == 34)
   {
      primary();
      gen(PSTR);
      if (!next(';'))
         expect(',', "; expected");
   }
   bool more = true;
   while (more && !failed)
   {
      int type = target();
      int op = storeOp;
      int arg = storeArg;
      gen(type == 1 ? INSTR : INNUM);
      gen2(op, arg);
      more = next(',');
   }
}

void readStatement()
{
   bool more = true;
   while (more && !failed)
   {
      int type = target();
      int op = storeOp;
      int arg = storeArg;
      gen(type == 1 ? RDSTR : RDNUM);
      gen2(op, arg);
      more = next(',');
   }
}

void dataStatement()
{
   bool more = true;
   while (more && !failed)
   {
      spaces();
      if (nData == MAX_DATA)
         fail("too much DATA");
      else
      {
         dataAt[nData] = p;
         nData++;
      }
      if (src[p] == 34)
      {
         p++;
         while (src[p] != 34 && src[p] != 0)
            p++;
         if (src[p] == 34)
            p++;
      }
      while (src[p] != 0 && src[p] != ',' && src[p] != ':')
         p++;
      more = next(',');
   }
}

void dimStatement()
{
   bool more = true;
   while (more && !failed)
   {
      spaces();
      if (!isLetter(src[p]))
         fail("a name is expected");
      uint32_t name = nameCode();
      expect('(', "( expected");
      int n = indexes();
      gen(DIM);
      gen2(symbol(name, 2), n);
      more = next(',');
   }
}

void open(int kind, int sym, int loop, int body, int exit)
{
   if (nOpen == 16)
   {
      fail("too many nested loops");
      return;
   }
   openKind[nOpen] = kind;
   openSym[nOpen] = sym;
   openLoop[nOpen] = loop;
   openBody[nOpen] = body;
   openExit[nOpen] = exit;
   nOpen++;
}

// FOR sym loop exit; the body; NEXT sym loop body
void forStatement()
{
   spaces();
   if (!isLetter(src[p]))
   {
      fail("a variable is expected");
      return;
   }
   int s = symbol(nameCode(), 0);
   expect('=', "= expected");
   number();
   gen2(STORE, s);
   if (!word("TO"))
   {
      fail("TO expected");
      return;
   }
   number();
   if (word("STEP"))
      number();
   else
      gen2(INT, 1);
   if (nLoops == MAX_LOOPS)
   {
      fail("too many FOR");
      return;
   }
   gen(FOR);
   gen2(s, nLoops);
   int exit = pc;
   gen(0);
   open(1, s, nLoops, pc, exit);
   nLoops++;
}

void nextStatement()
{
   bool more = true;
   while (more && !failed)
   {
      int s = -1;
      spaces();
      if (isLetter(src[p]) && !wordIs("ELSE"))
         s = symbol(nameCode(), 0);
      if (nOpen == 0 || openKind[nOpen - 1] != 1 || (s >= 0 && s != openSym[nOpen - 1]))
      {
         fail("NEXT without FOR");
         return;
      }
      nOpen--;
      gen(NEXT);
      gen2(openSym[nOpen], openLoop[nOpen]);
      gen(openBody[nOpen]);
      code[openExit[nOpen]] = pc;
      more = next(',');
   }
}

void wendStatement()
{
   if (nOpen == 0 || openKind[nOpen - 1] != 2)
   {
      fail("WEND without WHILE");
      return;
   }
   nOpen--;
   gen2(JMP, openBody[nOpen]);
   code[openExit[nOpen]] = pc;
}

void whileStatement()
{
   int start = pc;
   number();
   gen(JZ);
   int exit = pc;
   gen(0);
   open(2, 0, 0, start, exit);
}

// ON n GOTO 100, 200: ON how many, GOSUB or not, the addresses
void onStatement()
{
   number();
   bool sub = word("GOSUB");
   if (!sub && !word("GOTO"))
   {
      fail("GOTO expected");
      return;
   }
   gen(ON);
   int at = pc;
   gen2(0, sub ? 1 : 0);
   int n = 0;
   bool more = true;
   while (more && !failed)
   {
      lineTarget();
      n++;
      more = next(',');
   }
   code[at] = n;
}

void statements();

void branch()
{
   spaces();
   if (isDigit(src[p]))
   {
      gen(JMP);
      lineTarget();
   }
   else
      statements();
}

void ifStatement()
{
   number();
   if (!word("THEN") && !wordIs("GOTO"))
   {
      fail("THEN expected");
      return;
   }
   depth++;
   if (depth > 8)
   {
      fail("too many IF on the line");
      return;
   }
   gen(JZ);
   int no = pc;
   gen(0);
   branch();
   if (failed)
      return;
   if (word("ELSE"))
   {
      gen(JMP);
      int end = pc;
      gen(0);
      code[no] = pc;
      branch();
      code[end] = pc;
   }
   else
      code[no] = pc;
   depth--;
}

void statement()
{
   if (word("PRINT") || next('?'))
      printStatement();
   else if (word("IF"))
      ifStatement();
   else if (word("FOR"))
      forStatement();
   else if (word("NEXT"))
      nextStatement();
   else if (word("GOTO"))
   {
      gen(JMP);
      lineTarget();
   }
   else if (word("GOSUB"))
   {
      gen(GOSUB);
      lineTarget();
   }
   else if (word("RETURN"))
      gen(RETURN);
   else if (word("REM") || next(39))
   {
      while (src[p] != 0)
         p++;
   }
   else if (word("WHILE"))
      whileStatement();
   else if (word("WEND"))
      wendStatement();
   else if (word("DIM"))
      dimStatement();
   else if (word("INPUT"))
      inputStatement();
   else if (word("READ"))
      readStatement();
   else if (word("DATA"))
      dataStatement();
   else if (word("RESTORE"))
      gen(RESTORE);
   else if (word("ON"))
      onStatement();
   else if (word("END") || word("STOP"))
      gen(END);
   else if (word("CLS"))
      gen(CLS);
   else if (word("RANDOMIZE"))
   {
      number();
      gen(RAND);
   }
   else
   {
      word("LET");
      assignment();
   }
}

// up to the end of the line, or an ELSE
void statements()
{
   while (!failed)
   {
      spaces();
      if (src[p] != 0 && src[p] != ':' && !wordIs("ELSE"))
         statement();
      if (failed || !next(':'))
         return;
   }
}

void compileLine(int at)
{
   p = at;
   statements();
   spaces();
   if (!failed && src[p] != 0)
      fail("syntax error");
}

void startCompile()
{
   pc = 0;
   nConsts = 0;
   nFix = 0;
   nOpen = 0;
   nLoops = 0;
   depth = 0;
   failed = false;
}

void clearVariables()
{
   nSyms = 0;
   nStrings = 0;
   poolEnd = 0;
   nData = 0;
   dataNext = 0;
}

int findLine(int n)
{
   for (int i = 0; i < nLines; i++)
   {
      if (lineNo[i] == n)
         return i;
   }
   return -1;
}

// the addresses of the lines jumped to
void resolveLines()
{
   for (int i = 0; i < nFix && !failed; i++)
   {
      int l = findLine(fixLine[i]);
      if (l < 0)
      {
         print("line ");
         printInt(fixLine[i]);
         fail(" does not exist");
         return;
      }
      code[fixAt[i]] = lineCode[l];
   }
}

// ---------------------------------------------------------------- the machine

// an array's element for the index at st[at], and at + 1 if it has two
int element(int s, int at, int dims)
{
   if (symD1[s] == 0)         // not in a DIM: 0 to 10
   {
      symD1[s] = 11;
      symD2[s] = dims == 2 ? 11 : 1;
      symAt[s] = poolEnd;
      int n = symD1[s] * symD2[s];
      if (poolEnd + n > POOL)
      {
         fail("out of memory");
         symD1[s] = 0;
         return 0;
      }
      for (int i = 0; i < n; i++)
         pool[poolEnd + i] = 0.0;
      poolEnd += n;
   }
   int i = floorOf(st[at]);
   int j = 0;
   if (dims == 2)
      j = floorOf(st[at + 1]);
   if (i < 0 || i >= symD1[s] || j < 0 || j >= symD2[s])
   {
      fail("index out of range");
      return 0;
   }
   return symAt[s] + i * symD2[s] + j;
}

void dimArray(int s, int dims)
{
   int d2 = 1;
   if (dims == 2)
   {
      sp--;
      d2 = floorOf(st[sp]) + 1;
   }
   sp--;
   int d1 = floorOf(st[sp]) + 1;
   if (symD1[s] != 0)
   {
      fail("already has a size");
      return;
   }
   if (d1 < 1 || d2 < 1 || d1 > POOL || d2 > POOL || poolEnd + d1 * d2 > POOL)
   {
      fail("out of memory");
      return;
   }
   symD1[s] = d1;
   symD2[s] = d2;
   symAt[s] = poolEnd;
   for (int i = 0; i < d1 * d2; i++)
      pool[poolEnd + i] = 0.0;
   poolEnd += d1 * d2;
}

float function(int f, float x)
{
   if (f <= F_SQR)
   {
      if (f == F_SQR && x < 0.0)
         fail("square root of a negative number");
      if (f == F_LOG && x <= 0.0)
         fail("logarithm of zero or less");
      if (failed)
         return 0.0;
      return mathFunction(f, x);
   }
   if (f == F_ABS)
      return x < 0.0 ? 0.0 - x : x;
   if (f == F_INT)
   {
      // a float this large has no decimals (and may not fit in an int)
      if (x > 8000000.0 || x < -8000000.0)
         return x;
      return (float)(floorOf(x));
   }
   if (f == F_SGN)
   {
      if (x > 0.0)
         return 1.0;
      if (x < 0.0)
         return -1.0;
      return 0.0;
   }
   seed = seed * 1664525 + 1013904223;
   return (float)(seed >> 8) / 16777216.0;
}

void pushString(char *s)
{
   if (ssp == STRING_STACK)
   {
      fail("string expression too long");
      return;
   }
   copy(&sst[ssp * STR], s);
   ssp++;
}

// a quoted string, or a DATA item, of the program
void pushSource(int at, int quote)
{
   if (ssp == STRING_STACK)
   {
      fail("string expression too long");
      return;
   }
   int d = ssp * STR;
   int n = 0;
   while (n < STR - 1 && src[at + n] != 0 && src[at + n] != quote && (quote == 34 || src[at + n] != ':'))
   {
      sst[d + n] = src[at + n];
      n++;
   }
   sst[d + n] = 0;
   ssp++;
}

void stringFunction(int f)
{
   if (f == S_CHR || f == S_STR)
   {
      sp--;
      if (ssp == STRING_STACK)
      {
         fail("string expression too long");
         return;
      }
      int d = ssp * STR;
      if (f == S_CHR)
      {
         sst[d] = floorOf(st[sp]);
         sst[d + 1] = 0;
      }
      else
         formatNumber(st[sp], &sst[d]);
      ssp++;
      return;
   }
   int d = (ssp - 1) * STR;
   if (f == S_LEN || f == S_ASC || f == S_VAL)
   {
      ssp--;
      if (f == S_LEN)
         st[sp] = (float)(length(&sst[d]));
      else if (f == S_ASC)
         st[sp] = (float)(sst[d]);
      else
         st[sp] = toNumber(&sst[d]);
      sp++;
      return;
   }
   sp--;
   int n = floorOf(st[sp]);
   if (f == S_LEFT)
      slice(&sst[d], 0, n);
   else if (f == S_RIGHT)
      slice(&sst[d], length(&sst[d]) - n, n);
   else
   {
      sp--;
      slice(&sst[d], floorOf(st[sp]) - 1, n);
   }
}

void printNumber(float x)
{
   // at the end of the string stack: nothing else is being computed
   if (x >= 0.0)
      out(' ');
   formatNumber(x, &sst[(STRING_STACK - 1) * STR]);
   print(&sst[(STRING_STACK - 1) * STR]);
   out(' ');
}

bool readLine();

// the order of two strings: -1, 0 or 1
void compareStrings()
{
   ssp -= 2;
   int c = compare(&sst[ssp * STR], &sst[(ssp + 1) * STR]);
   if (c < 0)
      c = -1;
   if (c > 0)
      c = 1;
   st[sp] = (float)(c);
   sp++;
}

void readData(int op)
{
   if (dataNext == nData)
   {
      fail("out of DATA");
      return;
   }
   int at = dataAt[dataNext];
   dataNext++;
   if (op == RDNUM)
   {
      st[sp] = toNumber(&src[at]);
      sp++;
   }
   else if (src[at] == 34)
      pushSource(at + 1, 34);
   else
      pushSource(at, ',');
}

// the operations that take time or print
void slow(int op)
{
   switch (op)
   {
   case PNUM:
      sp--;
      printNumber(st[sp]);
      break;
   case PSTR:
      ssp--;
      print(&sst[ssp * STR]);
      break;
   case PNL:
      newLine();
      break;
   case PTAB:
      sp--;
      while (column < (int)(st[sp]))
         out(' ');
      break;
   case PZONE:
      do
         out(' ');
      while (column % 14 != 0);
      break;
   case SLIT:
      pushSource(code[pc], 34);
      pc++;
      break;
   case SVAR:
      pushString(&strVar[code[pc]]);
      pc++;
      break;
   case SSTORE:
      ssp--;
      copy(&strVar[code[pc]], &sst[ssp * STR]);
      pc++;
      break;
   case SADD:
      ssp--;
      append(&sst[(ssp - 1) * STR], &sst[ssp * STR]);
      break;
   case SCMP:
      compareStrings();
      break;
   case SFUNC:
      stringFunction(code[pc]);
      pc++;
      break;
   case INNUM:
   case INSTR:
      out('?');
      out(' ');
      if (!readLine())
      {
         fail("break");
         return;
      }
      if (op == INSTR)
         pushString(input);
      else
      {
         st[sp] = toNumber(input);
         sp++;
      }
      break;
   case RDNUM:
   case RDSTR:
      readData(op);
      break;
   case RESTORE:
      dataNext = 0;
      break;
   case RAND:
      sp--;
      seed = (int)(st[sp]) + 12345;
      break;
   case CLS:
      out(27);
      print("[2J");
      out(27);
      print("[H");
      column = 0;
      break;
   default:
      fail("bad code");
   }
}

// Runs code[] until END, an error or Ctrl-C. The frequent operations come
// first: a switch tests its cases one after the other.
void execute()
{
   int tick = 0;
   sp = 0;
   ssp = 0;
   gsp = 0;
   pc = 0;
   while (!failed)
   {
      int op = code[pc];
      pc++;
      if (op < JZ)
      {
         if (sp > STACK - 2)
         {
            fail("expression too long");
            return;
         }
         switch (op)
         {
         case VAR:
            st[sp] = symVal[code[pc]];
            sp++;
            pc++;
            break;
         case INT:
            st[sp] = code[pc];
            sp++;
            pc++;
            break;
         case STORE:
            sp--;
            symVal[code[pc]] = st[sp];
            pc++;
            break;
         case ADD:
            sp--;
            st[sp - 1] += st[sp];
            break;
         case SUB:
            sp--;
            st[sp - 1] -= st[sp];
            break;
         case MUL:
            sp--;
            st[sp - 1] *= st[sp];
            break;
         case LOAD1:
            st[sp - 1] = pool[element(code[pc], sp - 1, 1)];
            pc++;
            break;
         default:             // NUM
            st[sp] = consts[code[pc]];
            sp++;
            pc++;
         }
      }
      else if (op < NEXT)
      {
         sp--;
         switch (op)
         {
         case JZ:
            if (st[sp] == 0.0)
               pc = code[pc];
            else
               pc++;
            break;
         case LT:
            st[sp - 1] = st[sp - 1] < st[sp] ? -1.0 : 0.0;
            break;
         case GT:
            st[sp - 1] = st[sp - 1] > st[sp] ? -1.0 : 0.0;
            break;
         case EQ:
            st[sp - 1] = st[sp - 1] == st[sp] ? -1.0 : 0.0;
            break;
         case LE:
            st[sp - 1] = st[sp - 1] <= st[sp] ? -1.0 : 0.0;
            break;
         case GE:
            st[sp - 1] = st[sp - 1] >= st[sp] ? -1.0 : 0.0;
            break;
         case NE:
            st[sp - 1] = st[sp - 1] != st[sp] ? -1.0 : 0.0;
            break;
         default:             // JMP
            sp++;
            pc = code[pc];
            tick++;
         }
      }
      else if (op < LOAD2)
      {
         switch (op)
         {
         case NEXT:
         {
            int s = code[pc];
            int l = code[pc + 1];
            float v = symVal[s] + loopStep[l];
            symVal[s] = v;
            tick++;
            if (loopStep[l] >= 0.0 ? v <= loopLimit[l] : v >= loopLimit[l])
               pc = code[pc + 2];
            else
               pc += 3;
            break;
         }
         case STORE1:
            sp -= 2;
            pool[element(code[pc], sp, 1)] = st[sp + 1];
            pc++;
            break;
         case DIV:
            sp--;
            if (st[sp] == 0.0)
               fail("division by zero");
            else
               st[sp - 1] = st[sp - 1] / st[sp];
            break;
         case MOD:
            sp--;
            if (floorOf(st[sp]) == 0)
               fail("division by zero");
            else
               st[sp - 1] = floorOf(st[sp - 1]) % floorOf(st[sp]);
            break;
         case FOR:
         {
            int l = code[pc + 1];
            sp -= 2;
            loopLimit[l] = st[sp];
            loopStep[l] = st[sp + 1];
            float v = symVal[code[pc]];
            if (loopStep[l] >= 0.0 ? v <= loopLimit[l] : v >= loopLimit[l])
               pc += 3;
            else
               pc = code[pc + 2];
            break;
         }
         case AND:
            sp--;
            st[sp - 1] = floorOf(st[sp - 1]) & floorOf(st[sp]);
            break;
         case OR:
            sp--;
            st[sp - 1] = floorOf(st[sp - 1]) | floorOf(st[sp]);
            break;
         default:             // NEG
            st[sp - 1] = 0.0 - st[sp - 1];
         }
      }
      else if (op < PNUM)
      {
         switch (op)
         {
         case LOAD2:
            sp--;
            st[sp - 1] = pool[element(code[pc], sp - 1, 2)];
            pc++;
            break;
         case STORE2:
            sp -= 3;
            pool[element(code[pc], sp, 2)] = st[sp + 2];
            pc++;
            break;
         case GOSUB:
            if (gsp == MAX_GOSUB)
               fail("too many GOSUB");
            else
            {
               gosub[gsp] = pc + 1;
               gsp++;
               pc = code[pc];
            }
            tick++;
            break;
         case RETURN:
            if (gsp == 0)
               fail("RETURN without GOSUB");
            else
            {
               gsp--;
               pc = gosub[gsp];
            }
            break;
         case POW:
            sp--;
            st[sp - 1] = power(st[sp - 1], st[sp]);
            break;
         case NOT:
            st[sp - 1] = -1 - floorOf(st[sp - 1]);
            break;
         case FUNC:
            if (code[pc] == F_TIMER && sp < STACK)
            {
               st[sp] = timer();
               sp++;
            }
            else
               st[sp - 1] = function(code[pc], st[sp - 1]);
            pc++;
            break;
         default:             // DIM
            dimArray(code[pc], code[pc + 1]);
            pc += 2;
         }
      }
      else if (op == END)
         return;
      else if (op == ON)
      {
         sp--;
         int n = code[pc];
         int k = floorOf(st[sp]);
         if (k >= 1 && k <= n)
         {
            if (code[pc + 1] == 1)
            {
               if (gsp == MAX_GOSUB)
                  fail("too many GOSUB");
               else
               {
                  gosub[gsp] = pc + 2 + n;
                  gsp++;
               }
            }
            pc = code[pc + 1 + k];
         }
         else
            pc += 2 + n;
      }
      else
      {
         if (sp > STACK - 2)
            fail("expression too long");
         else
            slow(op);
      }
      if (tick > 2000)
      {
         tick = 0;
         if (breakKey() == 1)
            fail("break");
      }
   }
}

// ---------------------------------------------------------------- the prompt

// A line typed, in input; false for Ctrl-C
bool readLine()
{
   int n = 0;
   while (true)
   {
      int c = readChar();
      if (c == 13 || c == 10)
      {
         if (c == 10 && n == 0 && lastKey == 13)
         {
            lastKey = 0;      // the second character of an end of line
            continue;
         }
         lastKey = c;
         newLine();
         input[n] = 0;
         return true;
      }
      lastKey = c;
      if (c == 3)
      {
         newLine();
         input[0] = 0;
         return false;
      }
      if (c == 8 || c == 127)
      {
         if (n > 0)
         {
            n--;
            out(8);
            out(' ');
            out(8);
            column -= 4;
         }
      }
      else if (c >= 32 && c < 127 && n < 126)
      {
         input[n] = c;
         n++;
         out(c);
      }
   }
}

void removeLine(int l)
{
   // its text goes too, so that src only holds the program
   int at = lineAt[l];
   int n = length(&src[at]) + 1;
   for (int i = at; i + n < srcEnd; i++)
      src[i] = src[i + n];
   srcEnd -= n;
   for (int i = l; i < nLines - 1; i++)
   {
      lineNo[i] = lineNo[i + 1];
      lineAt[i] = lineAt[i + 1];
   }
   nLines--;
   for (int i = 0; i < nLines; i++)
   {
      if (lineAt[i] > at)
         lineAt[i] -= n;
   }
}

// the line in input from character `at0`, as line `no`
void storeLine(int no, int at0)
{
   int old = findLine(no);
   if (old >= 0)
      removeLine(old);
   while (input[at0] == ' ')
      at0++;
   if (input[at0] == 0)
      return;
   int n = length(&input[at0]);
   if (nLines == MAX_LINES || srcEnd + n + 130 > SRC_SIZE)
   {
      say("program too long");
      return;
   }
   int at = nLines;
   while (at > 0 && lineNo[at - 1] > no)
   {
      lineNo[at] = lineNo[at - 1];
      lineAt[at] = lineAt[at - 1];
      at--;
   }
   lineNo[at] = no;
   lineAt[at] = srcEnd;
   nLines++;
   for (int i = 0; i <= n; i++)
      src[srcEnd + i] = input[at0 + i];
   srcEnd += n + 1;
}

// the typed text, copied after the program, ready to be read at p
void immediate()
{
   int i = 0;
   while (input[i] != 0)
   {
      src[srcEnd + i] = input[i];
      i++;
   }
   src[srcEnd + i] = 0;
   p = srcEnd;
}

void list()
{
   int first = 0;
   int last = 999999;
   spaces();
   if (isDigit(src[p]))
   {
      first = (int)(toNumber(&src[p]));
      last = first;
      p += numberEnd;
   }
   if (next('-'))
   {
      last = 999999;
      spaces();
      if (isDigit(src[p]))
         last = (int)(toNumber(&src[p]));
   }
   for (int i = 0; i < nLines; i++)
   {
      if (lineNo[i] >= first && lineNo[i] <= last)
      {
         printInt(lineNo[i]);
         out(' ');
         print(&src[lineAt[i]]);
         newLine();
      }
   }
}

// the error, and its line if it has one
void report(int line)
{
   if (!failed)
      return;
   if (column > 0 && line >= 0)
      newLine();
   print(error);
   if (line >= 0)
   {
      print(" in line ");
      printInt(line);
   }
   newLine();
}

// the line the running program stopped at
int lineOf(int at)
{
   int l = -1;
   for (int i = 0; i < nLines; i++)
   {
      if (lineCode[i] < at)
         l = lineNo[i];
   }
   return l;
}

void run()
{
   startCompile();
   clearVariables();
   for (int i = 0; i < nLines; i++)
   {
      lineCode[i] = pc;
      compileLine(lineAt[i]);
      if (failed)
      {
         report(lineNo[i]);
         return;
      }
   }
   gen(END);
   if (nOpen > 0 && openKind[nOpen - 1] == 1)
      fail("FOR without NEXT");
   if (nOpen > 0)
      fail("WHILE without WEND");
   resolveLines();
   if (failed)
   {
      report(-1);
      return;
   }
   execute();
   report(lineOf(pc));
}

// a line without a number: run at once, the variables kept
void runNow()
{
   startCompile();
   compileLine(srcEnd);
   gen(END);
   if (nFix > 0)
      fail("only in a program");
   if (nOpen > 0)
      fail("loop not closed");
   if (!failed)
   {
      execute();
      if (column > 0)
         newLine();
   }
   report(-1);
}

void clearProgram()
{
   nLines = 0;
   srcEnd = 0;
   clearVariables();
}

void enterLine()
{
   int i = 0;
   while (input[i] == ' ')
      i++;
   if (isDigit(input[i]))
   {
      int no = (int)(toNumber(&input[i]));
      storeLine(no, i + numberEnd);
   }
}

void loadDemo(int n)
{
   clearProgram();
   int at = 0;
   int k = 0;
   int c = demoChar(n, 0);
   if (c == 0)
   {
      say("no such program");
      return;
   }
   while (c != 0)
   {
      if (c == 10)
      {
         input[k] = 0;
         enterLine();
         k = 0;
      }
      else if (k < 126)
      {
         input[k] = c;
         k++;
      }
      at++;
      c = demoChar(n, at);
   }
   // its title: the text of the first line
   if (nLines > 0)
   {
      print(&src[lineAt[0]]);
      newLine();
   }
}

void help()
{
   say("RUN  LIST [from-to]  NEW  LOAD n (1 to 8)  HELP  BYE      Ctrl-C or !: stop");
   say("PRINT a; b, c  INPUT a, b$  LET a = 1  DIM a(10), b(5, 5)");
   say("IF x THEN ... ELSE ...  FOR i = 1 TO 10 STEP 2 ... NEXT  WHILE x ... WEND");
   say("GOTO 100  GOSUB 100  RETURN  ON x GOTO 100, 200  READ a  DATA 1, 2  RESTORE");
   say("REM  CLS  RANDOMIZE n  END      several statements on a line: a = 1 : b = 2");
   say("+ - * / ^ MOD  = <> < > <= >=  AND OR NOT");
   say("SIN COS TAN ATN EXP LOG SQR ABS INT SGN RND(1) TIMER");
   say("a$ + b$  LEN ASC VAL CHR$ STR$ LEFT$(a$, n) RIGHT$ MID$(a$, from, n)  TAB(n)");
}

void main()
{
   say("BASIC - HELP for help");
   while (true)
   {
      print("> ");
      bool typed = readLine();
      immediate();
      spaces();
      if (!typed || src[p] == 0)
         continue;
      if (isDigit(src[p]))
         enterLine();
      else if (word("RUN"))
         run();
      else if (word("LIST"))
         list();
      else if (word("NEW"))
         clearProgram();
      else if (word("LOAD"))
      {
         spaces();
         loadDemo((int)(toNumber(&src[p])));
      }
      else if (word("HELP"))
         help();
      else if (word("BYE"))
         return;
      else
         runNow();
   }
}
