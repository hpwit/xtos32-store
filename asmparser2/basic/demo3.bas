10 REM MANDELBROT SET
20 C$ = " .:-=+*#%@"
30 FOR Y = -1.2 TO 1.2 STEP 0.1
40 FOR X = -2.1 TO 0.8 STEP 0.045
50 A = 0 : B = 0 : I = 0
60 WHILE I < 27 AND A * A + B * B < 4
70 T = A * A - B * B + X : B = 2 * A * B + Y : A = T : I = I + 1
80 WEND
90 PRINT MID$(C$, INT(I / 3) + 1, 1);
100 NEXT X
110 PRINT
120 NEXT Y
