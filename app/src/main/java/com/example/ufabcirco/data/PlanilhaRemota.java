package com.example.ufabcirco.data;

import java.io.IOException;

public interface PlanilhaRemota {
    SnapshotPlanilha ler() throws IOException;

    void escrever(SnapshotPlanilha snapshot) throws IOException;
}
