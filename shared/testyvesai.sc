// testyvesai.sc: wide rainbow sine scroller (pixel-drawn shaded font) with C64 raster bars, bouncing sprites and Hubbard-style music, Esc or q quits
char *msg = "     HELLO FROM XTOS32 ... LIVESCRIPT RAINBOW SCROLLER ... ENJOY THE COLORS AND THE MUSIC ...     ";
char *tune = "t140 l8 o5 a4 e8 a8 b8 o6 c8 o5 b8 a8 a4 f8 a8 o6 c4 o5 a4 g4 e8 g8 o6 c8 o5 b8 a8 g8 g4 d8 g8 b4 a4;t140 l16 o4 a o5 c e a e c o4 a o5 c e a e c o4 a o5 c e c o4 f a o5 c f c o4 a f a o5 c f c o4 a f a o5 c o4 a o4 c e g o5 c o4 g e c e g o5 c o4 g e c e g e o4 g b o5 d g d o4 b g b o5 d g d o4 b g b o5 d o4 b;t140 l16 o2 a a o3 a o2 a a a o3 a o2 a a a o3 a o2 a a a o3 a o2 a f f o3 f o2 f f f o3 f o2 f f f o3 f o2 f f f o3 f o2 f o2 c c o3 c o2 c c c o3 c o2 c c c o3 c o2 c c c o3 c o2 c g g o3 g o2 g g g o3 g o2 g g g o3 g o2 g g g o3 g o2 g";
int barR[6] = {255, 255, 80, 60, 200, 255};
int barG[6] = {40, 200, 255, 120, 60, 120};
int barB[6] = {40, 40, 80, 255, 255, 0};

uint8_t font[] = {
   0x0E,0x11,0x11,0x1F,0x11,0x11,0x11, 0x1E,0x11,0x11,0x1E,0x11,0x11,0x1E,
   0x0E,0x11,0x10,0x10,0x10,0x11,0x0E, 0x1E,0x11,0x11,0x11,0x11,0x11,0x1E,
   0x1F,0x10,0x10,0x1E,0x10,0x10,0x1F, 0x1F,0x10,0x10,0x1E,0x10,0x10,0x10,
   0x0E,0x11,0x10,0x17,0x11,0x11,0x0F, 0x11,0x11,0x11,0x1F,0x11,0x11,0x11,
   0x0E,0x04,0x04,0x04,0x04,0x04,0x0E, 0x07,0x02,0x02,0x02,0x02,0x12,0x0C,
   0x11,0x12,0x14,0x18,0x14,0x12,0x11, 0x10,0x10,0x10,0x10,0x10,0x10,0x1F,
   0x11,0x1B,0x15,0x15,0x11,0x11,0x11, 0x11,0x11,0x19,0x15,0x13,0x11,0x11,
   0x0E,0x11,0x11,0x11,0x11,0x11,0x0E, 0x1E,0x11,0x11,0x1E,0x10,0x10,0x10,
   0x0E,0x11,0x11,0x11,0x15,0x12,0x0D, 0x1E,0x11,0x11,0x1E,0x14,0x12,0x11,
   0x0F,0x10,0x10,0x0E,0x01,0x01,0x1E, 0x1F,0x04,0x04,0x04,0x04,0x04,0x04,
   0x11,0x11,0x11,0x11,0x11,0x11,0x0E, 0x11,0x11,0x11,0x11,0x11,0x0A,0x04,
   0x11,0x11,0x11,0x15,0x15,0x15,0x0A, 0x11,0x11,0x0A,0x04,0x0A,0x11,0x11,
   0x11,0x11,0x11,0x0A,0x04,0x04,0x04, 0x1F,0x01,0x02,0x04,0x08,0x10,0x1F,
   0x0E,0x11,0x13,0x15,0x19,0x11,0x0E, 0x04,0x0C,0x04,0x04,0x04,0x04,0x0E,
   0x0E,0x11,0x01,0x02,0x04,0x08,0x1F, 0x1F,0x02,0x04,0x02,0x01,0x11,0x0E,
   0x02,0x06,0x0A,0x12,0x1F,0x02,0x02, 0x1F,0x10,0x1E,0x01,0x01,0x11,0x0E,
   0x06,0x08,0x10,0x1E,0x11,0x11,0x0E, 0x1F,0x01,0x02,0x04,0x08,0x08,0x08,
   0x0E,0x11,0x11,0x0E,0x11,0x11,0x0E, 0x0E,0x11,0x11,0x0F,0x01,0x02,0x0C,
   0x00,0x00,0x00,0x00,0x00,0x0C,0x0C, 0x00,0x00,0x00,0x00,0x00,0x00,0x00
};

