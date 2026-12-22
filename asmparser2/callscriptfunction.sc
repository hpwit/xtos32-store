// XtOs32: asmparser2's examples/CallScriptFunction/CallScriptFunction.ino,
// adapted: the sketch called the script's fibonacci() from C++ for n = 0 to
// 10 and printed each result; main() does those calls now.
//      run callscriptfunction.sc

int fibonacci(int n)
{
   int a;
   a = 0;
   int b;
   b = 1;
   int i;
   for (i = 0; i < n; i++)
   {
      int t;
      t = a + b;
      a = b;
      b = t;
   }
   return a;
}

void main()
{
   // (what the sketch did from C++, with execute("fibonacci", args, 1, &result))
   for (int n = 0; n <= 10; n++)
      printfln("fibonacci(%d) = %d", n, fibonacci(n));
}
