// XtOs32: asmparser2's examples/PrintBinaryHex/PrintBinaryHex.ino, adapted:
// the sketch compiled the script with the C++ API and printed the binary's
// bytes in hex (printBinaryHex()), then a 12-byte sample buffer with
// printHex() at 4 bytes a line. On XtOs32 the compiled binary is a file:
//      cc printbinaryhex.sc         (writes printbinaryhex.bin)
//      run printbinaryhex.sc        (prints that file as printHex() did)
// `hexdump printbinaryhex.bin` shows it too, and `run printbinaryhex.bin`
// runs it without compiling. printHex() is now the script's.

int fact(int h)
{
   if (h == 1)
   {
      return 1;
   }
   return h * fact(h - 1);
}

// as the library's printHex(): an offset, then bytesPerLine bytes a line
void printHex(uint8_t *data, int size, int bytesPerLine)
{
   if (size <= 0)
   {
      printfln("(empty)");
      return;
   }
   for (int offset = 0; offset < size; offset += bytesPerLine)
   {
      printf("%06x: ", offset);
      int lineEnd = offset + bytesPerLine;
      if (lineEnd > size)
         lineEnd = size;
      for (int i = offset; i < lineEnd; i++)
         printf("%02x ", data[i]);
      printfln("");
   }
}

uint8_t binary[16384];
uint8_t sample[12] = {0xDE, 0xAD, 0xBE, 0xEF, 1, 2, 3, 4, 5, 6, 7, 8};

void main()
{
   int size = loadFile("printbinaryhex.bin", binary, 16384);
   if (size <= 0)
      printfln("no printbinaryhex.bin: `cc printbinaryhex.sc` makes it");
   else
   {
      printfln("compiled '%s': %d bytes (the file cc wrote)", "fact()/main()", size);
      printfln("");
      printHex(binary, size, 16);
   }
   printfln("");
   printfln("printHex() is generic -- also works on any other buffer, e.g.");
   printfln("an unrelated 12-byte buffer at 4 bytes/line:");
   printHex(sample, 12, 4);
   printfln("(and fact(6) = %d)", fact(6));
}
