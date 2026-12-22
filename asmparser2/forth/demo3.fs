\ the Mandelbrot set, in fixed point (4096 is 1)
variable x0  variable y0  variable zx  variable zy
: f* ( a b -- c ) * 12 rshift dup 524288 and if 1048576 - then ;
: sq dup f* ;
: step zx @ sq zy @ sq - x0 @ +  zx @ zy @ f* 2* y0 @ + zy ! zx ! ;
: out? zx @ sq zy @ sq + 16384 > ;
: count ( -- n ) 0 zx ! 0 zy ! 27 27 0 do step out? if drop i leave then loop ;
create shades char . c, char . c, char : c, char - c, char = c, char + c, char * c, char # c, char % c, char @ c,
: shade ( n -- ) 3 / shades + c@ emit ;
: row ( y -- ) y0 ! 64 0 do i 185 * 8600 - x0 ! count shade loop cr ;
: mandel 25 0 do i 400 * 4800 - row loop ;
mandel
