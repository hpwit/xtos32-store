// counter.sc: a number that changes over a picture drawn once. The script
// draws its background a single time and then only writes the number:
// drawText() and drawNumber() leave the picture as it was, so the digits do
// not pile up.      run counter.sc      q or Ctrl+C stops it.

void background()
{
   for (int y = 0; y < height; y++)
      for (int x = 0; x < width; x++)
         display[y * stride + x] = color565(x / 4, y / 2, 90);
}

int main()
{
   enableGraphicMode();
   // (two frames are shown in turn: the picture goes into both)
   background();
   updateDisplay();
   background();
   updateDisplay();
   int n = 0;
   while (readKey() != 'q')
   {
      textSize(4);
      textColor(255, 255, 255);
      drawText(60, 150, "frames drawn");
      textColor(255, 220, 60);
      drawNumber(60, 280, n * 37);
      updateDisplay();
      n = n + 1;
      delay(30);
   }
   return 0;
}
