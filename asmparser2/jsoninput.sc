// XtOs32: asmparser2's examples/JsonInput/JsonInput.ino, adapted: the sketch
// ran main() three times, each with a JSON document filling the `json ...
// as` variables (exec.execute("main", json), then updateJson() for a part),
// and showed that a broken JSON is refused. XtOs32 gives a script no JSON
// (its json variables keep their defaults: speed 50, the others 0), so the
// declarations are kept as they were and useJson() writes into them what
// each of the sketch's documents held. The script's main() is unchanged
// (renamed scriptMain()).      run jsoninput.sc

json dp.value as int g2;              // v1's form: an unquoted path
json dp.test as int g;
json dp2 as float x;
json "name" as char label[16];        // a string, cut to fit if longer
json "steps" as int steps[3];         // a JSON array fills an array
json "speed" as int speed = 50;       // 50 unless the JSON has a "speed"

int fib(int h)
{
   if (h <= 1)
      return h;
   return fib(h - 1) + fib(h - 2);
}

void scriptMain()
{
   int d = x * 5;
   printfln("%s: x * 5 = %d, speed %d", label, d, speed);
   printfln("fib of %d is %d", g2, fib(g2));
   printfln("fib of %d is %d", g, fib(g));
   printfln("steps %d %d %d", steps[0], steps[1], steps[2]);
}

// ---- what the sketch's JSON documents did ----

// a string into label, cut to fit (15 characters and the 0)
void setLabel(char *text)
{
   int i = 0;
   while (text[i] != 0 && i < 15)
   {
      label[i] = text[i];
      i++;
   }
   label[i] = 0;
}

void useJson(int document)
{
   if (document == 1)
   {
      // {"dp":{"value":6,"test":12},"dp2":4.5,"name":"first run","steps":[1,2,3]}
      g2 = 6;
      g = 12;
      x = 4.5;
      setLabel("first run");
      steps[0] = 1;
      steps[1] = 2;
      steps[2] = 3;
   }
   if (document == 2)
   {
      // {"dp":{"value":10,"test":20},"dp2":7.5854,"name":"second run","steps":[4,5,6],"speed":80}
      g2 = 10;
      g = 20;
      x = 7.5854;
      setLabel("second run");
      steps[0] = 4;
      steps[1] = 5;
      steps[2] = 6;
      speed = 80;
   }
   if (document == 3)
   {
      // updateJson("{\"dp\":{\"value\":15}}"): only g2 changes
      g2 = 15;
   }
}

void main()
{
   useJson(1);
   scriptMain();
   useJson(2);
   scriptMain();
   useJson(3);
   scriptMain();
   // the sketch's last call, execute("main", "{not json"), was refused:
   printfln("the last JSON was refused");
}
