// XtOs32: asmparser2's examples/DisplayIcon/DisplayIcon.ino, adapted.
// Sprites and scrolling text over a rainbow, on a 128x96 matrix, 30000
// frames. The matrix is a script array shown scaled to the screen by show();
// hsv(h, s, v) is read hsvColor[hsv(h, s, v)] (a script function can't
// return a CRGB); sync() is show().
//     run displayicon.sc      (Ctrl+C ends it)
// ==================== XtOs32 shim ====================
// What the sketch's host gave the script, done here: the LED matrix as a
// script array, hsv(), show() and the rest. A script function can't return
// a CRGB, so hsv(h, s, v) puts its colour in hsvColor[0] and returns 0: the
// sketch's `hsv(h, s, v)` reads `hsvColor[hsv(h, s, v)]` below.
#define LED_WIDTH 128
#define LED_HEIGHT 96

CRGB leds[LED_WIDTH * LED_HEIGHT];

CRGB hsvColor[1];

// the sketch's integer HSV to RGB (hue 0-255 in 6 regions of 43)
int hsv(int h, int s, int v)
{
   h = h & 255;
   if (s <= 0)
   {
      hsvColor[0] = CRGB(v, v, v);
      return 0;
   }
   int region = h / 43;
   int remainder = (h - region * 43) * 6;
   int p = (v * (255 - s)) >> 8;
   int q = (v * (255 - ((s * remainder) >> 8))) >> 8;
   int t = (v * (255 - ((s * (255 - remainder)) >> 8))) >> 8;
   if (region == 0)
      hsvColor[0] = CRGB(v, t, p);
   else if (region == 1)
      hsvColor[0] = CRGB(q, v, p);
   else if (region == 2)
      hsvColor[0] = CRGB(p, v, t);
   else if (region == 3)
      hsvColor[0] = CRGB(p, q, v);
   else if (region == 4)
      hsvColor[0] = CRGB(t, p, v);
   else
      hsvColor[0] = CRGB(v, p, q);
   return 0;
}

// where the matrix goes on the screen, set by ledsScreen()
int ledScale;      // each LED shown ledScale x ledScale pixels
int ledStep;       // 1, or more when the matrix is larger than the screen
int ledCols;       // LEDs shown across and down
int ledRows;
int ledLeft;       // the matrix's top left corner on the screen
int ledTop;
int ledReport = 0;   // 1: show() prints the frame rate every 2 seconds
uint32_t ledFrames = 0;
uint32_t ledSince = 0;

// The graphic mode, its pixel size (setPixelSize) as large as the matrix
// allows (fewer pixels to write in show()), then the matrix centred, each
// LED a block of whole pixels. Panel sizes are read at run time.
void ledsScreen()
{
   enableGraphicMode();
   setPixelSize(1);
   int w = width;
   int h = height;
   int p = w / LED_WIDTH;
   if (h / LED_HEIGHT < p)
      p = h / LED_HEIGHT;
   if (p > 5)
      p = 5;
   if (p < 1)
      p = 1;
   setPixelSize(p);
   w = width;
   h = height;
   ledStep = 1;
   while ((LED_WIDTH + ledStep - 1) / ledStep > w || (LED_HEIGHT + ledStep - 1) / ledStep > h)
      ledStep++;
   ledCols = (LED_WIDTH + ledStep - 1) / ledStep;
   ledRows = (LED_HEIGHT + ledStep - 1) / ledStep;
   ledScale = w / ledCols;
   if (h / ledRows < ledScale)
      ledScale = h / ledRows;
   ledLeft = (w - ledCols * ledScale) / 2;
   ledTop = (h - ledRows * ledScale) / 2;
   ledSince = millis();
}

// the frame rate, every 2 seconds, as the sketch's show() printed it
void ledsCount()
{
   ledFrames++;
   uint32_t now = millis();
   if (ledReport && now - ledSince >= 2000)
   {
      printfln("show(): %d fps", ledFrames * 1000 / (now - ledSince));
      ledFrames = 0;
      ledSince = now;
   }
}

// the matrix to the screen: each LED's CRGB as an RGB565 pixel; with
// ledScale > 1, a row of blocks is written once, then copied down
void show()
{
   int s = ledScale;
   for (int y = 0; y < ledRows; y++)
   {
      uint16_t *row = &display[(ledTop + y * s) * stride + ledLeft];
      int ly = y * ledStep;
      for (int x = 0; x < ledCols; x++)
      {
         CRGB c = leds[ly * LED_WIDTH + x * ledStep];
         uint16_t pixel = ((c.red & 0xF8) << 8) | ((c.green & 0xFC) << 3) | (c.blue >> 3);
         if (s == 1)
            row[x] = pixel;
         else
            vfill16(&row[x * s], pixel, s);
      }
      for (int k = 1; k < s; k++)
         vcopy16(&row[k * stride], row, ledCols * s);
   }
   updateDisplay();
   ledsCount();
}

