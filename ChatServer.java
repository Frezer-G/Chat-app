import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class ChatServer extends JFrame {

    private JTextArea messageArea;
    private JTextField portField;
    private JTextField serverInputField;
    private JButton serverSendButton;
    private JButton startButton;
    private ServerSocket serverSocket;
    private boolean running = false;
    private final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());

    public ChatServer() {
        setTitle("Chat Server - Simple Messaging");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(new EmptyBorder(10, 10, 0, 10));
        top.add(new JLabel("Port:"));
        portField = new JTextField("4000", 8);
        top.add(portField);
        startButton = new JButton("Start");
        top.add(startButton);
        add(top, BorderLayout.NORTH);

        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(messageArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(5, 10, 10, 10));
        serverInputField = new JTextField();
        serverSendButton = new JButton("Send");
        bottom.add(serverInputField, BorderLayout.CENTER);
        bottom.add(serverSendButton, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startServer());
        serverSendButton.addActionListener(e -> sendServerMessage());
        serverInputField.addActionListener(e -> sendServerMessage());

        setVisible(true);
    }

    private void addMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            messageArea.append(msg + "\n");
            messageArea.setCaretPosition(messageArea.getDocument().getLength());
        });
    }

    private String timestamp() {
        return "[" + new SimpleDateFormat("HH:mm").format(new Date()) + "]";
    }

    private void startServer() {
        if (running) return;

        try {
            int port = Integer.parseInt(portField.getText());
            serverSocket = new ServerSocket(port);
            running = true;
            addMessage(timestamp() + " Server started on port " + port);

            new Thread(() -> {
                while (running) {
                    try {
                        Socket socket = serverSocket.accept();
                        ClientHandler handler = new ClientHandler(socket);
                        clients.add(handler);
                        handler.start();
                        addMessage(timestamp() + " Client connected.");
                    } catch (Exception ignored) {}
                }
            }).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not start server.");
        }
    }

    private void sendServerMessage() {
        String text = serverInputField.getText().trim();
        if (text.isEmpty()) return;
        String msg = timestamp() + " SERVER: " + text;
        broadcast(msg);
        serverInputField.setText("");
    }

    private void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.send(message);
            }
        }
        addMessage(message);
    }

    private class ClientHandler extends Thread {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void send(String msg) {
            if (out != null) out.println(msg);
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                String msg;
                while ((msg = in.readLine()) != null) {
                    broadcast(msg);
                }
            } catch (Exception ignored) {}
            clients.remove(this);
            addMessage(timestamp() + " Client disconnected.");
        }
    }

    public static void main(String[] args) {
        new ChatServer();
    }
}
