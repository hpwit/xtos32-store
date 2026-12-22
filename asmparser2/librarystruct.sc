// XtOs32: asmparser2's examples/LibraryStruct/LibraryStruct.ino, adapted:
// the sketch bound two structs of libraries it did not write (key_return
// of the USB keyboard library, tm of <time.h>) with BIND_STRUCT, set
// today to 6/11/2026 and lastKey to 'a' 4, ran main(), let mktime() put the
// date right, and called keyboard() with its own key 'z' 29. Here both
// structs are declared in the script with the same fields, mktime()'s
// day/month/year carrying is the script's normalize(), and main() does what
// the sketch did around the script's part (unchanged, renamed scriptMain()).
//      run librarystruct.sc

struct key_return
{
   uint8_t key_char;
   uint8_t key_code;
};

struct tm
{
   int tm_sec;
   int tm_min;
   int tm_hour;
   int tm_mday;
   int tm_mon;
   int tm_year;
   int tm_wday;
   int tm_yday;
   int tm_isdst;
};

key_return lastKey;
tm today;

// ---- the script of the sketch ----

void keyboard(key_return *k)
{
   printfln("script: key '%c' code %d", k->key_char, k->key_code);
}

void addDays(tm *t, int days)
{
   t->tm_mday = t->tm_mday + days;   // mktime() normalizes it afterwards
}

void scriptMain()
{
   printfln("script: today is %d/%d/%d", today.tm_mday, today.tm_mon + 1, today.tm_year + 1900);
   printfln("script: last key '%c' code %d", lastKey.key_char, lastKey.key_code);
   addDays(&today, 30);
}

// ---- what the sketch did around it ----

int daysIn(int month, int year)
{
   if (month == 1)
   {
      if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0)
         return 29;
      return 28;
   }
   if (month == 3 || month == 5 || month == 8 || month == 10)
      return 30;
   return 31;
}

// mktime()'s part here: a day past the end of the month goes on to the next
void normalize(tm *t)
{
   while (t->tm_mday > daysIn(t->tm_mon, t->tm_year + 1900))
   {
      t->tm_mday = t->tm_mday - daysIn(t->tm_mon, t->tm_year + 1900);
      t->tm_mon = t->tm_mon + 1;
      if (t->tm_mon > 11)
      {
         t->tm_mon = 0;
         t->tm_year = t->tm_year + 1;
      }
   }
}

void main()
{
   lastKey.key_char = 'a';
   lastKey.key_code = 4;
   today.tm_year = 2026 - 1900;
   today.tm_mon = 10;    // November
   today.tm_mday = 6;
   today.tm_hour = 12;
   scriptMain();
   normalize(&today);
   printfln("sketch: 30 days later it is %d/%d/%d", today.tm_mday, today.tm_mon + 1, today.tm_year + 1900);
   key_return k;
   k.key_char = 'z';
   k.key_code = 29;
   keyboard(&k);
}
