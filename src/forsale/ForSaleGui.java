package forsale;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;

/**
 * Minimal Swing GUI that redirects the game's console I/O to a window.
 *
 * - System.in is connected to a piped input; typing into the input field
 *   sends lines to the game.
 * - System.out/System.err are redirected to the text area.
 */
public final class ForSaleGui {
    private final JFrame frame = new JFrame("For Sale — GUI Console");
    private final JTextArea outputArea = new JTextArea();
    private final JTextArea movesArea = new JTextArea();
    private final JTextArea gameStateArea = new JTextArea();
    private final JTextField inputField = new JTextField();
    private final JButton sendButton = new JButton("Send");
    private final JButton startButton = new JButton("Start Game");
    private final JPanel playersPanel = new JPanel();
    private final int PLAYER_COUNT = 4;
    private final JTextField[] playerNameFields = new JTextField[PLAYER_COUNT];
    private final JComboBox<String>[] playerTypeBoxes = new JComboBox[PLAYER_COUNT];

    private final PipedInputStream pipedIn = new PipedInputStream();
    private final PipedOutputStream pipedOut;

    public ForSaleGui() throws IOException {
        this.pipedOut = new PipedOutputStream(pipedIn);
        initUi();
        redirectIo();
    }

    private void initUi() {
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        movesArea.setEditable(false);
        movesArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        gameStateArea.setEditable(false);
        gameStateArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        gameStateArea.setText("=== Game State ===\n\nAvailable Cards: None\n\nRewards: None\n");

        JScrollPane scroll = new JScrollPane(outputArea);
        JScrollPane movesScroll = new JScrollPane(movesArea);
        JScrollPane stateScroll = new JScrollPane(gameStateArea);

        // Right panel: moves (top) and game state (bottom)
        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.add(movesScroll, BorderLayout.CENTER);
        rightPanel.add(stateScroll, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, rightPanel);
        split.setResizeWeight(0.6);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.add(inputField, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(sendButton);
        buttons.add(startButton);
        bottom.add(buttons, BorderLayout.EAST);

        // Player setup area
        playersPanel.setLayout(new GridLayout(PLAYER_COUNT, 3, 6, 6));
        for (int i = 0; i < PLAYER_COUNT; i++) {
            JLabel label = new JLabel("Player " + (i + 1));
            JTextField nameField = new JTextField("Player " + (i + 1));
            JComboBox<String> typeBox = new JComboBox<>(new String[] {"Human", "AI"});
            typeBox.setSelectedItem("AI"); // Default to AI
            playerNameFields[i] = nameField;
            playerTypeBoxes[i] = typeBox;
            playersPanel.add(label);
            playersPanel.add(nameField);
            playersPanel.add(typeBox);
        }

        frame.setLayout(new BorderLayout(6, 6));
        frame.add(playersPanel, BorderLayout.NORTH);
        frame.add(split, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        sendButton.addActionListener(this::onSend);
        inputField.addActionListener(e -> onSend(null));
        startButton.addActionListener(e -> onStart());
    }

    private void redirectIo() {
        PrintStream guiOut = new PrintStream(new TextAreaOutputStream(outputArea), true);
        System.setOut(guiOut);
        System.setErr(guiOut);
        // System.in will be set to pipedIn in main before starting game thread
    }

    private void onSend(ActionEvent ev) {
        String text = inputField.getText();
        if (text == null) return;
        try {
            pipedOut.write((text + "\n").getBytes());
            pipedOut.flush();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        inputField.setText("");
    }

    private void onStart() {
        startButton.setEnabled(false);

        // Write configured players to the game's stdin before starting
        new Thread(() -> {
            try {
                for (int i = 0; i < PLAYER_COUNT; i++) {
                    String name = playerNameFields[i].getText().trim();
                    if (name.isEmpty()) name = "Player " + (i + 1);
                    pipedOut.write((name + "\n").getBytes());
                    String type = (String) playerTypeBoxes[i].getSelectedItem();
                    String typeLine = "1".equals(type) ? "1" : ("Human".equals(type) ? "1" : "2");
                    // typeBox values are "Human" or "AI" — write 1 for Human, 2 for AI
                    typeLine = "Human".equals(type) ? "1" : "2";
                    pipedOut.write((typeLine + "\n").getBytes());
                }
                pipedOut.flush();

                // Hook moves registry listener to update UI in real time
                MovesRegistry.setListener(m -> SwingUtilities.invokeLater(() -> {
                    movesArea.append(String.format("Round %d: %s — %s\n",
                            m.round(), m.playerName(), m.summary()));
                    movesArea.setCaretPosition(movesArea.getDocument().getLength());
                }));

                // Hook game state registry listener to display cards and rewards
                GameStateRegistry.setListener((type, data) -> SwingUtilities.invokeLater(() -> {
                    if ("CARDS".equals(type) && data instanceof java.util.List) {
                        java.util.List<Integer> cards = (java.util.List<Integer>) data;
                        gameStateArea.setText("=== Game State ===\n\nAvailable Cards:\n" + cards + "\n\nRewards: (none)\n");
                    } else if ("REWARDS".equals(type) && data instanceof int[]) {
                        int[] rewards = (int[]) data;
                        gameStateArea.append(String.format("\nRewards:\n  1st: $%,d\n  2nd: $%,d\n  3rd: $%,d\n  4th: $%,d\n",
                                rewards[0], rewards[1], rewards[2], rewards[3]));
                    }
                }));

                System.setIn(pipedIn);
                ForSaleGame.main(new String[0]);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "ForSale-Game-Thread").start();
    }

    public void show() {
        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    public static void main(String[] args) throws Exception {
        ForSaleGui gui = new ForSaleGui();
        gui.show();
    }
}
