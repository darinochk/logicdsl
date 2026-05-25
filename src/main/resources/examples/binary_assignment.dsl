problem binary_assignment {
  var x[1..3,1..3] in 0..1;

  constraint x[1,1] + x[1,2] + x[1,3] == 1;
  constraint x[2,1] + x[2,2] + x[2,3] == 1;
  constraint x[3,1] + x[3,2] + x[3,3] == 1;

  constraint x[1,1] + x[2,1] + x[3,1] == 1;
  constraint x[1,2] + x[2,2] + x[3,2] == 1;
  constraint x[1,3] + x[2,3] + x[3,3] == 1;

  given x[1,2] = 1;
  solve;
}
