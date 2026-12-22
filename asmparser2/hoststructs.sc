// XtOs32: asmparser2's examples/HostStructs/HostStructs.ino, adapted: the
// sketch declared struct sensor in C++ (SCRIPT_STRUCT), filled probe and
// probes[3] and bound them; here they are declared in the script, with the
// same fields and starting values. The script's part is unchanged (renamed
// scriptPart()); main() runs it, then prints and checks what the sketch
// printed and checked afterwards.      run hoststructs.sc

struct sensor
{
   char id;
   int value;
   uint16_t count;
   float average;
};

sensor probe = {'A', 10, 0, 0.0};
sensor probes[3] = {{'x', 1, 0, 0.0}, {'y', 2, 0, 0.0}, {'z', 3, 0, 0.0}};

// ---- the script of the sketch ----

void scriptPart()
{
   probe.count = probe.count + 1;
   probe.value = probe.value * 3;
   probe.average = probe.value / 4.0;
   printfln("script: probe %c value %d count %d", probe.id, probe.value, probe.count);

   for (int i = 0; i < 3; i++)
   {
      probes[i].value = probes[i].value * 100;
      probes[i].count = i + 7;
      probes[i].average = probes[i].value / 8.0;
   }
   // and read back: 8 + 9
   probe.count = probes[1].count + probes[2].count;
}

// ---- what the sketch did around it ----

void main()
{
   scriptPart();
   printfln("sketch: probe %c value %d count %u average %.2f", probe.id, probe.value, probe.count, probe.average);
   for (int i = 0; i < 3; i++)
      printfln("sketch: probes[%d] %c value %d count %u average %.2f", i, probes[i].id, probes[i].value,
               probes[i].count, probes[i].average);
   bool ok = probe.value == 30 && probe.count == 17 && probe.average == 7.5;
   for (int i = 0; i < 3; i++)
   {
      float expected = (i + 1) * 12.5;
      if (probes[i].value != (i + 1) * 100 || probes[i].count != i + 7 || probes[i].average != expected)
         ok = false;
   }
   if (ok)
      printfln("PASS: the script and the sketch agree on every field");
   else
      printfln("FAIL");
}
