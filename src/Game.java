import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game extends JFrame {
    private static final Color APP_BACKGROUND = new Color(232, 243, 248);
    private static final Color PANEL_BACKGROUND = new Color(248, 251, 252);
    private static final Color PRIMARY = new Color(31, 117, 92);
    private static final Color PRIMARY_HOVER = new Color(24, 96, 75);
    private static final Color ACCENT = new Color(218, 54, 51);
    private static final Color TEXT = new Color(34, 51, 59);
    private static final Color MUTED = new Color(101, 119, 126);

    private final GameManager gameManager;
    private final Board board;
    private final CardLayout screenLayout;
    private final JPanel screens;
    private final JTextPane logArea;
    private final JPanel playersPanel;
    private final JLabel activePlayerLabel;
    private final JLabel diceLabel;
    private final JComboBox<Integer> playersComboBox;
    private final JButton rollButton;
    private final JButton terminateButton;
    private final JPanel centerControlPanel;
    private JLabel resultsTitleLabel;
    private JLabel resultsSubtitleLabel;
    private PodiumPanel podiumPanel;
    private JButton resultsNewGameButton;
    private JButton resultsExitButton;
    private boolean diceAnimating;
    private JDialog activeToast;

    public Game() {
        super("MONOTHESSALONIKI");
        applyLookAndFeel();

        board = new Board();
        gameManager = new GameManager(board);
        board.setGameManager(gameManager);

        screenLayout = new CardLayout();
        screens = new JPanel(screenLayout);
        screens.setBackground(APP_BACKGROUND);

        playersComboBox = new JComboBox<>(new Integer[]{2, 3, 4});
        styleComboBox(playersComboBox);

        activePlayerLabel = new JLabel("Δεν έχει ξεκινήσει παιχνίδι");
        activePlayerLabel.setFont(new Font("Arial", Font.BOLD, 17));
        activePlayerLabel.setForeground(TEXT);

        diceLabel = new JLabel("Ζάρι: –");
        diceLabel.setFont(new Font("Arial", Font.BOLD, 17));
        diceLabel.setForeground(TEXT);

        logArea = new JTextPane();
        logArea.setEditable(false);
        logArea.setFont(new Font("Arial", Font.PLAIN, 14));
        logArea.setForeground(TEXT);
        logArea.setBackground(Color.WHITE);
        logArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        setParagraphSpacing(logArea);

        playersPanel = new JPanel();
        playersPanel.setLayout(new BoxLayout(playersPanel, BoxLayout.Y_AXIS));
        playersPanel.setOpaque(false);

        rollButton = createButton("Ρίψη ζαριού", PRIMARY, Color.WHITE);
        terminateButton = createButton("Τερματισμός παρτίδας", new Color(238, 242, 244), TEXT);
        centerControlPanel = createCenterControlPanel();
        board.setCenterOverlayContent(centerControlPanel);

        screens.add(createStartScreen(), "start");
        screens.add(createGameScreen(), "game");
        screens.add(createResultsScreen(), "results");
        setContentPane(screens);

        bindActions();
        updateControls();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 760));
        setSize(1860, 1120);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        screenLayout.show(screens, "start");
    }

    private JPanel createStartScreen() {
        JPanel background = new SoftBackgroundPanel();
        background.setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(30, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(34, 52, 38, 52));
        card.setPreferredSize(new Dimension(610, 650));

        JLabel logo = new JLabel(createScaledIcon("center.png", 500, 280));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Καλώς ήρθατε στη MonoThessaloniki!");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel prompt = new JLabel("Πόσοι παίκτες θα συμμετέχουν;");
        prompt.setFont(new Font("Arial", Font.PLAIN, 16));
        prompt.setForeground(MUTED);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        selectorRow.setOpaque(false);
        JLabel playersLabel = new JLabel("Παίκτες");
        playersLabel.setFont(new Font("Arial", Font.BOLD, 16));
        playersLabel.setForeground(TEXT);
        selectorRow.add(playersLabel);
        selectorRow.add(playersComboBox);
        selectorRow.setMaximumSize(new Dimension(360, 48));

        JButton beginButton = createButton("Έναρξη παιχνιδιού", PRIMARY, Color.WHITE);
        beginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        beginButton.setMaximumSize(new Dimension(310, 48));
        beginButton.addActionListener(e -> startSelectedGame());

        JButton quitButton = createButton("Έξοδος", new Color(238, 242, 244), TEXT);
        quitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitButton.setMaximumSize(new Dimension(310, 44));
        quitButton.addActionListener(e -> System.exit(0));

        card.add(logo);
        card.add(Box.createVerticalStrut(14));
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(prompt);
        card.add(Box.createVerticalStrut(22));
        card.add(selectorRow);
        card.add(Box.createVerticalStrut(24));
        card.add(beginButton);
        card.add(Box.createVerticalStrut(10));
        card.add(quitButton);

        background.add(card);
        return background;
    }

    private JPanel createGameScreen() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(APP_BACKGROUND);

        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setBackground(PANEL_BACKGROUND);
        topBar.setBorder(new EmptyBorder(10, 18, 10, 18));

        JLabel hint = new JLabel("Ρίξε από το κέντρο του ταμπλό");
        hint.setFont(new Font("Arial", Font.BOLD, 15));
        hint.setForeground(MUTED);
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        hintPanel.setOpaque(false);
        hintPanel.add(hint);
        topBar.add(hintPanel, BorderLayout.WEST);

        JPanel turnInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 22, 6));
        turnInfo.setOpaque(false);
        turnInfo.add(diceLabel);
        topBar.add(turnInfo, BorderLayout.EAST);

        JPanel sidePanel = new JPanel(new BorderLayout(0, 14));
        sidePanel.setBackground(PANEL_BACKGROUND);
        sidePanel.setBorder(new EmptyBorder(18, 16, 16, 16));

        JPanel sideTop = new JPanel();
        sideTop.setLayout(new BoxLayout(sideTop, BoxLayout.Y_AXIS));
        sideTop.setOpaque(false);
        sideTop.add(sectionTitle("Παίκτες"));
        sideTop.add(Box.createVerticalStrut(8));
        sideTop.add(playersPanel);
        sideTop.add(Box.createVerticalStrut(16));
        sideTop.add(sectionTitle("Ιστορικό παιχνιδιού"));
        sidePanel.add(sideTop, BorderLayout.NORTH);

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(new Color(214, 225, 229)));
        logScroll.getVerticalScrollBar().setUnitIncrement(14);
        sidePanel.add(logScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setOpaque(false);
        terminateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        terminateButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        actions.add(terminateButton);
        sidePanel.add(actions, BorderLayout.SOUTH);

        // Η εσωτερική γεωμετρία του ταμπλό παραμένει πάντα 1440×1000.
        // Το Board τη σχεδιάζει ομοιόμορφα στον διαθέσιμο χώρο, χωρίς κόψιμο ή παραμόρφωση.
        sidePanel.setMinimumSize(new Dimension(330, 0));
        sidePanel.setPreferredSize(new Dimension(380, 0));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, board, sidePanel);
        splitPane.setResizeWeight(1.0);
        splitPane.setDividerSize(5);
        splitPane.setBorder(null);
        splitPane.setContinuousLayout(true);
        splitPane.setDividerLocation(0.79);

        root.add(topBar, BorderLayout.NORTH);
        root.add(splitPane, BorderLayout.CENTER);
        return root;
    }

    private JPanel createCenterControlPanel() {
        RoundedPanel card = new RoundedPanel(30, new Color(250, 252, 253, 235));
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.setMaximumSize(new Dimension(360, 130));
        card.setPreferredSize(new Dimension(360, 130));

        activePlayerLabel.setFont(new Font("Arial", Font.BOLD, 19));
        activePlayerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        activePlayerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        activePlayerLabel.setForeground(TEXT);

        rollButton.setFont(new Font("Arial", Font.BOLD, 15));
        rollButton.setPreferredSize(new Dimension(166, 44));
        rollButton.setMaximumSize(new Dimension(166, 44));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actionRow.setOpaque(false);
        actionRow.add(rollButton);

        content.add(activePlayerLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(actionRow);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createResultsScreen() {
        JPanel background = new SoftBackgroundPanel();
        background.setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(30, Color.WHITE);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(30, 36, 30, 36));
        card.setPreferredSize(new Dimension(960, 780));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BorderLayout(0, 18));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        resultsTitleLabel = new JLabel("Τελική κατάταξη", SwingConstants.CENTER);
        resultsTitleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        resultsTitleLabel.setForeground(TEXT);
        resultsTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        resultsSubtitleLabel = new JLabel("", SwingConstants.CENTER);
        resultsSubtitleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        resultsSubtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(resultsTitleLabel);
        header.add(Box.createVerticalStrut(8));
        header.add(resultsSubtitleLabel);

        podiumPanel = new PodiumPanel();
        podiumPanel.setPreferredSize(new Dimension(860, 500));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setOpaque(false);
        resultsNewGameButton = createButton("Νέα παρτίδα", PRIMARY, Color.WHITE);
        resultsExitButton = createButton("Έξοδος", new Color(238, 242, 244), TEXT);
        footer.add(resultsNewGameButton);
        footer.add(resultsExitButton);

        content.add(header, BorderLayout.NORTH);
        content.add(podiumPanel, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        background.add(card);
        return background;
    }

    private void bindActions() {
        rollButton.addActionListener(e -> animateDiceAndRoll());

        terminateButton.addActionListener(e -> showTerminatePanel());
        resultsNewGameButton.addActionListener(e -> {
            dismissActiveToast();
            board.setHighlightedSquare(-1);
            board.hideDiceOverlay();
            diceAnimating = false;
            diceLabel.setText("Ζάρι: –");
            updateControls();
            screenLayout.show(screens, "start");
        });
        resultsExitButton.addActionListener(e -> {
            dismissActiveToast();
            System.exit(0);
        });
    }

    private void startSelectedGame() {
        int players = (Integer) playersComboBox.getSelectedItem();
        gameManager.startGame(players);
        board.setHighlightedSquare(0);
        board.hideDiceOverlay();
        diceAnimating = false;
        diceLabel.setText("Ζάρι: –");
        refreshUI();
        screenLayout.show(screens, "game");
        showToast("Νέος γύρος", "Σειρά έχει ο " + gameManager.getCurrentPlayer().getId() + ".");
    }

    private void animateDiceAndRoll() {
        if (diceAnimating || !rollButton.isEnabled()) {
            return;
        }
        Player player = gameManager.getCurrentPlayer();
        if (player != null && player.isInJail()) {
            showJailChoiceDialog(player);
            return;
        }
        startDiceAnimation(false);
    }

    private void startDiceAnimation(boolean jailAttempt) {
        if (diceAnimating || !rollButton.isEnabled()) {
            return;
        }
        diceAnimating = true;
        rollButton.setEnabled(false);

        if (jailAttempt) {
            board.setDiceOverlay(1, 1, true, false);
            diceLabel.setText("Ζάρια: ...");
        } else {
            board.setDiceOverlay(1, true, false);
            diceLabel.setText("Ζάρι: ...");
        }

        final int[] frame = {0};
        Timer timer = new Timer(70, null);
        timer.setInitialDelay(0);
        timer.addActionListener(e -> {
            if (jailAttempt) {
                int leftFace = 1 + (int) (Math.random() * 6);
                int rightFace = 1 + (int) (Math.random() * 6);
                board.setDiceOverlay(leftFace, rightFace, true, false);
                diceLabel.setText("Ζάρια: " + leftFace + " + " + rightFace);
            } else {
                int randomFace = 1 + (int) (Math.random() * 6);
                board.setDiceOverlay(randomFace, true, false);
                diceLabel.setText("Ζάρι: " + randomFace);
            }
            frame[0]++;
            if (frame[0] >= 16) {
                timer.stop();
                finishDiceRoll(jailAttempt);
            }
        });
        timer.start();
    }

    private void showJailChoiceDialog(Player player) {
        JButton doublesButton = createButton("Ρίξε διπλά", PRIMARY, Color.WHITE);
        JButton payButton = createButton("Πλήρωσε " + formatMoney(GameManager.JAIL_RELEASE_FEE), new Color(238, 242, 244), TEXT);
        payButton.setEnabled(gameManager.canCurrentPlayerPayJailReleaseFee());

        JDialog dialog = createActionDialog(
                "Φυλακή",
                "Βρίσκεσαι στη Φυλακή.\n\nΜπορείς να ρίξεις διπλά για να βγεις ή να πληρώσεις " + formatMoney(GameManager.JAIL_RELEASE_FEE) + " και να συνεχίσεις.",
                new JButton[]{doublesButton, payButton}
        );

        doublesButton.addActionListener(e -> {
            dialog.dispose();
            startDiceAnimation(true);
        });

        payButton.addActionListener(e -> {
            if (!gameManager.releaseCurrentPlayerFromJailByPayment()) {
                dialog.dispose();
                showToast("Φυλακή", "Δεν έχεις αρκετά χρήματα για να πληρώσεις την έξοδο.");
                return;
            }
            dialog.dispose();
            refreshUI();
            startDiceAnimation(false);
        });

        dialog.setVisible(true);
    }

    private void finishDiceRoll(boolean jailAttempt) {
        Player player = gameManager.getCurrentPlayer();
        double balanceBefore = player == null ? 0 : player.getBalance();
        int logStartLength = gameManager.getGameLogText().length();
        int dice = gameManager.rollAndMoveCurrentPlayer();
        String gameLogText = gameManager.getGameLogText();
        String recentActionLog = logStartLength <= gameLogText.length()
                ? gameLogText.substring(logStartLength)
                : gameLogText;
        if (player != null) {
            board.setHighlightedSquare(player.getPosition());
        }
        if (jailAttempt) {
            diceLabel.setText("Ζάρια: " + gameManager.getLastDiceRoll1() + " + " + gameManager.getLastDiceRoll2());
        } else {
            diceLabel.setText("Ζάρι: " + (dice > 0 ? dice : "–"));
        }
        refreshUI();

        if (player == null || dice <= 0) {
            board.hideDiceOverlay();
            diceAnimating = false;
            updateControls();
            return;
        }

        if (jailAttempt) {
            board.setDiceOverlay(gameManager.getLastDiceRoll1(), gameManager.getLastDiceRoll2(), false, true);
        } else {
            board.setDiceOverlay(dice, false, true);
        }
        board.revalidate();
        board.repaint();

        Timer resultTimer = new Timer(1400, e -> {
            ((Timer) e.getSource()).stop();
            board.hideDiceOverlay();
            diceAnimating = false;
            updateControls();
            if (jailAttempt && !gameManager.didLastJailEscapeSucceed()) {
                showJailFailurePanel(player);
            } else {
                showLandingPanel(player, dice, balanceBefore, recentActionLog);
            }
            completeTurnAfterLanding();
        });
        resultTimer.setRepeats(false);
        resultTimer.start();
    }

    private void completeTurnAfterLanding() {
        if (!gameManager.isGameRunning()) {
            board.setHighlightedSquare(-1);
            board.hideDiceOverlay();
            diceAnimating = false;
            diceLabel.setText("Ζάρι: –");
            updateControls();
            showFinalStandingsPanel("Η παρτίδα ολοκληρώθηκε.");
            return;
        }

        gameManager.endTurn();
        board.setHighlightedSquare(-1);
        board.hideDiceOverlay();
        diceLabel.setText("Ζάρι: –");
        refreshUI();

        Player active = gameManager.getCurrentPlayer();
        if (active != null && gameManager.isGameRunning()) {
            String jailNote = active.isInJail() ? " Είναι στη Φυλακή και χρειάζεται διπλά για να βγει." : ".";
            showToast("Νέος γύρος", "Σειρά έχει ο " + active.getId() + jailNote);
        }
    }

    private void showLandingPanel(Player player, int dice, double balanceBefore, String recentActionLog) {
        Square square = gameManager.getLastLandedSquare();
        if (square == null) {
            return;
        }
        String title = "Έφερες " + dice + " — " + square.getName();
        String body;

        if ("RANDOM SIDE QUEST".equals(square.getName())) {
            title = "Τυχαία Δοκιμασία";
            body = formatLogExcerpt(recentActionLog, 5);
            if (body.isEmpty()) {
                body = "Η τυχαία δοκιμασία ολοκληρώθηκε.";
            }
        } else if (gameManager.wasLastJailTransferTriggered()) {
            title = "BUSTED! — Φυλακή";
            body = "BUSTED!\n\nΠας στη Φυλακή και θα χρειαστεί να φέρεις διπλά για να βγεις.";
        } else if (square.getIndex() == 8 || square.getName().equals("ΦΥΛΑΚΗ")) {
            body = "Την γλίτωσες, ήρθες μόνο για επίσκεψη στη Φυλακή.";
        } else if (square instanceof PropertySquare) {
            PropertySquare property = (PropertySquare) square;
            if (property.getOwner() == null) {
                if (property.canBeBoughtBy(player)) {
                    showPropertyPurchasePanel(player, property, title);
                    return;
                }
                body = "Η ιδιοκτησία δεν μπορεί να αγοραστεί.\n\nΤιμή τετραγώνου: "
                        + formatMoney(property.getCost()) + "\n\nΥπόλοιπο παίκτη: "
                        + formatMoney(player.getBalance());
            } else if (property.getOwner() == player) {
                body = "Αυτή η ιδιοκτησία σου ανήκει ήδη. Καλώς ήρθες σπίτι!";
            } else {
                body = "Ενοίκιο προς " + property.getOwner().getId() + ": "
                        + formatMoney(property.getRent()) + "\n\nΝέο υπόλοιπο: "
                        + formatMoney(player.getBalance());
            }
        } else if (square instanceof TaxSquare) {
            double paid = Math.max(0, balanceBefore - player.getBalance());
            body = "Φόρος / πρόστιμο: " + formatMoney(paid)
                    + "\n\nΝέο υπόλοιπο: " + formatMoney(player.getBalance());
        } else {
            double change = player.getBalance() - balanceBefore;
            if (change > 0) {
                body = "Κέρδισες: " + formatMoney(change)
                        + "\n\nΝέο υπόλοιπο: " + formatMoney(player.getBalance());
            } else if (change < 0) {
                body = "Πλήρωσες: " + formatMoney(-change)
                        + "\n\nΝέο υπόλοιπο: " + formatMoney(player.getBalance());
            } else {
                body = "Η ενέργεια του τετραγώνου ολοκληρώθηκε."
                        + "\n\nΥπόλοιπο παίκτη: " + formatMoney(player.getBalance());
            }
        }

        JButton continueButton = createButton("Συνέχεια", PRIMARY, Color.WHITE);
        showActionDialog(title, body, new JButton[]{continueButton}, true);
    }

    private String formatLogExcerpt(String logText, int maxLines) {
        if (logText == null || logText.isBlank()) {
            return "";
        }

        List<String> lines = new ArrayList<>();
        for (String line : logText.split("\\R")) {
            String cleaned = line.trim();
            if (!cleaned.isEmpty()) {
                lines.add(cleaned);
            }
        }
        if (lines.isEmpty()) {
            return "";
        }

        int startIndex = Math.max(0, lines.size() - maxLines);
        return String.join("\n", lines.subList(startIndex, lines.size()));
    }

    private void showJailFailurePanel(Player player) {
        JButton continueButton = createButton("Συνέχεια", PRIMARY, Color.WHITE);
        showActionDialog(
                "Φυλακή",
                "Δεν έφερες διπλά.\n\nΟ " + player.getId() + " παραμένει στη Φυλακή και θα προσπαθήσει ξανά στον επόμενο γύρο.",
                new JButton[]{continueButton},
                true
        );
    }

    private void showPropertyPurchasePanel(Player player, PropertySquare property, String title) {
        String body = "Η ιδιοκτησία είναι διαθέσιμη!"
                + "\n\nΤιμή τετραγώνου: " + formatMoney(property.getCost())
                + "\nΕνοίκιο: " + formatMoney(property.getRent())
                + "\n\nΥπόλοιπο παίκτη: " + formatMoney(player.getBalance());

        JButton rejectButton = createButton("Απόρριψη", new Color(238, 242, 244), TEXT);
        JButton buyButton = createButton("Αγορά", PRIMARY, Color.WHITE);
        JDialog dialog = createActionDialog(title, body, new JButton[]{rejectButton, buyButton});

        rejectButton.addActionListener(e -> {
            gameManager.addLog(player.getId() + " απέρριψε την αγορά της ιδιοκτησίας " + property.getName() + ".");
            dialog.dispose();
            refreshUI();
        });
        buyButton.addActionListener(e -> {
            gameManager.buyCurrentProperty();
            dialog.dispose();
            refreshUI();
        });
        dialog.setVisible(true);
    }

    private void showTerminatePanel() {
        JButton cancelButton = createButton("Συνέχεια παιχνιδιού", new Color(238, 242, 244), TEXT);
        JButton confirmButton = createButton("Τερματισμός", ACCENT, Color.WHITE);
        JDialog dialog = createActionDialog(
                "Τερματισμός παρτίδας",
                "Θέλετε σίγουρα να τερματίσετε την τρέχουσα παρτίδα;",
                new JButton[]{cancelButton, confirmButton}
        );
        cancelButton.addActionListener(e -> dialog.dispose());
        confirmButton.addActionListener(e -> {
            gameManager.terminateGameByUser();
            dialog.dispose();
            board.setHighlightedSquare(-1);
            board.hideDiceOverlay();
            diceAnimating = false;
            diceLabel.setText("Ζάρι: –");
            updateControls();
            showFinalStandingsPanel("Η παρτίδα τερματίστηκε από τον χρήστη.");
        });
        dialog.setVisible(true);
    }

    private void showFinalStandingsPanel(String reason) {
        dismissActiveToast();
        List<StandingEntry> standings = buildStandings();
        podiumPanel.setStandings(standings);

        if (standings.isEmpty()) {
            resultsTitleLabel.setText("Τελική κατάταξη");
            resultsSubtitleLabel.setText("<html><div style='text-align:center; color: " + rgbCss(MUTED)
                    + ";'>Δεν υπάρχουν διαθέσιμα αποτελέσματα.</div></html>");
        } else {
            StandingEntry winner = standings.get(0);
            resultsTitleLabel.setText("Τελική κατάταξη");
            resultsSubtitleLabel.setText("<html><div style='text-align:center; color: " + rgbCss(MUTED)
                    + ";'>"
                    + html(reason)
                    + "<br>Προσωρινός νικητής: "
                    + html(winner.playerName)
                    + " με "
                    + html(formatMoney(winner.balance))
                    + "."
                    + "</div></html>");
        }

        board.setHighlightedSquare(-1);
        board.hideDiceOverlay();
        diceAnimating = false;
        updateControls();
        screenLayout.show(screens, "results");
        podiumPanel.repaint();
    }

    private List<StandingEntry> buildStandings() {
        List<StandingEntry> standings = new ArrayList<>();
        for (Player player : gameManager.getPlayersByBalanceDescending()) {
            int playerNumber = extractPlayerNumber(player.getId());
            Color playerColor = Board.getPlayerColorForNumber(playerNumber <= 0 ? 1 : playerNumber);
            standings.add(new StandingEntry(player.getId(), player.getBalance(), playerColor));
        }
        return standings;
    }

    private int extractPlayerNumber(String playerId) {
        if (playerId == null) {
            return 0;
        }
        String digits = playerId.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private void showActionDialog(String title, String body, JButton[] buttons, boolean closeOnButton) {
        JDialog dialog = createActionDialog(title, body, buttons);
        if (closeOnButton) {
            for (JButton button : buttons) {
                button.addActionListener(e -> dialog.dispose());
            }
        }
        dialog.setVisible(true);
    }

    private JDialog createActionDialog(String title, String body, JButton[] buttons) {
        final JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        RoundedPanel card = new RoundedPanel(30, new Color(244, 246, 247));
        card.setBorder(new EmptyBorder(28, 34, 26, 34));
        card.setLayout(new BorderLayout(0, 18));

        JLabel titleLabel = new JLabel("<html><div style='text-align:center'>" + html(title) + "</div></html>", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 21));
        titleLabel.setForeground(TEXT);
        card.add(titleLabel, BorderLayout.NORTH);

        RoundedPanel messageCard = new RoundedPanel(18, new Color(232, 236, 238));
        messageCard.setLayout(new BorderLayout());
        messageCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JTextArea message = new JTextArea(body);
        message.setEditable(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setWrapStyleWord(true);
        message.setLineWrap(true);
        message.setFont(new Font("Arial", Font.PLAIN, 15));
        message.setForeground(MUTED);
        message.setRows(Math.max(2, body.split("\\n").length));
        message.setBorder(null);
        messageCard.add(message, BorderLayout.CENTER);
        card.add(messageCard, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new GridLayout(1, buttons.length, 10, 0));
        buttonRow.setOpaque(false);
        for (JButton button : buttons) {
            buttonRow.add(button);
        }
        card.add(buttonRow, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        int bodyLines = body.split("\\n", -1).length;
        dialog.setSize(540, bodyLines >= 5 ? 355 : (bodyLines >= 3 ? 315 : 265));
        try {
            dialog.setShape(new RoundRectangle2D.Double(0, 0, dialog.getWidth(), dialog.getHeight(), 30, 30));
        } catch (UnsupportedOperationException ignored) {
            // Η διαφάνεια του panel διατηρεί τις στρογγυλεμένες γωνίες όπου δεν υποστηρίζεται shape.
        }
        dialog.setLocationRelativeTo(this);
        return dialog;
    }

    private void showToast(String title, String message) {
        if (activeToast != null && activeToast.isDisplayable()) {
            activeToast.dispose();
        }

        final JDialog toast = new JDialog(this, false);
        activeToast = toast;
        toast.setUndecorated(true);
        toast.setAlwaysOnTop(true);
        toast.setBackground(new Color(0, 0, 0, 0));

        RoundedPanel panel = new RoundedPanel(22, new Color(37, 61, 70));
        panel.setLayout(new BorderLayout(0, 0));

        JPanel content = new JPanel(new BorderLayout(12, 4));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(14, 18, 11, 18));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(Color.WHITE);
        JTextArea messageLabel = new JTextArea(message);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        messageLabel.setForeground(new Color(220, 232, 235));
        messageLabel.setBackground(new Color(0, 0, 0, 0));
        messageLabel.setOpaque(false);
        messageLabel.setEditable(false);
        messageLabel.setFocusable(false);
        messageLabel.setLineWrap(true);
        messageLabel.setWrapStyleWord(true);
        messageLabel.setBorder(null);
        messageLabel.setColumns(30);
        messageLabel.setRows(Math.max(1, message.split("\\R", -1).length));
        content.add(titleLabel, BorderLayout.NORTH);
        content.add(messageLabel, BorderLayout.CENTER);
        panel.add(content, BorderLayout.CENTER);

        ToastProgressBar progressBar = new ToastProgressBar();
        progressBar.setPreferredSize(new Dimension(360, 5));
        panel.add(progressBar, BorderLayout.SOUTH);
        toast.setContentPane(panel);
        toast.setMinimumSize(new Dimension(360, 0));
        toast.pack();

        try {
            toast.setShape(new RoundRectangle2D.Double(0, 0, toast.getWidth(), toast.getHeight(), 22, 22));
        } catch (UnsupportedOperationException ignored) {
            // Χρησιμοποιείται η διαφάνεια του panel ως εναλλακτική.
        }

        Point frame = getLocationOnScreen();
        int targetX = frame.x + getWidth() - toast.getWidth() - 28;
        int startX = frame.x + getWidth() + 12;
        int y = frame.y + 78;
        toast.setLocation(startX, y);
        toast.setVisible(true);

        final long slideStartedAt = System.nanoTime();
        final int slideDurationMs = 320;
        Timer slideTimer = new Timer(15, null);
        slideTimer.addActionListener(e -> {
            if (!toast.isDisplayable()) {
                slideTimer.stop();
                return;
            }
            double elapsedMs = (System.nanoTime() - slideStartedAt) / 1_000_000.0;
            double progress = Math.min(1.0, elapsedMs / slideDurationMs);
            double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
            int currentX = startX + (int) Math.round((targetX - startX) * eased);
            toast.setLocation(currentX, y);
            if (progress >= 1.0) {
                slideTimer.stop();
                startToastProgress(toast, progressBar);
            }
        });
        slideTimer.start();
    }

    private void startToastProgress(JDialog toast, ToastProgressBar progressBar) {
        final long startedAt = System.nanoTime();
        final int durationMs = 2800;
        Timer progressTimer = new Timer(25, null);
        progressTimer.addActionListener(e -> {
            if (!toast.isDisplayable()) {
                progressTimer.stop();
                return;
            }
            double elapsedMs = (System.nanoTime() - startedAt) / 1_000_000.0;
            double progress = Math.min(1.0, elapsedMs / durationMs);
            progressBar.setProgress(progress);
            if (progress >= 1.0) {
                progressTimer.stop();
                toast.dispose();
                if (activeToast == toast) {
                    activeToast = null;
                }
            }
        });
        progressTimer.start();
    }

    private void refreshUI() {
        Player active = gameManager.getCurrentPlayer();
        if (active == null || !gameManager.isGameRunning()) {
            activePlayerLabel.setText("Δεν υπάρχει ενεργό παιχνίδι");
        } else {
            String jailSuffix = active.isInJail() ? "  •  Φυλακή" : "";
            activePlayerLabel.setText("Σειρά: " + active.getId() + jailSuffix + "  •  " + formatMoney(active.getBalance()));
        }
        refreshPlayersPanel();
        logArea.setText(gameManager.getGameLogText());
        logArea.setCaretPosition(logArea.getDocument().getLength());
        setParagraphSpacing(logArea);
        updateControls();
        board.repaint();
    }

    private void refreshPlayersPanel() {
        playersPanel.removeAll();
        Player current = gameManager.getCurrentPlayer();
        for (int i = 0; i < gameManager.getPlayers().size(); i++) {
            Player player = gameManager.getPlayers().get(i);
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBorder(new EmptyBorder(7, 9, 7, 9));
            row.setBackground(player == current && gameManager.isGameRunning()
                    ? new Color(223, 242, 234) : new Color(240, 245, 247));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            JLabel name = new JLabel("●  " + player.getId());
            name.setFont(new Font("Arial", Font.BOLD, 13));
            name.setForeground(Board.getPlayerColorForNumber(i + 1));
            JLabel balance = new JLabel(formatMoney(player.getBalance()));
            balance.setFont(new Font("Arial", Font.BOLD, 13));
            balance.setForeground(player.isActive() ? TEXT : MUTED);
            row.add(name, BorderLayout.WEST);
            row.add(balance, BorderLayout.EAST);
            playersPanel.add(row);
            if (i < gameManager.getPlayers().size() - 1) {
                playersPanel.add(Box.createVerticalStrut(4));
            }
        }
        playersPanel.revalidate();
        playersPanel.repaint();
    }

    private void updateControls() {
        boolean running = gameManager.isGameRunning();
        rollButton.setEnabled(running && !gameManager.hasRolledThisTurn() && !diceAnimating);
        terminateButton.setEnabled(running);
        board.setCenterOverlayVisible(running);
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text.toUpperCase());
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(MUTED);
        return label;
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new StyledButton(text, background, foreground);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(new EmptyBorder(11, 20, 11, 20));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleComboBox(JComboBox<Integer> comboBox) {
        comboBox.setFont(new Font("Arial", Font.BOLD, 16));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT);
        comboBox.setPreferredSize(new Dimension(90, 40));
        comboBox.setFocusable(false);
    }

    private void setParagraphSpacing(JTextPane pane) {
        StyledDocument document = pane.getStyledDocument();
        SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setLineSpacing(attributes, 0.22f);
        StyleConstants.setSpaceBelow(attributes, 5f);
        document.setParagraphAttributes(0, document.getLength(), attributes, false);
    }

    private ImageIcon createScaledIcon(String fileName, int maxWidth, int maxHeight) {
        Image image = loadImage(fileName);
        if (image == null) {
            return new ImageIcon();
        }
        int sourceW = image.getWidth(null);
        int sourceH = image.getHeight(null);
        double scale = Math.min((double) maxWidth / sourceW, (double) maxHeight / sourceH);
        int width = Math.max(1, (int) (sourceW * scale));
        int height = Math.max(1, (int) (sourceH * scale));
        return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    private Image loadImage(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            file = new File("../" + fileName);
        }
        if (file.exists()) {
            return new ImageIcon(file.getPath()).getImage();
        }
        URL resource = getClass().getResource("/" + fileName);
        return resource == null ? null : new ImageIcon(resource).getImage();
    }

    private String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String rgbCss(Color color) {
        return "rgb(" + color.getRed() + "," + color.getGreen() + "," + color.getBlue() + ")";
    }

    private static String formatMoney(double amount) {
        return String.format("€%.0f", amount);
    }

    private void dismissActiveToast() {
        if (activeToast != null && activeToast.isDisplayable()) {
            activeToast.dispose();
        }
        activeToast = null;
    }

    private void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Χρησιμοποιείται το προεπιλεγμένο θέμα της Java.
        }
        UIManager.put("Button.disabledText", new Color(145, 158, 164));
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;

        RoundedPanel(int radius, Color fill) {
            this.radius = radius;
            this.fill = fill;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class StyledButton extends JButton {
        private final Color baseColor;

        StyledButton(String text, Color baseColor, Color foreground) {
            super(text);
            this.baseColor = baseColor;
            setForeground(foreground);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = baseColor;
            if (!isEnabled()) {
                fill = blend(baseColor, Color.WHITE, 0.68f);
            } else if (getModel().isPressed()) {
                fill = baseColor.darker();
            } else if (getModel().isRollover()) {
                fill = baseColor.equals(PRIMARY) ? PRIMARY_HOVER : baseColor.darker();
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color blend(Color first, Color second, float secondWeight) {
            float firstWeight = 1f - secondWeight;
            return new Color(
                    Math.round(first.getRed() * firstWeight + second.getRed() * secondWeight),
                    Math.round(first.getGreen() * firstWeight + second.getGreen() * secondWeight),
                    Math.round(first.getBlue() * firstWeight + second.getBlue() * secondWeight)
            );
        }
    }

    private static class ToastProgressBar extends JComponent {
        private double progress;

        void setProgress(double progress) {
            this.progress = Math.max(0.0, Math.min(1.0, progress));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 45));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());

            int filledWidth = (int) Math.round(getWidth() * progress);
            if (filledWidth > 0) {
                g2.setColor(new Color(105, 211, 166));
                g2.fillRoundRect(0, 0, filledWidth, getHeight(), getHeight(), getHeight());
            }
            g2.dispose();
        }
    }

    private static class StandingEntry {
        private final String playerName;
        private final double balance;
        private final Color playerColor;

        StandingEntry(String playerName, double balance, Color playerColor) {
            this.playerName = playerName;
            this.balance = balance;
            this.playerColor = playerColor;
        }
    }

    private static class PodiumPanel extends JPanel {
        private List<StandingEntry> standings = Collections.emptyList();

        PodiumPanel() {
            setOpaque(false);
        }

        void setStandings(List<StandingEntry> standings) {
            this.standings = new ArrayList<>(standings);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            GradientPaint paint = new GradientPaint(
                    0, 0, new Color(240, 246, 250),
                    0, getHeight(), new Color(226, 237, 228)
            );
            g2.setPaint(paint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int podiumBaseY = (int) (height * 0.77);

            drawStageGlow(g2, centerX, podiumBaseY);
            drawPodiumBase(g2, centerX, podiumBaseY, width);

            if (standings.isEmpty()) {
                drawCenteredText(g2, "Δεν υπάρχουν παίκτες για κατάταξη.");
                g2.dispose();
                return;
            }

            int firstBlockWidth = Math.min(240, Math.max(170, width / 4));
            int secondBlockWidth = Math.min(190, Math.max(150, width / 5));
            int thirdBlockWidth = secondBlockWidth;
            int fourthBlockWidth = Math.min(260, Math.max(180, width / 3));

            int firstBlockHeight = Math.min(240, Math.max(170, (int) (height * 0.34)));
            int secondBlockHeight = Math.min(180, Math.max(130, (int) (height * 0.24)));
            int thirdBlockHeight = Math.min(160, Math.max(120, (int) (height * 0.21)));
            int fourthBlockHeight = Math.min(92, Math.max(74, (int) (height * 0.14)));

            int firstX = centerX - firstBlockWidth / 2;
            int secondX = centerX - firstBlockWidth / 2 - secondBlockWidth - 34;
            int thirdX = centerX + firstBlockWidth / 2 + 34;
            int fourthX = centerX - fourthBlockWidth / 2;

            if (standings.size() >= 2) {
                drawStanding(g2, standings.get(1), 2, secondX, podiumBaseY - secondBlockHeight, secondBlockWidth, secondBlockHeight, new Color(176, 184, 190));
            }

            if (standings.size() >= 3) {
                drawStanding(g2, standings.get(2), 3, thirdX, podiumBaseY - thirdBlockHeight, thirdBlockWidth, thirdBlockHeight, new Color(192, 126, 67));
            }

            drawStanding(g2, standings.get(0), 1, firstX, podiumBaseY - firstBlockHeight, firstBlockWidth, firstBlockHeight, new Color(234, 198, 62));

            if (standings.size() >= 4) {
                drawStanding(g2, standings.get(3), 4, fourthX, podiumBaseY + 26, fourthBlockWidth, fourthBlockHeight, new Color(89, 125, 156));
            }

            g2.dispose();
        }

        private void drawStageGlow(Graphics2D g2, int centerX, int podiumBaseY) {
            g2.setColor(new Color(255, 255, 255, 140));
            g2.fillOval(centerX - 240, podiumBaseY - 285, 220, 220);
            g2.fillOval(centerX + 30, podiumBaseY - 265, 180, 180);
            g2.fillOval(centerX - 70, podiumBaseY - 320, 260, 260);
        }

        private void drawPodiumBase(Graphics2D g2, int centerX, int podiumBaseY, int width) {
            g2.setColor(new Color(216, 227, 219));
            g2.fillRoundRect(centerX - 340, podiumBaseY - 20, 680, 20, 20, 20);
            g2.setColor(new Color(191, 207, 196));
            g2.fillRoundRect(centerX - 260, podiumBaseY, 520, 22, 20, 20);
            g2.setColor(new Color(160, 176, 169));
            g2.drawRoundRect(centerX - 340, podiumBaseY - 20, 680, 42, 20, 20);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(255, 255, 255, 70));
            g2.drawLine(40, podiumBaseY + 56, width - 40, podiumBaseY + 56);
        }

        private void drawStanding(Graphics2D g2, StandingEntry entry, int rank, int x, int y, int blockWidth, int blockHeight, Color blockColor) {
            int labelTop = Math.max(18, y - 64);
            int centerX = x + blockWidth / 2;

            g2.setFont(new Font("Arial", Font.BOLD, Math.max(18, blockWidth / 11)));
            g2.setColor(new Color(34, 51, 59));
            drawCenteredString(g2, entry.playerName, centerX, labelTop + 18);

            g2.setFont(new Font("Arial", Font.BOLD, Math.max(15, blockWidth / 13)));
            g2.setColor(new Color(101, 119, 126));
            drawCenteredString(g2, formatMoney(entry.balance), centerX, labelTop + 40);

            g2.setColor(new Color(entry.playerColor.getRed(), entry.playerColor.getGreen(), entry.playerColor.getBlue(), 210));
            g2.fillOval(centerX - 12, labelTop + 48, 24, 24);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(centerX - 12, labelTop + 48, 24, 24);

            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillRoundRect(x + 8, y + 10, blockWidth, blockHeight, 30, 30);

            g2.setColor(blockColor);
            g2.fillRoundRect(x, y, blockWidth, blockHeight, 30, 30);

            g2.setColor(blockColor.darker());
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(x, y, blockWidth, blockHeight, 30, 30);

            g2.setFont(new Font("Arial", Font.BOLD, Math.max(28, blockWidth / 5)));
            g2.setColor(new Color(255, 255, 255, 235));
            FontMetrics fm = g2.getFontMetrics();
            String rankText = String.valueOf(rank);
            int textX = x + (blockWidth - fm.stringWidth(rankText)) / 2;
            int textY = y + blockHeight / 2 + fm.getAscent() / 2 - 6;
            g2.drawString(rankText, textX, textY);

            g2.setFont(new Font("Arial", Font.BOLD, Math.max(13, blockWidth / 16)));
            g2.setColor(new Color(255, 255, 255, 220));
            String badgeText = rank == 1 ? "Προσωρινός νικητής" : "Θέση " + rank;
            drawCenteredString(g2, badgeText, centerX, y + blockHeight - 18);
        }

        private void drawCenteredText(Graphics2D g2, String text) {
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.setColor(new Color(34, 51, 59));
            drawCenteredString(g2, text, getWidth() / 2, getHeight() / 2);
        }

        private void drawCenteredString(Graphics2D g2, String text, int centerX, int baselineY) {
            FontMetrics fm = g2.getFontMetrics();
            int textX = centerX - fm.stringWidth(text) / 2;
            g2.drawString(text, textX, baselineY);
        }
    }

    private static class SoftBackgroundPanel extends JPanel {
        SoftBackgroundPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(223, 241, 246), getWidth(), getHeight(), new Color(239, 246, 235)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Game().setVisible(true));
    }
}
