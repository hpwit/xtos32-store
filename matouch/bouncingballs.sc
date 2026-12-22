// XtOs32: asmparser2's examples/matouch/BouncingBalls/BouncingBalls.ino, adapted
//   - led16/show16() through the shim below; W and H the screen's width and height (800 x 480 were written), rows `stride` apart
//   - main(int n) is balls(n): `run bouncingballs.sc 80` for 80 balls (the sketch read a number from the Serial Monitor)
//   - XtOs32's own hsv2() and rand(); no swapColorBytes(): hsv2() and black are all the colours
//   run bouncingballs.sc [BALLS]        (Ctrl+C ends it)
//
// The sketch's own description:
// Bouncing balls on the 800x480 RGB panel, drawn by an ESPLiveScript script
// straight into the frame buffer (led16), one frame per show16().

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// rand(n): XtOs32's gives 0 to n - 1, the sketch's 0 to n (a ball's speed,
// size and place are drawn from it: no difference to be seen)

// ===== the sketch's script =====
#define max_nb_balls 100
#define rmax 30
#define rmin 12
// XtOs32: the screen's size, one less: a ball's mirrored half may reach
// one row (column) past its clamped edge
#define W (width - 1)
#define H (height - 1)
#define true 1

struct ball
{
   float vx, vy, xc, yc, r;
   // positions in the two previous frames: the buffer drawn into still holds
   // the frame from two show16() ago, the ball is erased where it was then
   float ox1, oy1, ox2, oy2;
   uint16_t color;
   void drawBall(float cx, float cy, uint16_t c)
   {
      int startx = cx - r;
      int r2 = r * r;
      int starty = cy - r;
      int _xc = cx;
      int _yc = cy;
      for (int i = startx; i <= _xc; i++)
         for (int j = starty; j <= _yc; j++)
         {
            int distance = (i - cx) ^ 2 + (j - cy) ^ 2;
            if (distance <= r2)
            {
               int i2 = 2 * _xc - i;
               int j2 = 2 * _yc - j;
               led16[j * stride + i] = c;
               led16[j * stride + i2] = c;
               led16[j2 * stride + i] = c;
               led16[j2 * stride + i2] = c;
            }
         }
   }
   void eraseBall()
   {
      drawBall(ox2, oy2, 0);
   }
   void updateBall()
   {
      xc += vx;
      yc += vy;
      if (xc >= (W - r - 1))
      {
         xc = W - r - 1;
         vx = -vx;
      }
      if (xc < (r + 1))
      {
         xc = r + 1;
         vx = -vx;
      }
      if (yc >= H - r - 1)
      {
         yc = H - r - 1;
         vy = -vy;
      }
      if (yc < r + 1)
      {
         yc = r + 1;
         vy = -vy;
      }
      ox2 = ox1;
      oy2 = oy1;
      ox1 = xc;
      oy1 = yc;
      drawBall(xc, yc, color);
   }
   ball()
   {
      vx = (rand(300) / 255 + 0.7) * 4;
      vy = (rand(280) / 255 + 0.5) * 4;
      r = (rmax - rmin) * (rand(280) / 180) + rmin;
      xc = W / 2 * (rand(280) / 255 + 0.3) + 15;
      yc = H / 2 * (rand(280) / 255 + 0.3) + 15;
      color = hsv2(rand(255), 255, 255);
      ox1 = xc;
      oy1 = yc;
      ox2 = xc;
      oy2 = yc;
   }
};

ball Balls[max_nb_balls];

// n: the number of balls (the sketch's main(int n), given by the sketch)
void balls(int n)
{
   int num = n;
   if (num < 1)
      num = 1;
   if (num > max_nb_balls)
      num = max_nb_balls;
   printfln("number of balls:%d", num);
   while (true)
   {
      // erase all the balls first, then draw them all: no full screen clear,
      // a 768 KB memset per frame starves the panel's line copy from PSRAM
      for (int i = 0; i < num; i++)
         Balls[i].eraseBall();
      for (int i = 0; i < num; i++)
         Balls[i].updateBall();
      show16();
   }
}

// XtOs32: run bouncingballs.sc [BALLS], 50 balls when not given (1 to 100).
// setPixelSize(1): the whole screen, both buffers black (a ball is erased
// in the buffer that held it two frames ago)
int main()
{
   int n = 50;
   if (argc > 0)
      n = arg(0);
   setPixelSize(1);
   balls(n);
   return 0;
}
