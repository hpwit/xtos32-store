# asmparser2's examples on XtOs32

The example sketches of asmparser2 (`examples/<Sketch>/<Sketch>.ino`), made
into scripts XtOs32 runs as they are: `run FILE.sc`. Each file's header says
what the sketch's C++ side did and what changed. What the sketch gave the
script (host functions, host variables, host structs) is written in the
script itself; what the C++ side called (a script function with arguments,
a task, a second run) is done by the script's `main()`. Ctrl+C stops any of
them.

## The language and the C++ API

| file | from | shows |
| --- | --- | --- |
| `assemblyfunctions.sc` | AssemblyFunctions | Xtensa `__ASM__` functions next to C ones, timed with the cycle counter |
| `callscriptfunction.sc` | CallScriptFunction | a script function called with an argument, its result printed (fibonacci 0 to 10) |
| `compileerrors_1.sc` | CompileErrors | **meant to fail**: an undeclared variable; `check compileerrors_1.sc` shows the report |
| `compileerrors_2.sc` | CompileErrors | **meant to fail**: a missing `;`; `check compileerrors_2.sc` shows the report |
| `compileprogress.sc` | CompileProgress | the 200th prime (the sketch's compile progress bar is the C++ API's) |
| `executeastask.sc` | ExecuteAsTask | a ticking task paused, restarted, killed, started again (`startTask()`, `stopTask()`) |
| `factorial.sc` | Factorial | recursion: fact(5), fact(6), fact(7) |
| `fibonaccitiming.sc` | FibonacciTiming | recursive fib(40) timed with `micros()` (`run fibonaccitiming.sc 30`: another n) |
| `floatvsffloat.sc` | FloatVsFfloat | the same particle simulation in `float` and `ffloat`, timed every 5 s (q stops) |
| `forinarrays.sc` | ForInArrays | `for (x in array)` over numbers, structures and strings |
| `hoststructs.sc` | HostStructs | a struct and an array of them, written by the script and checked after (PASS) |
| `jsoninput.sc` | JsonInput | `json ... as` variables; XtOs32 gives no JSON, so the script sets what each document held |
| `jsonlivesettings.sc` | JsonLiveSettings | settings changing while the script runs: a new preset every 2 s |
| `keyboardcallback.sc` | KeyboardCallback | each key typed through the script's `keyboard()`: `a -> A` (Esc leaves) |
| `keyboardtest.sc` | KeyboardTest | the USB keyboard library's struct `key_return` (character, HID code); a line typed, Enter shows it |
| `languagebasics.sc` | LanguageBasics | variables, if/else, for, while, `?:` |
| `librarystruct.sc` | LibraryStruct | structs as libraries define them (`key_return`, `tm`), passed by pointer; a date 30 days later |
| `memoryallocator.sc` | MemoryAllocator | `alloc()`, `writeInt()`, `readInt()`, `free()` |
| `printbinaryhex.sc` | PrintBinaryHex | `cc printbinaryhex.sc`, then the script prints its own binary in hex |
| `printfibonacciassembly.sc` | PrintFibonacciAssembly | fib(10) (printing the generated assembly is the C++ API's) |
| `safemode.sc` | SafeMode | `safe_mode`: an array written out of its bounds stops the script ("stopped by an error") |
| `savescriptbinary.sc` | SaveScriptBinary | `cc savescriptbinary.sc`, then `run savescriptbinary.bin`: a script run from its binary |
| `schedulerdemo.sc` | SchedulerDemo | its three scripts as three tasks of one script: paused, killed, removed over 10 s |
| `scriptprintf.sc` | ScriptPrintf | `printf()` and `printfln()` |
| `simplescript.sc` | SimpleScript | fact(6) |
| `stringfunctions.sc` | StringFunctions | functions taking and returning strings |
| `structarguments.sc` | StructArguments | structs by value, by pointer, as an array |
| `structsandhostbindings.sc` | StructsAndHostBindings | a struct with a method |
| `switchcase.sc` | SwitchCase | switch: break, shared cases, fall-through, continue |
| `taskparameters.sc` | TaskParameters | a command line (`fib 30`, `count 5 0.5`, `hello Ada`, `stop`) starting tasks |
| `taskpointerparameters.sc` | TaskPointerParameters | tasks working on a string, an array and a struct, waited for |
| `twoscripts_a.sc`, `twoscripts_b.sc` | TwoScripts | the sketch's two scripts, one after the other |

## The network (join a Wi-Fi first: `wifi`)

| file | from | shows |
| --- | --- | --- |
| `nethttpping.sc` | NetHttpPing | ping, then a page over HTTP and HTTPS |
| `nettelnetchat.sc` | NetTelnetChat | a chat for 4 telnet clients, on port 2323 (23 is XtOs32's `telnetd`); Esc closes it |
| `netudp.sc` | NetUdp | "hello N" broadcast every second, and what others send (Esc stops) |

## Two interpreters written as scripts

| file | from | shows |
| --- | --- | --- |
| `basic/basic.sc` | BasicInterpreter | a BASIC: `LOAD 1` to `LOAD 8` read `basic/demo1.bas` ... `demo8.bas`, `RUN`, `HELP`, `BYE` |
| `forth/forth.sc` | ForthInterpreter | a Forth: `1 LOAD` to `8 LOAD` read `forth/demo1.fs` ... `demo8.fs`, `WORDS`, `BYE` |

The demo programs (the sketches' `demos.h`) are text files next to each
interpreter, read with `loadFile()` at each LOAD: edit them, or add
`demo9.bas` / `demo9.fs`. Lines are typed at the prompt (Backspace
corrects); Esc (or `!`) stops a running program, Ctrl+C the interpreter.

## The LED-matrix effects: drawn as a grid of blocks on the screen

The sketches that drew on an LED matrix, with each LED drawn as a block on
XtOs32's screen: `bouncingballs*.sc`, `gameoflife.sc`, `mandelbrot*.sc`,
`proceduraleffects_*.sc`, `rainbowcompare.sc`, `displayicon.sc`,
`multieffectcontroller.sc` (each file's header tells more).

## Not adapted

| sketch | why |
| --- | --- |
| AssemblyGPIO | drives GPIO pins directly (registers, from assembly); on XtOs32's boards the pins are the screen's, the touch panel's, the SD card's and the radio's: writing them would break the OS |
| DirectGPIO | the same: direct GPIO register writes |
| DirectGPIOSpeed | the same: toggles a pin as fast as it can |
| PinInterrupt | a pin interrupt calling into the script: XtOs32 has no free pin to give, and no interrupt into a running script |
| LoadScriptBinary | not a script of its own: it loads SaveScriptBinary's binary, which XtOs32 does with `run savescriptbinary.bin` |
