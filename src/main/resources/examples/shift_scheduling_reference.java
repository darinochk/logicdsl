CpModel model = new CpModel();
IntVar[][] work = new IntVar[3][3];
for (int employee = 0; employee < 3; employee++) {
  for (int slot = 0; slot < 3; slot++) {
    work[employee][slot] = model.newIntVar(0, 1, "work_" + employee + "_" + slot);
  }
}
model.addEquality(LinearExpr.sum(new IntVar[]{work[0][0], work[1][0], work[2][0]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{work[0][1], work[1][1], work[2][1]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{work[0][2], work[1][2], work[2][2]}), 1);
model.addLessOrEqual(LinearExpr.sum(new IntVar[]{work[0][0], work[0][1], work[0][2]}), 1);
model.addLessOrEqual(LinearExpr.sum(new IntVar[]{work[1][0], work[1][1], work[1][2]}), 1);
model.addLessOrEqual(LinearExpr.sum(new IntVar[]{work[2][0], work[2][1], work[2][2]}), 1);
model.addEquality(work[0][1], 0);
model.addEquality(work[2][0], 0);
CpSolver solver = new CpSolver();
solver.solve(model);
