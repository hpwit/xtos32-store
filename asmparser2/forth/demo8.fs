\ benchmark: milliseconds
: ms ( start -- ) ticks swap - . ." ms" cr ;
: empty 100000 0 do loop ;
: sums 0 50000 0 do i 2 * + i 4 / - loop drop ;
: fib dup 2 < if exit then dup 1- recurse swap 2 - recurse + ;
create flags 2000 allot
: strike ( n -- ) dup 1000 < if 2000 over 2* do 0 i flags + c! dup +loop then drop ;
: sieve flags 2000 1 fill 2000 2 do i flags + c@ if i strike then loop ;
." 100000 empty loops: " ticks empty ms
." 50000 sums: " ticks sums ms
." fib of 18: " ticks 18 fib drop ms
." 3 sieves of 2000: " ticks sieve sieve sieve ms
