// XtOs32: asmparser2's examples/PrintFibonacciAssembly/PrintFibonacciAssembly.ino,
// adapted: the sketch drove the compiler itself to print the Xtensa
// assembly it generated (header, content, footer) and the binary's size,
// then called fib(10). Seeing the assembly is the C++ API's (XtOs32's `cc`
// gives the binary: `hexdump` shows its bytes); main() does the call.
//      run printfibonacciassembly.sc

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
   printfln("fib(10) = %d", fib(10));
}