// the sketch's clear(): the LEDs off (XtOs32's clear() is the screen's)
void ledsClear()
{
   for (int i = 0; i < LED_WIDTH * LED_HEIGHT; i++)
      leds[i] = CRGB(0, 0, 0);
}


// the sketch's sync(): the frame shown
void sync()
{
   show();
}

// ==================== the sketch's script ====================
uint8_t ghostp[72]={  
  1,9,9,9,1,9,9,9,1,
  1,1,9,1,1,1,9,1,1,
  1,1,1,1,1,1,1,1,1,
  1,1,1,1,1,1,1,1,1,
  1,3,2,1,1,3,2,1,1,
  1,2,2,1,1,2,2,1,9,
  9,1,1,1,1,1,1,1,9,
  9,9,1,1,1,1,1,9,9};


CRGB palghost[4] = {CRGB(0,0,0), CRGB(255,0,0), CRGB(255,255,255), CRGB(0,0,255)};
CRGB palghost2[4] = {CRGB(0,0,0), CRGB(255,0,255), CRGB(255,255,255), CRGB(0,0,255)};

uint8_t mario[238]={
   100,3,3,100,100,100,100,100,100,100,100,100,100,100,100,100,100,
   100,3,3,3,2,2,2,2,2,2,100,100,100,100,100,100,100, 
   100,100,3,3,2,2,2,2,2,2,2,2,2,2,3,3,100,
   100,100,100,100,2,2,2,2,4,2,2,2,2,2,3,3,100,
    100,5,5,1,1,1,1,2,2,2,2,4,2,2,3,3,100, 
  5,5,1,1,1,1,1,2,1,1,1,2,100,100,3,3,100, 
    5,5,1,1,1,1,2,1,1,1,2,1,1,100,100,3,100,
  100,100,100,100,100,5,5,5,5,5,5,5,1,1,100,100,100,
  100,100,100,3,3,5,5,5,5,6,6,6,6,1,100,100,100,
  100,100,100,3,5,3,3,5,5,5,6,5,5,5,1,100,100,
  100,100,100,3,5,3,5,5,5,6,5,5,5,1,1,100,100,
  100,100,100,100,3,3,3,5,5,6,5,100,1,1,1,100,100, 
  100,100,100,100,1,1,1,1,1,1,1,1,1,5,5,100,100,
  100,100,100,100,100,1,1,1,1,1,100,100,5,5,5,100,100            
};
uint8_t cerise[196] = {
  100, 100, 100, 4, 4, 4, 4, 100, 100, 100, 100, 100, 100, 100,
  100, 100, 4, 1, 1, 1, 1, 4, 100, 100, 100, 100, 100, 100,
  100, 4, 1, 1, 2, 2, 1, 1, 4, 4, 4, 4, 100, 100,
  100, 4, 1, 1, 1, 1, 2, 1, 4, 1, 1, 1, 4, 100,
  100, 4, 1, 1, 1, 1, 1, 1, 4, 2, 2, 1, 1, 4,
  100, 4, 1, 1, 1, 1, 1, 1, 4, 1, 1, 2, 1, 4,
  100, 100, 4, 1, 1, 1, 1, 4, 1, 1, 1, 1, 1, 4,
  100, 100, 100, 4, 4, 3, 4, 1, 1, 1, 1, 1, 1, 4,
  100, 100, 100, 4, 3, 4, 100, 0, 1, 1, 1, 1, 4, 100,
  100, 100, 4, 3, 4, 4, 4, 3, 4, 4, 4, 4, 100, 100,
  100, 4, 4, 3, 4, 3, 3, 4, 100, 100, 100, 100, 100, 100,
  4, 3, 3, 3, 3, 4, 4, 100, 100, 100, 100, 100, 100, 100,
  4, 3, 3, 4, 4, 100, 100, 100, 100, 100, 100, 100, 100, 100,
  100, 4, 4, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100, 100
};


CRGB palm[7]={CRGB(255,0,0),CRGB(255,0,0), CRGB(0,0,255),CRGB(98,65,7),CRGB(255,255,0),CRGB(238,151,64),CRGB(0,0,0)};
CRGB palec[5] = {CRGB(0,0,0), CRGB(255,0,0), CRGB(255,255,255), CRGB(0,255,0),CRGB(0,0,0)};

