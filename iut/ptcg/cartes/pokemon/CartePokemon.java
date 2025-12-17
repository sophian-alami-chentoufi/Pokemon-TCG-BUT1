package fr.umontpellier.iut.ptcg.cartes.pokemon;

import java.util.ArrayList;
import java.util.List;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;

public abstract class CartePokemon extends Carte {
    /**
     * Les propriétés d'une carte sont immuables
     * (on ne change pas le texte imprimé sur la carte...)
     */
    private final int pointsVie;
    private final Type type;
    private final Type faiblesse;
    private final Type resistance;
    private final int coutRetraite;
    private final List<Attaque> attaques;

    public CartePokemon(
            String nom,
            String code,
            int pv,
            Type type,
            Type faiblesse,
            Type resistance,
            int coutRetraite) {
        super(nom, code);
        this.pointsVie = pv;
        this.type = type;
        this.faiblesse = faiblesse;
        this.resistance = resistance;
        this.coutRetraite = coutRetraite;
        this.attaques = new ArrayList<>();
    }

    public List<Attaque> getAttaques() {
        return attaques;
    }

    protected void ajouterAttaque(Attaque attaque) {
        attaques.add(attaque);
    }

    public int getPointsVie() {
        return pointsVie;
    }

    @Override
    public Type getTypePokemon() {
        return type;
    }

    public Type getFaiblesse() {
        return faiblesse;
    }

    public Type getResistance() {
        return resistance;
    }

    public int getCoutRetraite(Pokemon pokemon) {
        return coutRetraite;
    }

    //Méthode ajouté
    public void executerTalent(Joueur joueur){}

    //Méthode ajouté
    public boolean possedeTalent(){return false;}

    //Méthode ajouté
    public void setTalentUtilise(boolean b){}

    //Méthode ajouté
    public boolean executerTalentMinidraco(Joueur joueur){return false;}
}
