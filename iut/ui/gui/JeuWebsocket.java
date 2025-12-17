package fr.umontpellier.iut.ui.gui;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import fr.umontpellier.iut.ptcg.Jeu;
import fr.umontpellier.iut.ptcg.Joueur;
import fr.umontpellier.iut.ui.FermetureJeuException;

public class JeuWebsocket extends Jeu {
    /**
     * File d'attente des instructions recues par le serveur
     */
    private final BlockingQueue<String> inputQueue;

    public JeuWebsocket(Joueur joueur1, Joueur joueur2) {
        super(joueur1, joueur2);
        inputQueue = new LinkedBlockingQueue<>();
    }

    @Override
    public String lireLigne() {
        try {
            String result = inputQueue.take();
            if (result.equals("EOF")) {
                // L'entrée standard a été fermée
                throw new FermetureJeuException("Fermeture de l'entrée standard.");
            }
            return result;
        } catch (InterruptedException e) {
            throw new FermetureJeuException("Interruption de la lecture sur l'entrée standard.");
        }
    }

    @Override
    public void prompt(Joueur joueur, String instruction, List<Bouton> boutons) {
        super.prompt(joueur, instruction, boutons);
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        try {
            GameServer.setEtatJeu(mapper.writeValueAsString(dataMap()));
        } catch (JsonProcessingException e) {
            System.out.println("Erreur de sérialisation de l'état du jeu");
        }

    }

    public void addInput(String input) {
        inputQueue.add(input);
    }
}
