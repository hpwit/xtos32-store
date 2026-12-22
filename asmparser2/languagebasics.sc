// XtOs32: asmparser2's examples/LanguageBasics/LanguageBasics.ino, adapted:
// the sketch ran the compiler step by step and printed its insides (the
// syntax tree, the variables, the functions, the generated assembly, the
// binary's size) before running the script; those are the C++ API's, so
// only the running is left. printnum() was the sketch's function: it is the
// script's now, printing what it printed.      run languagebasics.sc

void printnum(int n)
{
   printfln("printnum: %d", n);
}

void main()
{
   int a;
   int b;
   int sum;
   a = 3;
   b = 4;
   sum = a + b * 2;
   printnum(sum);

   int i;
   for (i = 0; i < 5; i++)
   {
      if (i < 2)
      {
         printnum(i);
      }
      else
      {
         printnum(i * 10);
      }
   }

   int w;
   w = 0;
   while (w < 3)
   {
      printnum(w);
      w = w + 1;
   }

   int t;
   t = (sum > 10) ? 1 : 0;
   printnum(t);
   printfln("********** done **********");
}