// 8x8 sprite shapes: ball, heart, star, invader
uint8_t spr[] = {
   0x3C,0x7E,0xFF,0xFF,0xFF,0xFF,0x7E,0x3C,
   0x66,0xFF,0xFF,0xFF,0x7E,0x3C,0x18,0x00,
   0x18,0x18,0xFF,0x7E,0x3C,0x7E,0x66,0x42,
   0x24,0x7E,0xDB,0xFF,0xFF,0x7E,0x24,0x42
};

struct Sprite { float x, y, vx, vy; int shape, hue; };
const int NS = 8;
Sprite sp[8];

int msgLen()
{
   int n = 0;
   while (msg[n] != 0) n++;
   return n;
}

int glyphIndex(int c)
{
   if (c >= 'A' && c <= 'Z') return c - 'A';
   if (c >= '0' && c <= '9') return 26 + c - '0';
   if (c == '.') return 36;
   return 37;
}

void fillBox(int x, int y, int w, int h, uint16_t c)
{
   int W = width;
   int H = height;
   int S = stride;
   if (x < 0) { w = w + x; x = 0; }
   if (y < 0) { h = h + y; y = 0; }
   if (x + w > W) w = W - x;
   if (y + h > H) h = H - y;
   if (w <= 0 || h <= 0) return;
   for (int j = y; j < y + h; j++)
      vfill16(&display[j * S + x], c, w);
}

void rasterBars(int W, int H, int S, int t)
{
   int bh = H / 10;
   if (bh < 6) bh = 6;
   int half = bh / 2;
   for (int i = 0; i < 6; i++)
   {
      float a = t * 0.05 + i * 0.55;
      int cy = H / 2 + (int)(sin(a) * (H / 2 - half));
      for (int j = -half; j <= half; j++)
      {
         int y = cy + j;
         if (y < 0 || y >= H) continue;
         int d = abs(j);
         int lv = 255 - d * 230 / half;
         if (lv < 0) lv = 0;
         int r = barR[i] * lv / 255;
         int g = barG[i] * lv / 255;
         int b = barB[i] * lv / 255;
         if (d == 0)
         {
            r = 255; g = 255; b = 255;
         }
         vfill16(&display[y * S], color565(r, g, b), W);
      }
   }
}

int sprBit(int shape, int r, int c)
{
   if (r < 0 || r > 7 || c < 0 || c > 7) return 0;
   return (spr[shape * 8 + r] & (128 >> c)) != 0;
}

void drawSprite(int sx, int sy, int shape, int sps, uint16_t col, uint16_t edge)
{
   for (int r = -1; r < 9; r++)
      for (int c = -1; c < 9; c++)
      {
         if (sprBit(shape, r, c))
            fillBox(sx + c * sps, sy + r * sps, sps, sps, col);
         else if (sprBit(shape, r - 1, c) || sprBit(shape, r + 1, c) || sprBit(shape, r, c - 1) || sprBit(shape, r, c + 1))
            fillBox(sx + c * sps, sy + r * sps, sps, sps, edge);
      }
}

