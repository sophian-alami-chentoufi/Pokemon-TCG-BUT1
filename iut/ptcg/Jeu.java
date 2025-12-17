package fr.umontpellier.iut.ptcg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ptcg.cartes.dresseur.*;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieEau;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieElectrique;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieFeu;
import fr.umontpellier.iut.ptcg.cartes.pokemon.*;
import fr.umontpellier.iut.ui.FermetureJeuException;
import fr.umontpellier.iut.ui.gui.Bouton;

public class Jeu implements Runnable {
    /**
     * Les joueurs du jeu
     */
    private final Joueur[] joueurs;
    /**
     * Scanner utilisé pour lire les inputs du joueur (de l'entreé standard ou la
     * websocket)
     */
    private final Scanner scanner;
    /**
     * Liste des messages à afficher aux joueurs
     */
    private final List<String> log = new ArrayList<>();
    /**
     * Qui doit réaliser un choix
     */
    private Joueur joueurActif;
    /**
     * Instruction à afficher au joueur actif
     */
    private String instruction = "";
    /**
     * Compteur de tours de jeu, incrémenté de 1 avant chaque tour d'un joueur.
     * <p>
     * Le premier tour du premier joueur est le tour 1, le premier tour du second
     * joueur est le tour 2, etc.
     */
    private int compteurTour = 0;
    /**
     * Boutons pour les choix qui ne sont pas disponibles autrement
     */
    private List<Bouton> boutons;

    private Joueur joueurActuel;

    public Jeu(Joueur joueur1, Joueur joueur2) {
        this.joueurs = new Joueur[] { joueur1, joueur2 };
        joueur1.setJeu(this);
        joueur2.setJeu(this);
        this.joueurActif = joueurs[0];
        this.scanner = new Scanner(System.in);
    }

    /**
     * Renvoie le numéro du tour de jeu actuel
     */
    public int getCompteurTour() {
        return compteurTour;
    }

    /**
     * Exécute la boucle principale du jeu pour jouer une partie
     */
    public void run() {
        try {
            // initialisation (chaque joueur choisit ses pokémons de départ)
            log("<div class=\"section\">Initialisation</span>");
            joueurs[0].init();
            joueurs[1].init();
            
            // boucle des tours de jeu
            while (!estTermine()) {
                Joueur joueur = joueurs[compteurTour % 2];
                compteurTour += 1;
                log("<div class=\"section\">Tour %d %s</div>".formatted(compteurTour, joueur.toHTML()));

                //On effectue un tour normal du joueur
                joueur.jouerTour();

                //On réinitialise toutes les variables a la fin du tour du joueur
                joueur.finDuTour();

                //On vérifie si l'un des deux pokemon actif en jeu est brulé
                joueur.getAdversaire().pokemonBrule();
                joueur.pokemonBrule();

                //On met KO les pokemon en jeu qui n'on plus de vie (s'il y en a)
                joueur.getAdversaire().mettreKO(joueur.getAdversaire());
                joueur.mettreKO(joueur);
            }

            log("<div class=\"section\">Fin de la partie</div>");
            Joueur gagnant = getGagnant();
            if (gagnant == null) {
                log("Partie nulle.");
            } else {
                log("Le gagnant est %s.".formatted(gagnant.toHTML()));
            }
        } catch (FermetureJeuException e) {
            System.out.println("Interruption du jeu.");
        }
        // envoi d'un dernier prompt pour mettre à jour l'interface graphique
        prompt(joueurActif, "La partie est terminée", null);
    }

    /**
     * Teste si la partie est terminée.
     * <p>
     * Les conditions de victoire possibles sont :
     * — l'adversaire n'a plus de pokémon en jeu
     * — toutes les cartes récompense ont été prises
     * — l'adversaire n'a plus de carte dans son deck au début de son tour.
     *
     * @return {@code true} si la partie est terminée, {@code false} sinon
     */
    public boolean estTermine() {
        return (joueurs[1].getPokemonActif()==null && joueurs[1].getPokemonDeBanc().isEmpty()) || (joueurs[0].getPokemonActif()==null && joueurs[0].getPokemonDeBanc().isEmpty())
                || joueurs[1].getRecompenses().isEmpty() || joueurs[0].getRecompenses().isEmpty()
                || joueurs[1].getPioche().isEmpty() || joueurs[0].getPioche().isEmpty();
    }

