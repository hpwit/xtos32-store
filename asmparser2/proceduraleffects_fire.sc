// XtOs32: asmparser2's examples/ProceduralEffects/ProceduralEffects.ino, adapted.
// The sketch's fire script (a fire on a 128x96 matrix, one of its five
// effects). The matrix is a script array shown scaled to the screen by
// show(); show() prints the frame rate every 2 seconds. The script's main
// (20 seconds of the effect) is effect(), and main runs it forever.
// width/height renamed LED_WIDTH/LED_HEIGHT.
//     run proceduraleffects_fire.sc      (Ctrl+C ends it)
#define LED_WIDTH 128
#define LED_HEIGHT 96
#define rows 98

// the host functions XtOs32 has too
external uint32_t rand(uint32_t mod);
external uint32_t millis();

// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest. A script function can't return
// a CRGB, so hsv(h, s, v) puts its colour in hsvColor[0] and returns 0: the
// sketch's `hsv(h, s, v)` reads `hsvColor[hsv(h, s, v)]` below.

CRGB leds[LED_HEIGHT, LED_WIDTH];

// where the matrix goes on the screen, set by ledsScreen()
int ledScale;      // each LED shown ledScale x ledScale pixels
int ledStep;       // 1, or more when the matrix is larger than the screen
int ledCols;       // LEDs shown across and down
int ledRows;
int ledLeft;       // the matrix's top left corner on the screen
int ledTop;
int ledReport = 1;   // 1: show() prints the frame rate every 2 seconds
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

uint8_t heat[rows, LED_WIDTH];
CRGB palette[256];

void buildPalette()
{
   for (int i = 0; i < 256; i++)
   {
      if (i < 64)
         palette[i] = CRGB(i * 4, 0, 0);
      else if (i < 160)
         palette[i] = CRGB(255, (i - 64) * 8 / 3, 0);
      else
         palette[i] = CRGB(255, 255, (i - 160) * 8 / 3);
   }
}

void feedFire()
{
   for (int x = 0; x < LED_WIDTH; x++)
   {
      heat[LED_HEIGHT + 1, x] = heat[LED_HEIGHT + 1, x] * 13 / 16;
   }
   for (int b = 0; b < 4; b++)
   {
      int x0 = rand(127);
      int w = 2 + rand(8);
      for (int k = 0; k < w; k++)
      {
         heat[LED_HEIGHT + 1, (x0 + k) % LED_WIDTH] = 255;
      }
   }
   for (int x = 0; x < LED_WIDTH; x++)
   {
      heat[LED_HEIGHT, x] = heat[LED_HEIGHT + 1, x];
   }
}

void effect()
{
   buildPalette();
   for (int y = 0; y < rows; y++)
   {
      for (int x = 0; x < LED_WIDTH; x++)
      {
         heat[y, x] = 0;
      }
   }

   uint32_t start = millis();
   while (millis() - start < 20000)
   {
      feedFire();
      for (int y = 0; y < LED_HEIGHT; y++)
      {
         for (int x = 0; x < LED_WIDTH; x++)
         {
            int xl = (x + LED_WIDTH - 1) % LED_WIDTH;
            int xr = (x + 1) % LED_WIDTH;
            int s = heat[y + 1, xl] + heat[y + 1, x] + heat[y + 1, xr] + heat[y + 2, x];
            int v = s * 32 / 130;
            heat[y, x] = v;
            leds[y, x] = palette[v];
         }
      }
      show();
   }
}

// XtOs32: the sketch ran this effect 20 seconds at a time, between the
// others; here it goes on until Ctrl+C
void main()
{
   ledsScreen();
   printfln("********** fire **********");
   while (true)
      effect();
}
