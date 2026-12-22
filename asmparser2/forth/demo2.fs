\ prime numbers: a sieve of bytes
1000 constant size
create flags size allot
: flag ( n -- addr ) flags + ;
: strike ( n -- ) dup 2* size < if size over 2* do 0 i flag c! dup +loop then drop ;
: sieve flags size 1 fill size 2 do i flag c@ if i strike then loop ;
: primes 0 size 2 do i flag c@ if 1+ i 100 < if i . then then loop ;
sieve primes cr . ." primes up to " size . cr
