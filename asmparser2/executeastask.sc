// XtOs32: asmparser2's examples/ExecuteAsTask/ExecuteAsTask.ino, adapted:
// the sketch ran the script's ticking main() as a FreeRTOS task
// (executeAsTask()) and, from its loop(), paused it for 3 s, restarted it,
// killed it and started it again, over and over. Here the script does it
// itself: the ticker is a script task (startTask()), main() plays the
// sketch's loop(). A script task cannot be suspended from outside, so
// pause()/restart() become a flag the ticker looks at; kill() is
// stopTask(). XtOs32's own safe stop of a script is Ctrl+C (it also stops
// its tasks).      run executeastask.sc      Ctrl+C stops it.

int n = 0;          // the ticker's count: kept while paused, from 0 after a kill
int paused = 0;

void ticker(int unused)
{
   while (true)
   {
      if (paused == 0)
      {
         printfln("script task tick %d", n);
         n = n + 1;
         delay(1000);
      }
      else
         delay(10);
   }
}

void report(char *action, char *state)
{
   printfln("loop(): %s -> %s", action, state);
}

int main()
{
   report("compiled", "not started");
   int t = startTask(ticker, 0);
   if (t < 0)
   {
      printfln("could not start the task");
      return 1;
   }
   report("startTask(ticker)", "running");
   while (true)
   {
      delay(5000);
      paused = 1;
      report("pause", "paused");
      delay(3000);             // no ticks
      paused = 0;
      report("restart", "running");
      delay(3000);             // ticks carry on from where they stopped
      stopTask(t);
      report("stopTask()", "stopped");
      delay(2000);             // no ticks
      n = 0;
      t = startTask(ticker, 0);
      report("startTask(ticker) again", "running");
   }
   return 0;
}
