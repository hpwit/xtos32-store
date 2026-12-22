// settings.sc: the board's settings, in the console look.
//
//   Sound, screen   brightness, the screen's sleep, volume, the speaker,
//                   the keyboard on the screen at the start
//   Network         the Wi-Fi network (Scan lists the networks around in a
//                   window: choose one, Connect), the file server, the
//                   time server and the time zone
//   Bluetooth       on or off, the keyboard paired, its layout, pairing
//
// Keys: 1 2 3 choose a page, s scans, q closes. What is changed is kept
// (the shell's commands do the same: brightness, blank, volume, sound,
// wifi, httpd, ntp, tz, ble, layout).

#define MOST 64

// the colour scheme's roles, for uiColor()
#define ACCENT 3
#define SECOND 4
#define THIRD 5
#define ALERT 6

int widgets[MOST];
int pageOf[MOST];
int count = 0;
int page = 0;
int running = 1;

int status;          // the line at the bottom

// page 0
int brightBar;
int brightShown;
int sleepList;
int volumeBar;
int volumeShown;
int speakerBox;
int keyboardBox;
int clickBox;
char *sleepChoices = "Never|1 minute|5 minutes|10 minutes|30 minutes";
int sleepMinutes[5];

// page 1
int netShown;
int serverBox;
int remoteBox;
int updatesBox;
int clockShown;
int timeBox;
int zoneList;
char *zoneNames = "UTC|Paris, Brussels (summer)|London|New York";
char zoneChoices[160];   // the names, after the zone set now when it is not one of them
int zoneFirst = 0;       // 1: the first choice is that zone
char *zoneRules = "UTC0|CET-1CEST,M3.5.0,M10.5.0/3|GMT0BST,M3.5.0/1,M10.5.0|EST5EDT,M3.2.0,M11.1.0";

// the networks found: their window
int found;
int foundTitle;
int foundList;
int foundConnect;
int foundCancel;
int foundCount = 0;
int foundShown = 0;

// page 2
int bleBox;
int keyboardShown;
int layoutList;

char line[80];
char part[64];

// ---- texts ----

// src at line[at]: the place after it
int put(int at, char *src)
{
   int i = 0;
   while (src[i] != 0 && at < 78)
   {
      line[at] = src[i];
      at++;
      i++;
   }
   line[at] = 0;
   return at;
}

int putNumber(int at, int n)
{
   char digits[12];
   int k = 0;
   int negative = 0;
   if (n < 0)
   {
      negative = 1;
      n = -n;
   }
   if (n == 0)
   {
      digits[0] = '0';
      k = 1;
   }
   while (n > 0 && k < 11)
   {
      digits[k] = '0' + n % 10;
      n = n / 10;
      k++;
   }
   if (negative == 1 && at < 78)
   {
      line[at] = '-';
      at++;
   }
   while (k > 0 && at < 78)
   {
      k--;
      line[at] = digits[k];
      at++;
   }
   line[at] = 0;
   return at;
}

// spaces up to column `to`
int padTo(int at, int to)
{
   while (at < to && at < 78)
   {
      line[at] = ' ';
      at++;
   }
   line[at] = 0;
   return at;
}

// part k of a list "A|B|C" into part[]
void pick(char *all, int k)
{
   int i = 0;
   int n = 0;
   while (all[i] != 0 && k > 0)
   {
      if (all[i] == '|')
         k--;
      i++;
   }
   while (all[i] != 0 && all[i] != '|' && n < 63)
   {
      part[n] = all[i];
      n++;
      i++;
   }
   part[n] = 0;
}

int same(char *a, char *b)
{
   int i = 0;
   while (a[i] != 0 && a[i] == b[i])
      i++;
   if (a[i] == b[i])
      return 1;
   return 0;
}

void say(char *text)
{
   status.text = text;
}

// a caption at the left of a row: its box holds the text at the size of
// the switches' texts (a console label takes the largest that fits its box)
int narrow = 0;           // a screen narrower than 640 (the T-Deck's): thin rows, short labels
int sides[4];             // the side bar's buttons

// a text for the wide screen, or a shorter one for the narrow
char *pick(char *wide, char *small)
{
   if (narrow == 1)
      return small;
   return wide;
}

int caption(int y, int w, int r, char *text)
{
   if (narrow == 1)
      return uiLabel(0, y, w, r, text);
   return uiLabel(0, y + (r - 32) / 2, w, 32, text);
}

// ---- pages ----

