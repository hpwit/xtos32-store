// testyvesai.sc: wide rainbow sine scroller with lower music, Esc or q quits
char *msg = "     HELLO FROM XTOS32 ... LIVESCRIPT RAINBOW SCROLLER ... ENJOY THE COLORS AND THE MUSIC ...     ";
char cb[24][2];

int msgLen()
{
   int n = 0;
   while (msg[n] != 0) n++;
   return n;
}

int main()
{
   enableGraphicMode();
   setPixelSize(2);
   int W = width;
   int H = height;
   int S = stride;
   int ts = H / 60;
   if (ts < 2) ts = 2;
   if (ts > 8) ts = 8;
   int cw = 12 * ts;
   int len = msgLen();
   int total = len * cw;
   float off = 0;
   int t = 0;
   synthWave(1);
   synthEnvelope(10, 200, 60, 300);
   playMusic("t96 l8 o2 c g o3 c e d o2 g b o3 d c o2 g a f g4 r4;t96 l2 o1 c g a f", 1);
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
      // scrolling text, each character colored and waving
      textSize(ts);
      int first = (int)(off) / cw;
      int n = 0;
      for (int i = first; i < first + W / cw + 2 && n < 22; i++)
      {
         int idx = i % len;
         int x = i * cw - (int)(off);
         float a = (x + t * 3) * 0.015;
         int y = H / 2 + (int)(sin(a) * amp) + 7 * ts;
         cb[n][0] = msg[idx];
         cb[n][1] = 0;
         int hue = (idx * 12 + t * 4) % 256;
         int r = sin8(hue);
         int g = sin8((hue + 85) % 256);
         int b = sin8((hue + 170) % 256);
         textColor(r, g, b);
         drawText(x, y, &cb[n][0]);
         n++;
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
