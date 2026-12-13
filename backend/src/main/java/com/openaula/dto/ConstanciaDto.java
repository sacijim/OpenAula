package com.openaula.dto;

import java.time.LocalDate;
import java.util.List;

/** Racha de estudio y ranking semanal. */
public final class ConstanciaDto {

    private ConstanciaDto() {
    }

    /** @param diasSemana días de esta semana (lunes a domingo) en que estudió */
    public record Mia(int racha, boolean estudioHoy, LocalDate inicioSemana, LocalDate hoy,
                      List<LocalDate> diasSemana) {
    }

    public record Puesto(int puesto, String nombre, int dias, int lecciones, boolean yo) {
    }

    public record Ranking(LocalDate desde, LocalDate hasta, List<Puesto> puestos) {
    }
}
