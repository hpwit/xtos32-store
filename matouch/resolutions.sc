// XtOs32: asmparser2's examples/matouch/Resolutions/Resolutions.ino, adapted
//   - XtOs32's setResolution() takes its M800x480... numbers (the sketch bound
//     structures): showResolution() is given the number and the pixel's size
//   - the sixth mode, 266x480 (each pixel 3 x 1), is not XtOs32's: W400x240
//     takes its place (400 x 240, each pixel 1 x 1: in the middle of an
//     800 x 480 panel, scaled down to the T-Deck's 320 x 240)
//   - the text with drawText()/drawNumber() (the sketch's setCursor() and
//     printf() on the panel), tprintln() is printfln(); the size written is
//     the one XtOs32 gives (on the T-Deck M800x480 is 320 x 240, M400x240
//     160 x 120...)
//   - Escape ends the script; otherwise it starts again, as the sketch's loop()
//   run resolutions.sc [SECONDS]        (Ctrl+C ends it)
//
// The sketch's own description:
// The six resolutions of the 800x480 RGB panel, one after the other: the
// script examples/asm/resolutions.sc of SolarOS, run from a sketch. Each
// frame draws a rainbow, a 50 x 50 sun bouncing around and the resolution
// in the top left corner; the lower the resolution, the bigger and blockier
// they get on the panel.
//
//   800x480  each pixel 1 x 1   (pixel_size 1)
//   400x240             2 x 2   (2)
//   266x160             3 x 3   (3)
//   200x120             4 x 4   (4)
//   160x96              5 x 5   (5)
//   266x480             3 x 1   (6)       XtOs32: W400x240, 1 x 1 in a window
//
// 2 seconds each (SECONDS below); with a USB keyboard, any key goes to the
// next one and Escape stops. Then it starts again.

// ===== XtOs32 shim: what the sketch bound =====
// the number of digits of n (n >= 0): where the text goes on after it
int digits(int n)
{
   int d = 1;
   while (n >= 10)
   {
      n = n / 10;
      d++;
   }
   return d;
}

// the sketch's printf("%d x %d\n", ...) at (2, 2): a character is 12 pixels
// wide, 14 high, at textSize(1); y is the text's baseline
void writeSize(int x, int y, int a, int b, char *between)
{
   drawNumber(x, y, a);
   int x2 = x + 12 * digits(a);
   drawText(x2, y, between);
   drawNumber(x2 + 12 * 3, y, b);
}

// ===== the sketch's script =====
uint16_t img[2500];      // the 50 x 50 image, row by row; 0 is transparent
uint16_t row[800];       // one rainbow row, copied down the screen

// builds the sun: a disc shaded from yellow to orange, and 12 rays
void makeImage()
{
   for (int y = 0; y < 50; y++)
   {
      for (int x = 0; x < 50; x++)
      {
         int dx = x - 25;
         int dy = y - 25;
         int d2 = dx * dx + dy * dy;
         uint16_t c = 0;
         if (d2 <= 13 * 13)
            c = hsv2(20 + (d2 * 20) / 169, 255, 255);   // yellow core to orange edge
         else if (d2 <= 24 * 24)
         {
            float fy = dy;                              // atan2 takes floats
            float fx = dx;
            float a = atan2(fy, fx) * 12.0 / 6.2832;    // 12 rays
            int whole = a;                              // no casts: an int keeps the whole part
            float f = a - whole;
            if (f < 0)
               f = f + 1.0;
            if (f < 0.25 || f > 0.75)
               c = hsv2(28, 255, 255);
         }
         img[y * 50 + x] = c;
      }
   }
}

void drawImage(int px, int py)
{
   for (int y = 0; y < 50; y++)
   {
      int sy = py + y;
      if (sy >= 0 && sy < height)
      {
         for (int x = 0; x < 50; x++)
         {
            int sx = px + x;
            uint16_t c = img[y * 50 + x];
            if (c != 0 && sx >= 0 && sx < width)
               display[sy * stride + sx] = c;
         }
      }
   }
}

void drawFrame(int t, int px, int py, int divx, int divy)
{
   // every pixel is redrawn below: no clear(), which would write the whole
   // frame buffer once more (768 KB at 800 x 480) and slow everything down
   for (int x = 0; x < width; x++)
      row[x] = hsv2((x * 255) / width + t, 255, 110);
   for (int y = 0; y < height; y++)
      for (int x = 0; x < width; x++)
         display[y * stride + x] = row[x];
   drawImage(px, py);
   writeSize(2, 16, width, height, " x ");    // the text at the top left
   drawText(2, 34, "pixel");
   writeSize(2 + 12 * 6, 34, divx, divy, "x");
   updateDisplay();
}

// shows one resolution for `seconds`; false when Escape was pressed
bool showResolution(int r, int divx, int divy, int seconds)
{
   setResolution(r);
   printfln("%d x %d   (each pixel %d x %d)", width, height, divx, divy);
   int w = width;                             // XtOs32: as ints (the sun may be larger
   int h = height;                            // than the T-Deck's 64 x 48 at pixel size 5)
   int px = (w - 50) / 2;
   int py = (h - 50) / 2;
   int vx = 1;
   int vy = 1;
   uint32_t start = millis();
   int t = 0;
   while (millis() - start < seconds * 1000)
   {
      drawFrame(t, px, py, divx, divy);
      t = t + 3;
      px = px + vx;
      py = py + vy;
      if (px < 0 || px + 50 > w)
         vx = -vx;
      if (py < 0 || py + 50 > h)
         vy = -vy;
      int k = readKey();
      if (k == 27)
         return false;
      if (k > 0 && k < 128)
         return true;
   }
   return true;
}

// the sketch's main(int seconds); false when Escape was pressed
bool resolutions(int seconds)
{
   if (!showResolution(M800x480, 1, 1, seconds)) return false;
   if (!showResolution(M400x240, 2, 2, seconds)) return false;
   if (!showResolution(M266x160, 3, 3, seconds)) return false;
   if (!showResolution(M200x120, 4, 4, seconds)) return false;
   if (!showResolution(M160x96, 5, 5, seconds)) return false;
   if (!showResolution(W400x240, 1, 1, seconds)) return false;
   return true;
}

// XtOs32: run resolutions.sc [SECONDS], 2 seconds each when not given; over
// and over (the sketch's loop()) until Escape
int main()
{
   int seconds = 2;
   if (argc > 0)
      seconds = arg(0);
   if (seconds < 1)
      seconds = 2;
   enableGraphicMode();
   textColor(255, 255, 255);
   textSize(1);
   makeImage();
   while (resolutions(seconds))
      delay(500);
   return 0;
}
