// XtOs32: asmparser2's examples/NetHttpPing/NetHttpPing.ino, adapted: the
// sketch joined the Wi-Fi itself (WiFi.begin()) and registered the net
// functions; on XtOs32 both are the OS's (`wifi` joins a network), so
// main() only checks that there is one first. The script is otherwise
// unchanged.      run nethttpping.sc

uint8_t buf[257];

// the answer to GET / on socket s, its first 256 bytes printed
int get(int s, char *host)
{
   if (s < 0)
      return -1;
   netPrint(s, "GET / HTTP/1.1\nHost: ");
   netPrint(s, host);
   netPrint(s, "\nConnection: close\n\n");
   int total = 0;
   int n = netRecv(s, buf, 256, 5000);
   while (n > 0)
   {
      if (total == 0)
      {
         buf[n] = 0;
         printfln("%s", buf);
      }
      total = total + n;
      n = netRecv(s, buf, 256, 5000);
   }
   netClose(s);
   return total;
}

int main()
{
   if (!netReady())
   {
      printfln("no network: join one with `wifi` first");
      return 1;
   }
   printfln("address %s", netLocalIP());
   printfln("ping 8.8.8.8: %d ms", netPing("8.8.8.8", 1000));
   printfln("ping example.com: %d ms", netPing("example.com", 1000));
   printfln("http: %d bytes", get(netConnect("example.com", 80), "example.com"));
   printfln("https: %d bytes", get(netConnectTLS("example.com", 443), "example.com"));
   return 0;
}
