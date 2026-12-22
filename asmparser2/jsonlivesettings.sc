// XtOs32: asmparser2's examples/JsonLiveSettings/JsonLiveSettings.ino,
// adapted: the sketch ran main() as a task and, from its loop(), handed it
// a new JSON preset every 2 s, which the script's applySettings() (a host
// function) put into its `json` variables; wait() was the sketch's delay().
// XtOs32 gives a script no JSON, so applySettings() is now in the script:
// every 2 s it applies the next preset, field by field, as the JSON would
// have (a preset without a field leaves it as it was; a string too long is
// cut to fit). The script's main() is unchanged.
//      run jsonlivesettings.sc      Ctrl+C stops it.

json "speed" as int speed = 10;
json "color" as char color[12];
json "steps" as int steps[3];

// ---- what the sketch gave ----

int nextPreset = 0;
uint32_t lastPreset = 0;

void wait(int ms)
{
   delay(ms);
}

void setColor(char *text)
{
   int i = 0;
   while (text[i] != 0 && i < 11)
   {
      color[i] = text[i];
      i++;
   }
   color[i] = 0;
}

void setSteps(int a, int b, int c)
{
   steps[0] = a;
   steps[1] = b;
   steps[2] = c;
}

// the next preset, the first at once and then one every 2 s
void applySettings()
{
   if (nextPreset > 3)
      return;
   if (nextPreset > 0 && millis() - lastPreset <= 2000)
      return;
   lastPreset = millis();
   if (nextPreset == 0)
   {
      speed = 10;
      setColor("red");
      setSteps(1, 2, 3);
   }
   if (nextPreset == 1)
   {
      printfln("sketch: sending {\"speed\":25,\"color\":\"green\",\"steps\":[4,5,6]}");
      speed = 25;
      setColor("green");
      setSteps(4, 5, 6);
   }
   if (nextPreset == 2)
   {
      printfln("sketch: sending {\"color\":\"blue\"}");     // only the color changes
      setColor("blue");
   }
   if (nextPreset == 3)
   {
      printfln("sketch: sending {\"speed\":-5,\"color\":\"a very long name\",\"steps\":[7,8,9]}");
      speed = -5;
      setColor("a very long name");
      setSteps(7, 8, 9);
   }
   nextPreset++;
}

// ---- the script of the sketch ----

void main()
{
   int frame = 0;
   int position = 0;
   while (true)
   {
      applySettings();                  // new settings, if any, come in here
      position = position + speed;
      frame++;
      if (frame % 20 == 0)
         printfln("script: frame %d, position %d, speed %d, color %s, steps %d %d %d",
                  frame, position, speed, color, steps[0], steps[1], steps[2]);
      wait(50);
   }
}
