// XtOs32: asmparser2's examples/NetTelnetChat/NetTelnetChat.ino, adapted: a
// chat for up to 4 telnet clients, what one types going to the others. The
// sketch joined the Wi-Fi and bound delay(); both are XtOs32's here. Port
// 2323 instead of 23 (XtOs32's remote shell, `telnetd`, has 23). share()'s
// parameter `from` is now `sender` (from is a word of the language: the
// original did not compile). The clients[] table is the script's own. Esc
// (or Ctrl+C) closes the chat.
//      run nettelnetchat.sc      then, from computers: telnet <address> 2323

#define PORT 2323

int clients[4];
uint8_t line[128];

// what client `sender` typed, to every other client
void share(int sender, int n)
{
   line[n] = 0;
   for (int i = 0; i < 4; i++)
   {
      if (clients[i] >= 0 && i != sender)
      {
         netPrint(clients[i], netRemoteIP(clients[sender]));
         netPrint(clients[i], "> ");
         netSend(clients[i], line, n);
      }
   }
}

void main()
{
   if (!netReady())
   {
      printfln("no network: join one with `wifi` first");
      return;
   }
   for (int i = 0; i < 4; i++)
      clients[i] = -1;
   int server = netListen(PORT);
   if (server < 0)
   {
      printfln("chat: cannot listen on port %d", PORT);
      return;
   }
   printfln("chat: telnet %s %d     (Esc closes it)", netLocalIP(), PORT);
   while (readKey() != 27)
   {
      // a newcomer, if one is there
      int c = netAccept(server, 0);
      if (c >= 0)
      {
         int placed = 0;
         for (int i = 0; i < 4; i++)
         {
            if (placed == 0 && clients[i] < 0)
            {
               clients[i] = c;
               placed = 1;
               netPrint(c, "welcome to the chat\n");
               printfln("chat: %s joined", netRemoteIP(c));
            }
         }
         if (placed == 0)
         {
            netPrint(c, "the chat is full\n");
            netClose(c);
         }
      }
      // what each one typed
      for (int i = 0; i < 4; i++)
      {
         if (clients[i] >= 0)
         {
            int n = netRecv(clients[i], line, 127, 0);
            if (n > 0)
               share(i, n);
            if (n < 0)
            {
               printfln("chat: %s left", netRemoteIP(clients[i]));
               netClose(clients[i]);
               clients[i] = -1;
            }
         }
      }
      delay(20);
   }
   printfln("chat: closed");
}
