// XtOs32: asmparser2's examples/CompileProgress/CompileProgress.ino,
// adapted: the sketch gave the compiler a progress callback
// (setCompileProgress()) that drew a bar while the script compiled, timed
// the compile, then called main() and printed what it returned. On XtOs32
// `run` does the compiling (the callback is the C++ API's, not a script's);
// main() now times its own work and prints the 200th prime itself.
//      run compileprogress.sc

int primes[200];

int isPrime(int n)
{
   if (n < 2)
      return 0;
   for (int d = 2; d * d <= n; d++)
      if (n % d == 0)
         return 0;
   return 1;
}

int fillPrimes()
{
   int count = 0;
   int n = 2;
   while (count < 200)
   {
      if (isPrime(n) == 1)
      {
         primes[count] = n;
         count++;
      }
      n++;
   }
   return primes[199];
}

int main()
{
   uint32_t t0 = micros();
   int result = fillPrimes();
   printfln("found in %u us", micros() - t0);
   printfln("the 200th prime is %d", result);
   return result;
}
