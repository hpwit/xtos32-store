// brightness.sc (console look): the screen's brightness, on XtOs32.
//
// The slider sets the backlight from 1 to 100 as it moves
// (setBrightness()); the side bar's buttons go to three levels at once.
// brightness() gives the level in use; the last one is kept for the next
// start when the script ends. Keys: d, m, f for dim, medium and full, q to
// exit.      run /examples/ui/console/brightness.sc

int level;     // the slider
int reading;   // its value, shown
int status;    // the line at the bottom

// the colour scheme's roles, for uiColor()
#define ACCENT 3
#define THIRD 5

void show(int value, char *what)
{
   setBrightness(value);
   level.value = value;
   uiSetNumber(reading, value);
   status.text = what;
}

void onLevel(int id)
{
   setBrightness(level.value);
   uiSetNumber(reading, level.value);
   status.text = "Set by the slider";
}

void onDim(int id)
{
   show(15, "Dim");
}

void onMedium(int id)
{
   show(50, "Medium");
}

void onFull(int id)
{
   show(100, "Full");
}

void onExit(int id)
{
   uiQuit();
}

int main()
{
   uiTheme(1);
   uiBegin("Brightness");
   int dim = uiSideButton("Dim");
   int medium = uiSideButton("Medium");
   int full = uiSideButton("Full");
   int quit = uiSideButton("Exit");
   uiOnPress(dim, onDim);
   uiOnPress(medium, onMedium);
   uiOnPress(full, onFull);
   uiOnPress(quit, onExit);
   uiKey(dim, 'd');
   uiKey(medium, 'm');
   uiKey(full, 'f');
   uiKey(quit, 'q');

   int w = uiWidth();
   int h = uiHeight();
   int top = uiTop();

   uiLabel(0, top, w, 24, "Screen brightness");
   level = uiSlider(0, top + 40, w - 70, 36, 1, 100);
   reading = uiLabel(w - 60, top + 40, 60, 36, "");
   reading.textColor = uiColor(ACCENT);
   uiOnPress(level, onLevel);

   status = uiLabel(0, h - 34, w, 30, "");
   status.backColor = uiColor(THIRD);

   int now = brightness();
   if (now < 0)
   {
      level.value = 100;
      status.text = "This board cannot dim its backlight";
   }
   else
   {
      level.value = now;
      uiSetNumber(reading, now);
      status.text = "Move the slider";
   }

   uiRun();
   return 0;
}
