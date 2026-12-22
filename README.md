# The XtOs32 store

Scripts for [XtOs32](https://github.com/hpwit/XtOs32), the small OS of the MaTouch 5" and 7" and the LilyGO T-Deck Plus: games, examples, LiveScript demos, adapted to XtOs32 (its keys, its screens).

On the board, with Wi-Fi:

```text
store                      the folders and files at the top
store games                what is in games/
store get tetris           games/tetris/ into /examples/tetris
store get tetris -o /sd    into /sd/tetris
store push /aihello.sc     a script of the board's into shared/ (a GitHub token needed: store token)
```

- `games/`: games (with their data files: .wad)
- `matouch/`: examples for the MaTouch boards
- `asmparser2/`: LiveScript examples, with `basic/` and `forth/` interpreters
- `ui/`: the UI toolkit's examples
- `shared/`: scripts sent from boards with `store push`

The Freedoom data in `games/ironforge` comes with its license (`freedoom-COPYING.txt`). No Game Boy ROM is here: put your own on the SD card.
