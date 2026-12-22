// XtOs32: asmparser2's examples/MultiEffectController/MultiEffectController.ino, adapted.
// Five effects on an 80x40 matrix. The matrix is a script array shown scaled
// to the screen by show(); hsv(h, s, v) is read hsvColor[hsv(h, s, v)] (a
// script function can't return a CRGB); clear() is ledsClear(). The sketch's
// button on pin 4 (pinInterrupt calling onModeButton) is a key here: any key
// switches to the next effect, Esc ends the script.
//     run multieffectcontroller.sc      (Ctrl+C ends it)
#define WIDTH 80
#define HEIGHT 40
#define NUM_PARTICLES 160
#define NUM_STARS 220
#define NUM_RIPPLES 70
#define NUM_COMETS 50

#define MODE_PARTICLES 0
#define MODE_STARS 1
#define MODE_PLASMA 2
#define MODE_RIPPLES 3
#define MODE_COMETS 4
#define NUM_MODES 5

#define GRAVITY 0.06
#define FRICTION 0.985
#define TRAIL_FADE 4

// the host functions XtOs32 has too
external uint32_t rand(uint32_t mod);
external void delay(uint32_t d);
external uint32_t millis();
external float sin(float h);
external float hypot(float x, float y);

// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest. A script function can't return
// a CRGB, so hsv(h, s, v) puts its colour in hsvColor[0] and returns 0: the
// sketch's `hsv(h, s, v)` reads `hsvColor[hsv(h, s, v)]` below.
#define LED_WIDTH 80   // WIDTH
#define LED_HEIGHT 40  // HEIGHT

CRGB leds[HEIGHT, WIDTH];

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
// ==================== hardware / host bindings ====================


// ==================== global state ====================

uint8_t trail[HEIGHT, WIDTH];
int mode = MODE_PARTICLES;
uint32_t frame = 0;

// ==================== particle fountain ====================

struct Particle
{
   float x, y, vx, vy;
   int life, maxLife;
   int hue;

   void reset()
   {
      x = WIDTH / 2;
      y = HEIGHT / 2;
      vx = (rand(200) / 100.0) - 1.0;
      vy = -(rand(150) / 100.0) - 0.4;
      maxLife = 40 + rand(60);
      life = maxLife;
      hue = rand(255);
   }

   void update()
   {
      vy = vy + GRAVITY;
      vx = vx * FRICTION;
      x = x + vx;
      y = y + vy;
      life--;
      if (life <= 0 || x < 0 || x >= WIDTH || y >= HEIGHT)
      {
         reset();
      }
   }

   void draw()
   {
      if (life <= 0)
         return;
      int px = (int)(x);
      int py = (int)(y);
      if (px < 0 || px >= WIDTH || py < 0 || py >= HEIGHT)
         return;
      int brightness = 255 * life / maxLife;
      leds[py, px] = hsvColor[hsv(hue, 255, brightness)];
   }

   Particle()
   {
      reset();
   }
};

// ==================== twinkling stars ====================

struct Star
{
   int x, y;
   uint8_t brightness;
   bool rising;

   void reset()
   {
      x = rand(WIDTH);
      y = rand(HEIGHT / 2);
      brightness = rand(120);
      rising = true;
   }

   void update()
   {
      if (rising)
      {
         if (brightness >= 250)
         {
            rising = false;
         }
         else
         {
            brightness = brightness + 6;
         }
      }
      else
      {
         if (brightness <= 8)
         {
            reset();
         }
         else
         {
            brightness = brightness - 3;
         }
      }
   }

   void draw()
   {
      leds[y, x] = hsvColor[hsv(160, 40, brightness)];
   }

   Star()
   {
      reset();
   }
};

// ==================== expanding ripples ====================

struct Ripple
{
   int cx, cy;
   int radius;
   int maxRadius;
   int hue;
   bool active;

   void reset()
   {
      cx = rand(WIDTH);
      cy = rand(HEIGHT);
      radius = 0;
      maxRadius = 6 + rand(14);
      hue = rand(255);
      active = true;
   }

   void update()
   {
      if (!active)
         return;
      radius++;
      if (radius >= maxRadius)
      {
         active = false;
      }
   }

