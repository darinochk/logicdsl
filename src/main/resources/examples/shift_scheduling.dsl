problem shift_scheduling {
  // work[employee, slot] = 1 if employee works in the slot
  var work[1..3,1..3] in 0..1;

  // every slot must be covered by exactly one employee
  constraint work[1,1] + work[2,1] + work[3,1] == 1;
  constraint work[1,2] + work[2,2] + work[3,2] == 1;
  constraint work[1,3] + work[2,3] + work[3,3] == 1;

  // each employee can work at most one slot
  constraint work[1,1] + work[1,2] + work[1,3] <= 1;
  constraint work[2,1] + work[2,2] + work[2,3] <= 1;
  constraint work[3,1] + work[3,2] + work[3,3] <= 1;

  // availability
  given work[1,2] = 0;
  given work[3,1] = 0;

  solve;
}
