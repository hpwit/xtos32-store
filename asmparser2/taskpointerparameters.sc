// XtOs32: asmparser2's examples/TaskPointerParameters/TaskPointerParameters.ino,
// adapted: the sketch started the script's functions as tasks with
// pointers to its own data (a string, an int array, its struct Target),
// waiting for each to end, then printed the target the script had moved
// and greeted again after changing the string. Here the data are the
// script's globals and the tasks its own (startTask(), waitTask()). A
// script task takes one int, so small runners call greet(), sumValues()
// and moveTarget() (unchanged) with those pointers.
//      run taskpointerparameters.sc

// the same fields, in the same order, as the sketch's Target below
struct target
{
   int x;
   int y;
   int hits;
};

// a string: char *, read where the sketch keeps it
void greet(char *name, int times)
{
   for (int i = 1; i <= times; i++)
      printfln("%d: hello %s", i, name);
}

// an array: a pointer and its length
void sumValues(int *values, int count)
{
   int total = 0;
   for (int i = 0; i < count; i++)
      total = total + values[i];
   printfln("%d values, sum %d", count, total);
}

// a structure: the script writes into the sketch's own struct
void moveTarget(target *t, int dx, int dy)
{
   t->x = t->x + dx;
   t->y = t->y + dy;
   t->hits = t->hits + 1;
   printfln("target moved to %d,%d (%d moves)", t->x, t->y, t->hits);
}

// ---- what the sketch did ----

char name[32];
int values[5] = {3, 14, 15, 92, 65};
target goal;

void setName(char *text)
{
   int i = 0;
   while (text[i] != 0 && i < 31)
   {
      name[i] = text[i];
      i++;
   }
   name[i] = 0;
}

void greetRunner(int times)
{
   greet(name, times);
}

void sumRunner(int count)
{
   sumValues(values, count);
}

void moveRunner(int unused)
{
   moveTarget(&goal, 5, -2);
}

// a task started, and waited for
void runTask(int t)
{
   if (t < 0)
   {
      printfln("could not start the task");
      return;
   }
   waitTask(t);
}

void main()
{
   setName("ESPLiveScript");
   goal.x = 10;
   goal.y = 20;
   goal.hits = 0;
   runTask(startTask(greetRunner, 3));
   runTask(startTask(sumRunner, 5));
   for (int i = 0; i < 2; i++)
      runTask(startTask(moveRunner, 0));
   printfln("in the sketch: target is at %d,%d after %d moves", goal.x, goal.y, goal.hits);
   setName("ESP32-S3");
   runTask(startTask(greetRunner, 1));
}
