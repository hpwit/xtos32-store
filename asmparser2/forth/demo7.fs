\ Sierpinski's triangle
: row ( y -- ) 31 over - spaces dup 1+ 0 do dup i - i and if space space else [char] * emit space then loop drop cr ;
: triangle 32 0 do i row loop ;
triangle