int main()
{
   enableGraphicMode();
   setPixelSize(2);
   int W = width;
   int H = height;
   int S = stride;
   int ps = H / 40;
   if (ps < 3) ps = 3;
   int cw = 6 * ps;
   int len = msgLen();
   int total = len * cw;
   int sh = ps / 2;
   if (sh < 1) sh = 1;
   int sps = H / 80;
   if (sps < 1) sps = 1;
   int ssz = 8 * sps;
   for (int i = 0; i < NS; i++)
   {
      sp[i].x = rand(W - ssz);
      sp[i].y = rand(H - ssz);
      sp[i].vx = (float)(rand(30) + 10) / 10;
      sp[i].vy = (float)(rand(30) + 10) / 10;
      if (rand(2) == 0) sp[i].vx = -sp[i].vx;
      if (rand(2) == 0) sp[i].vy = -sp[i].vy;
      sp[i].shape = i % 4;
      sp[i].hue = i * 32;
   }
   float off = 0;
   int t = 0;
   // C64 SID-style: square wave, short punchy envelope
   synthWave(0);
   synthEnvelope(2, 90, 50, 80);
   playMusic(tune, 1);
   while (true)
   {
      int k = readKey();
      if (k == 27 || k == 'q') break;
      // rainbow stripes background
      for (int y = 0; y < H; y++)
      {
         int hue = (y * 2 + t * 3) % 256;
         int v = 60 + sin8((y * 4 + t * 5) % 256) / 4;
         vfill16(&display[y * S], hsv2(hue, 255, v), W);
      }
      // C64 copper raster bars
      rasterBars(W, H, S, t);
      // wide colorful sine band
      int amp = H / 4;
      int band = H / 10;
      for (int x = 0; x < W; x++)
      {
         float a = (x + t * 4) * 0.02;
         int cy = H / 2 + (int)(sin(a) * amp);
         uint16_t c = hsv2((x + t * 6) % 256, 200, 255);
         int y0 = cy - band / 2;
         for (int y = y0; y < y0 + band; y++)
            if (y >= 0 && y < H) display[y * S + x] = c;
      }
      // scanlines: darken every 4th line
      for (int y = 3; y < H; y += 4)
         vfill16(&display[y * S], 0, W);
      // bouncing sprites
      for (int i = 0; i < NS; i++)
      {
         sp[i].x = sp[i].x + sp[i].vx;
         sp[i].y = sp[i].y + sp[i].vy;
         if (sp[i].x < 0 || sp[i].x + ssz > W) { sp[i].vx = -sp[i].vx; sp[i].x = sp[i].x + sp[i].vx; }
         if (sp[i].y < 0 || sp[i].y + ssz > H) { sp[i].vy = -sp[i].vy; sp[i].y = sp[i].y + sp[i].vy; }
         int bob = (int)(sin(t * 0.15 + i) * sps * 2);
         uint16_t col = hsv2((sp[i].hue + t * 2) % 256, 220, 255);
         drawSprite((int)(sp[i].x), (int)(sp[i].y) + bob, sp[i].shape, sps, col, 0);
      }
      // scrolling pixel font: shadow pass, then shaded rainbow blocks
      int first = (int)(off) / cw;
      for (int pass = 0; pass < 2; pass++)
      {
         for (int i = first; i < first + W / cw + 2; i++)
         {
            int idx = i % len;
            int g = glyphIndex(msg[idx]);
            if (g == 37) continue;
            int x = i * cw - (int)(off);
            int baseHue = idx * 12 + t * 4;
            for (int col = 0; col < 5; col++)
            {
               int px = x + col * ps;
               if (px + ps + sh < 0 || px >= W) continue;
               float a = (px + t * 3) * 0.015;
               int cy = H / 2 + (int)(sin(a) * amp);
               int top = cy - 7 * ps / 2;
               int mask = 16 >> col;
               for (int row = 0; row < 7; row++)
               {
                  if ((font[g * 7 + row] & mask) == 0) continue;
                  int py = top + row * ps;
                  if (pass == 0)
                     fillBox(px + sh, py + sh, ps, ps, color565(10, 0, 30));
                  else
                  {
                     int hue = (baseHue + row * 14) % 256;
                     int br = 255 - row * 12;
                     fillBox(px, py, ps, ps, hsv2(hue, 255, br));
                     fillBox(px, py, ps, 1, hsv2(hue, 90, 255));
                     fillBox(px, py + ps - 1, ps, 1, hsv2(hue, 255, br / 2));
                  }
               }
            }
         }
      }
      textSize(1);
      textColor(255, 255, 255);
      drawText(2, 12, "Esc/q quits");
      off = off + 3;
      if (off >= total) off = off - total;
      t++;
      updateDisplay();
   }
   stopMusic();
   return 0;
}
