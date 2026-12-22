// XtOs32: asmparser2's examples/SafeMode/SafeMode.ino, adapted (only this
// header added). With safe_mode every array access is checked: here
// drawBar(5, 5) writes bars[-1, 5], so main() is stopped there and "all
// bars drawn" never comes. The sketch gave a callback (onScriptRuntimeError)
// that printed the array, the index and its size, then told main() had been
// stopped; on XtOs32 the run stops at the faulty access and the terminal
// says "safemode.sc: stopped by an error" (the library's own message, with
// the array and the index, goes to the board's serial console). Take
// safe_mode away to see the unchecked version write outside the array.
//      run safemode.sc

safe_mode
#define width 8
#define height 5

uint8_t bars[height, width];

void drawBar(int x, int h)
{
   for (int y = 0; y <= h; y++)
   {
      bars[height - 1 - y, x] = 1;
   }
}

void main()
{
   for (int x = 0; x < width; x++)
   {
      drawBar(x, x % (height + 1));
   }
   printfln("all bars drawn");
}
