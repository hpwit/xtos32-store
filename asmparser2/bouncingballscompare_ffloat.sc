// XtOs32: asmparser2's examples/BouncingBallsCompare/BouncingBallsCompare.ino, adapted.
// The sketch's ffloat script (60 shaded balls on a 128x96 matrix, the sketch
// also has a float one): The matrix is a script array shown scaled to the
// screen by show(); hsv(h, s, v) is read hsvColor[hsv(h, s, v)] (a script
// function can't return a CRGB); FastLED CHSV colours as in the sketch. The
// script's main (one frame) is oneFrame(), and main shows frame after frame,
// printing the time a frame takes. width/height renamed
// LED_WIDTH/LED_HEIGHT, clear() is ledsClear().
//     run bouncingballscompare_ffloat.sc      (Ctrl+C ends it)
#define max_nb_balls 200
#define NUM_BALLS 60
#define rmax 12
#define rmin 4
#define LED_WIDTH 128
#define LED_HEIGHT 96
#define panel_width 128

// the host functions XtOs32 has too
external uint32_t rand(uint32_t mod);

// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest. A script function can't return
// a CRGB, so hsv(h, s, v) puts its colour in hsvColor[0] and returns 0: the
// sketch's `hsv(h, s, v)` reads `hsvColor[hsv(h, s, v)]` below.

CRGB leds[LED_WIDTH * LED_HEIGHT];

CRGB hsvColor[1];

// FastLED's CHSV (hsv2rgb_rainbow), as the sketch used it: XtOs32's hsv2()
// gives it as an RGB565 pixel, spread back here into red, green and blue
int hsv(int h, int s, int v)
{
   int c = hsv2(h, s, v);
   hsvColor[0] = CRGB((c >> 8) & 0xF8, (c >> 3) & 0xFC, (c << 3) & 0xF8);
   return 0;
}

// where the matrix goes on the screen, set by ledsScreen()
int ledScale;      // each LED shown ledScale x ledScale pixels
int ledStep;       // 1, or more when the matrix is larger than the screen
int ledCols;       // LEDs shown across and down
int ledRows;
int ledLeft;       // the matrix's top left corner on the screen
int ledTop;
int ledReport = 0;   // 1: show() prints the frame rate every 2 seconds
uint32_t ledFrames = 0;
uint32_t ledSince = 0;

// The graphic mode, its pixel size (setPixelSize) as large as the matrix
// allows (fewer pixels to write in show()), then the matrix centred, each
// LED a block of whole pixels. Panel sizes are read at run time.
void ledsScreen()
{
   enableGraphicMode();
   setPixelSize(1);
   int w = width;
   int h = height;
   int p = w / LED_WIDTH;
   if (h / LED_HEIGHT < p)
      p = h / LED_HEIGHT;
   if (p > 5)
      p = 5;
   if (p < 1)
      p = 1;
   setPixelSize(p);
   w = width;
   h = height;
   ledStep = 1;
   while ((LED_WIDTH + ledStep - 1) / ledStep > w || (LED_HEIGHT + ledStep - 1) / ledStep > h)
      ledStep++;
   ledCols = (LED_WIDTH + ledStep - 1) / ledStep;
   ledRows = (LED_HEIGHT + ledStep - 1) / ledStep;
   ledScale = w / ledCols;
   if (h / ledRows < ledScale)
      ledScale = h / ledRows;
   ledLeft = (w - ledCols * ledScale) / 2;
   ledTop = (h - ledRows * ledScale) / 2;
   ledSince = millis();
}

// the frame rate, every 2 seconds, as the sketch's show() printed it
void ledsCount()
{
   ledFrames++;
   uint32_t now = millis();
   if (ledReport && now - ledSince >= 2000)
   {
      printfln("show(): %d fps", ledFrames * 1000 / (now - ledSince));
      ledFrames = 0;
      ledSince = now;
   }
}