   void draw()
   {
      if (!active)
         return;
      int brightness = 255 - (255 * radius / maxRadius);
      for (int dx = -radius; dx <= radius; dx++)
      {
         int adx = dx;
         if (adx < 0)
            adx = -adx;
         int dy = radius - adx;
         int px = cx + dx;
         if (px < 0 || px >= WIDTH)
            continue;
         int py1 = cy + dy;
         int py2 = cy - dy;
         if (py1 >= 0 && py1 < HEIGHT)
            leds[py1, px] = hsvColor[hsv(hue, 255, brightness)];
         if (dy != 0 && py2 >= 0 && py2 < HEIGHT)
            leds[py2, px] = hsvColor[hsv(hue, 255, brightness)];
      }
   }

   Ripple()
   {
      reset();
   }
};

// ==================== edge-to-edge comets ====================

struct Comet
{
   float x, y, vx, vy;
   int hue;

   void reset()
   {
      int edge = rand(4);
      float speed = 0.6 + (rand(80) / 100.0);
      if (edge == 0)
      {
         x = 0;
         y = rand(HEIGHT);
         vx = speed;
         vy = (rand(100) / 100.0) - 0.5;
      }
      else if (edge == 1)
      {
         x = WIDTH - 1;
         y = rand(HEIGHT);
         vx = -speed;
         vy = (rand(100) / 100.0) - 0.5;
      }
      else if (edge == 2)
      {
         x = rand(WIDTH);
         y = 0;
         vy = speed;
         vx = (rand(100) / 100.0) - 0.5;
      }
      else
      {
         x = rand(WIDTH);
         y = HEIGHT - 1;
         vy = -speed;
         vx = (rand(100) / 100.0) - 0.5;
      }
      hue = rand(255);
   }

   void update()
   {
      x = x + vx;
      y = y + vy;
      if (x < -2 || x >= WIDTH + 2 || y < -2 || y >= HEIGHT + 2)
      {
         reset();
      }
   }

   void draw()
   {
      int px = (int)(x);
      int py = (int)(y);
      if (px < 0 || px >= WIDTH || py < 0 || py >= HEIGHT)
         return;
      leds[py, px] = hsvColor[hsv(hue, 200, 255)];
   }

   Comet()
   {
      reset();
   }
};

Particle particles[NUM_PARTICLES];
Star stars[NUM_STARS];
Ripple ripples[NUM_RIPPLES];
Comet comets[NUM_COMETS];
int sortIndex[NUM_PARTICLES];
int sortStarIndex[NUM_STARS];

// ==================== general-purpose math helpers ====================

int clampInt(int v, int lo, int hi)
{
   if (v < lo)
      return lo;
   if (v > hi)
      return hi;
   return v;
}

float lerp(float a, float b, float t)
{
   return a + (b - a) * t;
}

int gcd(int a, int b)
{
   if (b == 0)
      return a;
   return gcd(b, a % b);
}

int fib(int n)
{
   if (n < 2)
      return n;
   return fib(n - 1) + fib(n - 2);
}

bool isPrime(int n)
{
   if (n < 2)
      return false;
   for (int i = 2; i * i <= n; i++)
   {
      if (n % i == 0)
         return false;
   }
   return true;
}

int wrapInt(int v, int lo, int hi)
{
   int range = hi - lo;
   if (range <= 0)
      return lo;
   int r = (v - lo) % range;
   if (r < 0)
      r = r + range;
   return lo + r;
}

float smoothstep(float edge0, float edge1, float x)
{
   float t = (x - edge0) / (edge1 - edge0);
   t = clampInt((int)(t * 1000.0), 0, 1000) / 1000.0;
   return t * t * (3.0 - 2.0 * t);
}

int manhattanDistance(int x1, int y1, int x2, int y2)
{
   int dx = x1 - x2;
   int dy = y1 - y2;
   if (dx < 0)
      dx = -dx;
   if (dy < 0)
      dy = -dy;
   return dx + dy;
}

int countNearbyParticlePairs(int radius)
{
   int count = 0;
   for (int i = 0; i < NUM_PARTICLES; i++)
   {
      for (int j = i + 1; j < NUM_PARTICLES; j++)
      {
         int xi = (int)(particles[i].x);
         int yi = (int)(particles[i].y);
         int xj = (int)(particles[j].x);
         int yj = (int)(particles[j].y);
         if (manhattanDistance(xi, yi, xj, yj) <= radius)
         {
            count++;
         }
      }
   }
   return count;
}

