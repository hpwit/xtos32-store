// XtOs32: asmparser2's examples/CompileErrors/CompileErrors.ino, its first
// script ("undefinedVariable"), adapted (only this header added).
// This one is meant to fail: `check compileerrors_1.sc` shows the error
// report (line 10: b is used without being declared), as the sketch's
// showCompileError() did. `run compileerrors_1.sc` shows it too.

void main()
{
   int a = 3;
   b = a + 1;
   printfln("b = %d", b);
}
