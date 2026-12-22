// XtOs32: asmparser2's examples/SimpleScript/SimpleScript.ino, adapted: the
// sketch ran the (empty) main(), then called fact(6) from C++ and printed
// the result; main() does that call now.      run simplescript.sc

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
   printfln("fact(6) = %d", fact(6));
}
