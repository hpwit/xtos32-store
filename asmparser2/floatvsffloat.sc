// XtOs32: asmparser2's examples/FloatVsFfloat/FloatVsFfloat.ino, adapted:
// the sketch timed 100 runs of the script's simFloat() and simFfloat() from
// C++ (executeOnly() and micros()), then again every 5 s; benchmark() is now
// in the script and main() repeats it every 5 s.
//      run floatvsffloat.sc      q (or Ctrl+C) stops it.

#define N 64
#define STEPS 20

float px[N], py[N], vx[N], vy[N];
ffloat qx[N], qy[N], wx[N], wy[N];

// Particles under gravity and drag, bouncing on the floor and two walls,
// then their kinetic energy, centroid, the energy's square root (Newton's
// method: six divisions) and a cubic evaluated per particle (Horner).
// Returns a checksum: the four results times 100, added up.
int simFloat()
{
   for (int i = 0; i < N; i++)
   {
      px[i] = i * 1.5;
      py[i] = 10 + i * 0.25;
      vx[i] = 0.3 + i * 0.01;
      vy[i] = 0;
   }
   for (int step = 0; step < STEPS; step++)
   {
      for (int i = 0; i < N; i++)
      {
         vy[i] = vy[i] - 0.981 * 0.05;
         vx[i] = vx[i] * 0.995;
         px[i] = px[i] + vx[i] * 0.5;
         py[i] = py[i] + vy[i] * 0.5;
         if (py[i] < 0)
         {
            py[i] = -py[i];
            vy[i] = -vy[i] * 0.8;
         }
         if (px[i] > 100)
         {
            px[i] = 200 - px[i];
            vx[i] = -vx[i];
         }
         if (px[i] < 0)
         {
            px[i] = -px[i];
            vx[i] = -vx[i];
         }
      }
   }
   float energy = 0;
   float cx = 0;
   float poly = 0;
   for (int i = 0; i < N; i++)
   {
      energy = energy + (vx[i] * vx[i] + vy[i] * vy[i]) * 0.5;
      cx = cx + px[i];
      float t = py[i] * 0.1;
      poly = poly + ((0.25 * t - 1.5) * t + 2.75) * t - 0.5;
   }
   cx = cx / N;
   float root = energy / 2 + 1;
   for (int k = 0; k < 6; k++)
      root = (root + energy / root) * 0.5;
   int check = (int)(energy * 100);
   check = check + (int)(cx * 100);
   check = check + (int)(root * 100);
   check = check + (int)(poly * 100);
   return check;
}

// The same, line for line, in ffloat.
int simFfloat()
{
   for (int i = 0; i < N; i++)
   {
      qx[i] = i * 1.5;
      qy[i] = 10 + i * 0.25;
      wx[i] = 0.3 + i * 0.01;
      wy[i] = 0;
   }
   for (int step = 0; step < STEPS; step++)
   {
      for (int i = 0; i < N; i++)
      {
         wy[i] = wy[i] - 0.981 * 0.05;
         wx[i] = wx[i] * 0.995;
         qx[i] = qx[i] + wx[i] * 0.5;
         qy[i] = qy[i] + wy[i] * 0.5;
         if (qy[i] < 0)
         {
            qy[i] = -qy[i];
            wy[i] = -wy[i] * 0.8;
         }
         if (qx[i] > 100)
         {
            qx[i] = 200 - qx[i];
            wx[i] = -wx[i];
         }
         if (qx[i] < 0)
         {
            qx[i] = -qx[i];
            wx[i] = -wx[i];
         }
      }
   }
   ffloat energy = 0;
   ffloat cx = 0;
   ffloat poly = 0;
   for (int i = 0; i < N; i++)
   {
      energy = energy + (wx[i] * wx[i] + wy[i] * wy[i]) * 0.5;
      cx = cx + qx[i];
      ffloat t = qy[i] * 0.1;
      poly = poly + ((0.25 * t - 1.5) * t + 2.75) * t - 0.5;
   }
   cx = cx / N;
   ffloat root = energy / 2 + 1;
   for (int k = 0; k < 6; k++)
      root = (root + energy / root) * 0.5;
   int check = (int)(energy * 100);
   check = check + (int)(cx * 100);
   check = check + (int)(root * 100);
   check = check + (int)(poly * 100);
   return check;
}

// ---- what the sketch did from C++ ----

#define RUNS 100

int floatResult = 0;
int ffloatResult = 0;

uint32_t timeFloat()
{
   uint32_t start = micros();
   for (int i = 0; i < RUNS; i++)
      floatResult = simFloat();
   return micros() - start;
}

uint32_t timeFfloat()
{
   uint32_t start = micros();
   for (int i = 0; i < RUNS; i++)
      ffloatResult = simFfloat();
   return micros() - start;
}

void benchmark()
{
   floatResult = simFloat();     // once first, as the sketch did
   ffloatResult = simFfloat();
   uint32_t floatTime = timeFloat();
   uint32_t ffloatTime = timeFfloat();
   printfln("float : %d runs in %u us, %u us per run, checksum %d", RUNS, floatTime, floatTime / RUNS, floatResult);
   printfln("ffloat: %d runs in %u us, %u us per run, checksum %d", RUNS, ffloatTime, ffloatTime / RUNS, ffloatResult);
   if (floatTime > 0 && ffloatTime > 0)
   {
      float a = floatTime;
      float b = ffloatTime;
      if (ffloatTime < floatTime)
         printfln("ffloat is %.2f times faster than float", a / b);
      else
         printfln("ffloat is %.2f times slower than float", b / a);
      printfln("");
   }
}

void main()
{
   while (true)
   {
      benchmark();
      // 5 s, q leaves
      for (int i = 0; i < 100; i++)
      {
         if (readKey() == 'q')
            return;
         delay(50);
      }
   }
}