    /**
     * @return le gagnant de la partie, ou {@code null} si la partie n'est pas
     *         terminée ou si les joueurs ne peuvent pas être départagés (partie
     *         nulle).
     */
    public Joueur getGagnant() {
        //Ici nous exprimons les différents cas de figure sous forme de booléens
        boolean j0PlusDePokemon = joueurs[0].getPokemonActif() == null && joueurs[0].getPokemonDeBanc().isEmpty();
        boolean j1PlusDePokemon = joueurs[1].getPokemonActif() == null && joueurs[1].getPokemonDeBanc().isEmpty();
        boolean j0PlusDeCarteRecompense = joueurs[0].getRecompenses().isEmpty();
        boolean j1PlusDeCarteRecompense = joueurs[1].getRecompenses().isEmpty();
        boolean j0PiocheVide = joueurs[0].getPioche().isEmpty();
        boolean j1PiocheVide = joueurs[1].getPioche().isEmpty();

        //Si les deux n'on plus de pokemon en jeu OU les deux n'on plus de carte récompense en meme temps OU les deux n'on plus de deck
        if ((j0PlusDePokemon && j1PlusDePokemon) || (j0PlusDeCarteRecompense && j1PlusDeCarteRecompense) || (j0PiocheVide && j1PiocheVide)) {
            //alors égalité
            return null;
        }
        //Si le joueur 0 n'a plus de pokemon OU le joueur 0 n'a plus de deck OU le joueur 1 n'a plus de carte récompense
        if (j0PlusDePokemon || j0PiocheVide || j1PlusDeCarteRecompense) {
            //Le gagnant est le joueur 2
            return joueurs[1];
        }
        //Cas inverse
        if (j1PlusDePokemon || j1PiocheVide || j0PlusDeCarteRecompense) {
            //Le gagnant est le joueur 1
            return joueurs[0];
        }
        return null;
    }

    /**
     * Exécute un tirage à pile ou face
     *
     * @return {@code true} si le tirage est face, {@code false} sinon
     */
    public boolean lancerPiece() {
        boolean resultat = Math.random() < 0.5;
        log("Tirage : %s".formatted(resultat ? "face ✅" : "pile ❌"));
        return resultat;
    }

    /**
     * Ajoute un message au log du jeu
     *
     * @param message le message à ajouter
     */
    public void log(String message) {
        log.add(message);
    }

    /**
     * Envoie l'état de la partie pour affichage aux joueurs avant de faire un choix
     *
     * @param instruction l'instruction qui est donnée au joueur
     * @param boutons     boutons pour les choix qui ne sont pas disponibles
     *                    autrement (ou {@code null})
     */
    public void prompt(Joueur joueur, String instruction, List<Bouton> boutons) {
        if (boutons == null) {
            boutons = new ArrayList<>();
        }

        this.joueurActif = joueur;
        this.instruction = instruction;
        this.boutons = boutons;

        System.out.println();
        System.out.println(this);
        if (boutons.isEmpty()) {
            System.out.printf(">>> %s: %s <<<\n", joueur.getNom(), instruction);
        } else {
            StringJoiner joiner = new StringJoiner(" / ");
            for (Bouton bouton : boutons) {
                joiner.add(bouton.toString());
            }
            System.out.printf(">>> %s: %s [%s] <<<\n", joueur.getNom(), instruction, joiner);
        }
    }

    /**
     * Lit une ligne de l'entrée standard
     * C'est cette méthode qui doit être appelée à chaque fois qu'on veut lire
     * l'entrée clavier de l'utilisateur (par exemple dans {@code Player.choisir})
     *
     * @return une chaîne de caractères correspondant à l'entrée suivante dans la
     *         file
     */
    public String lireLigne() {
        return scanner.nextLine();
    }

    public String toString() {
        StringJoiner joiner = new StringJoiner("\n");
        joiner.add(joueurs[0].toString());
        joiner.add(joueurs[1].toString());
        for (String message : log) {
            joiner.add(message);
        }
        return joiner.toString();
    }

    /**
     * Renvoie une représentation du jeu sous la forme d'un dictionnaire de
     * valeurs sérialisables (qui sera converti en JSON pour l'envoyer à l'interface
     * graphique)
     */
    public Map<String, Object> dataMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("players", Stream.of(joueurs).map(Joueur::dataMap).collect(Collectors.toList()));
        map.put("activePlayer", joueurActif == joueurs[0] ? 0 : 1);
        map.put("instruction", instruction);
        map.put("buttons", boutons.stream().map(Bouton::dataMap).collect(Collectors.toList()));
        map.put("log", log);
        return map;
    }

    //Méthode ajouté
    public Joueur[] getJoueurs() {
        return joueurs;
    }
    public Joueur getJoueurActuel() {
        return joueurActuel;
    }
   
}

