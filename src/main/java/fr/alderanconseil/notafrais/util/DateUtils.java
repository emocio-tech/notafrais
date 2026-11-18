package fr.alderanconseil.notafrais.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Petits utilitaires de dates partagés.
 */
public class DateUtils {

    private static final DateTimeFormatter FORMAT_FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Formate une date ISO (yyyy-MM-dd) au format français jj/mm/aaaa.
     */
    public static String formatFr(String dateIso) {
        return LocalDate.parse(dateIso).format(FORMAT_FR);
    }

    /**
     * Préfixe ISO d'un mois donné, par exemple 2026-04.
     */
    public static String moisIso(int annee, int mois) {
        return String.format("%04d-%02d", annee, mois);
    }

    public static int joursOuvresEntre(LocalDate debut, LocalDate fin) {
        int total = 0;
        LocalDate jour = debut;
        while (!jour.isAfter(fin)) {
            if (jour.getDayOfWeek().getValue() < 6) {
                total++;
            }
            jour = jour.plusDays(1);
        }
        return total;
    }
}
