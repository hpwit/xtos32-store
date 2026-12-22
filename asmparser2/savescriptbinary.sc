// XtOs32: asmparser2's examples/SaveScriptBinary/SaveScriptBinary.ino,
// adapted: the sketch compiled the script to a binary and saved it to
// /script.bin, for LoadScriptBinary.ino to load (binding key_char and
// report() itself) and call keyboard() with key_char 0 to 5. On XtOs32:
//      cc savescriptbinary.sc        (writes savescriptbinary.bin)
//      run savescriptbinary.bin      (runs it, no compiling)
// key_char and report() were the loading sketch's: they are the script's
// now, and main() makes the loading sketch's six calls.

int key_char;

void report(int c)
{
   printfln("script reported: %d", c);
}

int keyboard()
{
   int c;
   c = key_char + 1;
   report(c);
   return c;
}

void main()
{
   // (what LoadScriptBinary.ino did with the binary)
   for (int n = 0; n <= 5; n++)
   {
      key_char = n;
      int result = keyboard();
      printfln("key_char=%d -> keyboard() returned %d", n, result);
   }
}
