package com.arcadehub.fx.net;

import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.MessageCodec;
import com.arcadehub.common.protocol.ProtocolException;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * TCP connection to the ArcadeHub server, designed for JavaFX.
 * All listener callbacks are dispatched on the JavaFX Application Thread.
 */
public class FxServerConnection {

    private static final Logger log = LoggerFactory.getLogger(FxServerConnection.class);

    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;
    private volatile boolean connected;
    private Thread readerThread;

    private final CopyOnWriteArrayList<Consumer<Message>> listeners = new CopyOnWriteArrayList<>();
    private Consumer<String> onDisconnect;

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"));
        connected = true;

        readerThread = new Thread(this::readLoop, "fx-server-reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    public synchronized void send(Message message) {
        if (!connected) return;
        try {
            writer.write(MessageCodec.encode(message));
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            log.error("Send failed: {}", e.getMessage());
            disconnect("Send failed: " + e.getMessage());
        }
    }

    public String nextRequestId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public void addListener(Consumer<Message> listener) {
        listeners.add(listener);
    }

    public void setOnDisconnect(Consumer<String> onDisconnect) {
        this.onDisconnect = onDisconnect;
    }

    public void disconnect(String reason) {
        if (!connected) return;
        connected = false;
        try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        try { if (writer != null) writer.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        if (onDisconnect != null) {
            Platform.runLater(() -> onDisconnect.accept(reason));
        }
    }

    public boolean isConnected() { return connected; }

    private void readLoop() {
        try {
            while (connected) {
                String line = reader.readLine();
                if (line == null) break;
                try {
                    Message msg = MessageCodec.decode(line);
                    Platform.runLater(() -> {
                        for (Consumer<Message> l : listeners) {
                            try { l.accept(msg); } catch (Exception e) {
                                log.warn("Listener error: {}", e.getMessage());
                            }
                        }
                    });
                } catch (ProtocolException e) {
                    log.warn("Decode error: {}", e.getMessage());
                }
            }
        } catch (IOException e) {
            if (connected) log.debug("Connection lost: {}", e.getMessage());
        } finally {
            disconnect("Connection closed");
        }
    }
}
