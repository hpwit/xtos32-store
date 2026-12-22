// XtOs32: asmparser2's examples/MandelbrotCompare/MandelbrotCompare.ino, adapted.
// The sketch's ffloat script (a 128x96 Mandelbrot, the sketch also has a
// float one): The matrix is a script array shown scaled to the screen by
// show(); hsv(h, s, v) is read hsvColor[hsv(h, s, v)] (a script function
// can't return a CRGB); FastLED CHSV colours as in the sketch. The script's
// main (one picture) is renderFrame(); main draws it again and again,
// printing the time it takes. width/height renamed LED_WIDTH/LED_HEIGHT.
//     run mandelbrotcompare_ffloat.sc      (Ctrl+C ends it)
#define maxIterations 50
#define LED_WIDTH 128
#define LED_HEIGHT 96

// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest. A script function can't return
// a CRGB, so hsv(h, s, v) puts its colour in hsvColor[0] and returns 0: the
// sketch's `hsv(h, s, v)` reads `hsvColor[hsv(h, s, v)]` below.

CRGB leds[LED_HEIGHT, LED_WIDTH];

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
         CRGB c = leds[ly, x * ledStep];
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

void render2D(int x1, int y1)
{
   ffloat x0 = x1 * 2.7 / LED_WIDTH - 2.1;
   ffloat y0 = y1 * 2.2 / LED_HEIGHT - 1.1;
   ffloat x = 0;
   ffloat y = 0;
   ffloat x2 = 0;
   ffloat y2 = 0;
   int iter = 0;
   while (iter < maxIterations && x2 + y2 <= 4)
   {
      ffloat fX = x2 - y2 + x0;
      y = 2 * x * y + y0;
      x = fX;
      x2 = x * x;
      y2 = y * y;
      iter++;
   }
   if (iter < maxIterations)
   {
      leds[y1 * LED_WIDTH + x1] = hsvColor[hsv((iter * 255 / maxIterations), 255, 255)];
   }
   else
   {
      leds[y1 * LED_WIDTH + x1] = CRGB(0, 0, 0);
   }
}

void renderFrame()
{
   for (int i = 0; i < LED_WIDTH; i++)
   {
      for (int j = 0; j < LED_HEIGHT; j++)
      {
         render2D(i, j);
      }
   }
}

// XtOs32: the sketch timed renderFrame() (the script's main, one frame) against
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
      renderFrame();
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
