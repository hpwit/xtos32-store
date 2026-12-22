// XtOs32: asmparser2's examples/NetUdp/NetUdp.ino, adapted: says "hello N"
// to the whole network (UDP broadcast, port 4210) every second and prints
// what others send to that port. The sketch joined the Wi-Fi and ran main()
// as a task; on XtOs32 the network is the OS's (`wifi`) and main() runs as
// any script. Esc (or Ctrl+C) stops it; otherwise unchanged.
//      run netudp.sc      (two boards running it hear each other)

uint8_t buf[128];
char hello[32];

void main()
{
   if (!netReady())
   {
      printfln("no network: join one with `wifi` first");
      return;
   }
   int u = netUdp(4210);
   int count = 0;
   while (readKey() != 27)
   {
      count++;
      int n = 0;
      hello[0] = 'h'; hello[1] = 'e'; hello[2] = 'l'; hello[3] = 'l'; hello[4] = 'o';
      hello[5] = ' '; hello[6] = '0' + count % 10; hello[7] = 0;
      netSendTo(u, "255.255.255.255", 4210, hello, 7);
      // a second of listening: what came, from whom
      n = netRecv(u, buf, 127, 1000);
      while (n > 0)
      {
         buf[n] = 0;
         printfln("%s:%d says %s", netRemoteIP(u), netRemotePort(u), buf);
         n = netRecv(u, buf, 127, 0);
      }
   }
}
