package fr.alderanconseil.notafrais.model;

import java.util.Arrays;

/**
 * Vues de la liste des notes de frais ({@code /notes?vue=...}).
 */
public enum ExpenseView {

    /** Les notes de l'utilisateur connecté. */
    MES_NOTES("mes-notes", "Mes notes de frais"),
    /** Les notes des employés rattachés au RH connecté. */
    EQUIPE("equipe", "Notes de mon équipe"),
    /** Toutes les notes (administrateur). */
    TOUTES("toutes", "Toutes les notes");

    private final String code;
    private final String titre;

    ExpenseView(String code, String titre) {
        this.code = code;
        this.titre = titre;
    }

    public String getCode() {
        return code;
    }

    public String getTitre() {
        return titre;
    }

    /**
     * Retrouve une vue par son code d'URL, ou {@code null} si le code est vide ou inconnu.
     */
    public static ExpenseView depuisCode(String code) {
        return Arrays.stream(values()).filter(vue -> vue.code.equals(code)).findFirst().orElse(null);
    }
}
