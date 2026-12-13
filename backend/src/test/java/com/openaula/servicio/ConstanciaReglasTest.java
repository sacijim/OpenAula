package com.openaula.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Reglas de la racha y del nombre público, sin base de datos. */
class ConstanciaReglasTest {

    private static final LocalDate HOY = LocalDate.of(2027, 3, 10);

    @Test
    void laRachaCuentaDesdeHoyODesdeAyer() {
        assertThat(ConstanciaService.racha(Set.of(), HOY)).isZero();
        assertThat(ConstanciaService.racha(Set.of(HOY, HOY.minusDays(1)), HOY)).isEqualTo(2);
        assertThat(ConstanciaService.racha(Set.of(HOY.minusDays(1), HOY.minusDays(2)), HOY)).isEqualTo(2);
        assertThat(ConstanciaService.racha(Set.of(HOY.minusDays(2)), HOY)).isZero();
        assertThat(ConstanciaService.racha(Set.of(HOY, HOY.minusDays(2)), HOY)).isEqualTo(1);
    }

    @Test
    void elRankingNoMuestraElApellidoCompleto() {
        assertThat(ConstanciaService.nombrePublico("Ana Torres Quispe")).isEqualTo("Ana T.");
        assertThat(ConstanciaService.nombrePublico("  Ana  ")).isEqualTo("Ana");
    }
}
