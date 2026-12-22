// XtOs32: asmparser2's examples/TaskParameters/TaskParameters.ino, adapted:
// the sketch read commands on the serial line and started the script's
// functions as tasks with their parameters (executeAsTask() with an int, an
// int and a float, a string). Here the command line is the script's
// (readKey(), typed characters echoed) and the tasks are its own
// (startTask()). A script task takes one int, so fibTask() is started as it
// is and countTask() and helloTask() through small runners that pass them
// their parameters from globals. The three task functions are unchanged.
//      run taskparameters.sc
//   fib 30          count 5 0.5          hello Ada          stop
// quit (or Esc, or Ctrl+C) leaves.

int fib(int n)
{
   if (n < 2)
      return n;
   return fib(n - 1) + fib(n - 2);
}

// one int parameter
void fibTask(int n)
{
   printfln("computing fib(%d)...", n);
   uint32_t start = millis();
   int value = fib(n);
   printfln("fib(%d) = %d   (%d ms)", n, value, millis() - start);
}

// an int and a float parameter
void countTask(int times, float pause)
{
   int ms = pause * 1000;
   for (int i = 1; i <= times; i++)
   {
      printfln("count %d / %d", i, times);
      delay(ms);
   }
   printfln("count done");
}

// a string parameter: the sketch passes the text's address
void helloTask(char *name)
{
   printfln("hello %s, from a script task", name);
}

// ---- what the sketch did ----

int countTimes;
float countPause;
char helloName[32];

void countRunner(int unused)
{
   countTask(countTimes, countPause);
}

void helloRunner(int unused)
{
   helloTask(helloName);
}

int tasks[8] = {-1, -1, -1, -1, -1, -1, -1, -1};

void started(int t)
{
   if (t < 0)
   {
      printfln("could not start the task");
      return;
   }
   for (int i = 0; i < 8; i++)
   {
      if (tasks[i] < 0 || !taskRunning(tasks[i]))
      {
         tasks[i] = t;
         return;
      }
   }
}

// stops the tasks still running; 1 if there was one
int stopAll()
{
   int any = 0;
   for (int i = 0; i < 8; i++)
   {
      if (tasks[i] >= 0 && taskRunning(tasks[i]))
      {
         stopTask(tasks[i]);
         any = 1;
      }
      tasks[i] = -1;
   }
   return any;
}

char line[64];
int len = 0;
int wordAt[4];
int nWords = 0;

// line cut into words (at most 4), each ended by a 0
void splitWords()
{
   nWords = 0;
   int i = 0;
   while (i < len && nWords < 4)
   {
      while (i < len && line[i] == ' ')
         i++;
      if (i >= len)
         break;
      wordAt[nWords] = i;
      nWords++;
      while (i < len && line[i] != ' ')
         i++;
      line[i] = 0;
      i++;
   }
}

bool same(int w, char *text)
{
   int at = wordAt[w];
   int i = 0;
   while (text[i] != 0)
   {
      if (line[at + i] != text[i])
         return false;
      i++;
   }
   return line[at + i] == 0;
}

// a word as a number: digits, a sign, a decimal point
float number(int w)
{
   if (w >= nWords)
      return 0.0;
   int at = wordAt[w];
   float sign = 1.0;
   if (line[at] == '-')
   {
      sign = -1.0;
      at++;
   }
   float value = 0.0;
   float scale = 0.0;
   while (line[at] != 0)
   {
      char c = line[at];
      if (c == '.')
         scale = 1.0;
      else if (c >= '0' && c <= '9')
      {
         value = value * 10.0 + (c - '0');
         scale = scale * 10.0;
      }
      at++;
   }
   if (scale > 0.0)
      value = value / scale;
   return sign * value;
}

void help()
{
   printfln("commands: fib <n>, count <times> <seconds>, hello <name>, stop, quit");
}

// false for quit
bool runCommand()
{
   splitWords();
   if (nWords == 0)
      return true;
   if (same(0, "quit"))
      return false;
   if (same(0, "stop"))
   {
      if (stopAll() == 1)
         printfln("stopped");
      else
         printfln("nothing running");
   }
   else if (same(0, "fib"))
   {
      int n = number(1);
      started(startTaskOn(fibTask, n, 255, 1, 16384));
   }
   else if (same(0, "count"))
   {
      countTimes = number(1);
      countPause = number(2);
      started(startTaskOn(countRunner, 0, 255, 1, 16384));
   }
   else if (same(0, "hello"))
   {
      // the previous hello may still read helloName
      stopAll();
      char *name = "world";
      if (nWords > 1)
         name = &line[wordAt[1]];
      int i = 0;
      while (name[i] != 0 && i < 31)
      {
         helloName[i] = name[i];
         i++;
      }
      helloName[i] = 0;
      started(startTask(helloRunner, 0));
   }
   else
      help();
   return true;
}

void main()
{
   help();
   while (true)
   {
      int c = readKey();
      if (c == 0)
      {
         delay(10);
         continue;
      }
      if (c == 27)
         return;
      if (c == 10 || c == 13)
      {
         printfln("");
         if (len > 0)
         {
            line[len] = 0;
            if (!runCommand())
               return;
            len = 0;
         }
      }
      else if (c == 8 || c == 127)
      {
         if (len > 0)
         {
            len--;
            printf("%c %c", 8, 8);
         }
      }
      else if (c >= 32 && c < 127 && len < 63)
      {
         line[len] = c;
         len++;
         printf("%c", c);
      }
   }
}
