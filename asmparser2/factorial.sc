// XtOs32: asmparser2's examples/Factorial/Factorial.ino, adapted: the sketch
// called the script's fact() from C++ with 5, 6 and 7 and printed the
// results; main() does it now.      run factorial.sc

int fact(int h)
{
   if (h == 1)
   {
      return 1;
   }
   return h * fact(h - 1);
}

void main()
{
   for (int n = 5; n <= 7; n++)
      printfln("factorial of %d is %d", n, fact(n));
}
