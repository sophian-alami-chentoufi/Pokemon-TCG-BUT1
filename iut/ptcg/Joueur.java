package fr.umontpellier.iut.ptcg;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import fr.umontpellier.iut.ptcg.cartes.Carte;
import fr.umontpellier.iut.ptcg.cartes.dresseur.*;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieEau;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieElectrique;
import fr.umontpellier.iut.ptcg.cartes.energie.EnergieFeu;
import fr.umontpellier.iut.ptcg.cartes.pokemon.Attaque;
import fr.umontpellier.iut.ptcg.cartes.pokemon.CartePokemon;
import fr.umontpellier.iut.ptcg.cartes.pokemon.CartePokemonBase;
import fr.umontpellier.iut.ui.Utils;
import fr.umontpellier.iut.ui.gui.Bouton;

public class Joueur {
    /**
    * Nom du joueur
    */
    private final String nom;
    /**
    * Les cartes dans la pile de pioche (deck)
    * <p>
    * Remarque : On considère que la fin de la liste correspond au sommet de la
    * pioche (donc la prochaine carte piochée est la dernière de la liste)
    */
    private final List<Carte> pioche;
    /**
    * Les cartes dans la pile de défausse
    */
    private final List<Carte> defausse;
    /**
    * Les cartes dans la main du joueur
    */
    private final List<Carte> main;
    /**
    * Les cartes récompenses restantes
    * <p>
    * Lorsqu'un joueur met un pokémon adverse K.O. il prend la première carte de
    * cette liste en main.
    */
    private final List<Carte> recompenses;
    /**
    * Le pokémon actif
    */
    private Pokemon pokemonActif;
    /**
    * Liste des pokémon de banc. Cette liste a toujours 5 éléments qui
    * correspondent aux 5 emplacements du banc. La liste contient {@code null} si
    * l'emplacement est vide.
    */
    private final List<Pokemon> banc;
    
    /**
    * Carte qui est en train d'être jouée (utilisée pour représenter dans
    * l'interface graphique une carte qui a été retirée de la main du joueur, mais
    * qui n'est pas encore posée quelque part)
    */
    private Carte carteEnJeu;
    /**
    * Référence vers le jeu auquel le joueur appartient (initialement {@code null},
    * c'est le jeu qui doit appeler la méthode {@code setJeu} pour initialiser
    * cette référence)
    */
    private Jeu jeu;
    
    //Attribut ajouté
    private boolean aJoueEnergie;
    
    //Attribut ajouté
    private boolean aJoueSupporterCeTour = false;
    
    //Atribut ajouté
    private boolean aBattuEnRetraite;
    
    
    public Joueur(String nom, List<Carte> deck) {
        this.nom = nom;
        // toutes les cartes du deck sont initialement placées dans la pioche
        pioche = new ArrayList<>(deck);
        defausse = new ArrayList<>();
        main = new ArrayList<>();
        recompenses = new ArrayList<>();
        
        // préparation des emplacements de pokémon (tous initialement vides)
        pokemonActif = null;
        banc = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            banc.add(null);
        }
        
