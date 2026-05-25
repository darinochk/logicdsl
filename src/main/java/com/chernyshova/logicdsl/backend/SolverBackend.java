package com.chernyshova.logicdsl.backend;

import com.chernyshova.logicdsl.ir.ModelIR;

public interface SolverBackend {
    SolverResult solve(ModelIR model);
}
