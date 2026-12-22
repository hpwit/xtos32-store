// XtOs32: asmparser2's examples/matouch/ShaderRainbow888/ShaderRainbow888.ino, adapted
//   - show16() through the shim below; chsv() and show888(), the sketch's C functions, written in the shim
//   - swapColorBytes(1) and setPixelSize(1) first: the whole screen (800 x 480, or 320 x 240), byte-swapped RGB565
//   - XtOs32's own micros()
//   run shaderrainbow888.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// The rainbow of ShaderRainbow, as a shader that gives RGB888: 3 bytes a
// pixel, red, green, blue (docs/shaders.md, "Pictures of 3 bytes a pixel").
// Every pixel is FastLED's rainbow CHSV(x + y + i, 255, 255), and i goes up
// by 1 each frame, computed 8 pixels at a time with the ESP32-S3's PIE
// instructions into a uint8_t line of 800 x 3 bytes.
//
// A shader can't call CHSV, so two tables of 256 hold its red and green
// (packed in one number) and its blue, computed with FastLED's integer
// arithmetic; rgb888() writes the three bytes. Before it starts, the script
// checks every byte of its picture against CHSV, for a few values of i:
//   CHECK rainbow888 shader: 0 bytes differ from CHSV
// then every 100 frames it prints how long the shader takes for a frame's
// 384000 pixels (1152000 bytes):
//   BENCH shader rgb888: ... us a frame
//
// The MaTouch's panel takes RGB565: show888() stands in for the driver of an
// RGB888 display, turning each line into the panel's pixels (not counted in
// the time above).

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// chsv(h): FastLED's rainbow CHSV(h, 255, 255) as 0xRRGGBB (the sketch's,
// from FastLED; here hsv2rgb_rainbow written out, its scale8() as FastLED's)
int scale8(int i, int scale)
{
   return (i * (1 + scale)) >> 8;
}

int chsv(int hue)
{
   int h = hue & 255;
   int offset8 = (h & 31) << 3;
   int third = scale8(offset8, 85);
   int twothirds = scale8(offset8, 170);
   int r = 0;
   int g = 0;
   int b = 0;
   int section = h >> 5;
   if (section == 0)
   {
      r = 255 - third;
      g = third;
   }
   else if (section == 1)
   {
      r = 171;
      g = 85 + third;
   }
   else if (section == 2)
   {
      r = 171 - twothirds;
      g = 170 + third;
   }
   else if (section == 3)
   {
      g = 255 - third;
      b = third;
   }
   else if (section == 4)
   {
      g = 171 - twothirds;
      b = 85 + twothirds;
   }
   else if (section == 5)
   {
      r = third;
      b = 255 - third;
   }
   else if (section == 6)
   {
      r = 85 + third;
      b = 171 - third;
   }
   else
   {
      r = 170 + third;
      b = 85 - third;
   }
   return (r << 16) | (g << 8) | b;
}

// show888(line, y): a line of 3 bytes a pixel to row y of the screen, as
// RGB565 with its two bytes swapped (the sketch's stand-in for an RGB888
// display's driver; swapColorBytes(1) in main())
void show888(uint8_t *line, int y)
{
   if (y >= height)
      return;
   uint16_t *row = &display[y * stride];
   for (int x = 0; x < width; x++)
   {
      int p = 3 * x;
      int j = ((line[p] & 0xF8) << 8) | ((line[p + 1] & 0xFC) << 3) | (line[p + 2] >> 3);
      row[x] = ((j << 8) | (j >> 8)) & 0xFFFF;
   }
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

shader CRGB rainbow888(vint16 x, int y)
{
   vint16 hue = (x + ((y + i) & 255)) & 255;
   vint16 rg = lut(rgTab, hue);
   return rgb888(rgb(rg & 255, (rg >> 8) & 255, lut(bTab, hue)));
}

uint8_t line[800 * 3];       // one row, 3 bytes a pixel

int main()
{
   swapColorBytes(1);
   setPixelSize(1);
   tables();

   // every byte of the shader's rows against CHSV, for a few values of i
   int wrong = 0;
   for (i = 0; i < 256; i = i + 85)
   {
      for (int y = 0; y < height; y++)
      {
         shadeRows(line, width, y, y + 1, rainbow888);
         for (int x = 0; x < width; x++)
         {
            int c = chsv(x + y + i);
            if (line[3 * x] != ((c >> 16) & 255))
            {
               wrong = wrong + 1;
            }
            if (line[3 * x + 1] != ((c >> 8) & 255))
            {
               wrong = wrong + 1;
            }
            if (line[3 * x + 2] != (c & 255))
            {
               wrong = wrong + 1;
            }
         }
      }
   }
   printfln("CHECK rainbow888 shader: %d bytes differ from CHSV", wrong);

   uint32_t spent = 0;
   i = 0;
   while (true)
   {
      for (int y = 0; y < height; y++)
      {
         uint32_t t0 = micros();
         shadeRows(line, width, y, y + 1, rainbow888);
         spent = spent + (micros() - t0);
         show888(line, y);
      }
      show16();
      i = i + 1;
      if (i % 100 == 0)
      {
         printfln("BENCH shader rgb888: %d us a frame", spent / 100);
         spent = 0;
      }
   }
}
