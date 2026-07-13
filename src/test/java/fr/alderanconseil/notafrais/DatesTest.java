package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.utils.Dates;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatesTest {

    @Test
    void formatFrancais() {
        assertEquals("08/04/2026", Dates.formatFr("2026-04-08"));
    }

    @Test
    void prefixeMois() {
        assertEquals("2026-04", Dates.moisIso(2026, 4));
    }
}
