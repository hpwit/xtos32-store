\ words that make words: CREATE ... DOES>
: array create cells allot does> swap cells + ;
10 array squares
: fill-squares 10 0 do i i * i squares ! loop ;
: show 10 0 do i squares @ . loop cr ;
fill-squares show
: colour create , does> @ ." colour number " . cr ;
1 colour red 2 colour green 3 colour blue
red green blue
: unless postpone 0= postpone if ; immediate
: odd? ( n -- ) dup 1 and unless . ." is even" else . ." is odd" then cr ;
7 odd? 8 odd?
: size ( n -- ) case 0 of ." none" endof 1 of ." one" endof 2 of ." a pair" endof dup . ." of them" endcase cr ;
0 size 1 size 2 size 5 size
: twice ( xt -- ) dup execute execute ;
: star ." * " ;
' star twice cr