// a widget of page p
int on(int p, int w)
{
   if (count < MOST)
   {
      widgets[count] = w;
      pageOf[count] = p;
      count++;
   }
   return w;
}

void showFound(int shown)
{
   foundShown = shown;
   found.visible = shown;
   foundTitle.visible = shown;
   foundList.visible = shown;
   foundConnect.visible = shown;
   foundCancel.visible = shown;
}

void showPage(int p)
{
   page = p;
   showFound(0);
   for (int i = 0; i < count; i++)
   {
      int w = widgets[i];
      if (pageOf[i] == p)
         w.visible = 1;
      else
         w.visible = 0;
   }
}

// what changes by itself: the network, the time, the keyboard
void refresh()
{
   int at;
   if (page == 1 && foundShown == 0)
   {
      int state = wifiState();
      if (state == 2)
      {
         at = put(0, wifiName());
         at = put(at, "   ");
         at = putNumber(at, wifiSignal());
         at = put(at, " dBm   ");
         at = put(at, wifiAddress());
      }
      else if (state == 1)
      {
         at = put(0, "Joining ");
         at = put(at, wifiName());
         at = put(at, "...");
      }
      else
         at = put(0, "No network: Scan to choose one");
      netShown.text = line;
      clockShown.text = timeNow();
   }
   if (page == 2)
   {
      int state = bleState();
      if (state == 0)
         at = put(0, "Bluetooth is off");
      else if (state == 2)
         at = put(0, "Pairing: put the keyboard in its pairing mode");
      else
      {
         at = put(0, "Keyboard   ");
         char *name = bleKeyboard();
         if (name[0] == 0)
            at = put(at, "none: Pair a keyboard");
         else
         {
            at = put(at, name);
            if (state == 3)
               at = put(at, "   connected");
            else
               at = put(at, "   not here");
         }
      }
      keyboardShown.text = line;
   }
}

void onDevice(int id) { showPage(0); say("SOUND AND SCREEN"); }
void onNetwork(int id) { showPage(1); refresh(); say("WI-FI AND TIME"); }
void onBluetooth(int id) { showPage(2); refresh(); say("BLUETOOTH"); }
void onClose(int id) { running = 0; }

// ---- page 0: sound and screen ----

void onBright(int id)
{
   setBrightness(brightBar.value);
   uiSetNumber(brightShown, brightBar.value);
}

void onSleep(int id)
{
   setScreenOff(sleepMinutes[sleepList.value]);
   say("SCREEN SLEEP CHANGED");
}

void onVolume(int id)
{
   setVolume(volumeBar.value);
   uiSetNumber(volumeShown, volumeBar.value);
}

void onTest(int id)
{
   if (speakerNow() == 1)
   {
      beep();
      say("BEEP");
   }
   else
      say("THE SPEAKER IS OFF NOW");
}

void onSpeaker(int id)
{
   setSpeaker(speakerBox.value);
   if (speakerBox.value == speakerNow())
      say("AS IT IS NOW");
   else if (speakerBox.value == 1)
      say("SPEAKER AT THE NEXT START (NO USB KEYBOARD)");
   else
      say("USB KEYBOARD AT THE NEXT START (NO SPEAKER)");
}

void onClick(int id)
{
   setKeyboardSound(clickBox.value);
   if (clickBox.value == 1)
      say("THE KEYS CLICK");
   else
      say("THE KEYS ARE SILENT");
}

void onKeyboard(int id)
{
   setKeyboardAtStart(keyboardBox.value);
   say("KEPT FOR THE NEXT START");
}

// ---- page 1: Wi-Fi and time ----

void onScan(int id)
{
   int at;
   say("LOOKING FOR NETWORKS...");
   uiUpdate();
   foundCount = wifiScan();
   uiListClear(foundList);
   if (foundCount < 0)
   {
      say("WI-FI IS NOT READY");
      return;
   }
   for (int i = 0; i < foundCount && i < 32; i++)
   {
      at = put(0, wifiFound(i));
      at = padTo(at, 22);
      at = putNumber(at, wifiFoundSignal(i));
      at = put(at, " dBm   ");
      if (wifiFoundLocked(i) == 1)
         at = put(at, "locked");
      else
         at = put(at, "open");
      uiListAdd(foundList, line);
   }
   if (foundCount > 0)
      foundList.value = 0;
   showFound(1);
   at = putNumber(0, foundCount);
   at = put(at, " NETWORKS FOUND");
   say(line);
}

void onFoundCancel(int id)
{
   showPage(1);
   refresh();
   say("WI-FI AND TIME");
}

