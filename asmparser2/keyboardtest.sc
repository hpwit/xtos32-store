// XtOs32: asmparser2's examples/KeyboardTest/KeyboardTest.ino, adapted: the
// sketch ran a USB host keyboard library which, at each key, filled its
// struct key_return (key_char, key_code: the USB HID code) and called the
// script's keyboard(). XtOs32 does not call into a running script: the
// struct is declared here as the library has it, and main() polls readKey(),
// fills `key` (the HID code worked out from the key: Enter 40, Backspace 42,
// letters 4 to 29...) and calls keyboard(). The script's keyboard() and
// main() are unchanged (main() renamed scriptMain(); setup_keyboard() has
// nothing to do now).      run keyboardtest.sc      Ctrl+C leaves.

struct key_return
{
   uint8_t key_char;
   uint8_t key_code;
};

key_return key;

void setup_keyboard(uint32_t handle)
{
}

// ---- the script of the sketch ----

char line[100];
int len = 0;

void keyboard()
{
   if (key.key_code == 40)            // Enter: show the line typed
   {
      printf("line (%d chars): ", len);
      for (int i = 0; i < len; i++)
         printf("%c", line[i]);
      printfln("");
      len = 0;
   }
   else if (key.key_code == 42)       // Backspace
   {
      if (len > 0)
         len--;
      printfln("backspace, %d chars", len);
   }
   else if (key.key_char != 0)
   {
      if (len < 99)
      {
         line[len] = key.key_char;
         len++;
      }
      printfln("key '%c' code %d", key.key_char, key.key_code);
   }
   else
      printfln("key code %d (no character)", key.key_code);
}

void scriptMain()
{
   setup_keyboard(_handle_);
   printfln("ready: type on the USB keyboard, Enter shows the line");
}

// ---- what the keyboard library did ----

// XtOs32's key (readKey()) to the USB HID code the library gave
int hidCode(int c)
{
   if (c >= 'a' && c <= 'z')
      return 4 + c - 'a';
   if (c >= 'A' && c <= 'Z')
      return 4 + c - 'A';
   if (c >= '1' && c <= '9')
      return 30 + c - '1';
   if (c == '0')
      return 39;
   if (c == 10)
      return 40;
   if (c == 27)
      return 41;
   if (c == 8)
      return 42;
   if (c == 9)
      return 43;
   if (c == ' ')
      return 44;
   if (c == 131)
      return 79;                     // right
   if (c == 130)
      return 80;                     // left
   if (c == 129)
      return 81;                     // down
   if (c == 128)
      return 82;                     // up
   return 0;                         // (a symbol: its code depends on the layout)
}

void main()
{
   scriptMain();
   while (true)
   {
      int c = readKey();
      if (c == 0)
      {
         delay(10);
         continue;
      }
      key.key_code = hidCode(c);
      if (c >= 32 && c < 127)
         key.key_char = c;
      else
         key.key_char = 0;
      keyboard();
   }
}
