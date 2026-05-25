package com.chernyshova.logicdsl.backend;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class SolverResult {
    private final String solverName;
    private final String status;
    private final long wallTimeMillis;
    private final Map<String, Long> assignments;

    public SolverResult(String solverName, String status, long wallTimeMillis, Map<String, Long> assignments) {
        this.solverName = solverName;
        this.status = status;
        this.wallTimeMillis = wallTimeMillis;
        this.assignments = new LinkedHashMap<>(assignments);
    }

    public String getSolverName() {
        return solverName;
    }

    public String getStatus() {
        return status;
    }

    public long getWallTimeMillis() {
        return wallTimeMillis;
    }

    public Map<String, Long> getAssignments() {
        return Collections.unmodifiableMap(assignments);
    }
}