void onFoundConnect(int id)
{
   int i = foundList.value;
   if (i < 0 || i >= foundCount)
      return;
   char name[40];
   char *n = wifiFound(i);
   int k = 0;
   while (n[k] != 0 && k < 39)
   {
      name[k] = n[k];
      k++;
   }
   name[k] = 0;
   char *password = "";
   if (wifiFoundLocked(i) == 1)
   {
      put(0, "Password for ");
      put(13, name);
      password = uiInput("Wi-Fi", line, "");
      if (password[0] == 0)
      {
         onFoundCancel(0);
         return;
      }
   }
   showPage(1);
   say("JOINING...");
   uiUpdate();
   if (wifiConnect(name, password) == 0)
      say("CONNECTED");
   else
      say("NOT CONNECTED (IT KEEPS TRYING)");
   refresh();
}

void onDisconnect(int id)
{
   wifiDisconnect();
   say("DISCONNECTED");
   refresh();
}

void onForget(int id)
{
   if (uiMessage("Wi-Fi", "Forget this network and its password?", "Forget|Keep") != 0)
      return;
   wifiForget();
   say("FORGOTTEN");
   refresh();
}

void onServer(int id)
{
   setFileServer(serverBox.value);
   if (serverBox.value == 1)
      say("FILE SERVER ON");
   else
      say("FILE SERVER OFF");
}

// the remote shell and the updates ask for a password: one, the first time
int havePassword()
{
   if (remotePassword() == 1)
      return 1;
   char *typed = uiInput("Password", "For the remote shell and updates (4 or more):", "");
   if (setRemotePassword(typed) != 0)
   {
      say("NO PASSWORD: 4 CHARACTERS AT LEAST");
      return 0;
   }
   return 1;
}

void onRemote(int id)
{
   if (remoteBox.value == 1 && havePassword() == 0)
   {
      remoteBox.value = 0;
      return;
   }
   setRemoteShell(remoteBox.value);
   if (remoteBox.value == 1)
   {
      int at = put(0, "TELNET ");
      at = put(at, wifiAddress());
      say(line);
   }
   else
      say("REMOTE SHELL OFF");
}

void onUpdates(int id)
{
   if (updatesBox.value == 1 && havePassword() == 0)
   {
      updatesBox.value = 0;
      return;
   }
   setUpdates(updatesBox.value);
   if (updatesBox.value == 1)
      say("UPDATES OVER WI-FI ON");
   else
      say("UPDATES OVER WI-FI OFF");
}

void onSync(int id)
{
   say("ASKING THE TIME SERVER...");
   uiUpdate();
   if (setTimeServer(uiText(timeBox)) == 0)
      say("THE CLOCK IS SET");
   else
      say("NO ANSWER FROM THAT SERVER");
   refresh();
}

void onZone(int id)
{
   if (zoneList.value < zoneFirst)
      return;
   pick(zoneRules, zoneList.value - zoneFirst);
   setTimeZone(part);
   say("TIME ZONE CHANGED");
   refresh();
}

// ---- page 2: Bluetooth ----

void onBle(int id)
{
   setBle(bleBox.value);
   refresh();
}

void onLayout(int id)
{
   setKeyboardLayout(layoutList.value);
   say("LAYOUT CHANGED");
}

void onPair(int id)
{
   blePair();
   bleBox.value = 1;
   say("LOOKING FOR A KEYBOARD FOR 30 S");
   refresh();
}

void onBleForget(int id)
{
   if (uiMessage("Bluetooth", "Forget the keyboard paired?", "Forget|Keep") != 0)
      return;
   bleForget();
   say("KEYBOARD FORGOTTEN");
   refresh();
}

