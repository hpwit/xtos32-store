// XtOs32: asmparser2's examples/ForInArrays/ForInArrays.ino, adapted
// (nothing to change: the sketch only called main(); for-in loops over
// arrays of numbers, structures and strings).      run forinarrays.sc

int notes[] = {60, 62, 64, 65, 67, 69};
float weights[] = {0.5, 1.0, 1.5, 2.0, 2.5, 2.5};
int rows[] = {1, 2, 3};
int cols[] = {10, 20};
uint8_t levels[] = {0, 64, 128, 255};

struct voice
{
   int note;
   float gain;
};
voice voices[] = {{60, 0.5}, {64, 1.0}, {67, 0.25}};

char *colors[] = {"red", "green", "blue"};

struct item
{
   char *name;
   int price;
};
item shop[] = {{"apple", 3}, {"kiwi", 25}, {"melon", 120}};

int length(char *s)
{
   int n = 0;
   while (s[n] != 0)
      n++;
   return n;
}

void main()
{
   // 2. one element at a time
   printf("notes:");
   for (n in notes)
      printf(" %d", n);
   printfln("");

   int sum = 0;
   int highest = 0;
   for (n in notes)
   {
      sum = sum + n;
      if (n > highest)
         highest = n;
   }
   printfln("sum %d, highest %d", sum, highest);

   // 3. the C++ form, and a type of your choice
   printf("doubled:");
   for (int n : notes)
      printf(" %d", n * 2);
   printfln("");

   float total = 0;
   float wsum = 0;
   int i = 0;
   for (float w in weights)
   {
      total = total + w * notes[i];
      wsum = wsum + w;
      i++;
   }
   printfln("weighted average: %.2f", total / wsum);

   // 4. continue skips an element, break leaves the loop
   printf("odd notes until 67:");
   for (n in notes)
   {
      if (n == 67)
         break;
      if (n % 2 == 0)
         continue;
      printf(" %d", n);
   }
   printfln("");

   // 5. nested
   printf("pairs:");
   for (r in rows)
      for (c in cols)
         printf(" %d-%d", r, c);
   printfln("");

   // 6. an existing variable gets the elements
   int level = 0;
   for (level in levels)
   {
   }
   printfln("last level: %d", level);

   // 7. structures: v is the element, not a copy
   for (v in voices)
      v.gain = v.gain * 2;
   printf("voices:");
   for (v in voices)
      printf(" %d@%.2f", v.note, v.gain);
   printfln("");

   // 8. strings
   printf("colors:");
   int shortest = 100;
   for (c in colors)
   {
      printf(" %s", c);
      if (length(c) < shortest)
         shortest = length(c);
   }
   printfln(" (%d letters for the shortest)", shortest);

   for (i in shop)
      printfln("%s costs %d", i.name, i.price);
   shop[1].name = "golden kiwi";
   printfln("now: %s", shop[1].name);
}
