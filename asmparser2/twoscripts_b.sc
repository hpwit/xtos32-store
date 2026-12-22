// XtOs32: asmparser2's examples/TwoScripts/TwoScripts.ino, its second
// script, adapted (only this header added). The sketch compiled and ran
// one script, freed it, then compiled and ran this one: on XtOs32 each is
// a file of its own, run one after the other.
//      run twoscripts_a.sc      then      run twoscripts_b.sc

void main()
{
   for (int i = 0; i < 3; i++)
   {
      printfln("script2 i:%d", i * i);
   }
}
