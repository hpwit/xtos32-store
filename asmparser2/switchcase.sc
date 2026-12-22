// XtOs32: asmparser2's examples/SwitchCase/SwitchCase.ino, adapted (nothing
// to change: the sketch only called main(); switch with break, shared
// cases, fall-through and continue).      run switchcase.sc

#define RED 0
#define GREEN 1
#define YELLOW 2

char *colorName(int c)
{
   switch (c)
   {
   case RED:
      return "red";
   case GREEN:
      return "green";
   case YELLOW:
      return "yellow";
   default:
      return "?";
   }
}

void main()
{
   // 1. A state machine: every case ends with break.
   int light = RED;
   for (int step = 0; step < 4; step++)
   {
      printfln("light: %s", colorName(light));
      switch (light)
      {
      case RED:
         light = GREEN;
         break;
      case GREEN:
         light = YELLOW;
         break;
      case YELLOW:
         light = RED;
         break;
      }
   }

   // 2. Several cases sharing a body, and falling through on purpose.
   for (int day = 0; day < 7; day++)
   {
      switch (day)
      {
      case 0:
      case 6:
         printfln("day %d: weekend", day);
         break;
      case 5:
         printfln("day %d: friday!", day);
         // no break: carries on into default
      default:
         printfln("day %d: work", day);
      }
   }

   // 3. In a loop: break leaves the switch, continue goes to the next i.
   int sum = 0;
   for (int i = 0; i < 6; i++)
   {
      switch (i % 3)
      {
      case 0:
         continue;
      case 1:
         sum = sum + i;
         break;
      default:
         sum = sum + 100;
      }
      printfln("i=%d sum=%d", i, sum);
   }
}
