// XtOs32: asmparser2's examples/ScriptPrintf/ScriptPrintf.ino, adapted
// (nothing to change: the sketch only called main(); printf() and
// printfln() write to XtOs32's terminal).      run scriptprintf.sc

void main()
{
   printfln("ESPLiveScript2 says hello!");

   for (int i = 1; i <= 5; i++)
   {
      printfln("square of %d is %d", i, i * i);
   }

   printf("done.");
   printfln("");
}
