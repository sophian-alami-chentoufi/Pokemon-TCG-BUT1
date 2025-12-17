package fr.umontpellier.iut.ui.gui;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

import javax.websocket.DeploymentException;
import javax.websocket.Session;

import org.glassfish.tyrus.server.Server;

import com.sun.net.httpserver.HttpServer;

import fr.umontpellier.iut.ptcg.FabriqueDecks;
import fr.umontpellier.iut.ptcg.Joueur;

public class GameServer {
    //http://localhost:4242/
    /**
     * Liste des clients connectés au serveur
     */
    private static final ArrayList<Session> clients = new ArrayList<>();
    /**
     * Description de l'état du jeu, envoyé aux clients pour la mise à jour de
     * l'interface graphique
     */
    private static String etatJeu = "";
    /**
     * Instance de jeu exécutée par le serveur
     */
    private static JeuWebsocket jeu;

    public static void main(String[] args) throws IOException, DeploymentException {
        // Tirer aléatoirement 8 cartes préparation
        jeu = new JeuWebsocket(
                new Joueur(
                        "Red",
                        FabriqueDecks.makeRelentlessFlame()),
                new Joueur(
                        "Blue",
                        FabriqueDecks.makeSoaringStorm()));

        // SERVEUR HTTP (pour l'interface graphique)
        // Crée un contexte pour les requêtes HTTP, attache le handler et démarre le
        // serveur HTTP
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(4242), 0);
        httpServer.createContext("/", new StaticFileHandler("/", "front", "index.html"));
        httpServer.start();

        // SERVEUR WEBSOCKET (pour communiquer entre l'interface et le jeu)
        // Prépare le serveur websocket
        Server server = new Server("localhost", 3232, "/", WebSocketClient.class);
        server.start(); // lance le serveur

        // Démarre le jeu dans un nouveau thread (exécute la méthode Jeu.run())
        new Thread(jeu).start();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                // écoute les entrées au clavier
                try {
                    jeu.addInput(scanner.nextLine());
                } catch (NoSuchElementException e) {
                    // Si l'entrée standard est fermée, on envoie un EOF à la file d'instructions
                    jeu.addInput("EOF");
                    break;
                }
            }
        }

        server.stop();
        httpServer.stop(0);
    }

    /**
     * Ajoute une nouvelle instruction à la file d'instructions
     * (cette méthode est appelée lorsqu'un message est reçue sur la websocket)
     *
     * @param message l'instruction à ajouter
     */
    public static void addInput(String message) {
        jeu.addInput(message);
    }

    /**
     * Met à jour l'état de la partie, et envoie le nouvel état à tous les clients
     * connectés
     *
     * @param etatJeu l'état de la partie
     */
    public static void setEtatJeu(String etatJeu) {
        GameServer.etatJeu = etatJeu;
        // Envoie l'état de la partie à tous les clients

        for (Session session : clients) {
            if (session != null) {
                try {
                    session.getBasicRemote().sendText(etatJeu);
                } catch (IOException ex) {
                    System.out.println("Erreur d'envoi de l'état de la partie à un client");
                }
            }
        }
    }

    /**
     * Ajoute un nouveau client à la liste, et lui transmet l'état actuel de la
     * partie
     * (cette méthode est appelée lorsqu'une nouvelle connexion est établie)
     *
     * @param session la session du nouveau client
     */
    public static void addClient(Session session) {
        GameServer.clients.add(session);
        try {
            session.getBasicRemote().sendText(etatJeu);
        } catch (IOException e) {
            System.out.println("Erreur d'envoi de l'état de la partie à un nouveau client");
        }
    }

    /**
     * Retire un client de la liste
     * (cette méthode est appelée lorsqu'une connexion est fermée)
     *
     * @param session la session du client à retirer
     */
    public static void removeClient(Session session) {
        GameServer.clients.remove(session);
    }
}
