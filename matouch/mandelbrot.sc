// XtOs32: asmparser2's examples/matouch/Mandelbrot/Mandelbrot.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - swapColorBytes(1) first; setPixelsize() and hsv2() are XtOs32's own (the same as the sketch's):
//   -   800 x 480 on the MaTouch, 320 x 240 on the T-Deck (setPixelsize(2) to 4 in main() for faster frames)
//   run mandelbrot.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// A Mandelbrot zoom on the 800x480 RGB panel, drawn by an ESPLiveScript
// script straight into the frame buffer (led16), one frame per show16().
// The script zooms towards a point on the edge of the set and starts over
// after 300 frames. setPixelsize(1), in the script, draws every pixel of
// the 800x480 screen; 2, 3 or 4 make bigger cells, and faster frames.

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// ===== the sketch's script =====
#define MAXITER 64

int main()
{
   swapColorBytes(1);
   setPixelsize(1);   // one pixel per cell: the full 800x480 (2, 3, 4: bigger cells, faster)
   printfln("width:%d height:%d", width, height);
   while (true)
   {
      float scale = 3.0 / width;          // the width of a cell in the plane
      for (int frame = 0; frame < 300; frame++)
      {
         float left = -0.743643887 - scale * width / 2;
         float top = 0.131825904 - scale * height / 2;
         for (int y = 0; y < height; y++)
         {
            float ci = top + y * scale;
            for (int x = 0; x < width; x++)
            {
               float cr = left + x * scale;
               float zr = 0.0;
               float zi = 0.0;
               float zr2 = 0.0;
               float zi2 = 0.0;
               int iter = 0;
               while (iter < MAXITER && zr2 + zi2 <= 4.0)
               {
                  zi = 2.0 * zr * zi + ci;
                  zr = zr2 - zi2 + cr;
                  zr2 = zr * zr;
                  zi2 = zi * zi;
                  iter++;
               }
               if (iter == MAXITER)
                  led16[y * stride + x] = 0;
               else
                  led16[y * stride + x] = hsv2((iter * 8 + frame) % 256, 255, 255);
            }
         }
         show16();
         scale = scale * 0.96;             // zoom in by 4% each frame
      }
   }
}
