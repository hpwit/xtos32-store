// XtOs32: asmparser2's examples/SchedulerDemo/SchedulerDemo.ino, adapted:
// the sketch added three scripts to its scriptScheduler (busy: counts
// primes flat out, pinned to core 1; blink: counts 10 times a second;
// countdown: 5 to 1, then ends), ran them as tasks, and over 10 s paused
// and restarted busy, killed blink, removed countdown, ran blink again and
// removed everything, listing them and their counters (host variables)
// each second. Here the three scripts' main() are three tasks of this
// script (startTask()/startTaskOn()), the counters are its globals, and
// main() plays the sketch's loop(). A task cannot be suspended from
// outside: pausing busy is a flag it looks at; kill and remove are
// stopTask().      run schedulerdemo.sc      (10 s, then it ends)

uint32_t busyCount = 0;
uint32_t blinkCount = 0;
uint32_t countdownCount = 0;
int busyPaused = 0;

// ---- busyScript ----

bool isPrime(int n)
{
   if (n < 2)
      return false;
   for (int d = 2; d * d <= n; d++)
      if (n % d == 0)
         return false;
   return true;
}

void busy(int unused)
{
   int n = 2;
   while (true)
   {
      if (isPrime(n))
         busyCount++;
      n++;
      if (n % 500 == 0)
         delay(1);
      if (n > 1000000)
         n = 2;
      while (busyPaused == 1)
         delay(10);
   }
}

// ---- blinkScript ----

void blink(int unused)
{
   while (true)
   {
      blinkCount++;
      delay(100);
   }
}

// ---- countdownScript ----

void countdown(int unused)
{
   for (int i = 5; i > 0; i--)
   {
      printfln("countdown: %d", i);
      countdownCount++;
      delay(300);
   }
   printfln("countdown: done");
}

// ---- what the sketch did with its scheduler ----

char *names[3] = {"busy", "blink", "countdown"};
int task[3] = {-1, -1, -1};
int added[3] = {1, 1, 1};

void list()
{
   for (int i = 0; i < 3; i++)
   {
      if (added[i] == 0)
         continue;
      char *state = "not started";
      if (task[i] >= 0)
      {
         if (taskRunning(task[i]))
         {
            if (i == 0 && busyPaused == 1)
               state = "paused";
            else
               state = "running";
         }
         else
            state = "stopped";
      }
      printfln("    %s: %s", names[i], state);
   }
   if (added[0] + added[1] + added[2] == 0)
      printfln("    (no scripts)");
}

// stops a task (kill), 1 if it was running
int kill(int i)
{
   int was = 0;
   if (task[i] >= 0 && taskRunning(task[i]))
      was = 1;
   if (task[i] >= 0)
      stopTask(task[i]);
   return was;
}

void showCounters()
{
   printfln("    counters: busy %u  blink %u  countdown %u", busyCount, blinkCount, countdownCount);
   printfln("");
}

void main()
{
   printfln("--- 3 scripts added");
   list();
   task[0] = startTaskOn(busy, 0, 1, 1, 8192);     // pinned to core 1
   task[1] = startTask(blink, 0);
   task[2] = startTask(countdown, 0);
   printfln("");
   printfln("--- all running");
   for (int step = 1; step <= 10; step++)
   {
      delay(1000);
      if (step == 1)
      {
         busyPaused = 1;
         printfln("--- pause busy: %d", 1);
      }
      if (step == 3)
      {
         busyPaused = 0;
         printfln("--- restart busy: %d", 1);
      }
      if (step == 5)
         printfln("--- kill blink: %d", kill(1));
      if (step == 6)
      {
         kill(2);
         added[2] = 0;
         printfln("--- remove countdown: %d", 1);
      }
      if (step == 7)
      {
         task[1] = startTask(blink, 0);
         printfln("--- run blink again: %d", task[1] >= 0);
      }
      if (step == 9)
      {
         printfln("--- remove everything");
         for (int i = 0; i < 3; i++)
         {
            kill(i);
            added[i] = 0;
         }
      }
      printfln("t = %d s", step);
      list();
      showCounters();
   }
   printfln("SCHED DONE");
}
