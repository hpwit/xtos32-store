// XtOs32: asmparser2's examples/MemoryAllocator/MemoryAllocator.ino,
// adapted: the script is unchanged (alloc(), writeInt(), readInt(), free():
// memory taken and given back by the script); main() now also prints the
// line the sketch printed after it (the old main() is scriptMain()).
//      run memoryallocator.sc

void scriptMain()
{
   uint32_t b;
   b = alloc(40);
   printfln("b=%u", b);
   int i;
   for (i = 0; i < 10; i++)
      writeInt(b, i*4, i*i);
   int sum;
   sum = 0;
   for (i = 0; i < 10; i++)
      sum = sum + readInt(b, i*4);
   printfln("sum of squares 0..9 = %d", sum);
   free(b);
}

void main()
{
   scriptMain();
   printfln("********** done **********");
}
