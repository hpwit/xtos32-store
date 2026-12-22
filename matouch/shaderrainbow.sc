// XtOs32: asmparser2's examples/matouch/ShaderRainbow/ShaderRainbow.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - swapColorBytes(1) and setPixelSize(1) first: the whole screen, byte-swapped RGB565 as rgb565swap() gives and
//   -   as XtOs32's hsv2() then gives too (the check compares the two); XtOs32's own micros()
//   run shaderrainbow.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// The classical rainbow as a shader, on the 800x480 RGB panel: every pixel
// is hsv2(x + y + i, 255, 255), and i goes up by 1 each frame, computed 8
// pixels at a time with the ESP32-S3's PIE instructions (docs/shaders.md).
// examples/matouch/RainbowPixel draws the same picture one pixel at a time.
//
// hsv2() is FastLED's rainbow HSV on an 8-bit hue, then RGB565: with
// saturation and value at 255 the colour only depends on the hue,
// (x + y + i) & 255. A shader can't call hsv2(), so two tables of 256 hold
// its red and green (packed in one number) and its blue, computed once with
// FastLED's integer arithmetic; rgb565swap() then packs the pixel as hsv2()
// does. Before it starts, the script checks its picture against hsv2(),
// pixel by pixel:
//   CHECK rainbow shader: 0 pixels differ from hsv2()
// then every 100 frames it prints how long a frame's 384000 pixels take:
//   BENCH shader: ... us a frame

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// ===== the sketch's script =====
s_int rgTab[256];            // red + green * 256 (as 16 bits) for each hue
s_int bTab[256];             // blue
int i;                       // goes up by 1 each frame

// FastLED's hsv2rgb_rainbow(hue, 255, 255), as SolarOS's hsv2() computes it
void tables()
{
   for (int h = 0; h < 256; h++)
   {
      int offset8 = (h & 31) * 8;
      int third = (offset8 * 86) >> 8;        // scale8(offset8, 85)
      int twothirds = (offset8 * 171) >> 8;   // scale8(offset8, 170)
      int r = 0;
      int g = 0;
      int b = 0;
      int section = h >> 5;
      if (section == 0)
      {
         r = 255 - third;
         g = third;
      }
      if (section == 1)
      {
         r = 171;
         g = 85 + third;
      }
      if (section == 2)
      {
         r = 171 - twothirds;
         g = 170 + third;
      }
      if (section == 3)
      {
         g = 255 - third;
         b = third;
      }
      if (section == 4)
      {
         g = 171 - twothirds;
         b = 85 + twothirds;
      }
      if (section == 5)
      {
         r = third;
         b = 255 - third;
      }
      if (section == 6)
      {
         r = 85 + third;
         b = 171 - third;
      }
      if (section == 7)
      {
         r = 170 + third;
         b = 85 - third;
      }
      int rg = r + g * 256;
      if (rg > 32767)
      {
         rg = rg - 65536;     // the same 16 bits in an s_int
      }
      rgTab[h] = rg;
      bTab[h] = b;
   }
}

shader uint16_t rainbow(vint16 x, int y)
{
   vint16 hue = (x + ((y + i) & 255)) & 255;
   vint16 rg = lut(rgTab, hue);
   return rgb565swap(rgb(rg & 255, (rg >> 8) & 255, lut(bTab, hue)));
}

void draw()
{
   for (int y = 0; y < height; y++)
   {
      shadeRows(&led16[y * stride], width, y, y + 1, rainbow);
   }
}

int main()
{
   swapColorBytes(1);
   setPixelSize(1);
   tables();

   // the shader's picture against hsv2(), for a few values of i
   int wrong = 0;
   for (i = 0; i < 256; i = i + 85)
   {
      draw();
      for (int y = 0; y < height; y++)
      {
         for (int x = 0; x < width; x++)
         {
            if (led16[y * stride + x] != hsv2(x + y + i, 255, 255))
            {
               wrong = wrong + 1;
            }
         }
      }
   }
   printfln("CHECK rainbow shader: %d pixels differ from hsv2()", wrong);

   uint32_t spent = 0;
   i = 0;
   while (true)
   {
      uint32_t t0 = micros();
      draw();
      spent = spent + (micros() - t0);
      show16();
      i = i + 1;
      if (i % 100 == 0)
      {
         printfln("BENCH shader: %d us a frame", spent / 100);
         spent = 0;
      }
   }
}
