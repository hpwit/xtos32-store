// XtOs32: asmparser2's examples/StructsAndHostBindings/StructsAndHostBindings.ino,
// adapted: the sketch bound a function println(int) ("script says: ...")
// and a variable brightness (100). XtOs32 has its own println() and
// brightness() (the screen's), so they are the script's own here, under the
// names printValue() and brightnessPercent (the sketch's C++ name). The
// sketch printed "done" after main(); main() does it now.
//      run structsandhostbindings.sc

int brightnessPercent = 100;

void printValue(int v)
{
   printfln("script says: %d", v);
}

struct pixel
{
   int r;
   int g;
   int b;
   void scale()
   {
      r = r * brightnessPercent / 100;
      g = g * brightnessPercent / 100;
      b = b * brightnessPercent / 100;
   }
};

pixel px;

void main()
{
   px.r = 255;
   px.g = 128;
   px.b = 0;
   px.scale();
   printValue(px.r);
   printfln("********** done **********");
}