void displaypic(int x, int y,char * pic,CRGB *palette, int h, int w)
{
//printf("x:%d y:%d\n",x,y);

for (int i=0;i<w;i++)
   {
      for(int j=0;j<h;j++)
      {
            if(pic[i+j*w]<9)
            {
               leds[(i+x)%128+((j+y)%96)*128]=palette[pic[i+j*w]];
            }
      }    
   }
}

// Amstrad CPC 464 style 8x8 letters, a to z, one byte per row
uint8_t cpcfont[208] = {
  0x00,0x00,0x78,0x0C,0x7C,0xCC,0x76,0x00,
  0xE0,0x60,0x7C,0x66,0x66,0x66,0xDC,0x00,
  0x00,0x00,0x7C,0xC6,0xC0,0xC6,0x7C,0x00,
  0x1C,0x0C,0x7C,0xCC,0xCC,0xCC,0x76,0x00,
  0x00,0x00,0x7C,0xC6,0xFE,0xC0,0x7C,0x00,
  0x1C,0x36,0x30,0x78,0x30,0x30,0x78,0x00,
  0x00,0x00,0x76,0xCC,0xCC,0x7C,0x0C,0xF8,
  0xE0,0x60,0x6C,0x76,0x66,0x66,0xE6,0x00,
  0x18,0x00,0x38,0x18,0x18,0x18,0x3C,0x00,
  0x06,0x00,0x06,0x06,0x06,0x66,0x66,0x3C,
  0xE0,0x60,0x66,0x6C,0x78,0x6C,0xE6,0x00,
  0x38,0x18,0x18,0x18,0x18,0x18,0x3C,0x00,
  0x00,0x00,0x6C,0xFE,0xD6,0xD6,0xC6,0x00,
  0x00,0x00,0xDC,0x66,0x66,0x66,0x66,0x00,
  0x00,0x00,0x7C,0xC6,0xC6,0xC6,0x7C,0x00,
  0x00,0x00,0xDC,0x66,0x66,0x7C,0x60,0xF0,
  0x00,0x00,0x76,0xCC,0xCC,0x7C,0x0C,0x1E,
  0x00,0x00,0xDC,0x76,0x60,0x60,0xF0,0x00,
  0x00,0x00,0x7E,0xC0,0x7C,0x06,0xFC,0x00,
  0x30,0x30,0x7C,0x30,0x30,0x36,0x1C,0x00,
  0x00,0x00,0xCC,0xCC,0xCC,0xCC,0x76,0x00,
  0x00,0x00,0xC6,0xC6,0xC6,0x6C,0x38,0x00,
  0x00,0x00,0xC6,0xD6,0xD6,0xFE,0x6C,0x00,
  0x00,0x00,0xC6,0x6C,0x38,0x6C,0xC6,0x00,
  0x00,0x00,0xC6,0xC6,0xC6,0x7E,0x06,0xFC,
  0x00,0x00,0x7E,0x4C,0x18,0x32,0x7E,0x00};

char *line1 = "here we are";
char *line2 = "second line";
CRGB paltext[3] = {CRGB(0,0,0), CRGB(255,255,0), CRGB(0,255,255)};

// draws t with its left edge at x; pixels off the screen are skipped
void drawtext(int x, int y, char *t, CRGB *pal, int color)
{
   int k = 0;
   while (t[k] != 0)
   {
      int c = t[k];
      if (c >= 97 && c <= 122)
      {
         for (int row = 0; row < 8; row++)
         {
            int bits = cpcfont[(c - 97) * 8 + row];
            for (int col = 0; col < 8; col++)
            {
               int px = x + k * 8 + col;
               if ((bits & (128 >> col)) != 0 && px >= 0 && px < 128)
                  leds[px + (y + row) * 128] = pal[color];
            }
         }
      }
      k++;
   }
}

void main()
{
   ledsScreen();




for(int m=0;m<30000;m++)
{
   
for(int i=0;i<128;i++)
{
    for(int j=0;j<96;j++)
    {
        leds[i+j*128]=hsvColor[hsv(i+j+m,255,100)];
    }
}

float pos=40*sin(3.14*(m%100)/50)+40;
float posy=40*sin(3.14*(m%100)/50+1.58)+40;
displaypic(posy,0 ,ghostp,palghost, 8,9);
displaypic(m,15,mario,palm,14,17);
displaypic(pos,posy,cerise,palec,14,14);

// two lines of text: the first scrolls left, the second right, each
// with a black shadow; 216 = 128 pixels of screen + 88 of text
int tx = 128 - m % 216;
drawtext(tx + 1, 67, line1, paltext, 0);
drawtext(tx, 66, line1, paltext, 1);
tx = m % 216 - 88;
drawtext(tx + 1, 81, line2, paltext, 0);
drawtext(tx, 80, line2, paltext, 2);

sync();
//print2(g,m);
}
}
