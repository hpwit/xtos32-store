\ the towers of Hanoi: pegs 1, 2 and 3
variable moves
: move ( from to -- ) 1 moves +! swap . ." -> " . ."   " moves @ 8 mod 0= if cr then ;
: other ( from to -- peg ) + 6 swap - ;
: hanoi ( n from to -- ) 2 pick 0= if 2drop drop exit then
  2 pick 1- 2 pick 2 pick 2dup other nip recurse
  2dup move
  2 pick 1- 2 pick 2 pick 2dup other rot drop swap recurse
  2drop drop ;
0 moves ! 5 1 3 hanoi cr moves @ . ." moves" cr
