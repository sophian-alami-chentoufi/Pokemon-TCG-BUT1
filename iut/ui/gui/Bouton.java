package fr.umontpellier.iut.ui.gui;

import java.util.Map;

public record Bouton(
        String label,
        String valeur) {

    public Bouton(String valeur) {
        this(valeur, valeur);
    }

    public String toString() {
        if (label.equals(valeur)) {
            return valeur;
        } else {
            return label + " (" + valeur + ")";
        }
    }

    public Map<String, Object> dataMap() {
        return Map.ofEntries(
                Map.entry("label", label),
                Map.entry("value", valeur));
    }
}