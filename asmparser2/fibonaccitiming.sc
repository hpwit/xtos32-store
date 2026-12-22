// XtOs32: asmparser2's examples/FibonacciTiming/FibonacciTiming.ino,
// adapted: the sketch timed the script's recursive fib(40) from C++ with
// micros(); main() does it now. fib(40) takes a few seconds (and, being
// pure computing, does not look at Ctrl+C until it is done): give a smaller
// n as an argument for a quicker run.
//      run fibonaccitiming.sc        run fibonaccitiming.sc 30

int fib(int n)
{
   if (n < 2)
   {
      return n;
   }
   return fib(n - 1) + fib(n - 2);
}

void main()
{
   int n = 40;
   if (argc > 0)
      n = arg(0);
   uint32_t start = micros();
   int result = fib(n);
   uint32_t elapsed = micros() - start;
   float seconds = elapsed;
   seconds = seconds / 1000000.0;
   printfln("fib(%d) = %d, took %u us (%.3f s)", n, result, elapsed, seconds);
}