        // Mélange toutes les cartes dans la pioche et pioche 7 cartes en main. Cette
        // boucle est répétée tant que le joueur n'a pas pioché de pokémon de base en
        // main.
        // Prépare les cartes récompense.
        boolean aPokemonDeBase;
        do {
            main.clear();
            melangerPioche();
            for (int i = 0; i < 7; i++) {
                main.add(pioche.removeLast());
            }
            aPokemonDeBase = false;
            for (Carte c : main) {
                if (c.estPokemonDeBase()) {
                    aPokemonDeBase = true;
                    break;
                    
                }
            }
        } while(!aPokemonDeBase);
        for(int i = 0; i < 6; i++) {
            recompenses.add(pioche.removeLast());
        }
    }
    
    public List<String> getEmplacementsDisponibles() {
        List<String> emplacements = new ArrayList<>();
        for (int i = 0; i < banc.size(); i++) {
            if (banc.get(i) == null) {
                emplacements.add("BANC:" + (i));
            }
        }
        return emplacements;
        
    }
    public List<Pokemon> getBanc() {
        return banc;
    }
    public List<Carte> getMain() {
        return main;
    }
    
    public Jeu getJeu() {
        return jeu;
    }
    
    public void setJeu(Jeu jeu) {
        this.jeu = jeu;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setCarteEnJeu(Carte carte) {
        carteEnJeu = carte;
    }
    
    /**
    * Mélange les cartes de la pioche
    */
    public void melangerPioche() {
        Collections.shuffle(pioche);
    }
    
    public Pokemon getPokemonActif() {
        return pokemonActif;
    }
    
    public void setPokemonActif(Pokemon pokemon) {
        pokemonActif = pokemon;
    }
    
    /**
    * Met un pokémon dans un emplacement de banc
    *
    * @param pokemon le pokémon à mettre dans l'emplacement
    * @param index   indice de l'emplacement de banc
    */
    public void setPokemonBanc(Pokemon pokemon, int index) {
        banc.set(index, pokemon);
    }
    /* 
    public void appliquerDegatsAttaque(int nbDegats) {
    getAdversaire().getPokemonActif().appliquerDegats(
    nbDegats,
    pokemonActif.getCartePokemon().getTypePokemon());
    
    }
    */
    public List<Pokemon> getPokemonDeBanc() {
        List<Pokemon> pokemonDeBanc = new ArrayList<>();
        for(Pokemon p : banc) {
            if(p != null) {
                pokemonDeBanc.add(p);
            }
        }
        return pokemonDeBanc;
        
        
    }
    
    
    
    /**
    * Exécute la phase d'initialisation du jeu pour le joueur, pendant laquelle le
    * joueur doit choisir son pokémon actif et éventuellement poser d'autres
    * pokémon de base de sa main sur son banc.
    * <p>
    * Prérequis : le joueur doit avoir au moins une carte pokémon de base en main
    */
    public void init() {
        // Créer une liste des Pokémon de base dans la main
        List<String> choixPossibles = new ArrayList<>();
        for (Carte carte : main) {
            if (carte.estPokemonDeBase()) {
                choixPossibles.add(carte.getMessage());
            }
        }
        
        // Demander au joueur de choisir un Pokémon de base à mettre en actif
        String choix = choisir(
        "Choisissez votre Pokémon Actif",
        choixPossibles,
        null,
        false);
        
        // Récupérer l'ID du Pokémon choisi
        String id = Utils.getArgument(choix);
        Carte carte = Carte.get(id);
        carteEnJeu = carte;
        carte.jouer(this);  // Jouer le Pokémon actif
        main.remove(carte);  // Retirer la carte de la main
        
        carteEnJeu = null;  // Réinitialiser la carte en jeu après l'avoir posée
        
        // Maintenant demander à poser des Pokémon sur le banc
        while (true) {
            // Re-créer la liste des Pokémon de base dans la main pour le banc
            choixPossibles = new ArrayList<>();
            for (Carte cartesBanc : main) {
                if (cartesBanc.estPokemonDeBase()) {
                    choixPossibles.add(cartesBanc.getMessage());
                }
            }
            
            
            
            // Demander au joueur de choisir un Pokémon de base à poser sur le banc ou de passer
            String choix1 = choisir(
            "Choisissez un Pokémon de base à poser sur le banc ou passez",
            choixPossibles,
            null,
            true);
            
            // Si le joueur décide de passer, sortir de la boucle
            if (choix1.equals("")) {
                break;
            }
            
            // Récupérer l'ID du Pokémon choisi pour le banc
            String id1 = Utils.getArgument(choix1);
            Carte carteBanc = Carte.get(id1);
            main.remove(carteBanc);  // Retirer la carte de la main après l'avoir posée sur le banc
            carteEnJeu = carteBanc;
            
            // Appeler la méthode jouer pour poser le Pokémon sur le banc
            carteBanc.jouer(this);  // L'appel à jouer va gérer l'emplacement sur le banc
            
            
            
            
            
            carteEnJeu = null;
        }
    }
    
    /**
    * Exécute un tirage à pile ou face
    * <p>
    * Remarque : Cette méthode appelle directement l'implémentation de
    * {@code lancerPiece()} dans {@code Jeu}
    *
    * @return {@code true} si le tirage est face, {@code false} sinon
    */
    public boolean lancerPiece() {
        return jeu.lancerPiece();
    }
    
    /**
    * Attend une entrée de la part du joueur (au clavier ou sur la websocket) et
    * renvoie le choix du joueur.
    * <p>
    * Cette méthode lit les entrées du jeu ({@code Jeu.lireligne()}) jusqu'à ce
    * qu'un choix valide (un élément de {@code choix} ou une valeur d'un élément
    * {@code boutons} ou éventuellement la chaîne vide si l'utilisateur est
    * autorisé à passer) soit reçu. Lorsqu'un choix valide est obtenu, il est
    * renvoyé par la fonction.
    * <p>
    * Exemple d'utilisation pour demander à un joueur de répondre à une question
    * par "oui" ou "non" :
    *
    * <pre>
    * <code>
    *List<String> choix = Arrays.asList("oui", "non");
    *String input = choisir("Voulez vous faire ceci ?", choix, null, false);
    * </code>
    * </pre>
    *
    * Si par contre, on voulait proposer les réponses à l'aide de boutons, on
    * pourrait utiliser :
    *
    * <pre>
    * <code>
    *List<String> boutons = Arrays.asList(new Bouton("Oui", "oui"), new Bouton("Non", "non"));
    *String input = choisir("Voulez-vous faire cela ?", null, boutons, false);
    * </code>
    * </pre>
    *
    * (ici le premier bouton a le label "Oui" et envoie la String "oui" s'il est
    * cliqué, le second a le label "Non" et envoie la String "non" s'il est
    * cliqué)
    *
    * @param instruction message à afficher à l'écran pour indiquer au joueur la
    *                    nature du choix qui est attendu
    * @param choix       une collection de chaînes de caractères correspondant aux
    *                    choix valides attendus du joueur (ou {@code null})
    * @param boutons     une collection d'objets de type Bouton définis par deux
    *                    chaînes de caractères (label, valeur) correspondant aux
    *                    choix valides attendus du joueur qui doivent être
    *                    représentés par des boutons sur l'interface graphique (le
    *                    label est affiché sur le bouton, la valeur est ce qui est
    *                    envoyé au jeu quand le bouton est cliqué) ou {@code null}
    * @param peutPasser  booléen indiquant si le joueur a le droit de passer sans
    *                    faire de choix. S'il est autorisé à passer, c'est la
    *                    chaîne de caractères vide ({@code ""}) qui signifie qu'il
    *                    souhaite passer.
    * @return le choix de l'utilisateur (un élement de {@code choix}, ou la valeur
    *         d'un élément de {@code boutons} ou la chaîne vide)
    */
    public String choisir(
    String instruction,
    Collection<String> choix,
    List<Bouton> boutons,
    boolean peutPasser) {
        if (choix == null)
        choix = new ArrayList<>();
        if (boutons == null)
        boutons = new ArrayList<>();
        
        HashSet<String> choixDistincts = new HashSet<>(choix);
        choixDistincts.addAll(boutons.stream().map(Bouton::valeur).toList());
        if (peutPasser || choixDistincts.isEmpty()) {
            // s'il n'y a aucun choix valide, on autorise l'utilisateur à passer
            choixDistincts.add("");
        }
        
        String entree;
        // Lit l'entrée de l'utilisateur jusqu'à obtenir un choix valide
        while (true) {
            jeu.prompt(this, instruction, boutons);
            entree = jeu.lireLigne();
            System.out.println("Ligne lue: " + entree);
            // si une réponse valide est obtenue, elle est renvoyée
            if (choixDistincts.contains(entree)) {
                return entree;
            }
        }
    }
    
    /**
    * Exécute un tour de jeu pour le joueur. Un tour de jeu consiste à :
    * <p>
    * -
    */
    public void jouerTour() {
        this.setJoueSupporterCeTour(false);
        boolean tourFini = false;
        aJoueEnergie = false;
        aBattuEnRetraite = false;
        
        
        //On pioche
        log(nom+" pioche une carte");
        piocherCarte(1);
        
        //Pour éviter que le joueur ait fini son tour avant d'avoir attaqué ou passé, on créer un boucle while qui dit grossièrement:
        //"Tant que le tout n'est pas fini (tant que je n'ai ni attaqué ni passé) je continue a jouer des cartes
        while(!tourFini) {
            //On liste les choix possibles pour les cartes en main
            List<String> choixPossible = new ArrayList<>();
            for (Carte carte : main) {
                if (carte.peutJouer(this)) {
                    choixPossible.add(carte.getMessage());
                }
            }
            //On liste les choix possibles pour les attaques
            for (Attaque attaque : getAttaquesPossibles()) {
                choixPossible.add(attaque.getMessage());
            }
            //Si le pokemon actif peut battre en retraite, on créer un bouton équivalent
            if(peutRetraite()){
                Bouton retraite = new Bouton("","RETRAITE");
                choixPossible.add(retraite.valeur());
            }
            
            //On liste les pokemon en jeu ayant un talent
            for(Pokemon p : pokemonsQuiOntTalent()){
                choixPossible.add(p.getCartePokemon().getMessage());
            }
            
            
            //On demande au joueur ce qu'il veut faire
            log("Deck: "+pioche.size()+", Défausse: "+defausse.size()+", Récompenses: "+recompenses.size());
            String choix = choisir("Que voulez vous faire", choixPossible, null, true);
            if (choix.equals("")) {
                //S'il décide de passer on sort de la méthode
                log(nom+" a passé le tour");
                break;
            }
            else {
                //Sinon
                if (!Utils.getCommand(choix).equals("ATTAQUE")) {
                    if(!Utils.getCommand(choix).equals("RETRAITE")) {
                        //S'il n'a choisis ni d'attaquer ni de battre en retraite, on récupère la carte choisis
                        String id = Utils.getArgument(choix);
                        Carte carte = Carte.get(id);
                        if(pokemonsQuiOntTalent().contains(getPokemon(carte))){
                            //Si c'est une carte qui possède un talent (donc un carte en jeu), on éxecute son talent
                            getPokemon(carte).getCartePokemon().executerTalent(this);
                        }
                        else {
                            //Sinon on applique l'effet de la carte (Vu que ce n'est ni une attaque, ni une retraite et ni un talent)
                            carteEnJeu = carte;
                            main.remove(carte);
                            carte.jouer(this);
                            carteEnJeu = null;
                        }
                    }
                    else{
                        //Sinon on fait battre le pokemon en retraite
                        battreRtraite();
                    }
                }
                else {
                    //Sinon on liste toutes les attaques qu'il peut lancer
                    for (Attaque attaque : getAttaquesPossibles()) {
                        if (attaque.getMessage().equals(choix)) {
                            //On lance l'attaque choisis
                            attaque.attaquer(this);
                            //On vérifie si un Lanturn adverse peut activer son talent
                            getAdversaire().executerTalentLanturn(getAdversaire());
                            return;
                        }
                    }
                }
            }
            
        }
        
        // FIN... :), Bougeret Marin, Simonet Geuneviève, Simon Dreyer, Gille Trombetonni, Malo Gasquet, Petru Valicov, Gaelle Hisler, Poupet Victor :) ;)
    }
    
    
    /**
    * Indique si le joueur peut battre en retraite. Pour pouvoir battre en
    * retraite, if faut
    * <p>
    * - que le joueur ait un pokémon actif
    * — que le joueur ait au moins un pokémon sur son banc
    * — que le pokémon actif soit capable de battre en retraite (énergie
    * suffisante, et éventuels états spéciaux)
    * — que le joueur n'ait pas déjà battu en retraite pendant ce tour
    *
    * @return {@code true} si le joueur peut battre en retraite, {@code false}
    *         sinon
    */
    
    //Méthode modifié
    public boolean peutRetraite() {
        
        if(pokemonActif != null && !getPokemonDeBanc().isEmpty() && !aBattuEnRetraite) {
            //Si ce n'est pas un Minidraco ayant activé son talent
            if(!pokemonActif.getCartePokemon().executerTalentMinidraco(this)) {
                int nbEnergieDetecte = 0;
                for (Carte carte : pokemonActif.getCartes()) {
                    if (carte.estEnergie()) {
                        nbEnergieDetecte++;
                    }
                }
                if (nbEnergieDetecte >= pokemonActif.getCartePokemon().getCoutRetraite(pokemonActif)) {
                    return true;
                }
            }
            else{
                //Sinon on revoie True
                return true;
            }
        }
        return false;
    }
    
    //Méthode ajouté
    public void battreRtraite(){
        if(!pokemonActif.getCartePokemon().executerTalentMinidraco(this)) {
            List<String> energiesChoisis = new ArrayList<>();
            for (Carte c : pokemonActif.getCartes()) {
                if (c.estEnergie()) {
                    energiesChoisis.add(c.getMessage());
                }
            }
            for (int i = 0; i < pokemonActif.getCartePokemon().getCoutRetraite(pokemonActif); i++) {
                String choix = choisir("Choisissez une energie a défausser", energiesChoisis, null, false);
                Carte c = Carte.get(Utils.getArgument(choix));
                pokemonActif.removeCarte(c);
                defausse.add(c);
                energiesChoisis.remove(choix);
            }
        }
        else{
            log("Talent Passif activé ! Aqua-Élévation");
        }
        if(pokemonActif.estBrule()){
            log(pokemonActif.getCartePokemon().getNom()+" bat en retraite, il n'est plus brulé");
        }
        pokemonActif.setBrule(false);
        List<String> pokemonsBancs = new ArrayList<>();
        for(Pokemon p : getPokemonDeBanc()){
            pokemonsBancs.add(p.getCartePokemon().getMessage());
        }
        String choix = choisir("Veuillez choisir le nouveau pokemon actif",pokemonsBancs,null,false);
        Carte c = Carte.get(Utils.getArgument(choix));
        Pokemon pokemonChoisis = getPokemon(c);
        Pokemon ancienActif = getPokemonActif();
        setPokemonActif(pokemonChoisis);
        setPokemonBanc(ancienActif,getBanc().indexOf(pokemonChoisis));
        aBattuEnRetraite=true;
    }
    
    /**
    * Renvoie la liste des attaques que le pokémon actif du joueur peut exécuter
    * pendant ce tour.
    * <p>
    * Cette fonction ne liste que les attaques dont le coût en énergie est couvert
    * par l'énergie du pokémon actif (obtenues en appelant
    * {@code pokemonActif.getAttaquesPossibles()}).
    * <p>
    * Remarque : Si c'est le premier tour du premier joueur, la fonction renvoie
    * toujours une liste vide, car le premier joueur n'a pas le droit d'exécuter
    * une
    * attaque pendant son premier tour.
    * <p>
    * Prérequis : On suppose que la fonction n'est appelée que pendant un des tours
    * du joueur
    *
    * @return la liste des attaques que le pokémon actif du joueur peut exécuter
    */
    public List<Attaque> getAttaquesPossibles() {
        //On renvoie une liste vide si c'est le premier tour du joueur
        if ((getJeu().getCompteurTour() <= 1 && this == getJeu().getJoueurs()[0]) || pokemonActif == null) {
            return new ArrayList<>();
        }
        
        List<Attaque> attaquesPossibles = new ArrayList<>();
        
        // On récupère les energies attache au pokemon
        List<Carte> energiesDisponibles = new ArrayList<>();
        for (Carte c : pokemonActif.getCartes()) {
            if (c.estEnergie()) {
                energiesDisponibles.add(c);
            }
        }
        
        for (Attaque attaque : pokemonActif.getCartePokemon().getAttaques()) {
            Map<Type, Integer> cout = attaque.getCoutEnergie();
            
            // on copie les energies utilisé et restante après chaque attaques
            List<Carte> energiesRestantes = new ArrayList<>(energiesDisponibles);
            List<Carte> energiesUtilisees = new ArrayList<>();
            boolean coutSatisfait = true;
            
            // On vérifie les energies spécifique requis
            for (Map.Entry<Type, Integer> paire : cout.entrySet()) {
                Type type = paire.getKey();
                int quantite = paire.getValue();
                
                if (type != Type.INCOLORE) {
                    int count = 0;
                    for (Carte c : energiesRestantes) {
                        if (c.getTypeEnergie() == type) {
                            energiesUtilisees.add(c);
                            count++;
                            if (count == quantite) {
                                break;
                            }
                        }
                    }
                    
                    if (count < quantite) {
                        coutSatisfait = false;
                    }
                }
            }
            
            if (coutSatisfait) {
                // on vérifie pour les energies incolore
                int coutIncolore = cout.getOrDefault(Type.INCOLORE, 0);
                
                // on refait une copie
                List<Carte> resteApresSpecifiques = new ArrayList<>(energiesDisponibles);
                resteApresSpecifiques.removeAll(energiesUtilisees);
                
                if (resteApresSpecifiques.size() >= coutIncolore) {
                    for (int i = 0; i < coutIncolore; i++) {
                        energiesUtilisees.add(resteApresSpecifiques.get(i));
                    }
                } else {
                    coutSatisfait = false;
                }
            }
            
            // Si les coûts sont satisfaits, on ajoute l'attaque
            if (coutSatisfait) {
                attaquesPossibles.add(attaque);
            }
        }
        
        return attaquesPossibles;
    }
    
    
    public String toString() {
        StringJoiner linesJoiner = new StringJoiner("\n");
        // nom du joueur
        linesJoiner.add("=== %s ===".formatted(nom));
        // informations générales
        linesJoiner.add("Pioche: %d, Défausse: %d, Récompenses: %d".formatted(pioche.size(), defausse.size(),
        recompenses.size()));
        // main
        StringJoiner mainJoiner = new StringJoiner(", ");
        main.stream().sorted().forEach(carte -> mainJoiner.add(carte.toString()));
        linesJoiner.add("Main: " + mainJoiner);
        linesJoiner.add("");
        // pokémon actif
        if (pokemonActif == null) {
            linesJoiner.add("Pokemon actif: aucun");
        } else {
            linesJoiner.add("Pokemon actif: " + pokemonActif);
        }
        // banc
        StringJoiner bancJoiner = new StringJoiner(" / ");
        for (Pokemon pokemon : banc) {
            if (pokemon == null) {
                bancJoiner.add("vide");
            } else {
                bancJoiner.add(pokemon.toString());
            }
        }
        linesJoiner.add("Banc: " + bancJoiner);
        linesJoiner.add("");
        return linesJoiner.toString();
    }
    
    /**
    * Ajoute un message au log du jeu
    *
    * @param message le message à ajouter
    */
    public void log(String message) {
        jeu.log(message);
    }
    
    public String toHTML() {
        return "<span class=\"player\">" + nom + "</span>";
    }
    
    /**
    * @return une représentation du jeu sous la forme d'un dictionnaire qui pourra
    *         être converti en JSON pour l'interface graphique
    */
    public Map<String, Object> dataMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", nom);
        map.put("draw", pioche.stream().map(Carte::dataMap).toList());
        map.put("discard", defausse.stream().map(Carte::dataMap).toList());
        map.put("hand", main.stream().sorted().map(Carte::dataMap).toList());
        map.put("prizes", recompenses.stream().map(Carte::dataMap).toList());
        map.put("activePokemon", pokemonActif == null ? null : pokemonActif.dataMap());
        map.put("cardInPlay", carteEnJeu == null ? null : carteEnJeu.dataMap());
        map.put("bench", banc.stream().map(pokemon -> pokemon == null ? null : pokemon.dataMap()).toList());
        map.put("attacks", getAttaquesPossibles().stream().map(Attaque::getNom).toList());
        map.put("canRetreat", peutRetraite());
        return map;
    }
    
    //Méthode ajouté
    public Joueur getAdversaire() {
        Joueur[] joueurs = getJeu().getJoueurs();
        if(joueurs[0]==this){
            return joueurs[1];
        }
        return joueurs[0];
    }
    
    //Méthode ajouté
    public void piocherCarte(int nbCarte){
        for(int i = 0; i<nbCarte; i++) {
            main.add(pioche.removeLast());
        }
    }
    
    //Méthode ajouté
    public List<Carte> getPokemonEvolutifBanc(){
        List<Carte> pokemonEvolutifBanc = new ArrayList<>();
        for(Pokemon p : getPokemonDeBanc()){
            if(p.getCartePokemon().estPokemonEvolutif()) {
                pokemonEvolutifBanc.add(p.getCartePokemon());
            }
        }
        return pokemonEvolutifBanc;
    }
    
    //Méthode ajouté
    public Pokemon getPokemon(Carte c){
        if(pokemonActif!=null && pokemonActif.getCartePokemon()==c) {
            return pokemonActif;
        }
        for(Pokemon p: banc){
            if(p!=null && p.getCartePokemon()==c) {
                return p;
            }
        }
        return null;
    }
    
    //Méthode ajouté
    public void appliquerDegatsAttaque(int nbDegats){
        getAdversaire().getPokemonActif().appliquerDegats(nbDegats,this);
    }
    
    //Méthode ajouté
    public void addDefausse(Carte carte){
        defausse.add(carte);
    }
    
    //Méthode ajouté
    public List<Carte> getPioche(){
        return pioche;
    }
    
    //Méthode ajouté
    public void removePioche(Carte carte){
        pioche.remove(carte);
    }
    
    //Méthode ajouté
    public void addPioche(Carte c){
        pioche.add(c);
    }
    
    //Méthode ajouté
    public void addFinPioche(Carte c){
        pioche.addLast(c);
    }
    
    //Méthode ajouté
    public void addBanc(Pokemon pokemon){
        for(Pokemon p : banc){
            if(p==null){
                p=pokemon;
                return;
            }
        }
    }
    
    //Méthode ajouté
    public List<Carte> getDefausse(){
        return defausse;
    }
    
    //Méthode ajouté
    public void removeDefausse(Carte c){
        defausse.remove(c);
    }
    
    //Méthode ajouté
    public void addMain(Carte c){
        main.add(c);
    }
    
    //Méthode ajouté
    public void removeMain(Carte c){
        main.remove(c);
    }
    
    //Méthode ajouté
    public List<Carte> getRecompenses(){
        return recompenses;
    }
    
    //Méthode ajouté
    public void recupererRecompense(int nb){
        for(int i = 0; i<nb; i++){
            if(!recompenses.isEmpty()) {
                main.add(recompenses.remove(0));
            }
        }
    }
    
    //Méthode ajouté
    public void setaJoueEnergie(boolean b){
        aJoueEnergie = b;
    }
    
    //Méthode ajouté
    public boolean getaJoueEnergie(){
        return aJoueEnergie;
    }
    
    //Méthode ajouté
    public void mettreKO(Joueur joueur) {
        List<Pokemon> pokemons = new ArrayList<>(getPokemonDeBanc());
        int nbPokemonsKO = 0;
        pokemons.add(pokemonActif);
        
        for (Pokemon p : pokemons) {
            if (p.estKO()) {
                nbPokemonsKO++;
                List<Carte> cartesADefausser = new ArrayList<>(p.getCartes());
                for (Carte carte : cartesADefausser) {
                    p.removeCarte(carte);
                    joueur.addDefausse(carte);
                }
                
                if (p == pokemonActif) {
                    pokemonActif = null;
                }
                else {
                    int emplacementDansLeBanc = joueur.getBanc().indexOf(p);
                    if (emplacementDansLeBanc >= 0) {
                        joueur.setPokemonBanc(null, emplacementDansLeBanc);
                    }
                }
                
            }
        }
        joueur.getAdversaire().recupererRecompense(nbPokemonsKO);
        
        if (pokemonActif == null && !getPokemonDeBanc().isEmpty()) {
            List<String> choixPossibles = new ArrayList<>();
            for (Pokemon pokemonBanc : getPokemonDeBanc()) {
                choixPossibles.add(pokemonBanc.getCartePokemon().getMessage());
            }
            String choix = choisir("Choisissez le nouveau Pokémon Actif", choixPossibles, null, false);
            Carte c = Carte.get(Utils.getArgument(choix));
            Pokemon nouveauPokemonActif = joueur.getPokemon(c);
            int emplacementBancNouveauPokemonActif = joueur.getBanc().indexOf(nouveauPokemonActif);
            if (emplacementBancNouveauPokemonActif >= 0) {
                joueur.setPokemonBanc(null, emplacementBancNouveauPokemonActif);
            }
            pokemonActif = nouveauPokemonActif;
        }
    }
    
    // Méthode ajouté 
    public void finDuTour() {
        // Réinitialise le flag d'évolution de tous les Pokémon
        if (pokemonActif != null) {
            pokemonActif.setJoueCeTour(false);
        }
        for (Pokemon p : banc) {
            if (p != null) {
                p.setJoueCeTour(false);
            }
        }
        //Reinitialisation des booléens pour les talents
        List<Pokemon> pokemons = new ArrayList<>(getPokemonDeBanc());
        pokemons.add(pokemonActif);
        for(Pokemon p : pokemons){
            if(p.getCartePokemon().possedeTalent()){
                p.getCartePokemon().setTalentUtilise(false);
            }
        }
    }
    
    //Méthode ajouté
    public void pokemonBrule(){
        if(pokemonActif.estBrule()){
            pokemonActif.ajouterDegats(20);
            log(pokemonActif.getCartePokemon().getNom()+" perd 20 PV du a sa brulure");
            if(lancerPiece()){
                pokemonActif.setBrule(false);
                log(pokemonActif.getCartePokemon().getNom()+" n'est plus brulé");
            }
        }
    }
    //Méthode ajouté
    public boolean aJoueSupporterCeTour() {
        return aJoueSupporterCeTour;
    }
    //Méthode ajouté
    
    public void setJoueSupporterCeTour(boolean aJoue) {
        this.aJoueSupporterCeTour = aJoue;
    }
    
    //Méthode ajouté
    public void setaBattuEnRetraite(boolean b){
        aBattuEnRetraite=b;
    }
    
    //Méthode ajouté
    public boolean getABattuEnRetraite(){
        return aBattuEnRetraite;
    }
    
    //Méthode ajouté
    public List<Pokemon> pokemonsQuiOntTalent(){
        List<Pokemon> pokemons = new ArrayList<>(getPokemonDeBanc());
        List<Pokemon> pokemonsQuiOntUnTalent = new ArrayList<>();
        pokemons.add(pokemonActif);
        for(Pokemon p : pokemons){
            if(p.getCartePokemon().possedeTalent() && !p.getCartePokemon().getNom().equals("Lanturn")){
                pokemonsQuiOntUnTalent.add(p);
            }
        }
        return pokemonsQuiOntUnTalent;
    }
    
    //Méthode ajouté
    public void executerTalentLanturn(Joueur joueur){
        List<Pokemon> pokemonsEnJeu = new ArrayList<>(getPokemonDeBanc());
        pokemonsEnJeu.add(pokemonActif);
        for(Pokemon p : pokemonsEnJeu){
            if(p.getCartePokemon().possedeTalent() && p.getCartePokemon().getNom().equals("Lanturn") && !p.estKO()){
                p.getCartePokemon().executerTalent(joueur);
            }
        }
        
    }
    //Méthode ajouté
    public void echangerActifContre(Pokemon nouveauActif) {
        if (!banc.contains(nouveauActif)) return;
        
        Pokemon ancienActif = pokemonActif;
        banc.remove(nouveauActif);
        banc.add(ancienActif);
        pokemonActif = nouveauActif;
    }
    // Ajout Méthode 
    public boolean estPremierTour() {
        return jeu.getCompteurTour() <= 2;
    }
    
    
    
}