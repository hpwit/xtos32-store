// XtOs32: asmparser2's examples/KeyboardCallback/KeyboardCallback.ino,
// adapted: the sketch put each character read on the serial line into the
// host variable key_char, called the script's keyboard() and printed
// "c -> C". XtOs32 does not call into a running script, so main() polls
// readKey() and does the same; key_char is the script's own variable now.
//      run keyboardcallback.sc      type letters; Esc leaves.

int key_char;

int keyboard()
{
   int c;
   c = key_char;
   if (c >= 97)
   {
      if (c <= 122)
      {
         c = c - 32;
      }
   }
   return c;
}

void main()
{
   printfln("type letters (Esc leaves)");
   while (true)
   {
      int k = readKey();
      if (k == 27)
         return;
      if (k > 0 && k < 127)
      {
         key_char = k;
         int result = keyboard();
         printfln("%c -> %c", key_char, result);
      }
      else
         delay(10);
   }
}
