// XtOs32: asmparser2's examples/matouch/ShaderNeon/ShaderNeon.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - the 400 x 240 picture from xtScreen() (below) in place of setPixelsize(2): 2 x 2 pixels on 800 x 480, setResolution(W400x240) on the T-Deck
//   - swapColorBytes(1): the picture is byte-swapped RGB565, as on the sketch's panel
//   - XtOs32's own micros()
//   run shaderneon.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// A neon kaleidoscope drawn by a shader, on the 800x480 RGB panel in 400x240
// (see the README, "Shaders: a function for every pixel"): large rings,
// rings inside them and diamonds, mirrored four ways around the centre.
// They breathe, the colours run outward from blue to gold, and where the
// lines meet the saturating additions of the vector unit turn them white.
// 404 instructions for 8 pixels: the heaviest of the shader examples.
//
// Every 100 frames it prints how long a frame's 96000 pixels take:
//   BENCH shader neon: 31452 us a frame
//
// On a MaTouch 7" (ESP32-S3 with PSRAM): 31.5 ms a frame. The same picture
// computed one pixel at a time by an ordinary script takes 251.2 ms, and
// gives the same pixels (docs/shaders.md).

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// the sketch's 400 x 240 picture (its setPixelsize(2) on the 800 x 480
// panel): each pixel 2 x 2 on a panel of 800 x 480 or more; on a smaller one
// (the T-Deck's 320 x 240) setResolution(W400x240), 400 x 240 scaled down.
// 0 when there is no 400 x 240 frame to draw into
int xtScreen()
{
   setPixelSize(1);
   if (width >= 800 && height >= 480)
      setPixelSize(2);
   else
      setResolution(W400x240);
   clear();
   if (width < 400 || height < 240)
   {
      printfln("this needs a 400 x 240 picture, the screen gives %d x %d", width, height);
      return 0;
   }
   return 1;
}

// ===== the sketch's script =====
#define W 400
#define H 240

s_int glow[256];            // the light of a line at a distance: a bright core, then a halo
int t;                      // the time, 0 to 1023

void setup()
{
   for (int i = 0; i < 256; i++)
   {
      glow[i] = 255 * 300 / (300 + i * i);
   }
}

shader uint16_t neon(vint16 x, int y)
{
   // ---- once per row: the same above and below the middle row
   int ay = y - (H / 2);
   if (ay < 0)
   {
      ay = 0 - ay;
   }
   int v = ((ay + 32) & 63) - 32;              // in a cell of 64 x 64, one centred on the picture
   int w = ((ay + 16) & 31) - 16;              // in a quarter of the cell
   int aw = w;
   if (aw < 0)
   {
      aw = 0 - aw;
   }
   int band = ((ay + 16) >> 5) * 64;                  // which quarter cell, for the colours
   int bigBand = ((ay + 32) >> 6) * 128;              // which cell
   int ay2 = (ay * ay) >> 4;
   int edgeY = 16 - aw;                        // to the edge of the quarter cell

   // ---- 8 pixels at a time
   vint16 ax = vabs(x - (W / 2));              // mirrored left and right
   vint16 u = ((ax + 32) & 63) - 32;
   vint16 s = ((ax + 16) & 31) - 16;
   vint16 spot = ((ax + 16) >> 5) * 64 + band;        // which quarter cell, counted from the centre
   vint16 cell = ((ax + 32) >> 6) * 128 + bigBand;    // which cell

   // the large ring of each cell, its radius breathing between 18 and 26
   // (larger, its glow would be cut by the edge of the cell)
   vint16 r1 = 22 + (vsin(cell * 3 - t * 6) >> 5);
   vint16 e1 = vabs(u * u + v * v - r1 * r1) >> 3;
   vint16 g1 = lut(glow, clamp(e1, 0, 255));

   // a ring in each quarter cell, 5 to 13
   vint16 r2 = 9 + (vsin(spot * 5 + t * 10) >> 5);
   vint16 e2 = vabs(s * s + w * w - r2 * r2) >> 1;
   vint16 g2 = lut(glow, clamp(e2, 0, 255));

   // a diamond in each quarter cell
   vint16 r3 = 7 + (vsin(spot * 7 - t * 4) >> 5);
   vint16 e3 = vabs(vabs(s) + aw - r3) * 6;
   vint16 g3 = vmax(255 - e3 * 4, 0);
   g3 = g3 * g3 >> 8;

   // faint lines between the cells, as on a grid
   vint16 edge = vmin(16 - vabs(s), edgeY);
   vint16 g4 = vmax(40 - edge * 12, 0);

   // the colours: from blue to gold and back, running outward
   vint16 far = (ax * ax >> 4) + ay2;          // distance² / 16 from the centre
   vint16 k = 128 + vsin((far >> 3) - t * 4);
   vint16 k2 = 128 + vsin((far >> 2) + t * 6);
   vrgb c1 = lerp(rgb(0x3070FF), rgb(0xFFB030), k);
   vrgb c2 = lerp(rgb(0x40B8FF), rgb(0xD040FF), k2 >> 1);

   // brighter toward the edges of the picture
   vint16 lift = clamp(110 + (far >> 4), 110, 330);   // dark in the middle

   vrgb light = c1 * g1 >> 8;
   light = light + (c2 * g2 >> 8);
   light = light + (rgb(0xFFF0C0) * g3 >> 9);
   light = light + (rgb(0x3060FF) * g4 >> 8);
   light = light + rgb(0x060E20);             // the dark blue behind
   light = light * lift >> 8;
   vint16 core = (g1 * g1 >> 11) + (g2 * g2 >> 11);   // the white heart of the lines
   return rgb565swap(light + core);
}

int main()
{
   swapColorBytes(1);
   if (xtScreen() == 0)
      return 0;
   setup();
   uint32_t spent = 0;
   int n = 0;
   while (true)
   {
      t = (n * 4) & 1023;
      uint32_t t0 = micros();
      // a row of the picture is 800 pixels apart from the next in led16,
      // whatever the pixel size: one row at a time, each to its place
      for (int y = 0; y < H; y++)
      {
         shadeRows(&led16[y * stride], W, y, y + 1, neon);
      }
      spent = spent + (micros() - t0);
      show16();
      n = n + 1;
      if (n % 100 == 0)
      {
         printfln("BENCH shader neon: %d us a frame", spent / 100);
         spent = 0;
      }
   }
}
