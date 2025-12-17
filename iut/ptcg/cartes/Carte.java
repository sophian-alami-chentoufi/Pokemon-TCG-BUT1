package fr.umontpellier.iut.ptcg.cartes;

import java.util.HashMap;
import java.util.Map;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Type;

public abstract class Carte implements Comparable<Carte> {
    /**
     * Permet de donner un identifiant unique à chaque carte
     * (utile pour l'interface utilisateur)
     */
    private static int compteur = 0;
    /**
     * Dictionnaire de toutes les cartes du jeu,
     * indexées par leur identifiant
     */
    private static final Map<String, Carte> listeCartes = new HashMap<>();
    private final String id;
    private final String nom;
    private final String code;

    public Carte(String nom, String code) {
        this.id = "%d".formatted(compteur);
        compteur++;
        listeCartes.put(this.id, this);
        this.nom = nom;
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return "CARTE:%s".formatted(id);
    }

    public String getCode() {
        return code;
    }

    public static Carte get(String id) {
        return listeCartes.get(id);
    }

    public String toString() {
        return "%s (%s)".formatted(nom, id);
    }

    /**
     * @return le type de l'énergie fournie pour les cartes énergie
     *         et {@code null} pour les autres cartes
     */
    public Type getTypeEnergie() {
        return null;
    }

    /**
     * @return le type du pokémon pour les cartes pokemon
     *         et {@code null} pour les autres cartes
     */
    public Type getTypePokemon() {
        return null;
    }

    public boolean estPokemonDeBase() {
        return false;
    }

    public boolean estPokemonEvolutif() {
        return false;
    }

    public abstract boolean peutJouer(Joueur joueur);

    public abstract void jouer(Joueur joueur);

    public abstract int getRangComparaison();

    public int compareTo(Carte o) {
        if (this.getRangComparaison() != o.getRangComparaison()) {
            return this.getRangComparaison() - o.getRangComparaison();
        }
        if (this.nom.equals(o.nom)) {
            return this.id.compareTo(o.id);
        }
        return this.nom.compareTo(o.nom);
    }

    public Map<String, Object> dataMap() {
        return Map.ofEntries(
                Map.entry("name", nom),
                Map.entry("code", code),
                Map.entry("id", id));
    }

    public String toHTML() {
        return "<span class=\"card\">%s (%s)</span>".formatted(nom, id);
    }

    //Méthode ajouté
    public boolean estEnergie(){
        return false;
    }
}
