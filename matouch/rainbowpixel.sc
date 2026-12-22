// XtOs32: asmparser2's examples/matouch/RainbowPixel/RainbowPixel.ino, adapted
//   - led16/show16() through the shim below, rows `stride` apart (800 was written)
//   - swapColorBytes(1) and setPixelSize(1) first: the screen, byte-swapped RGB565 as the sketch's hsv2() made
//   - XtOs32's own hsv2() and micros() (the same as the sketch's)
//   run rainbowpixel.sc        (Ctrl+C ends it)
//
// The sketch's own description:
// The classical rainbow, one pixel at a time, on the 800x480 RGB panel: every
// pixel is hsv2(x + y + i, 255, 255), and i goes up by 1 each frame (the
// SolarOS manual's example, at the panel's full resolution).
// examples/matouch/ShaderRainbow draws the same picture with a shader, 8
// pixels at a time.
//
// Every 100 frames it prints how long a frame's 384000 pixels take:
//   BENCH pixel by pixel: ... us a frame

// ===== XtOs32 shim: what the sketch bound =====
// led16, the sketch's frame buffer: XtOs32's display (rows `stride` apart)
#define led16 display

// show16(): the frame shown, the other buffer to draw into
void show16()
{
   updateDisplay();
}

// ===== the sketch's script =====
int main()
{
   swapColorBytes(1);
   setPixelSize(1);
   uint32_t spent = 0;
   int i = 0;
   while (true)
   {
      uint32_t t0 = micros();
      for (int y = 0; y < height; y++)
      {
         for (int x = 0; x < width; x++)
         {
            led16[y * stride + x] = hsv2(x + y + i, 255, 255);
         }
      }
      spent = spent + (micros() - t0);
      show16();
      i = i + 1;
      if (i % 100 == 0)
      {
         printfln("BENCH pixel by pixel: %d us a frame", spent / 100);
         spent = 0;
      }
   }
}
