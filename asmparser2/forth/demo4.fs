\ eight queens
variable solutions
create board 8 cells allot
: queen ( row -- addr ) cells board + ;
: safe? ( row -- flag ) true swap dup 0 ?do
  dup queen @ i queen @ -  dup 0= if drop swap drop false swap leave then
  abs over i - = if swap drop false swap leave then loop drop ;
: show solutions @ 1 = if 8 0 do 8 0 do j queen @ i = if ." Q " else ." . " then loop cr loop then ;
: place ( row -- ) dup 8 = if drop 1 solutions +! show exit then
  8 0 do i over queen ! dup safe? if dup 1+ recurse then loop drop ;
0 solutions ! 0 place solutions @ . ." solutions" cr