int main()
{
   sleepMinutes[0] = 0;
   sleepMinutes[1] = 1;
   sleepMinutes[2] = 5;
   sleepMinutes[3] = 10;
   sleepMinutes[4] = 30;

   // the console look; on a narrow screen (the T-Deck's) with thinner rows
   if (uiWidth() < 640)
      narrow = 1;
   uiTheme(1);
   uiBegin("Settings");
   char *first = "Sound, screen";
   if (narrow == 1)
      first = "Sound";       // (a side button of 72 dots)
   int b = uiSideButton(first);
   sides[0] = b;
   uiOnPress(b, onDevice);
   uiKey(b, '1');
   b = uiSideButton(pick("Network", "Net"));
   sides[1] = b;
   uiOnPress(b, onNetwork);
   uiKey(b, '2');
   b = uiSideButton(pick("Bluetooth", "BT"));
   sides[2] = b;
   uiOnPress(b, onBluetooth);
   uiKey(b, '3');
   b = uiSideButton("Close");
   sides[3] = b;
   uiOnPress(b, onClose);
   uiKey(b, 'q');
   // (thin blocks on a narrow screen: their labels in their middle)
   if (narrow == 1)
      for (int i = 0; i < 4; i++)
      {
         int side = sides[i];
         side.align = 2;
         side.valign = 2;
      }

   int w = uiWidth();
   int h = uiHeight();
   int top = uiTop();
   int r = uiRowHeight();
   if (narrow == 1)
      r = 22;                // (six rows to a page on 240 dots)
   int m = 8;
   int lw = 170;              // the captions' column
   if (narrow == 1)
   {
      m = 3;
      lw = 70;
   }
   int half = (w - m) / 2;    // two buttons side by side
   int third3 = (w - 2 * m) / 3;
   int cx = lw;               // the controls'
   int cw = w - cx - 80;
   int y = top;
   int v;

   // ---- 0: sound and screen ----
   on(0, caption(y, lw, r, "Brightness"));
   brightBar = on(0, uiSlider(cx, y, cw, r, 1, 100));
   brightShown = on(0, uiLabel(cx + cw + 10, y, 70, r, ""));
   brightShown.textColor = uiColor(ACCENT);
   uiOnPress(brightBar, onBright);
   y = y + r + m;
   on(0, caption(y, lw, r, "Screen off"));
   sleepList = on(0, uiDropdown(cx, y, w - cx < 260 ? w - cx : 260, r, sleepChoices));
   uiOnPress(sleepList, onSleep);
   y = y + r + m;
   on(0, caption(y, lw, r, "Volume"));
   volumeBar = on(0, uiSlider(cx, y, cw, r, 0, 100));
   volumeShown = on(0, uiLabel(cx + cw + 10, y, 70, r, ""));
   volumeShown.textColor = uiColor(ACCENT);
   uiOnPress(volumeBar, onVolume);
   y = y + r + m;
   speakerBox = on(0, uiCheckbox(0, y, w < 700 ? half : 330, r, "Speaker on"));
   uiOnPress(speakerBox, onSpeaker);
   b = on(0, uiButton(w < 700 ? half + m : 340, y, w < 700 ? half : 200, r, "Test sound"));
   uiOnPress(b, onTest);
   y = y + r + m;
   keyboardBox = on(0, uiCheckbox(0, y, w, r, pick("Keyboard on the screen at the start", "Screen keyboard")));
   uiOnPress(keyboardBox, onKeyboard);
   y = y + r + m;
   clickBox = on(0, uiCheckbox(0, y, w, r, "Sound of its keys"));
   uiOnPress(clickBox, onClick);

   // ---- 1: Wi-Fi and time ----
   y = top;
   netShown = on(1, uiLabel(0, y, w, r, ""));
   y = y + r + m;
   b = on(1, uiButton(0, y, narrow == 1 ? third3 : 170, r, "Scan"));
   uiOnPress(b, onScan);
   uiKey(b, 's');
   b = on(1, uiButton(narrow == 1 ? third3 + m : 180, y, narrow == 1 ? third3 : 200, r, pick("Disconnect", "Leave")));
   uiOnPress(b, onDisconnect);
   b = on(1, uiButton(narrow == 1 ? 2 * (third3 + m) : 390, y, narrow == 1 ? third3 : 170, r, "Forget"));
   uiOnPress(b, onForget);
   y = y + r + m;
   int third = w / 3;
   serverBox = on(1, uiCheckbox(0, y, third - 4, r, pick("File server", "Files")));
   uiOnPress(serverBox, onServer);
   remoteBox = on(1, uiCheckbox(third, y, third - 4, r, pick("Remote shell", "Shell")));
   uiOnPress(remoteBox, onRemote);
   updatesBox = on(1, uiCheckbox(2 * third, y, w - 2 * third, r, pick("OTA updates", "OTA")));
   uiOnPress(updatesBox, onUpdates);
   y = y + r + m;
   clockShown = on(1, uiLabel(0, y, w, r, ""));
   clockShown.textColor = uiColor(ACCENT);
   y = y + r + m;
   on(1, caption(y, lw, r, pick("Time server", "Server")));
   int syncW = narrow == 1 ? 70 : 170;
   int boxW = narrow == 1 ? w - cx - syncW - m : 260;
   timeBox = on(1, uiTextBox(cx, y, boxW, r, timeServer()));
   char *syncText = "Sync now";
   if (narrow == 1)
      syncText = "Sync";
   b = on(1, uiButton(cx + boxW + m, y, syncW, r, syncText));
   uiOnPress(b, onSync);
   y = y + r + m;
   on(1, caption(y, lw, r, "Zone"));
   // the zone set now, first, when it is not one of the list's (tz +1)
   char *zone = timeZone();
   int known = -1;
   for (int i = 0; i < 4; i++)
   {
      pick(zoneRules, i);
      if (same(part, zone) == 1)
         known = i;
   }
   int at = 0;
   if (known < 0)
   {
      at = put(0, "As set: ");
      at = put(at, zone);
      at = put(at, "|");
      zoneFirst = 1;
   }
   at = put(at, zoneNames);
   for (int i = 0; i <= at; i++)
      zoneChoices[i] = line[i];
   zoneList = on(1, uiDropdown(cx, y, w - cx < 360 ? w - cx : 360, r, zoneChoices));
   if (known >= 0)
      zoneList.value = known;
   else
      zoneList.value = 0;
   uiOnPress(zoneList, onZone);

   // the networks found: a window over the page
   int fx = narrow == 1 ? m : 20;
   int fy = top;
   int fw = w - 2 * fx;
   int fh = h - fy - r - 2 * m;
   found = uiLabel(fx, fy, fw, fh, "");
   found.backColor = 0x000000;
   found.borderColor = uiColor(SECOND);
   foundTitle = uiLabel(fx + 2, fy + 2, fw - 4, r, " NETWORKS FOUND");
   foundTitle.backColor = uiColor(SECOND);
   foundTitle.textColor = 0x000000;
   foundList = uiList(fx + m, fy + r + m, fw - 2 * m, fh - 2 * r - 3 * m - 4);
   int fb = narrow == 1 ? 80 : 170;
   foundConnect = uiButton(fx + fw - 2 * fb - 2 * m, fy + fh - r - m, fb, r, "Connect");
   foundCancel = uiButton(fx + fw - fb - m, fy + fh - r - m, fb, r, "Cancel");
   uiOnPress(foundConnect, onFoundConnect);
   uiOnPress(foundCancel, onFoundCancel);
   uiOnPress(foundList, onFoundConnect);

   // ---- 2: Bluetooth ----
   y = top;
   bleBox = on(2, uiCheckbox(0, y, w, r, "Bluetooth on"));
   uiOnPress(bleBox, onBle);
   y = y + r + m;
   keyboardShown = on(2, uiLabel(0, y, w, r, ""));
   y = y + r + m;
   on(2, caption(y, lw, r, "Layout"));
   layoutList = on(2, uiDropdown(cx, y, w - cx < 300 ? w - cx : 300, r, "US QWERTY|French AZERTY|Belgian AZERTY"));
   uiOnPress(layoutList, onLayout);
   y = y + r + m;
   b = on(2, uiButton(0, y, narrow == 1 ? half : 260, r, pick("Pair a keyboard", "Pair")));
   uiOnPress(b, onPair);
   b = on(2, uiButton(narrow == 1 ? half + m : 270, y, narrow == 1 ? half : 200, r, pick("Forget it", "Forget")));
   uiOnPress(b, onBleForget);

   status = uiLabel(0, h - r, w, r, "SOUND AND SCREEN");
   status.backColor = uiColor(THIRD);
   status.textColor = 0x000000;

   // ---- what the board has now ----
   v = brightness();
   if (v < 0)
   {
      v = 100;
      brightBar.enabled = 0;
   }
   brightBar.value = v;
   uiSetNumber(brightShown, v);
   v = screenOff();
   for (int i = 0; i < 5; i++)
      if (sleepMinutes[i] == v)
         sleepList.value = i;
   volumeBar.value = volume();
   uiSetNumber(volumeShown, volume());
   speakerBox.value = speaker();
   keyboardBox.value = keyboardAtStart();
   clickBox.value = keyboardSound();
   serverBox.value = fileServer();
   remoteBox.value = remoteShell();
   updatesBox.value = updates();
   if (bleState() > 0)
      bleBox.value = 1;
   layoutList.value = keyboardLayout();

   showPage(0);
   int ticks = 0;
   while (running == 1)
   {
      uiUpdate();
      delay(10);
      ticks++;
      if (ticks % 100 == 0)
         refresh();
   }
   return 0;
}
