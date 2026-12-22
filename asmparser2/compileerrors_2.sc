// XtOs32: asmparser2's examples/CompileErrors/CompileErrors.ino, its second
// script ("missingSemicolon"), adapted (only this header added).
// This one is meant to fail: `check compileerrors_2.sc` shows the error
// report (no ; after `int a = 3`, reported on line 10, the line after it), as the
// sketch's showCompileError() did. `run compileerrors_2.sc` shows it too.

void main()
{
   int a = 3
   a = a + 1;
   printfln("a = %d", a);
}
