10 REM GUESS THE NUMBER
20 RANDOMIZE TIMER * 1000
30 N = INT(RND(1) * 100) + 1 : T = 0
40 PRINT "I have a number from 1 to 100."
50 INPUT "Your guess"; G
60 T = T + 1
70 IF G < N THEN PRINT "Too low." : GOTO 50
80 IF G > N THEN PRINT "Too high." : GOTO 50
90 PRINT "Found in"; T; "tries!"
100 INPUT "Again (Y/N)"; A$
110 IF LEFT$(A$, 1) = "Y" OR LEFT$(A$, 1) = "y" THEN 30
