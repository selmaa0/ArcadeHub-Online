package com.arcadehub.cli.net;

import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.MessageCodec;
import com.arcadehub.common.protocol.ProtocolException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Manages the TCP connection to the ArcadeHub server.
 * Sends messages and dispatches incoming messages to listeners.
 */
public class ServerConnection {

    private static final Logger log = LoggerFactory.getLogger(ServerConnection.class);

    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;
    private volatile boolean connected;
    private Thread readerThread;

    private final CopyOnWriteArrayList<Consumer<Message>> listeners = new CopyOnWriteArrayList<>();
    private final Map<String, Consumer<Message>> responseHandlers = new ConcurrentHashMap<>();

    public ServerConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Connects to the server and starts the reader thread.
     */
    public void connect() throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"));
        connected = true;

        readerThread = new Thread(this::readLoop, "server-reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    /**
     * Sends a message to the server.
     */
    public synchronized void send(Message message) {
        if (!connected) return;
        try {
            String json = MessageCodec.encode(message);
            writer.write(json);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            log.error("Failed to send message: {}", e.getMessage());
            disconnect();
        }
    }

    /**
     * Sends a message and registers a one-shot response handler keyed by requestId.
     */
    public void sendWithCallback(Message message, Consumer<Message> callback) {
        if (message.getRequestId() == null) {
            message.setRequestId(UUID.randomUUID().toString());
        }
        responseHandlers.put(message.getRequestId(), callback);
        send(message);
    }

    /**
     * Generates a unique request ID.
     */
    public String nextRequestId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Registers a general message listener for all incoming messages.
     */
    public void addListener(Consumer<Message> listener) {
        listeners.add(listener);
    }

    public void disconnect() {
        connected = false;
        try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        try { if (writer != null) writer.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    public boolean isConnected() {
        return connected;
    }

    private void readLoop() {
        try {
            while (connected) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                try {
                    Message msg = MessageCodec.decode(line);
                    dispatch(msg);
                } catch (ProtocolException e) {
                    log.warn("Failed to decode server message: {}", e.getMessage());
                }
            }
        } catch (IOException e) {
            if (connected) {
                log.error("Connection lost: {}", e.getMessage());
            }
        } finally {
            connected = false;
        }
    }

    private void dispatch(Message msg) {
        // Check for response handler first
        if (msg.getRequestId() != null) {
            Consumer<Message> handler = responseHandlers.remove(msg.getRequestId());
            if (handler != null) {
                handler.accept(msg);
            }
        }
        // Notify all general listeners
        for (Consumer<Message> listener : listeners) {
            try {
                listener.accept(msg);
            } catch (Exception e) {
                log.warn("Listener error: {}", e.getMessage());
            }
        }
    }
}
