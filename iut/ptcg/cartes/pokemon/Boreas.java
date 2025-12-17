package fr.umontpellier.iut.ptcg.cartes.pokemon;

import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ptcg.Pokemon;
import fr.umontpellier.iut.ptcg.Type;
import fr.umontpellier.iut.ptcg.cartes.Carte;

public class Boreas extends CartePokemonBase {
    public Boreas() {
        super(
                "Boréas",
                "UNM178",
                120,
                Type.INCOLORE,
                Type.ELECTRIQUE,
                Type.COMBAT,
                1);

        ajouterAttaque(new Attaque("Coud'Phalange",this,Type.INCOLORE,1) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Boréas a utilisé Coud'Phalange");
                joueur.appliquerDegatsAttaque(20);
            }
        });

        ajouterAttaque(new Attaque("Tornade Fulgurante",this,Type.INCOLORE,3) {
            @Override
            public void attaquer(Joueur joueur) {
                joueur.log(joueur.getNom()+": Boréas a utilisé Tornade Fulgurante");
                joueur.appliquerDegatsAttaque(80);
                boolean possedeFulguris = false;
                for(Pokemon p : joueur.getPokemonDeBanc()){
                    if(p.getCartePokemon().getNom().equals("Fulguris")){
                        possedeFulguris = true;
                        break;
                    }
                }
                if(possedeFulguris){
                    for(Pokemon p : joueur.getAdversaire().getPokemonDeBanc()){
                        p.ajouterDegats(20);
                    }
                }
            }
        });
    }
}
