\ numbers: factorials, Fibonacci, gcd
: fact ( n -- n! ) dup 2 < if drop 1 else dup 1- recurse * then ;
: fib ( n -- f ) 0 1 rot 0 ?do tuck + loop drop ;
: gcd ( a b -- d ) begin dup while tuck mod repeat drop ;
: facts 11 1 do i 3 .r ." ! = " i fact . cr loop ;
: fibs 20 0 do i fib . loop cr ;
facts fibs
." gcd of 1071 and 462: " 1071 462 gcd . cr
