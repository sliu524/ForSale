package forsale;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;

/**
 * Swing GUI for For Sale with redesigned layout:
 * - Top: Moves log (wide)
 * - Bottom left: Game output + input
 * - Bottom right: Cards and rewards (compact)
 * - Player setup as initial popup dialog
 */
public final class ForSaleGui {
    private final JFrame frame = new JFrame("For Sale");
    private final JTextArea outputArea = new JTextArea();
    private final JTextArea movesArea = new JTextArea();
    private final JTextArea gameStateArea = new JTextArea();
    private final CardDisplayPanel cardDisplay = new CardDisplayPanel();
    private final JTextField inputField = new JTextField();
    private final JDialog playerSetupDialog = new JDialog();
    private final int PLAYER_COUNT = 4;
    private final JTextField[] playerNameFields = new JTextField[PLAYER_COUNT];
    private final JComboBox<String>[] playerTypeBoxes = new JComboBox[PLAYER_COUNT];

    private final PipedInputStream pipedIn = new PipedInputStream();
    private final PipedOutputStream pipedOut;

    public ForSaleGui() throws IOException {
        this.pipedOut = new PipedOutputStream(pipedIn);
        initUi();
        redirectIo();
        showPlayerSetupDialog();
    }

    private void initUi() {
        // Setup text areas
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        outputArea.setLineWrap(true);
        
        movesArea.setEditable(false);
        movesArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        
        gameStateArea.setEditable(false);
        gameStateArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        gameStateArea.setText("=== Game State ===\n\nRewards:\n(not yet shown)\n");

        // Top: Cards + Rewards horizontally (1/3 height)
        JScrollPane stateScroll = new JScrollPane(gameStateArea);
        stateScroll.setPreferredSize(new Dimension(200, 0));
        
        JSplitPane topSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cardDisplay, stateScroll);
        topSplit.setResizeWeight(0.7);

        // Bottom left: Console output + input
        JScrollPane outputScroll = new JScrollPane(outputArea);
        JPanel leftBottom = new JPanel(new BorderLayout(6, 6));
        leftBottom.add(outputScroll, BorderLayout.CENTER);
        
        JPanel inputPanel = new JPanel(new BorderLayout(6, 6));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JLabel promptLabel = new JLabel("Your input:");
        inputPanel.add(promptLabel, BorderLayout.NORTH);
        inputPanel.add(inputField, BorderLayout.CENTER);
        leftBottom.add(inputPanel, BorderLayout.SOUTH);

        // Bottom right: Move records (1/3 width)
        JPanel rightBottom = new JPanel(new BorderLayout(6, 6));
        rightBottom.setBorder(BorderFactory.createTitledBorder("Game Records"));
        JScrollPane movesScroll = new JScrollPane(movesArea);
        rightBottom.add(movesScroll, BorderLayout.CENTER);

        // Bottom split: left (2/3) and right (1/3)
        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftBottom, rightBottom);
        bottomSplit.setResizeWeight(0.65);

        // Main split: top (cards/rewards 1/4) and bottom (console + records 3/4)
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSplit, bottomSplit);
        mainSplit.setResizeWeight(0.25);

        frame.setLayout(new BorderLayout(6, 6));
        frame.add(mainSplit, BorderLayout.CENTER);
        frame.setSize(1400, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        inputField.addActionListener(e -> onSend(null));
    }

    private void showPlayerSetupDialog() {
        playerSetupDialog.setTitle("Player Setup — For Sale");
        playerSetupDialog.setModal(true);
        playerSetupDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel("Configure Players");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        content.add(titleLabel, BorderLayout.NORTH);

        // Player setup grid
        JPanel setupGrid = new JPanel(new GridLayout(5, 3, 8, 8));
        JLabel h1 = new JLabel("Player");
        JLabel h2 = new JLabel("Name");
        JLabel h3 = new JLabel("Type");
        h1.setFont(new Font("Arial", Font.BOLD, 11));
        h2.setFont(new Font("Arial", Font.BOLD, 11));
        h3.setFont(new Font("Arial", Font.BOLD, 11));
        setupGrid.add(h1);
        setupGrid.add(h2);
        setupGrid.add(h3);

        for (int i = 0; i < PLAYER_COUNT; i++) {
            JLabel label = new JLabel("Player " + (i + 1));
            JTextField nameField = new JTextField("Player " + (i + 1), 15);
            JComboBox<String> typeBox = new JComboBox<>(new String[] {"Human", "AI"});
            typeBox.setSelectedItem("AI");
            playerNameFields[i] = nameField;
            playerTypeBoxes[i] = typeBox;
            setupGrid.add(label);
            setupGrid.add(nameField);
            setupGrid.add(typeBox);
        }
        content.add(setupGrid, BorderLayout.CENTER);

        // Start button
        JButton startBtn = new JButton("Start Game");
        startBtn.setPreferredSize(new Dimension(120, 40));
        startBtn.addActionListener(e -> {
            playerSetupDialog.dispose();
            onGameStart();
        });
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(startBtn);
        content.add(buttonPanel, BorderLayout.SOUTH);

        playerSetupDialog.add(content);
        playerSetupDialog.setSize(400, 300);
        playerSetupDialog.setLocationRelativeTo(null);
        playerSetupDialog.setVisible(true);
    }

    private void redirectIo() {
        PrintStream guiOut = new PrintStream(new TextAreaOutputStream(outputArea), true);
        System.setOut(guiOut);
        System.setErr(guiOut);
    }

    private void onSend(java.awt.event.ActionEvent ev) {
        String text = inputField.getText();
        if (text == null || text.isEmpty()) return;
        try {
            pipedOut.write((text + "\n").getBytes());
            pipedOut.flush();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        inputField.setText("");
    }

    private void onGameStart() {
        inputField.setEnabled(false);
        frame.setVisible(true);

        new Thread(() -> {
            try {
                // Send player configurations
                for (int i = 0; i < PLAYER_COUNT; i++) {
                    String name = playerNameFields[i].getText().trim();
                    if (name.isEmpty()) name = "Player " + (i + 1);
                    pipedOut.write((name + "\n").getBytes());
                    String type = (String) playerTypeBoxes[i].getSelectedItem();
                    String typeLine = "Human".equals(type) ? "1" : "2";
                    pipedOut.write((typeLine + "\n").getBytes());
                }
                pipedOut.flush();

                // Hook registries for UI updates
                MovesRegistry.setListener(m -> SwingUtilities.invokeLater(() -> {
                    movesArea.append(String.format("Round %d: %s → %s\n",
                            m.round(), m.playerName(), m.summary()));
                    movesArea.setCaretPosition(movesArea.getDocument().getLength());
                }));

                GameStateRegistry.setListener((type, data) -> SwingUtilities.invokeLater(() -> {
                    if ("CARDS".equals(type) && data instanceof java.util.List) {
                        java.util.List<Integer> cards = (java.util.List<Integer>) data;
                        cardDisplay.setAvailableCards(cards);
                    } else if ("REWARDS".equals(type) && data instanceof int[]) {
                        int[] rewards = (int[]) data;
                        gameStateArea.setText(String.format(
                            "=== Rewards ===\n\n1st: $%,d\n2nd: $%,d\n3rd: $%,d\n4th: $%,d\n",
                            rewards[0], rewards[1], rewards[2], rewards[3]));
                    }
                }));

                System.setIn(pipedIn);
                inputField.setEnabled(true);
                ForSaleGame.main(new String[0]);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "ForSale-Game-Thread").start();
    }

    public static void main(String[] args) throws Exception {
        ForSaleGui gui = new ForSaleGui();
    }
}
