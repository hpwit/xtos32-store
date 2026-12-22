// XtOs32: asmparser2's examples/matouch/ShaderMandelbrot/ShaderMandelbrot.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - the 400 x 240 picture from xtScreen() (below) in place of setPixelsize(2): 2 x 2 pixels on 800 x 480, setResolution(W400x240) on the T-Deck
//   - swapColorBytes(1): the picture is byte-swapped RGB565, as on the sketch's panel
//   - XtOs32's own micros()
//   run shadermandelbrot.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// The Mandelbrot set drawn by a shader, zooming in over 500 frames, on the
// 800x480 RGB panel in 400x240 (see the README, "Shaders: a function for
// every pixel"). From the whole set it moves to the Elephant Valley, the
// cusp on its right, 20 times closer at the end, then starts again; the
// colours turn as it goes.
//
// A shader has no loop: the 32 steps of z = z * z + c are written one after
// the other. And it computes with 16-bit numbers (4096 is 1): that is what
// stops the zoom at 20 times. Deeper, neighbouring pixels would fall on the
// same point; that needs 32 bits, which the vector unit has no
// multiplication for (see examples/matouch/Mandelbrot for floats).
//
// Every 100 frames it prints how long a frame's 96000 pixels take:
//   BENCH shader mandelbrot: 52700 us a frame
//
// On a MaTouch 7" (ESP32-S3 with PSRAM): 52.6 ms a frame, whatever the
// picture. One pixel at a time, an ordinary script (whose loop stops as
// soon as a point escapes) takes 518 to 729 ms, for the same pixels
// (docs/shaders.md).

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
#define FRAMES 500

int left;                   // the real part at x = 0, 4096 is 1
int top;                    // the imaginary part at y = 0
int step;                   // from a pixel to the next, 4096 * 256 is 1
int t;                      // the frame, for the colours

// where frame f looks: from 3.2 wide around (-0.6, 0) at frame 0 to
// 0.16 wide around (0.2925, 0.0154) at the last
void place(int f)
{
   float k = f / (FRAMES - 1.0);
   float zoom = 1.0;
   for (int i = 0; i < f; i++)
   {
      zoom = zoom * 0.99402;               // 0.99402 ^ 499: 1/20
   }
   float width = 3.2 * zoom;
   float cx = -0.6 + (0.2925 + 0.6) * (1.0 - zoom) / 0.95;
   float cy = 0.0154 * (1.0 - zoom) / 0.95;
   float s = width / W;
   step = s * 4096.0 * 256.0;
   left = (cx - s * (W / 2)) * 4096.0;
   top = (cy - s * (H / 2)) * 4096.0;
   t = f;
}

shader uint16_t mandel(vint16 x, int y)
{
   int ci0 = top + ((y * step) >> 8);       // once per row
   vint16 ci = ci0;
   vint16 cr = left + (x * step >> 8);
   vint16 zr = cr;                          // the first step: z = c
   vint16 zi = ci;
   vint16 zr2 = 0;
   vint16 zi2 = 0;
   vint16 live = 0 - 1;                     // all ones: not escaped yet
   vint16 count = 0;
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);
   zr2 = zr * zr >> 12;
   zi2 = zi * zi >> 12;
   live = live & ((zr2 + zi2) < 16000);
   count = count - live;
   zi = clamp((zr * zi >> 11) + ci, -8191, 8191);
   zr = clamp(zr2 - zi2 + cr, -8191, 8191);

   // the colour from the number of steps before escaping; black inside
   vint16 h = count * 36 + t * 4;
   vrgb c = rgb(128 + vsin(h), 128 + vsin(h + 341), 128 + vsin(h + 683));
   c = c * vmin(count * 24 + 64, 256) >> 8; // darker for the points that escape at once
   return rgb565swap(sel(live == 0, c, rgb(0, 0, 0)));
}

int main()
{
   swapColorBytes(1);
   if (xtScreen() == 0)
      return 0;
   uint32_t spent = 0;
   int f = 0;
   int n = 0;
   while (true)
   {
      place(f);
      uint32_t t0 = micros();
      // a row of the picture is 800 pixels apart from the next in led16,
      // whatever the pixel size: one row at a time, each to its place
      for (int y = 0; y < H; y++)
      {
         shadeRows(&led16[y * stride], W, y, y + 1, mandel);
      }
      spent = spent + (micros() - t0);
      show16();
      f = (f + 1) % FRAMES;
      n = n + 1;
      if (n % 100 == 0)
      {
         printfln("BENCH shader mandelbrot: %d us a frame", spent / 100);
         spent = 0;
      }
   }
}
