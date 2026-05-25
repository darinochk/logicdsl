problem latin_square {
  param n = 3;
  var cell[1..3,1..3] in 1..3;

  constraint cell[1,1] == 1;
  constraint cell[1,2] == 2;
  constraint cell[1,3] == 3;

  constraint cell[1,1] + cell[1,2] + cell[1,3] == 6;
  constraint cell[2,1] + cell[2,2] + cell[2,3] == 6;
  constraint cell[3,1] + cell[3,2] + cell[3,3] == 6;

  constraint cell[1,1] + cell[2,1] + cell[3,1] == 6;
  constraint cell[1,2] + cell[2,2] + cell[3,2] == 6;
  constraint cell[1,3] + cell[2,3] + cell[3,3] == 6;

  solve;
}
