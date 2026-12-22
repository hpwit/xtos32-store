// aihello.sc: big "Hello from Claude" over big translucent outlined circles, with the time, Esc or q quits
struct Ball { float x, y, vx, vy; int r, hue; };

Ball balls[12];

void disc(int cx, int cy, int r, uint16_t c, int W, int H)
{
   int y0 = cy - r;
   int y1 = cy + r;
   if (y0 < 0) y0 = 0;
   if (y1 > H - 1) y1 = H - 1;
   int ch = (c & 0xF7DE) >> 1;
   for (int y = y0; y <= y1; y++)
   {
      int dy = y - cy;
      int d = r * r - dy * dy;
      int hw = 0;
      while ((hw + 1) * (hw + 1) <= d) hw++;
      int xa = cx - hw;
      int xb = cx + hw;
      if (xa < 0) xa = 0;
      if (xb > W - 1) xb = W - 1;
      int row = y * stride;
      for (int x = xa; x <= xb; x++)
      {
         int v = display[row + x];
         display[row + x] = ((v & 0xF7DE) >> 1) + ch;
      }
   }
}

void ring(int cx, int cy, int r, uint16_t c, int W, int H)
{
   int steps = r * 7;
   if (steps < 16) steps = 16;
   for (int i = 0; i < steps; i++)
   {
      float a = i * 6.2831853 / steps;
      int x = cx + (int)(r * sin(a + 1.5707963));
      int y = cy + (int)(r * sin(a));
      if (x >= 0 && x < W && y >= 0 && y < H)
         display[y * stride + x] = c;
   }
}

int main()
{
   enableGraphicMode();
   setPixelSize(2);
   int W = width;
   int H = height;
   int n = 12;
   for (int i = 0; i < n; i++)
   {
      balls[i].r = H / 7 + rand(H / 5);
      balls[i].x = rand(W);
      balls[i].y = rand(H);
      balls[i].vx = (rand(5) + 1) * (rand(2) == 0 ? 1 : -1) * 0.6;
      balls[i].vy = (rand(5) + 1) * (rand(2) == 0 ? 1 : -1) * 0.6;
      balls[i].hue = rand(256);
   }
   uint16_t bg = color565(10, 0, 30);
   uint16_t white = color565(255, 255, 255);
   while (true)
   {
      int k = readKey();
      if (k == 27 || k == 'q') break;
      for (int y = 0; y < H; y++)
         vfill16(&display[y * stride], bg, W);
      for (int i = 0; i < n; i++)
      {
         balls[i].x = balls[i].x + balls[i].vx;
         balls[i].y = balls[i].y + balls[i].vy;
         if (balls[i].x < 0 || balls[i].x > W) balls[i].vx = -balls[i].vx;
         if (balls[i].y < 0 || balls[i].y > H) balls[i].vy = -balls[i].vy;
         balls[i].hue = (balls[i].hue + 1) % 256;
         int bx = (int)(balls[i].x);
         int by = (int)(balls[i].y);
         disc(bx, by, balls[i].r, hsv2(balls[i].hue, 220, 230), W, H);
         ring(bx, by, balls[i].r, white, W, H);
      }
      int s = W / (12 * 7);
      if (s < 1) s = 1;
      if (s > 8) s = 8;
      int tw = 5 * 12 * s;
      int cy = H / 2;
      textSize(s);
      textColor(0, 0, 0);
      drawText((W - tw) / 2 + 2, cy - 2 * s + 2, "Hello");
      textColor(255, 255, 255);
      drawText((W - tw) / 2, cy - 2 * s, "Hello");
      int s2 = s / 2;
      if (s2 < 1) s2 = 1;
      int tw2 = 10 * 12 * s2;
      textSize(s2);
      textColor(0, 0, 0);
      drawText((W - tw2) / 2 + 1, cy + 16 * s2 + 1, "from Claude");
      textColor(255, 230, 120);
      drawText((W - tw2) / 2, cy + 16 * s2, "from Claude");
      char *t = timeNow();
      int tl = 0;
      while (t[tl] != 0) tl++;
      int tw3 = tl * 12;
      int ty = cy + 16 * s2 + 22;
      textSize(1);
      textColor(0, 0, 0);
      drawText((W - tw3) / 2 + 1, ty + 1, t);
      textColor(180, 230, 255);
      drawText((W - tw3) / 2, ty, t);
      textColor(200, 200, 200);
      drawText(4, H - 4, "Esc/q quits");
      updateDisplay();
   }
   return 0;
}
