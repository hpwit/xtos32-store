// XtOs32: asmparser2's examples/ProceduralEffects/ProceduralEffects.ino, adapted.
// The sketch's squares script (spinning squares on a 128x96 matrix, one of
// its five effects). The matrix is a script array shown scaled to the screen
// by show(); hsv(h, s, v) is read hsvColor[hsv(h, s, v)] (a script function
// can't return a CRGB); show() prints the frame rate every 2 seconds. The
// script's main (20 seconds of the effect) is effect(), and main runs it
// forever. width/height renamed LED_WIDTH/LED_HEIGHT.
//     run proceduraleffects_squares.sc      (Ctrl+C ends it)
#define LED_WIDTH 128
#define LED_HEIGHT 96
#define NSQ 6

// the host functions XtOs32 has too
external float sin(float a);
external uint32_t millis();

// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest. A script function can't return
// a CRGB, so hsv(h, s, v) puts its colour in hsvColor[0] and returns 0: the
// sketch's `hsv(h, s, v)` reads `hsvColor[hsv(h, s, v)]` below.

CRGB leds[LED_HEIGHT, LED_WIDTH];

CRGB hsvColor[1];

// the sketch's integer HSV to RGB (hue 0-255 in 6 regions of 43)
int hsv(int h, int s, int v)
{
   h = h & 255;
   if (s <= 0)
   {
      hsvColor[0] = CRGB(v, v, v);
      return 0;
   }
   int region = h / 43;
   int remainder = (h - region * 43) * 6;
   int p = (v * (255 - s)) >> 8;
   int q = (v * (255 - ((s * remainder) >> 8))) >> 8;
   int t = (v * (255 - ((s * (255 - remainder)) >> 8))) >> 8;
   if (region == 0)
      hsvColor[0] = CRGB(v, t, p);
   else if (region == 1)
      hsvColor[0] = CRGB(q, v, p);
   else if (region == 2)
      hsvColor[0] = CRGB(p, v, t);
   else if (region == 3)
      hsvColor[0] = CRGB(p, q, v);
   else if (region == 4)
      hsvColor[0] = CRGB(t, p, v);
   else
      hsvColor[0] = CRGB(v, p, q);
   return 0;
}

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

uint8_t wave[256];
int qx[NSQ];
int qy[NSQ];
int qc[NSQ];
int qs[NSQ];
int qsize[NSQ];

void moveSquares(int t)
{
   for (int i = 0; i < NSQ; i++)
   {
      int orbit = (t + i * 43) % 256;
      int reach = 24 + (i % 2) * 16;
      int oc = wave[(orbit + 64) % 256] - 128;
      int os = wave[orbit] - 128;
      qx[i] = 64 + reach * oc / 127;
      qy[i] = 48 + reach * os / 160;
      int spin = (t * 3 + i * 40) % 256;
      if (i % 2 == 1)
         spin = 255 - spin;
      qc[i] = wave[(spin + 64) % 256] - 128;
      qs[i] = wave[spin] - 128;
      qsize[i] = (9 + wave[(t * 2 + i * 60) % 256] / 40) * 127;
   }
}

void effect()
{
   for (int i = 0; i < 256; i++)
   {
      float a = i * 0.02454369;
      wave[i] = (int)(sin(a) * 127.0 + 128.0);
   }
   uint32_t start = millis();
   int t = 0;
   while (millis() - start < 20000)
   {
      moveSquares(t);
      int flow = 256 - (t * 2) % 256;
      for (int y = 0; y < LED_HEIGHT; y++)
      {
         for (int x = 0; x < LED_WIDTH; x++)
         {
            int dx = x - 64;
            int dy = y - 48;
            int twist = (t + (dx * dx + dy * dy) / 48) % 256;
            int c = wave[(twist + 64) % 256] - 128;
            int s = wave[twist] - 128;
            int u = dx * c + dy * s;
            int w = dy * c - dx * s;
            if (u < 0)
               u = 0 - u;
            if (w < 0)
               w = 0 - w;
            int m = u;
            if (w > m)
               m = w;
            m = m / 127;
            int band = wave[(m * 10 + flow) % 256];
            int v = band * band / 520;
            int hue = m * 3 + t;
            int sat = 255;
            for (int i = 0; i < NSQ; i++)
            {
               dx = x - qx[i];
               dy = y - qy[i];
               u = dx * qc[i] + dy * qs[i];
               w = dy * qc[i] - dx * qs[i];
               int across = u;
               if (u < 0)
                  u = 0 - u;
               if (w < 0)
                  w = 0 - w;
               m = u;
               if (w > m)
                  m = w;
               if (m < qsize[i])
               {
                  int g = m * 255 / qsize[i];
                  v = 110 + g * 145 / 255;
                  hue = i * 43 + 64 + across * 56 / qsize[i] + t * 2;
                  sat = 255 - g * g / 600;
               }
            }
            leds[y, x] = hsvColor[hsv((hue + 512) % 256, sat, v)];
         }
      }
      show();
      t++;
   }
}

// XtOs32: the sketch ran this effect 20 seconds at a time, between the
// others; here it goes on until Ctrl+C
void main()
{
   ledsScreen();
   printfln("********** squares **********");
   while (true)
      effect();
}
