problem test {
  param size = 9;
  var cell[1..9,1..9] in 1..9;
  constraint x == 5;
  solve;
}