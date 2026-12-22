// XtOs32: asmparser2's examples/matouch/RainbowScript/RainbowScript.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - swapColorBytes(1) and setPixelSize(1) first; the loop goes on until Ctrl+C (1000000 frames before)
//   - XtOs32's own hsv2() (the same as the sketch's); the sketch printed the frames a second, not done here
//   run rainbowscript.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// Scrolling rainbow on the 800x480 RGB panel, drawn by an ESPLiveScript script
// straight into the frame buffer (led16), one frame per show16().

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// ===== the sketch's script =====
uint16_t line[800];

int main()
{
   swapColorBytes(1);
   setPixelSize(1);
   for (int t = 0; true; t++)
   {
      for (int x = 0; x < width; x++)
      {
         line[x] = hsv2(((x * 256) / width + t) % 256, 255, 255);
      }
      for (int y = 0; y < height; y++)
      {
         for (int x = 0; x < width; x++)
         {
            led16[y * stride + x] = line[x];
         }
      }
      show16();
   }
}
