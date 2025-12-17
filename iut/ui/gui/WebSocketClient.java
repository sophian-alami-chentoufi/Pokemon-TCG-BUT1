package fr.umontpellier.iut.ui.gui;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;

@ServerEndpoint(value = "/")
public class WebSocketClient {

    @OnOpen
    @SuppressWarnings("unused")
    public void onOpen(Session session) {
        GameServer.addClient(session);
    }

    @OnMessage
    @SuppressWarnings("unused")
    public void onMessage(String message, Session session) {
        GameServer.addInput(message);
    }

    @OnClose
    @SuppressWarnings("unused")
    public void onClose(Session session) {
        GameServer.removeClient(session);
    }
}