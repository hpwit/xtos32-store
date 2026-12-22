// XtOs32: asmparser2's examples/BouncingBalls/BouncingBalls.ino, adapted.
// The sketch's host only printed setPixel()/clear()/show(); here the 384x168
// picture is a script array of RGB565 pixels shown on the screen (scaled
// down to fit a small screen), setPixel()'s colour taken as a hue.
// width/height renamed LED_WIDTH/LED_HEIGHT (XtOs32 has its own), clear() is
// ledsClear().
//     run bouncingballs.sc      (Ctrl+C ends it)
// (setPixel(), clear(), show(): the XtOs32 shim below)
external uint32_t rand(uint32_t s);
// printfln is a compiler built-in (see runtime_functions.h/README.md's
// "Built-in printf / printfln" and ScriptPrintf.ino) -- no `external`
// declaration or bindFunction() call needed, unlike every other host
// call in this script. See setup()'s own comment on the bindFunction()
// call this used to have here, before printf/printfln became built-in.

#define max_nb_balls 20
#define rmax 8
#define rmin 8
#define LED_WIDTH 384
#define LED_HEIGHT 168
#define true 1

// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest.

uint16_t leds[LED_HEIGHT * LED_WIDTH];   // the picture, RGB565 pixels
uint16_t hues[256];                      // setPixel()'s colour: a hue

// setPixel(x, y, c): c a hue, 0-255 (FastLED's rainbow, full colour)
void setPixel(int x, int y, int c)
{
   if (x >= 0 && x < LED_WIDTH && y >= 0 && y < LED_HEIGHT)
      leds[y * LED_WIDTH + x] = hues[c & 255];
}

// the sketch's clear(): the picture black (XtOs32's clear() is the screen's)
void ledsClear()
{
   vfill16(leds, 0, LED_WIDTH * LED_HEIGHT);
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
   for (int i = 0; i < 256; i++)
      hues[i] = hsv2(i, 255, 255);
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

// the picture to the screen, each of its pixels ledScale x ledScale
void show()
{
   int s = ledScale;
   for (int y = 0; y < ledRows; y++)
   {
      uint16_t *row = &display[(ledTop + y * s) * stride + ledLeft];
      int ly = y * ledStep;
      if (ledStep == 1 && s == 1)
         vcopy16(row, &leds[ly * LED_WIDTH], LED_WIDTH);
      else
      {
         for (int x = 0; x < ledCols; x++)
         {
            uint16_t pixel = leds[ly * LED_WIDTH + x * ledStep];
            if (s == 1)
               row[x] = pixel;
            else
               vfill16(&row[x * s], pixel, s);
         }
         for (int k = 1; k < s; k++)
            vcopy16(&row[k * stride], row, ledCols * s);
      }
   }
   updateDisplay();
   ledsCount();
}

// ==================== the sketch's script ====================

struct ball
{
   float vx, vy, xc, yc, r;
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
               setPixel(i,j,color);
               setPixel((int)(2 * xc - i),j,color);
               setPixel((int)(2 * xc - i),(int)(2 * yc - j),color);
               setPixel(i,(int)(2 * yc - j),color);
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

void main()
{
   ledsScreen();
   int num = 8;
   if (num > max_nb_balls)
   {
      num = max_nb_balls;
   }
   if (num <= 0)
   {
      num = 1;
   }
   printfln("numberof balls:%d",num);
   uint32_t h;
   while (true)
   {
      ledsClear();
      for (int i = 0; i < num; i++)
         Balls[i].updateBall();
      h++;
      show();
   }
}
