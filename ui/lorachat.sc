// lorachat.sc: a chat over LoRa, between boards that have a radio (the
// T-Deck) and the same LoRa settings (`lora` in the shell). Type a line and
// Enter (or Send): it goes to everyone in range as "NAME: line", NAME the
// board's (its hostname). What comes shows in the list, with its signal.
// q or Esc closes (Ctrl+[ on the T-Deck: the trackball's press, then [).

int list;
int box;
int status;
int running = 1;
char packet[256];
char line[80];

// line = a + b + c (at most 79 characters)
void join(char *a, char *b, char *c)
{
   int n = 0;
   int i = 0;
   while (a[i] != 0 && n < 79)
   {
      line[n] = a[i];
      n++;
      i++;
   }
   i = 0;
   while (b[i] != 0 && n < 79)
   {
      line[n] = b[i];
      n++;
      i++;
   }
   i = 0;
   while (c[i] != 0 && n < 79)
   {
      line[n] = c[i];
      n++;
      i++;
   }
   line[n] = 0;
}

void show(char *text)
{
   // (a list keeps 32 lines: when full, it starts again)
   if (uiListCount(list) >= 32)
      uiListClear(list);
   int at = uiListAdd(list, text);
   list.value = at;
}

void onSend(int id)
{
   char *typed = box.text;
   if (typed[0] == 0)
      return;
   join(hostname(), ": ", typed);
   status.text = "sending...";
   uiUpdate();
   if (loraSend(line) == 0)
   {
      show(line);
      status.text = "sent";
   }
   else
      status.text = "not sent: no radio?";
   box.text = "";
}

void onQuit(int id)
{
   running = 0;
}

int main()
{
   uiTheme(2);
   uiBegin("LoRa chat");
   int quit = uiSideButton("Quit");
   uiOnPress(quit, onQuit);
   uiKey(quit, 27);

   int w = uiWidth();
   int h = uiHeight();
   int top = uiTop();
   int r = uiRowHeight();
   int m = 4;
   list = uiList(m, top, w - 2 * m, h - top - 2 * r - 3 * m);
   box = uiTextBox(m, h - 2 * r - m, w - 80 - 3 * m, r, "");
   int send = uiButton(w - 80 - m, h - 2 * r - m, 80, r, "Send");
   status = uiLabel(m, h - r, w - 2 * m, r, "");
   uiOnPress(send, onSend);
   uiOnPress(box, onSend);
   if (loraWaiting() < 0)
      status.text = "this board has no LoRa radio";
   else
      status.text = "listening";

   while (running == 1)
   {
      uiUpdate();
      if (loraReceive(packet, 256) >= 0)
      {
         char signal[24];
         int k = 0;
         int v = loraRssi();
         signal[k] = ' ';
         k++;
         signal[k] = '(';
         k++;
         if (v < 0)
         {
            signal[k] = '-';
            k++;
            v = -v;
         }
         if (v >= 100)
         {
            signal[k] = '0' + v / 100;
            k++;
         }
         if (v >= 10)
         {
            signal[k] = '0' + v / 10 % 10;
            k++;
         }
         signal[k] = '0' + v % 10;
         k++;
         signal[k] = ')';
         k++;
         signal[k] = 0;
         join(packet, signal, "");
         show(line);
         beep();
      }
      delay(10);
   }
   return 0;
}
