// XtOs32: asmparser2's examples/matouch/GameOfLife/GameOfLife.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - swapColorBytes(1) first; setPixelsize(2), clear(), hsv2() are XtOs32's own (the same as the sketch's):
//   -   400 x 240 cells on 800 x 480, 160 x 120 on the T-Deck's 320 x 240
//   run gameoflife.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// Game of Life on the 800x480 RGB panel, drawn by an ESPLiveScript script
// straight into the frame buffer (led16), one generation per show16().
// 800x480 cells, one pixel each (setPixelsize(1)). setPixelsize(2..5) gives bigger
// cells: the frame buffer keeps its 800 pixel stride, only its top-left part is shown.

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// ===== the sketch's script =====
uint8_t copy[480,800];
uint8_t line1[800];
uint8_t linec[800];

void create_leds(int o)
{
   uint16_t color = hsv2(o % 256, 255, 255);
   for (int j = 1; j < height - 1; j++)
   {
      for (int h = 0; h < width; h++)
      {
         line1[h] = linec[h];
         linec[h] = copy[j,h];
      }
      for (int i = 1; i < width - 1; i++)
      {
         int res = linec[i - 1] + linec[i + 1];
         res = res + line1[i - 1] + line1[i + 1] + line1[i];
         res = res + copy[j+1,i-1] + copy[j+1,i+1] + copy[j+1,i];
         bool alive = false;
         int l = copy[j,i];
         if (res == 3)
            alive = true;
         else
            alive = (l == 1 && res == 2) ? true : false;
         if (alive)
         {
            led16[j * stride + i] = color;
            copy[j,i] = 1;
         }
         else
         {
            led16[j * stride + i] = 0;
            copy[j,i] = 0;
         }
      }
   }
}

int main()
{
   swapColorBytes(1);
   setPixelsize(2);
   printfln("width:%d height:%d", width, height);
   while (true)
   {
      for (int h = 0; h < 480 * 800; h++)
      {
         copy[h] = 0;
      }
      for (int h = 0; h < height; h++)
      {
         copy[h,width/2] = 1;
      }
      clear();
      show16();
      for (int i = 0; i < 500; i++)
      {
         create_leds(i);
         show16();
      }
   }
}
