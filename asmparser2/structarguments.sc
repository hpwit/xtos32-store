// XtOs32: asmparser2's examples/StructArguments/StructArguments.ino,
// adapted: the structs ball and key_event were declared by the sketch
// (SCRIPT_STRUCT); they are declared here with the same fields. The sketch
// ran main(), then called keyboard() with a pointer to its own key_event
// {'a', 4}; the new main() does both (the old one is scriptMain()).
//      run structarguments.sc

struct ball
{
   int x;
   int y;
   int dx;
   int dy;
};

struct key_event
{
   char key;
   char code;
};

ball balls[3];

// by value: changes stay in the copy
int distance2(ball b, int x, int y)
{
   b.x = b.x - x;
   b.y = b.y - y;
   return b.x * b.x + b.y * b.y;
}

// by pointer: changes the caller's ball
void step(ball *b)
{
   b->x = b->x + b->dx;
   b->y = b->y + b->dy;
   if (b->x < 0 || b->x > 100)
      b->dx = -b->dx;
   if (b->y < 0 || b->y > 100)
      b->dy = -b->dy;
}

// a pointer to the first of n balls
void stepAll(ball *b, int n)
{
   for (int i = 0; i < n; i++)
      step(&b[i]);
}

void scriptMain()
{
   for (int i = 0; i < 3; i++)
   {
      balls[i].x = 10 * i;
      balls[i].y = 50;
      balls[i].dx = 3 + i;
      balls[i].dy = 2;
   }
   for (int t = 0; t < 20; t++)
      stepAll(balls, 3);
   for (int i = 0; i < 3; i++)
      printfln("ball %d at %d,%d, distance2 to the center %d", i, balls[i].x, balls[i].y, distance2(balls[i], 50, 50));

   ball one;
   one.x = 99;
   one.y = 50;
   one.dx = 5;
   one.dy = 0;
   step(&one);
   printfln("one bounced: x %d dx %d", one.x, one.dx);
}

// called by the sketch with a pointer to its own key_event
void keyboard(key_event *k)
{
   printfln("key '%c' code %d", k->key, k->code);
}

void main()
{
   scriptMain();
   key_event k;
   k.key = 'a';
   k.code = 4;
   keyboard(&k);
}
