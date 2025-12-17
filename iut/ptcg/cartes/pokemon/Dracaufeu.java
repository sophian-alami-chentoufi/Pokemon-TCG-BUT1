package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieFeu;

import java.sql.ClientInfoStatus;
import java.util.ArrayList;
import java.util.List;

public class Dracaufeu extends CartePokemonEvolution {
    //Attribut ajouté
    private boolean talentUtilise = false;
    public Dracaufeu() {
        super(
                "Dracaufeu",
                "TEU014",
                150,
                Type.FEU,
                Type.EAU,
                null,
                2,
                "Reptincel",
                2);

        ajouterAttaque(new Attaque("Balle Incendiaire Continue",this,Type.FEU,2) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Dracaufeu a utilisé Balle Incendiaire Continue");
                int nbEnergieFeuDeffausse = 0;
                List<Carte> copie = new ArrayList<>(joueur.getPokemonActif().getCartes());
                for(Carte c : copie) {
                    if(c.getTypeEnergie() == Type.FEU) {
                        joueur.getPokemonActif().removeCarte(c);
                        joueur.addDefausse(c);
                        nbEnergieFeuDeffausse++;
                    }
                }
                joueur.appliquerDegatsAttaque(30+(nbEnergieFeuDeffausse*50));
            }
        });
    }

    //Méthode ajouté
    @Override
    public boolean possedeTalent(){return true;}

    //Méthode ajouté
    @Override
    public void setTalentUtilise(boolean b){
        talentUtilise=b;
    }

    //Méthode ajouté
    @Override
    public void executerTalent(Joueur joueur){
        if(!talentUtilise && !joueur.getPioche().isEmpty()) {
            joueur.log("Talent ! Vous avez utilisé Détermination Rugissante");
            int nbEnergieAttaché = 0;
            Pokemon p = joueur.getPokemon(this);
            List<Carte> deck = new ArrayList<>(joueur.getPioche());
            for (Carte c : deck) {
                if (c.getTypeEnergie() != null && c.getTypeEnergie().equals(Type.FEU)) {
                    joueur.removePioche(c);
                    p.addCarte(c);
                    nbEnergieAttaché++;
                    if (nbEnergieAttaché >= 2) {
                        break;
                    }
                }
            }
            //Partie uniquement affichage
            for(int i = nbEnergieAttaché; i<2; i++) {
                joueur.log("Vous n'avez plus d'énergie Feu");
            }
            p.ajouterDegats(20);
            joueur.melangerPioche();
            talentUtilise = true;
        }
    }
}
