// XtOs32: asmparser2's examples/matouch/CyclicSpirals/CyclicSpirals.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - the 400 x 240 picture from xtScreen() (below) in place of setPixelsize(2): 2 x 2 pixels on 800 x 480, setResolution(W400x240) on the T-Deck
//   - swapColorBytes(1): the picture is byte-swapped RGB565, as on the sketch's panel
//   - frames and vectorized, the sketch's two bound variables, set in the shim: one run, vectorized, until Ctrl+C
//   - XtOs32's own hsv2() and micros()
//   run cyclicspirals.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// Cyclic cellular automaton on the 800x480 RGB panel, written so that the
// compiler vectorizes it on the ESP32-S3 (see the README, "ESP32-S3: vector
// code"). 400x240 cells of 2x2 pixels, each in one of 16 states: a cell moves
// to the next state when one of its four neighbours is already there. From
// random noise grow small crystals, then large domains, then spirals that
// turn for ever; each cell that changes glows, and the colours drift.
//
// Each frame is three passes over every row, all vectorized (16 cells per
// pass): the step, the glow (15 when the cell changed, then one less a
// frame), and the colour index (state + 16 * glow); then an ordinary loop
// draws through a 256-colour palette.
//
// The script is compiled twice: first with the vectorizer off
// (setLoopVectorize(false)) for 300 frames, then on, for good. Every 100
// frames it prints the time of a frame's computing and drawing, and a
// checksum of the picture: the same in both runs.

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// the sketch compiled the script twice, vectorizer off then on; XtOs32's
// compiler vectorizes on the ESP32-S3: one run, for ever
int frames = 0;
int vectorized = 1;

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

// two grids of states 0..15, used in turn: cur -> nxt, then nxt -> cur
uint8_t cur[height, width];
uint8_t nxt[height, width];
// how bright each cell glows: 15 when it just changed, then one less a frame
uint8_t glow[height, width];
// the colour of each cell: its state + 16 * its glow, an index into pal
uint8_t idx[height, width];
uint16_t pal[256];
uint32_t seed = 12345;

// a cell moves to the next state (15 wraps to 0) when one of its four
// neighbours is already there
void cycleCurToNxt(int j)
{
   for (int i = 1; i < width - 1; i++)
   {
      uint8_t c = cur[j, i];
      uint8_t n = (c + 1) & 15;
      uint8_t hit = (cur[j, i - 1] == n) | (cur[j, i + 1] == n) | (cur[j - 1, i] == n) | (cur[j + 1, i] == n);
      nxt[j, i] = (c + hit) & 15;
   }
}

void cycleNxtToCur(int j)
{
   for (int i = 1; i < width - 1; i++)
   {
      uint8_t c = nxt[j, i];
      uint8_t n = (c + 1) & 15;
      uint8_t hit = (nxt[j, i - 1] == n) | (nxt[j, i + 1] == n) | (nxt[j - 1, i] == n) | (nxt[j + 1, i] == n);
      cur[j, i] = (c + hit) & 15;
   }
}

// 15 where the cell changed (0 - 1 is all ones), else the glow fades by one
void glowRow(int j)
{
   for (int i = 0; i < width; i++)
   {
      uint8_t changed = nxt[j, i] != cur[j, i];
      glow[j, i] = ((0 - changed) & 15) | (glow[j, i] - (glow[j, i] > 0));
   }
}

// the palette index of the new state: state + 16 * glow
void indexFromNxt(int j)
{
   for (int i = 0; i < width; i++)
   {
      uint8_t g2 = glow[j, i] + glow[j, i];
      uint8_t g4 = g2 + g2;
      uint8_t g8 = g4 + g4;
      idx[j, i] = nxt[j, i] + g8 + g8;
   }
}

void indexFromCur(int j)
{
   for (int i = 0; i < width; i++)
   {
      uint8_t g2 = glow[j, i] + glow[j, i];
      uint8_t g4 = g2 + g2;
      uint8_t g8 = g4 + g4;
      idx[j, i] = cur[j, i] + g8 + g8;
   }
}

int random16()
{
   seed = seed * 1103515245 + 12345;
   return (seed >> 16) & 15;
}

void seedGrid()
{
   for (int h = 0; h < width * height; h++)
   {
      cur[h] = random16();
      nxt[h] = cur[h];
      glow[h] = 0;
   }
}

// one frame: a step one way or the other, then the glow and the colours
void frame(int f)
{
   if ((f & 1) == 0)
   {
      for (int j = 1; j < height - 1; j++)
         cycleCurToNxt(j);
      for (int j = 0; j < height; j++)
      {
         glowRow(j);
         indexFromNxt(j);
      }
   }
   else
   {
      for (int j = 1; j < height - 1; j++)
         cycleNxtToCur(j);
      // glowRow compares nxt (old) with cur (new): the same test
      for (int j = 0; j < height; j++)
      {
         glowRow(j);
         indexFromCur(j);
      }
   }
}

// the palette for a hue: index state + 16 * glow
void buildPalette(int hue)
{
   for (int g = 0; g < 16; g++)
   {
      for (int s = 0; s < 16; s++)
      {
         pal[s + g * 16] = hsv2((s * 16 + hue) % 256, 255, 60 + g * 13);
      }
   }
}

void draw()
{
   for (int j = 0; j < height; j++)
   {
      for (int i = 0; i < width; i++)
      {
         led16[j * stride + i] = pal[idx[j, i]];
      }
   }
}

// frames: how many to show, 0 for ever (the noise comes back every 1500)
int main()
{
   swapColorBytes(1);
   if (xtScreen() == 0)
      return 0;
   seedGrid();
   uint32_t computeTime = 0;
   uint32_t drawTime = 0;
   int f = 0;
   while (frames == 0 || f < frames)
   {
      if (f > 0 && f % 1500 == 0)
         seedGrid();
      uint32_t t0 = micros();
      frame(f);
      uint32_t t1 = micros();
      buildPalette(f / 2);
      draw();
      uint32_t t2 = micros();
      show16();
      computeTime = computeTime + (t1 - t0);
      drawTime = drawTime + (t2 - t1);
      f++;
      if (f % 100 == 0)
      {
         int sum = 0;
         for (int h = 0; h < width * height; h++)
            sum = sum + idx[h] * (h % 89 + 1);
         printfln("BENCH %s frame %d: compute %d us, draw %d us, checksum %d", vectorized ? "vector" : "scalar", f, computeTime / 100, drawTime / 100, sum);
         computeTime = 0;
         drawTime = 0;
      }
   }
}
