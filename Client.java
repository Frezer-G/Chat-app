import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Client extends JFrame {

    private JTextField hostField, portField, nameField, inputField;
    private JButton connectButton, sendButton;
    private JTextArea messageArea;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private boolean connected = false;

    public Client() {
        setTitle("Chat Client - Simple Messaging");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(new EmptyBorder(10, 10, 0, 10));

        top.add(new JLabel("Host:"));
        hostField = new JTextField("localhost", 8);
        top.add(hostField);

        top.add(new JLabel("Port:"));
        portField = new JTextField("4000", 5);
        top.add(portField);

        top.add(new JLabel("Name:"));
        nameField = new JTextField("User", 7);
        top.add(nameField);

        connectButton = new JButton("Connect");
        top.add(connectButton);

        add(top, BorderLayout.NORTH);

        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(messageArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(5, 10, 10, 10));

        inputField = new JTextField();
        sendButton = new JButton("Send");

        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);

        connectButton.addActionListener(e -> connect());
        sendButton.addActionListener(e -> send());
        inputField.addActionListener(e -> send());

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

    private void connect() {
        if (connected) return;

        try {
            socket = new Socket(hostField.getText(), Integer.parseInt(portField.getText()));
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            connected = true;

            addMessage(timestamp() + " Connected to server.");

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        addMessage(msg);
                    }
                } catch (Exception ignored) {}
            }).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Connection failed.");
        }
    }

    private void send() {
        if (!connected || inputField.getText().isBlank()) return;

        String finalMsg = timestamp() + " " + nameField.getText() + ": " + inputField.getText();

        out.println(finalMsg);
        inputField.setText("");
    }

    public static void main(String[] args) {
        new Client();
    }
}
