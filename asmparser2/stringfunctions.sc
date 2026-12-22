// XtOs32: asmparser2's examples/StringFunctions/StringFunctions.ino,
// adapted: colorName() and showText() were the sketch's C++ functions
// (bound with bindFunction()): they are the script's now, doing the same.
// The rest is unchanged: functions taking and returning strings.
//      run stringfunctions.sc

char *colors[] = {"red", "green", "blue"};

char *colorName(int i)
{
   return colors[i % 3];
}

void showText(char *t)
{
   printfln("showText: %s", t);
}

char *dayName(int d)
{
   if (d == 0)
      return "Sunday";
   if (d == 6)
      return "Saturday";
   return "a weekday";
}

char *evenOdd(int n, char *even, char *odd)
{
   if (n % 2 == 0)
      return even;
   return odd;
}

void main()
{
   for (int d = 0; d < 7; d++)
      printfln("day %d is %s", d, dayName(d));

   char *c = colorName(2);
   printfln("host colors: %s and %s", c, colorName(0));

   for (int n = 1; n <= 3; n++)
      showText(evenOdd(n, "even", "odd"));
}