void runDiagnostics()
{
   int a = 48;
   int b = 18;
   int g = gcd(a, b);
   printfln("diag gcd(48,18): %d", g);

   int f = fib(12);
   printfln("diag fib(12): %d", f);

   int primesFound = 0;
   for (int n = 2; n < 30; n++)
   {
      if (isPrime(n))
         primesFound++;
   }
   printfln("diag primes<30: %d", primesFound);

   int wrapped = wrapInt(-5, 0, 10);
   printfln("diag wrapInt(-5,0,10): %d", wrapped);

   float smooth = smoothstep(0.0, 10.0, 5.0);
   int smoothPct = (int)(smooth * 100.0);
   printfln("diag smoothstep(0,10,5)*100: %d", smoothPct);

   int dist = manhattanDistance(0, 0, WIDTH - 1, HEIGHT - 1);
   printfln("diag manhattanDistance corner: %d", dist);

   int nearby = countNearbyParticlePairs(3);
   printfln("diag nearby particle pairs: %d", nearby);
}

// ==================== particle draw-order sort ====================

void sortParticlesByLife()
{
   for (int i = 0; i < NUM_PARTICLES; i++)
      sortIndex[i] = i;

   for (int i = 1; i < NUM_PARTICLES; i++)
   {
      int key = sortIndex[i];
      int keyLife = particles[key].life;
      int j = i - 1;
      bool shifting = true;
      while (j >= 0 && shifting)
      {
         int prevIdx = sortIndex[j];
         int prevLife = particles[prevIdx].life;
         if (prevLife > keyLife)
         {
            sortIndex[j + 1] = prevIdx;
            j--;
         }
         else
         {
            shifting = false;
         }
      }
      sortIndex[j + 1] = key;
   }
}

void sortStarsByBrightness()
{
   for (int i = 0; i < NUM_STARS; i++)
      sortStarIndex[i] = i;

   for (int i = 1; i < NUM_STARS; i++)
   {
      int key = sortStarIndex[i];
      int keyBrightness = stars[key].brightness;
      int j = i - 1;
      bool shifting = true;
      while (j >= 0 && shifting)
      {
         int prevIdx = sortStarIndex[j];
         int prevBrightness = stars[prevIdx].brightness;
         if (prevBrightness > keyBrightness)
         {
            sortStarIndex[j + 1] = prevIdx;
            j--;
         }
         else
         {
            shifting = false;
         }
      }
      sortStarIndex[j + 1] = key;
   }
}

// ==================== trail buffer (internal, no external decl) ====================

void fadeTrail()
{
   for (int y = 0; y < HEIGHT; y++)
   {
      for (int x = 0; x < WIDTH; x++)
      {
         int v = trail[y, x];
         v = v - TRAIL_FADE;
         trail[y, x] = clampInt(v, 0, 255);
      }
   }
}

void stampTrail(int cx, int cy)
{
   for (int dy = -2; dy <= 2; dy++)
   {
      for (int dx = -2; dx <= 2; dx++)
      {
         int px = cx + dx;
         int py = cy + dy;
         if (px >= 0 && px < WIDTH && py >= 0 && py < HEIGHT)
         {
            trail[py, px] = 255;
         }
      }
   }
}

uint32_t trailChecksum()
{
   uint32_t sum = 0;
   for (int y = 0; y < HEIGHT; y++)
   {
      for (int x = 0; x < WIDTH; x++)
      {
         sum = sum + trail[y, x];
         sum = sum % 1000000007;
      }
   }
   return sum;
}

uint32_t checksumHistory[8];
int checksumHistoryIndex = 0;
int checksumHistoryCount = 0;

void recordChecksum(uint32_t cs)
{
   checksumHistory[checksumHistoryIndex] = cs;
   checksumHistoryIndex = (checksumHistoryIndex + 1) % 8;
   if (checksumHistoryCount < 8)
   {
      checksumHistoryCount++;
   }
}

uint32_t averageChecksumHistory()
{
   if (checksumHistoryCount == 0)
      return 0;
   uint32_t sum = 0;
   for (int i = 0; i < checksumHistoryCount; i++)
   {
      sum = sum + checksumHistory[i];
   }
   return sum / checksumHistoryCount;
}

// ==================== effect renderers ====================