// the matrix to the screen: each LED's CRGB as an RGB565 pixel; with
// ledScale > 1, a row of blocks is written once, then copied down
void show()
{
   int s = ledScale;
   for (int y = 0; y < ledRows; y++)
   {
      uint16_t *row = &display[(ledTop + y * s) * stride + ledLeft];
      int ly = y * ledStep;
      for (int x = 0; x < ledCols; x++)
      {
         CRGB c = leds[ly * LED_WIDTH + x * ledStep];
         uint16_t pixel = ((c.red & 0xF8) << 8) | ((c.green & 0xFC) << 3) | (c.blue >> 3);
         if (s == 1)
            row[x] = pixel;
         else
            vfill16(&row[x * s], pixel, s);
      }
      for (int k = 1; k < s; k++)
         vcopy16(&row[k * stride], row, ledCols * s);
   }
   updateDisplay();
   ledsCount();
}

// the sketch's clear(): the LEDs off (XtOs32's clear() is the screen's)
void ledsClear()
{
   for (int i = 0; i < LED_WIDTH * LED_HEIGHT; i++)
      leds[i] = CRGB(0, 0, 0);
}

// ==================== the sketch's script ====================
// (leds, hsv(), show(), clear(): the XtOs32 shim above)

struct ball
{
   ffloat vx, vy, xc, yc, r;
   int color;
   void drawBall()
   {
      int startx = xc - r;
      int r2 = r * r;
      int starty = yc - r;
      int _xc = xc;
      int _yc = yc;
      for (int i = startx; i <= _xc; i++)
         for (int j = starty; j <= _yc; j++)
         {
            int distance = (i - xc) ^ 2 + (j - yc) ^ 2;
            if (distance <= r2)
            {
               // distance^2 / r^4 as (distance / r^2)^2: both would pass
               // ffloat's +-32768 on the bigger balls (r up to ~16).
               ffloat q = distance;
               q = q / r2;
               ffloat shade = 255 * (1 - q * q);
               int v = shade;
               CRGB cc = hsvColor[hsv(color, 255, v)];
               leds[j * panel_width + i] = cc;
               leds[j * panel_width + (int)(2 * xc - i)] = cc;
               leds[(int)(2 * xc - i) + (int)(2 * yc - j) * panel_width] = cc;
               leds[i + (int)(2 * yc - j) * panel_width] = cc;
            }
         }
   }
   void updateBall()
   {
      xc += vx;
      yc += vy;
      if (xc >= (LED_WIDTH - r - 1))
      {
         xc = LED_WIDTH - r - 1;
         vx = -vx;
      }
      if (xc < (r + 1))
      {
         xc = r + 1;
         vx = -vx;
      }
      if (yc >= LED_HEIGHT - r - 1)
      {
         yc = LED_HEIGHT - r - 1;
         vy = -vy;
      }
      if (yc < r + 1)
      {
         yc = r + 1;
         vy = -vy;
      }
      drawBall();
   }
   ball()
   {
      vx = rand(300) / 255 + 0.7;
      vy = rand(280) / 255 + 0.5;
      r = (rmax - rmin) * (rand(280) / 180) + rmin;
      xc = LED_WIDTH / 2 * (rand(280) / 255 + 0.3) + 15;
      yc = LED_HEIGHT / 2 * (rand(280) / 255 + 0.3) + 15;
      color = rand(255);
   }
};

ball Balls[max_nb_balls];

void oneFrame()
{
   int num = NUM_BALLS;
   if (num > max_nb_balls)
      num = max_nb_balls;
   ledsClear();
   for (int i = 0; i < num; i++)
      Balls[i].updateBall();
}

// XtOs32: the sketch timed oneFrame() (the script's main, one frame) against
// native code; here it runs frame after frame, shown, and the time a frame
// takes is printed every 2 seconds
void main()
{
   ledsScreen();
   uint32_t busy = 0;
   int n = 0;
   uint32_t since = millis();
   while (true)
   {
      uint32_t t0 = micros();
      oneFrame();
      busy = busy + micros() - t0;
      n++;
      show();
      if (millis() - since >= 2000)
      {
         printfln("script ffloat: %d us a frame", busy / n);
         busy = 0;
         n = 0;
         since = millis();
      }
   }
}
