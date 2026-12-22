// XtOs32: asmparser2's examples/GameOfLife/GameOfLife.ino, adapted.
// Game of Life on a 128x128 matrix. The matrix is a script array shown
// scaled to the screen by show(); hsv(h, s, v) is read hsvColor[hsv(h, s,
// v)] (a script function can't return a CRGB). The script's main is
// generations(); main runs it again and again. width/height renamed
// LED_WIDTH/LED_HEIGHT, clear() is ledsClear().
//     run gameoflife.sc      (Ctrl+C ends it)
#define LED_WIDTH 128
#define LED_HEIGHT 128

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
uint8_t copy[LED_HEIGHT, LED_WIDTH];
uint8_t line1[LED_WIDTH];
uint8_t linec[LED_WIDTH];

void create_leds(int o) {
  CRGB color = hsvColor[hsv(o, 255, 255)];
  for (int j = 1; j < LED_HEIGHT - 1; j++) {
    for (int h = 0; h < LED_WIDTH; h++) {
      line1[h] = linec[h];
      linec[h] = copy[j, h];
    }
    for (int i = 1; i < LED_WIDTH - 1; i++) {

      int res = linec[i - 1] + linec[i + 1];
      res = res + line1[i - 1] + line1[i + 1] + line1[i];
      res = res + copy[j + 1, i - 1] + copy[j + 1, i + 1] + copy[j + 1, i];
      bool alive = false;
      int l = copy[j, i];

      if (res == 3)
        alive = true;
      else
        alive = (l == 1 && res == 2) ? true : false;
      if (alive) {
        leds[j, i] = color;
        copy[j, i] = 1;
      } else {
        leds[j, i] = CRGB(0, 0, 0);
        copy[j, i] = 0;
      }
    }
  }
}

int generations() {
  for (int h = 0; h < LED_WIDTH * LED_HEIGHT; h++) {
    copy[h] = 0;
  }
  for (int h = 0; h < LED_HEIGHT; h++) {
    copy[h, LED_WIDTH / 2] = 1;
  }
  ledsClear();
  show();
  for (int i = 0; i < 50; i++) {
    create_leds(i);
    show();
  }
}

// XtOs32: the sketch ran the 50 generations once; here they start again
// after a second, until Ctrl+C
void main()
{
   ledsScreen();
   while (true)
   {
      generations();
      delay(1000);
   }
}
