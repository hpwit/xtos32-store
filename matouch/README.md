# asmparser2's MaTouch examples on XtOs32

The non-game sketches of asmparser2's `examples/matouch/` (made for the
800 x 480 RGB panel), as standalone scripts: `run FILE.sc`, Ctrl+C ends
them. Each file starts with what was changed, then the sketch's own
description. The script is the sketch's, kept as it was; a short "XtOs32
shim" above it defines what the sketch bound and XtOs32 doesn't have:

- `led16`, the sketch's frame buffer, is `display` (`#define led16 display`),
  and its rows, 800 pixels apart in the sketch, are `stride` apart;
- `show16()` calls `updateDisplay()`;
- `hsv2()`, `setPixelsize()`, `clear()`, `rand()`, `millis()`, `micros()`
  and `atan2()` are XtOs32's own, and do what the sketch's did;
- `swapColorBytes(1)` first where the picture is byte-swapped RGB565 as the
  sketch's panel wanted it (the shaders' `rgb565swap()`; XtOs32's `hsv2()`
  then gives the same byte order).

The pictures of 400 x 240 (the sketch's `setPixelsize(2)`) come from
`xtScreen()` in the shim: each pixel 2 x 2 on an 800 x 480 panel (MaTouch
5" and 7"), `setResolution(W400x240)` on a smaller one (the T-Deck's
320 x 240: the 400 x 240 picture scaled down to it). The others use the
screen's `width` and `height` as they are: 800 x 480, or 320 x 240.

| File | Sketch | What it shows |
|---|---|---|
| `rainbowpixel.sc` | RainbowPixel | the classical rainbow, `hsv2(x + y + i)` one pixel at a time over the whole screen; prints the time of a frame |
| `rainbowscript.sc` | RainbowScript | a scrolling rainbow: one row of `hsv2()`, copied down the screen |
| `bouncingballs.sc` | BouncingBalls | bouncing balls drawn pixel by pixel, each erased where it was two frames ago (the buffer drawn into); `run bouncingballs.sc 80` for 80 balls (1 to 100, 50 when not given) |
| `cyclicspirals.sc` | CyclicSpirals | a cyclic cellular automaton, 400 x 240 cells of 16 states: from noise, crystals, then spirals; vectorized loops; prints the compute and draw times and a checksum |
| `gameoflife.sc` | GameOfLife | the Game of Life from a vertical line, `setPixelsize(2)` (400 x 240 cells on 800 x 480, 160 x 120 on the T-Deck), 500 generations then again |
| `gameoflifevec.sc` | GameOfLifeVec | the same, 400 x 240 cells, written so that the compiler vectorizes it; prints the times and a checksum |
| `mandelbrot.sc` | Mandelbrot | a Mandelbrot zoom in floats, every pixel of the screen (slow: change `setPixelsize(1)` to 2..4 for faster frames) |
| `resolutions.sc` | Resolutions | the pixel sizes one after the other (M800x480 to M160x96, then W400x240): a rainbow, a bouncing sun and the size written; any key: the next one, Escape ends it; `run resolutions.sc 5` for 5 seconds each |
| `shaderrainbow.sc` | ShaderRainbow | the rainbow of `rainbowpixel.sc` as a shader, 8 pixels at a time; first checks its picture against `hsv2()` (`CHECK ... 0 pixels differ`) |
| `shaderrainbow888.sc` | ShaderRainbow888 | the same as a shader of 3 bytes a pixel (RGB888) into a line, checked against FastLED's CHSV, then turned into the screen's pixels |
| `shaderball.sc` | ShaderBall | a chrome ball bouncing over a checkerboard, ray traced by a shader, 400 x 240 |
| `shaderballs.sc` | ShaderBalls | ten shaded balls over a sky, every pixel computed again each frame by a shader, 400 x 240 |
| `shadermandelbrot.sc` | ShaderMandelbrot | a Mandelbrot zoom by a shader in 16-bit numbers, 500 frames then again, 400 x 240 |
| `shaderneon.sc` | ShaderNeon | a neon kaleidoscope: rings and diamonds mirrored around the centre, 400 x 240 |

(`/examples/ballshader_full.sc` is ShaderBall's scene filling the screen.)

## Changed from the sketches

- **BouncingBalls**: its `main(int n)` is `balls(n)`, called by a `main()`
  that reads the number of balls from the command line (the sketch read it
  from the Serial Monitor and restarted the task). `W` and `H` are the
  screen's width and height less one: a ball's mirrored half may reach one
  row past the edge it was clamped to, which was row 480 on the panel.
- **CyclicSpirals**: the sketch compiled the script twice, the vectorizer off
  for 300 frames, then on; here it runs once, as XtOs32 compiles it
  (vectorized on the ESP32-S3), until Ctrl+C. Its bound `frames` and
  `vectorized` are variables of the shim.
- **RainbowScript, GameOfLifeVec**: their loops of 1000000 frames go on until
  Ctrl+C. RainbowScript's frames-a-second print (done by the sketch's
  `show16()`) is not done.
- **Resolutions**: XtOs32's `setResolution()` takes the numbers `M800x480`...
  (the sketch bound structures), so `showResolution()` is given the number
  and the pixel's size. The sketch's sixth mode, 266 x 480 (pixels 3 x 1),
  is not XtOs32's: `W400x240` takes its place. The text is `drawText()` and
  `drawNumber()` (the sketch's `setCursor()` and `printf()` on the panel),
  and shows the size XtOs32 gives (on the T-Deck M800x480 is 320 x 240).
  Escape ends the script (the sketch's `loop()` started it again).
- **ShaderRainbow888**: `chsv()` and `show888()`, C functions of the sketch,
  are written in the shim (FastLED's `hsv2rgb_rainbow()` written out, and
  RGB888 to byte-swapped RGB565 into row y of the screen).

## Compiling once, running later: CreateTetrisBinary, ExecuteTetrisBinary

asmparser2's `CreateTetrisBinary` compiles the Tetris script and saves the
compiled binary to the SD card (`/tetris.bin`); `ExecuteTetrisBinary` (and
`matouch5/ExecuteTetrisBinary`, the same for the MaTouch 5") loads it, binds
its names to its own functions and runs it, with no compiler. On XtOs32 that
is two commands of the shell, for any script:

```
cc tetris.sc                 compiles tetris.sc, saves tetris.bin (or: cc tetris.sc -o /sd/tetris.bin)
run tetris.bin               runs the compiled code at once: nothing is compiled
cc tetris.sc -b              into /bin: from then on `tetris` is a command, from any directory
```

`cc` keeps the names the script uses from XtOs32 (as CreateTetrisBinary's
binary keeps the names it was compiled with), and `run FILE.bin` finds them
in XtOs32 when it loads it: the binary needs no source and no compiler's
memory. A binary is tied to the XtOs32 that made it only through those names.

No script here for them: they are sketches about the compiler's binary
files, which the shell's `cc` and `run` do, and a script is not meant to
start `cc` or `run` through `shell()` from inside itself (the compiler,
the loader and the screen would be taken while the script holds them). The game
itself, Tetris, is XtOs32's `examples/games/tetris` (converted separately).
Try it with any script of this folder, for instance:

```
cc shaderneon.sc
run shaderneon.bin
```

## Not here

The games of `examples/matouch/` (ChromaQuest, CitySandbox, Driftwing,
FarLantern, GameBoy, GameLauncher, Ironforge, Lumenfall, MazeChase,
NeonRacer, Paint, PrismBreak, Tetris, Tramway, Valmora, Vault13H, Wickwire,
XenoWing) are not part of this folder: XtOs32's games are in
`examples/games/`.
