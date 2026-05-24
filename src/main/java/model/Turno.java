package com.plantoes.plantoes_api.model;

public enum Turno {
    MANHA(6),   // 07h–13h = 6 horas
    TARDE(6),   // 13h–19h = 6 horas
    NOITE(12);  // 19h–07h = 12 horas

    private final int horas;

    Turno(int horas) {
        this.horas = horas;
    }

    public int getHoras() {
        return horas;
    }
}
