problem sudoku {
  param size = 9;

  var cell[1..9,1..9] in 1..9;

  given cell[1,1] = 5;
  given cell[1,2] = 3;
  given cell[1,5] = 7;

  solve;
}