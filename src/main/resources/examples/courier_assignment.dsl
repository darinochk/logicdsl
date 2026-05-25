problem courier_assignment {
  // x[courier, route] = 1 if courier handles the route
  var x[1..3,1..3] in 0..1;

  // each courier gets exactly one route
  constraint x[1,1] + x[1,2] + x[1,3] == 1;
  constraint x[2,1] + x[2,2] + x[2,3] == 1;
  constraint x[3,1] + x[3,2] + x[3,3] == 1;

  // each route is handled by exactly one courier
  constraint x[1,1] + x[2,1] + x[3,1] == 1;
  constraint x[1,2] + x[2,2] + x[3,2] == 1;
  constraint x[1,3] + x[2,3] + x[3,3] == 1;

  // availability restrictions
  given x[1,3] = 0;
  given x[2,1] = 0;

  solve;
}
