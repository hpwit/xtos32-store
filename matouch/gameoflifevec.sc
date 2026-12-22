// XtOs32: asmparser2's examples/matouch/GameOfLifeVec/GameOfLifeVec.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - the 400 x 240 picture from xtScreen() (below) in place of setPixelsize(2): 2 x 2 pixels on 800 x 480, setResolution(W400x240) on the T-Deck
//   - swapColorBytes(1): the picture is byte-swapped RGB565, as on the sketch's panel
//   - the generations go on until Ctrl+C (1000000 before); XtOs32's own hsv2() and micros()
//   run gameoflifevec.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// Game of Life on the 800x480 RGB panel, 400x240 cells of 2x2 pixels
// (setPixelsize(2)), starting from one vertical line in the middle, written so that the
// compiler vectorizes it on the ESP32-S3 (see the README, "Loops vectorized on
// the ESP32-S3"): a generation is the sum of each row's three neighbours into a
// line buffer (sumRow), then the rule on three line buffers (ruleRow), both
// loops over byte arrays with no if. Drawing stays an ordinary loop.
// Every 50 generations it prints the average time of a generation and of its
// drawing, and a checksum of the grid (the same with or without vector code).

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// the sketch's 400 x 240 picture (its setPixelsize(2) on the 800 x 480
// panel): each pixel 2 x 2 on a panel of 800 x 480 or more; on a smaller one
// (the T-Deck's 320 x 240) setResolution(W400x240), 400 x 240 scaled down.
// 0 when there is no 400 x 240 frame to draw into
int xtScreen()
{
   setPixelSize(1);
   if (width >= 800 && height >= 480)
      setPixelSize(2);
   else
      setResolution(W400x240);
   clear();
   if (width < 400 || height < 240)
   {
      printfln("this needs a 400 x 240 picture, the screen gives %d x %d", width, height);
      return 0;
   }
   return 1;
}

// ===== the sketch's script =====
#define width 400
#define height 240

uint8_t copy[height, width];

// three line buffers of horizontal sums, used in rotation
uint8_t hs[3, width];

// hs[s] = left + cell + right, for row j
void sumRow(int j, int s)
{
   for (int i = 1; i < width - 1; i++)
   {
      hs[s, i] = copy[j, i - 1] + copy[j, i] + copy[j, i + 1];
   }
}

// the new row j, in place: n is the sum of the 9 cells around and including
// the cell; it lives if n == 3, or if it is alive and n == 4
void ruleRow(int j, int a, int c, int b)
{
   for (int i = 1; i < width - 1; i++)
   {
      uint8_t n = hs[a, i] + hs[c, i] + hs[b, i];
      copy[j, i] = (n == 3) | ((n == 4) & copy[j, i]);
   }
}

void step()
{
   int a = 0;
   int c = 1;
   int b = 2;
   sumRow(0, a);
   sumRow(1, c);
   for (int j = 1; j < height - 1; j++)
   {
      sumRow(j + 1, b); // the row below, before it changes
      ruleRow(j, a, c, b);
      int t = a;
      a = c;
      c = b;
      b = t;
   }
}

void draw(int o)
{
   uint16_t color = hsv2(o % 256, 255, 255);
   for (int j = 0; j < height; j++)
   {
      for (int i = 0; i < width; i++)
      {
         if (copy[j, i] == 1)
            led16[j * stride + i] = color;
         else
            led16[j * stride + i] = 0;
      }
   }
}

int main()
{
   swapColorBytes(1);
   if (xtScreen() == 0)
      return 0;
   for (int h = 0; h < width * height; h++)
   {
      copy[h] = 0;
   }
   for (int h = 0; h < height; h++)
   {
      copy[h, width / 2] = 1;
   }
   uint32_t stepTime = 0;
   uint32_t drawTime = 0;
   for (int g = 1; true; g++)
   {
      uint32_t t0 = micros();
      step();
      uint32_t t1 = micros();
      draw(g);
      uint32_t t2 = micros();
      show16();
      stepTime = stepTime + (t1 - t0);
      drawTime = drawTime + (t2 - t1);
      if (g % 50 == 0)
      {
         int sum = 0;
         for (int h = 0; h < width * height; h++)
         {
            sum = sum + copy[h] * (h % 97 + 1);
         }
         printfln("BENCH gen %d: step %d us, draw %d us, checksum %d", g, stepTime / 50, drawTime / 50, sum);
         stepTime = 0;
         drawTime = 0;
      }
   }
}
