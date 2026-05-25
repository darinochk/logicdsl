// Reference-style direct modeling example for metrics comparison.
// This file is intentionally lightweight and serves as a baseline for line-count metrics.
CpModel model = new CpModel();
IntVar[][] x = new IntVar[3][3];
for (int i = 0; i < 3; i++) {
  for (int j = 0; j < 3; j++) {
    x[i][j] = model.newIntVar(0, 1, "x_" + i + "_" + j);
  }
}
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][0], x[0][1], x[0][2]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[1][0], x[1][1], x[1][2]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[2][0], x[2][1], x[2][2]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][0], x[1][0], x[2][0]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][1], x[1][1], x[2][1]}), 1);
model.addEquality(LinearExpr.sum(new IntVar[]{x[0][2], x[1][2], x[2][2]}), 1);
model.addEquality(x[0][1], 1);
CpSolver solver = new CpSolver();
solver.solve(model);
