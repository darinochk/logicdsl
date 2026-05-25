CpModel model = new CpModel();
IntVar[][] x = new IntVar[3][3];
for (int courier = 0; courier < 3; courier++) {
  for (int route = 0; route < 3; route++) {
    x[courier][route] = model.newIntVar(0, 1, "x_" + courier + "_" + route);
  }
}
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][0], x[0][1], x[0][2]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[1][0], x[1][1], x[1][2]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[2][0], x[2][1], x[2][2]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][0], x[1][0], x[2][0]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][1], x[1][1], x[2][1]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][2], x[1][2], x[2][2]}), 1);
model.addEquality(x[0][2], 0);
model.addEquality(x[1][0], 0);
CpSolver solver = new CpSolver();
solver.solve(model);