void renderParticles()
{
   for (int i = 0; i < NUM_PARTICLES; i++)
      particles[i].update();

   sortParticlesByLife();

   for (int i = 0; i < NUM_PARTICLES; i++)
   {
      int idx = sortIndex[i];
      particles[idx].draw();
   }

   for (int i = 0; i < NUM_PARTICLES; i++)
   {
      int px = (int)(particles[i].x);
      int py = (int)(particles[i].y);
      stampTrail(px, py);
   }
}

void renderStars()
{
   for (int i = 0; i < NUM_STARS; i++)
      stars[i].update();

   sortStarsByBrightness();

   for (int i = 0; i < NUM_STARS; i++)
   {
      int idx = sortStarIndex[i];
      stars[idx].draw();
   }
}

void renderRipples()
{
   for (int i = 0; i < NUM_RIPPLES; i++)
   {
      ripples[i].update();
      ripples[i].draw();
      if (!ripples[i].active)
      {
         ripples[i].reset();
      }
   }
}

void renderComets()
{
   for (int i = 0; i < NUM_COMETS; i++)
   {
      comets[i].update();
      comets[i].draw();
      int px = (int)(comets[i].x);
      int py = (int)(comets[i].y);
      stampTrail(px, py);
   }
}

float plasmaValue(int x, int y, uint32_t t)
{
   float fx = x;
   float fy = y;
   float ft = t;

   float v1 = sin((fx / 8.0) + (ft / 40.0));
   float v2 = sin((fy / 6.0) - (ft / 55.0));
   float v3 = sin(((fx + fy) / 10.0) + (ft / 30.0));

   float cx = fx - (WIDTH / 2);
   float cy = fy - (HEIGHT / 2);
   float dist = hypot(cx, cy);
   float v4 = sin((dist / 4.0) - (ft / 20.0));

   return (v1 + v2 + v3 + v4) / 4.0;
}

void renderPlasma()
{
   uint32_t t = millis();
   for (int y = 0; y < HEIGHT; y++)
   {
      for (int x = 0; x < WIDTH; x++)
      {
         float v = plasmaValue(x, y, t);
         int hue = (int)(lerp(0, 255, (v + 1.0) / 2.0));
         leds[y, x] = hsvColor[hsv(hue, 255, 200)];
      }
   }
}

// ==================== mode switching ====================

void nextMode()
{
   mode = (mode + 1) % NUM_MODES;
   printfln("mode -> %d", mode);
}

void onModeButton()
{
   nextMode();
}

void drawModeIndicator()
{
   int hue = 0;
   if (mode == MODE_PARTICLES)
   {
      hue = 0;
   }
   else if (mode == MODE_STARS)
   {
      hue = 40;
   }
   else if (mode == MODE_RIPPLES)
   {
      hue = 90;
   }
   else if (mode == MODE_COMETS)
   {
      hue = 150;
   }
   else if (mode == MODE_PLASMA)
   {
      hue = 200;
   }
   else
   {
      hue = 255;
   }

   int barWidth = 4 + mode * 3;
   if (barWidth > WIDTH)
   {
      barWidth = WIDTH;
   }

   for (int x = 0; x < barWidth; x++)
   {
      leds[0, x] = hsvColor[hsv(hue, 255, 60)];
   }
}

// ==================== main ====================

int main()
{
   ledsScreen();
   ledsClear();
   runDiagnostics();

   // XtOs32: no button on pin 4 (pinInterrupt): a key, read in the loop

   uint32_t initialChecksum = trailChecksum();
   printfln("initial trail checksum: %d", initialChecksum);
   recordChecksum(initialChecksum);

   while (true)
   {
      fadeTrail();

      if (mode == MODE_PARTICLES)
      {
         renderParticles();
      }
      else if (mode == MODE_STARS)
      {
         renderStars();
      }
      else if (mode == MODE_RIPPLES)
      {
         renderRipples();
      }
      else if (mode == MODE_COMETS)
      {
         renderComets();
      }
      else
      {
         renderPlasma();
      }

      drawModeIndicator();

      frame++;
      if (frame % 500 == 0)
      {
         uint32_t cs = trailChecksum();
         printfln("trail checksum: %d", cs);
         recordChecksum(cs);
         uint32_t avgCs = averageChecksumHistory();
         printfln("trail checksum (8-sample average): %d", avgCs);
      }

      show();
      delay(16);

      // XtOs32: a key instead of the button: Esc ends, any other key
      // switches to the next effect
      int key = readKey();
      if (key == 27)
         return 0;
      if (key != 0)
         onModeButton();
   }
}
