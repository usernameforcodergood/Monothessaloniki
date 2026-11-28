import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.List;

public class Board extends JPanel {
    private static final Color BOARD_GREEN = new Color(218, 235, 225);
    private static final Color TILE_GREEN = new Color(244, 249, 241);
    private static final Color BOARD_LINE = new Color(38, 57, 54);
    static final int WIDTH = 1440;
    static final int HEIGHT = 1000;

    static final int HEADER_H = 22;
    static final int HEADER_V = 35;

    static final int TOP_SIDE = 0;
    static final int BOTTOM_SIDE = 1;
    static final int LEFT_SIDE = 2;
    static final int RIGHT_SIDE = 3;

    static final int TILE = 150;
    static final int CORNER = 170;
    static final int MARGIN = 20;

    private final List<Square> squares;
    private final Map<Integer, Rectangle> squareBounds;
    private GameManager gameManager;
    private int highlightedSquare = -1;
    private final JPanel centerOverlayPanel;
    private final DiceOverlayPanel diceOverlayPanel;

    private Image centerImage;
    private Image bottomRightImage;
    private Image bottomLeftImage;
    private Image upRightImage;
    private Image upLeftImage;

    public Board() {
        squares = new ArrayList<>();
        squareBounds = new HashMap<>();
        Dimension fixedBoardSize = new Dimension(WIDTH, HEIGHT);
        setPreferredSize(fixedBoardSize);
        setMinimumSize(new Dimension(650, 450));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        setBackground(BOARD_GREEN);

        centerImage = loadImage("center.png");
        bottomRightImage = loadImage("bottom_right.png");
        bottomLeftImage = loadImage("bottom_left.png");
        upRightImage = loadImage("up_right.png");
        upLeftImage = loadImage("up_left.png");

        setLayout(null);
        centerOverlayPanel = new JPanel(new GridBagLayout());
        centerOverlayPanel.setOpaque(false);
        centerOverlayPanel.setVisible(false);
        add(centerOverlayPanel);

        diceOverlayPanel = new DiceOverlayPanel();
        diceOverlayPanel.setVisible(false);
        add(diceOverlayPanel);

        createSquares();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        Rectangle center = getCenterScreenBounds();
        centerOverlayPanel.setBounds(center);
        diceOverlayPanel.setBounds(center);
        setComponentZOrder(centerOverlayPanel, 1);
        setComponentZOrder(diceOverlayPanel, 0);
    }

    private Rectangle getCenterScreenBounds() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return new Rectangle(0, 0, 0, 0);
        }
        double scale = Math.min((double) getWidth() / WIDTH, (double) getHeight() / HEIGHT);
        int renderedWidth = (int) Math.round(WIDTH * scale);
        int renderedHeight = (int) Math.round(HEIGHT * scale);
        int offsetX = (getWidth() - renderedWidth) / 2;
        int offsetY = (getHeight() - renderedHeight) / 2;
        int centerX = offsetX + (int) Math.round((MARGIN + CORNER) * scale);
        int centerY = offsetY + (int) Math.round((MARGIN + TILE) * scale);
        int centerW = (int) Math.round((WIDTH - 2 * MARGIN - 2 * CORNER) * scale);
        int centerH = (int) Math.round((HEIGHT - 2 * MARGIN - 2 * TILE) * scale);
        return new Rectangle(centerX, centerY, centerW, centerH);
    }

    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void setCenterOverlayContent(JComponent content) {
        centerOverlayPanel.removeAll();
        if (content != null) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.anchor = GridBagConstraints.NORTHWEST;
            constraints.insets = new Insets(22, 28, 0, 0);
            constraints.weightx = 1.0;
            constraints.weighty = 1.0;
            centerOverlayPanel.add(content, constraints);
        }
        centerOverlayPanel.revalidate();
        centerOverlayPanel.repaint();
    }

    public void setCenterOverlayVisible(boolean visible) {
        centerOverlayPanel.setVisible(visible);
    }

    public void resetSquares() {
        createSquares();
    }

    private void createSquares() {
        squares.clear();
        addSpecialSquare("ΑΦΕΤΗΡΙΑ", (p, gm) -> gm.addLog("Ο " + p.getId() + " βρίσκεται στην Αφετηρία."));
        addProperty("ΚΑΜΑΡΑ", 60, 20);
        addTax("ΠΡΟΣΤΙΜΟ ΟΑΣΘ", 150);
        addProperty("ΡΟΤΟΝΤΑ", 70, 20);
        addProperty("ΜΕΤΡΟ ΔΗΜΟΚΡΑΤΙΑΣ", 200, 35);
        addRandomQuest();
        addProperty("ΠΑΝΕΠΙΣΤΗΜΙΟ ΜΑΚΕΔΟΝΙΑΣ", 100, 45);
        addProperty("ΑΡΙΣΤΟΤΕΛΕΙΟ ΠΑΝΕΠΙΣΤΗΜΙΟ ΘΕΣΣΑΛΟΝΙΚΗΣ", 120, 50);
        addSpecialSquare("ΦΥΛΑΚΗ", (p, gm) -> gm.addLog("Ο " + p.getId() + " τη γλίτωσε — ήρθε μόνο για επίσκεψη στη Φυλακή."));
        addRandomQuest();
        addProperty("ΠΛΑΤΕΙΑ ΑΡΙΣΤΟΤΕΛΟΥΣ", 140, 55);
        addProperty("ΠΛΑΤΕΙΑ ΝΑΥΑΡΙΝΟΥ", 160, 55);
        addProperty("ΜΕΤΡΟ ΒΕΝΙΖΕΛΟΥ", 200, 35);
        addRandomQuest();
        addProperty("ΝΕΑ ΠΑΡΑΛΙΑ", 180, 65);
        addProperty("ΑΝΩ-ΠΟΛΗ", 200, 70);
        addSpecialSquare("ΧΑΡΤΖΙΛΙΚΙ", (p, gm) -> {
            p.receive(200);
            gm.addLog("Χαρτζιλίκι: ο " + p.getId() + " κέρδισε " + gm.formatMoney(200) + ".");
        });
        addProperty("ΛΑΔΑΔΙΚΑ", 220, 75);
        addRandomQuest();
        addProperty("ΔΕΘ", 240, 80);
        addProperty("ΜΕΤΡΟ ΑΓΙΑΣ ΣΟΦΙΑΣ", 200, 35);
        addProperty("ΚΑΛΑΜΑΡΙΑ", 260, 85);
        addTax("ΠΡΟΣΤΙΜΟ ΟΑΣΘ", 150);
        addProperty("ΤΟΥΜΠΑ", 280, 90);
        addSpecialSquare("ΠΗΓΑΙΝΕ ΣΤΗ ΦΥΛΑΚΗ", (p, gm) -> gm.sendToJail(p));
        addProperty("ΛΕΥΚΟΣ ΠΥΡΓΟΣ", 300, 95);
        addRandomQuest();
        addProperty("ΠΕΖΟΔΡΟΜΟΣ ΑΓΙΑΣ ΣΟΦΙΑΣ", 320, 100);
        addProperty("ΜΕΤΡΟ ΣΥΝΤΡΙΒΑΝΙ", 200, 35);
        addProperty("ΛΕΩΦΟΡΟΣ ΝΙΚΗΣ", 350, 110);
        addTax("ΠΡΟΣΤΙΜΟ ΟΑΣΘ", 150);
        addProperty("ΟΔΟΣ ΤΣΙΜΙΣΚΗ", 400, 120);
    }

    private interface SpecialAction {
        void apply(Player player, GameManager gameManager);
    }

    private void addSpecialSquare(String name, SpecialAction action) {
        int index = squares.size();
        squares.add(new Square(name, index) {
            @Override
            public void executeAction(Player player, GameManager gameManager) {
                action.apply(player, gameManager);
            }
        });
    }

    private void addRandomQuest() {
        int index = squares.size();
        squares.add(new Square("RANDOM SIDE QUEST", index) {
            @Override
            public void executeAction(Player player, GameManager gameManager) {
                gameManager.drawRandomQuest(player);
            }
        });
    }

    private void addProperty(String name, double cost, double rent) {
        squares.add(new PropertySquare(name, squares.size(), cost, rent));
    }

    private void addTax(String name, double amount) {
        squares.add(new TaxSquare(name, squares.size(), amount));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        double scale = Math.min((double) getWidth() / WIDTH, (double) getHeight() / HEIGHT);
        int renderedWidth = (int) Math.round(WIDTH * scale);
        int renderedHeight = (int) Math.round(HEIGHT * scale);
        int offsetX = (getWidth() - renderedWidth) / 2;
        int offsetY = (getHeight() - renderedHeight) / 2;

        int w = WIDTH;
        int h = HEIGHT;
        squareBounds.clear();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setStroke(new BasicStroke(2));
        g2.setFont(new Font("Arial", Font.BOLD, 13));

        g2.setColor(BOARD_GREEN);
        g2.fillRect(0, 0, w, h);

        int topY = MARGIN;
        int bottomY = h - MARGIN - TILE;

        int leftX = MARGIN;
        int rightX = w - MARGIN - CORNER;

        int middleX = MARGIN + CORNER;
        int middleW = w - 2 * MARGIN - 2 * CORNER;

        int sideY = MARGIN + TILE;
        int sideH = h - 2 * MARGIN - 2 * TILE;

        int centerX = MARGIN + CORNER;
        int centerY = MARGIN + TILE;
        int centerW = w - 2 * MARGIN - 2 * CORNER;
        int centerH = h - 2 * MARGIN - 2 * TILE;

        drawCenterImage(g2, centerX, centerY, centerW, centerH);

        drawHorizontalTiles(g2, middleX, topY, middleW, TILE, TOP_SIDE, new String[]{
                "ΛΑΔΑΔΙΚΑ", "RANDOM\nSIDE\nQUEST", "ΔΕΘ",
                "ΜΕΤΡΟ\nΑΓΙΑΣ ΣΟΦΙΑΣ", "ΚΑΛΑΜΑΡΙΑ", "ΠΡΟΣΤΙΜΟ\nΟΑΣΘ", "ΤΟΥΜΠΑ"
        }, new int[]{17, 18, 19, 20, 21, 22, 23});

        drawHorizontalTiles(g2, middleX, bottomY, middleW, TILE, BOTTOM_SIDE, new String[]{
                "ΑΡΙΣΤΟΤΕΛΕΙΟ\nΠΑΝΕΠΙΣΤΗΜΙΟ\nΘΕΣΣΑΛΟΝΙΚΗΣ",
                "ΠΑΝΕΠΙΣΤΗΜΙΟ\nΜΑΚΕΔΟΝΙΑΣ",
                "RANDOM\nSIDE\nQUEST",
                "ΜΕΤΡΟ\nΔΗΜΟΚΡΑΤΙΑΣ",
                "ΡΟΤΟΝΤΑ",
                "ΠΡΟΣΤΙΜΟ\nΟΑΣΘ",
                "ΚΑΜΑΡΑ"
        }, new int[]{7, 6, 5, 4, 3, 2, 1});

        drawVerticalTiles(g2, leftX, sideY, CORNER, sideH, LEFT_SIDE, new String[]{
                "ΑΝΩ-ΠΟΛΗ", "ΝΕΑ\nΠΑΡΑΛΙΑ", "RANDOM\nSIDE\nQUEST",
                "ΜΕΤΡΟ\nΒΕΝΙΖΕΛΟΥ",
                "ΠΛΑΤΕΙΑ\nΝΑΥΑΡΙΝΟΥ", "ΠΛΑΤΕΙΑ\nΑΡΙΣΤΟΤΕΛΟΥΣ",
                "RANDOM\nSIDE\nQUEST"
        }, new int[]{15, 14, 13, 12, 11, 10, 9});

        drawVerticalTiles(g2, rightX, sideY, CORNER, sideH, RIGHT_SIDE, new String[]{
                "ΛΕΥΚΟΣ\nΠΥΡΓΟΣ", "RANDOM\nSIDE\nQUEST", "ΠΕΖΟΔΡΟΜΟΣ\nΑΓΙΑΣ ΣΟΦΙΑΣ",
                "ΜΕΤΡΟ\nΣΥΝΤΡΙΒΑΝΙ", "ΛΕΩΦΟΡΟΣ\nΝΙΚΗΣ", "ΠΡΟΣΤΙΜΟ\nΟΑΣΘ", "ΟΔΟΣ\nΤΣΙΜΙΣΚΗ"
        }, new int[]{25, 26, 27, 28, 29, 30, 31});

        drawCornerImage(g2, leftX, topY, CORNER, TILE, upLeftImage, "ΧΑΡΤΖΙΛΙΚΙ", 16);
        drawCornerImage(g2, rightX, topY, CORNER, TILE, upRightImage, "ΠΗΓΑΙΝΕ\nΣΤΗ\nΦΥΛΑΚΗ", 24);
        drawCornerImage(g2, leftX, bottomY, CORNER, TILE, bottomLeftImage, "ΦΥΛΑΚΗ", 8);
        drawCornerImage(g2, rightX, bottomY, CORNER, TILE, bottomRightImage, "ΑΦΕΤΗΡΙΑ", 0);

        drawHighlightedSquare(g2);
        drawOwnershipMarkers(g2);
        drawPlayerTokens(g2);
        g2.dispose();
    }

    public void setDiceOverlay(int value, boolean animating, boolean showResult) {
        diceOverlayPanel.update(Math.max(1, Math.min(6, value)), animating, showResult);
        revalidate();
        doLayout();
        diceOverlayPanel.setVisible(true);
        setComponentZOrder(diceOverlayPanel, 0);
        diceOverlayPanel.repaint();
    }

    public void setDiceOverlay(int leftValue, int rightValue, boolean animating, boolean showResult) {
        diceOverlayPanel.updatePair(
                Math.max(1, Math.min(6, leftValue)),
                Math.max(1, Math.min(6, rightValue)),
                animating,
                showResult
        );
        revalidate();
        doLayout();
        diceOverlayPanel.setVisible(true);
        setComponentZOrder(diceOverlayPanel, 0);
        diceOverlayPanel.repaint();
    }

    public void hideDiceOverlay() {
        diceOverlayPanel.setVisible(false);
        diceOverlayPanel.repaint();
    }

    private Image loadImage(String fileName) {
        ImageIcon icon = new ImageIcon(fileName);
        if (icon.getIconWidth() > 0) {
            return icon.getImage();
        }

        File parentFile = new File("../" + fileName);
        icon = new ImageIcon(parentFile.getPath());
        if (icon.getIconWidth() > 0) {
            return icon.getImage();
        }

        URL resource = getClass().getResource("/" + fileName);
        if (resource != null) {
            icon = new ImageIcon(resource);
            if (icon.getIconWidth() > 0) {
                return icon.getImage();
            }
        }
        return null;
    }

    private void drawCenterImage(Graphics2D g2, int x, int y, int width, int height) {
        g2.setColor(BOARD_GREEN);
        g2.fillRect(x, y, width, height);

        if (centerImage != null) {
            g2.drawImage(centerImage, x, y, width, height, this);
        }

        g2.setColor(BOARD_LINE);
        g2.drawRect(x, y, width, height);
    }

    private void drawCornerImage(Graphics2D g2, int x, int y, int width, int height, Image image, String fallbackText, int squareIndex) {
        squareBounds.put(squareIndex, new Rectangle(x, y, width, height));
        g2.setColor(TILE_GREEN);
        g2.fillRect(x, y, width, height);

        if (image != null) {
            g2.drawImage(image, x, y, width, height, this);
        } else {
            drawText(g2, fallbackText, x, y, width, height);
        }

        g2.setColor(BOARD_LINE);
        g2.drawRect(x, y, width, height);
    }

    private void drawHorizontalTiles(Graphics2D g2, int x, int y, int width, int height, int side, String[] names, int[] squareIndexes) {
        int tiles = names.length;
        int tileW = width / tiles;

        for (int i = 0; i < tiles; i++) {
            int tx = x + i * tileW;
            int currentTileW = i == tiles - 1 ? width - tileW * i : tileW;
            squareBounds.put(squareIndexes[i], new Rectangle(tx, y, currentTileW, height));

            g2.setColor(TILE_GREEN);
            g2.fillRect(tx, y, currentTileW, height);

            g2.setColor(BOARD_LINE);
            g2.drawRect(tx, y, currentTileW, height);

            if (isMetro(names[i])) {
                if (side == TOP_SIDE) {
                    drawText(g2, "ΜΕΤΡΟ", tx, y + height - HEADER_H, currentTileW, HEADER_H);
                    drawText(g2, getMetroStationName(names[i]), tx, y, currentTileW, height - HEADER_H);
                } else {
                    drawText(g2, "ΜΕΤΡΟ", tx, y, currentTileW, HEADER_H);
                    drawText(g2, getMetroStationName(names[i]), tx, y + HEADER_H, currentTileW, height - HEADER_H);
                }
            } else if (hasPropertyHeader(names[i])) {
                Color headerColor = getHeaderColor(names[i]);
                g2.setColor(headerColor);

                if (side == TOP_SIDE) {
                    g2.fillRect(tx, y + height - HEADER_H, currentTileW, HEADER_H);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(tx, y + height - HEADER_H, currentTileW, HEADER_H);
                    drawText(g2, names[i], tx, y, currentTileW, height - HEADER_H);
                } else {
                    g2.fillRect(tx, y, currentTileW, HEADER_H);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(tx, y, currentTileW, HEADER_H);
                    drawText(g2, names[i], tx, y + HEADER_H, currentTileW, height - HEADER_H);
                }
            } else {
                drawText(g2, names[i], tx, y, currentTileW, height);
            }

            drawPriceBadge(g2, squareIndexes[i], tx, y, currentTileW, height, TOP_SIDE);
        }
    }

    private void drawVerticalTiles(Graphics2D g2, int x, int y, int width, int height, int side, String[] names, int[] squareIndexes) {
        int tiles = names.length;
        int tileH = height / tiles;

        for (int i = 0; i < tiles; i++) {
            int ty = y + i * tileH;
            int currentTileH = i == tiles - 1 ? height - tileH * i : tileH;
            squareBounds.put(squareIndexes[i], new Rectangle(x, ty, width, currentTileH));

            g2.setColor(TILE_GREEN);
            g2.fillRect(x, ty, width, currentTileH);

            g2.setColor(BOARD_LINE);
            g2.drawRect(x, ty, width, currentTileH);

            if (isMetro(names[i])) {
                g2.setColor(Color.BLACK);

                if (side == LEFT_SIDE) {
                    drawRotatedText(g2, "ΜΕΤΡΟ", x + width - HEADER_V, ty, HEADER_V, currentTileH, false);
                    drawText(g2, getMetroStationName(names[i]), x, ty, width - HEADER_V, currentTileH);
                } else {
                    drawRotatedText(g2, "ΜΕΤΡΟ", x, ty, HEADER_V, currentTileH, true);
                    drawText(g2, getMetroStationName(names[i]), x + HEADER_V, ty, width - HEADER_V, currentTileH);
                }
            } else if (hasPropertyHeader(names[i])) {
                Color headerColor = getHeaderColor(names[i]);
                g2.setColor(headerColor);

                if (side == LEFT_SIDE) {
                    g2.fillRect(x + width - HEADER_V, ty, HEADER_V, currentTileH);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(x + width - HEADER_V, ty, HEADER_V, currentTileH);
                    drawText(g2, names[i], x, ty, width - HEADER_V, currentTileH);
                } else {
                    g2.fillRect(x, ty, HEADER_V, currentTileH);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(x, ty, HEADER_V, currentTileH);
                    drawText(g2, names[i], x + HEADER_V, ty, width - HEADER_V, currentTileH);
                }
            } else {
                drawText(g2, names[i], x, ty, width, currentTileH);
            }

            drawPriceBadge(g2, squareIndexes[i], x, ty, width, currentTileH, side);
        }
    }

    private void drawPriceBadge(Graphics2D g2, int squareIndex, int x, int y, int width, int height, int side) {
        if (squareIndex < 0 || squareIndex >= squares.size()) {
            return;
        }

        Square square = squares.get(squareIndex);
        if (!(square instanceof PropertySquare)) {
            return;
        }

        PropertySquare property = (PropertySquare) square;
        String priceText = String.format("€%.0f", property.getCost());

        Graphics2D copy = (Graphics2D) g2.create();
        copy.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm = copy.getFontMetrics();
        int padX = 7;
        int padY = 4;
        int badgeW = fm.stringWidth(priceText) + padX * 2;
        int badgeH = fm.getHeight() + padY;

        int badgeX;
        int badgeY;
        switch (side) {
            case TOP_SIDE:
                badgeX = x + width - badgeW - 7;
                badgeY = y + 7;
                break;
            case BOTTOM_SIDE:
                badgeX = x + width - badgeW - 7;
                badgeY = y + height - badgeH - 7;
                break;
            case LEFT_SIDE:
                badgeX = x + 7;
                badgeY = y + 7;
                break;
            case RIGHT_SIDE:
            default:
                badgeX = x + width - badgeW - 7;
                badgeY = y + 7;
                break;
        }

        copy.setColor(new Color(255, 255, 255, 225));
        copy.fillRoundRect(badgeX, badgeY, badgeW, badgeH, 12, 12);
        copy.setColor(new Color(34, 51, 59));
        copy.drawRoundRect(badgeX, badgeY, badgeW, badgeH, 12, 12);
        copy.drawString(priceText, badgeX + padX, badgeY + fm.getAscent());
        copy.dispose();
    }

    private void drawOwnershipMarkers(Graphics2D g2) {
        if (gameManager == null) {
            return;
        }
        for (Square square : squares) {
            if (!(square instanceof PropertySquare)) {
                continue;
            }
            PropertySquare property = (PropertySquare) square;
            Player owner = property.getOwner();
            if (owner == null) {
                continue;
            }
            Rectangle r = squareBounds.get(square.getIndex());
            if (r == null) {
                continue;
            }
            int playerNumber = getPlayerNumber(owner);
            g2.setColor(getPlayerColor(playerNumber));
            g2.fillOval(r.x + 8, r.y + 8, 18, 18);
            g2.setColor(Color.BLACK);
            g2.drawOval(r.x + 8, r.y + 8, 18, 18);
        }
    }

    private void drawHighlightedSquare(Graphics2D g2) {
        Rectangle r = squareBounds.get(highlightedSquare);
        if (r == null) {
            return;
        }
        Graphics2D copy = (Graphics2D) g2.create();
        copy.setColor(new Color(255, 183, 3, 65));
        copy.fillRect(r.x + 2, r.y + 2, r.width - 3, r.height - 3);
        copy.setColor(new Color(255, 149, 0));
        copy.setStroke(new BasicStroke(5));
        copy.drawRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6);
        copy.dispose();
    }

    private void drawPlayerTokens(Graphics2D g2) {
        if (gameManager == null) {
            return;
        }
        for (Player player : gameManager.getPlayers()) {
            if (!player.isActive()) {
                continue;
            }
            Rectangle r = squareBounds.get(player.getPosition());
            if (r == null) {
                continue;
            }
            int playerNumber = getPlayerNumber(player);
            int offsetX = ((playerNumber - 1) % 2) * 28 - 14;
            int offsetY = ((playerNumber - 1) / 2) * 28 - 14;
            int cx = r.x + r.width / 2 + offsetX;
            int cy = r.y + r.height / 2 + offsetY;

            g2.setColor(getPlayerColor(playerNumber));
            g2.fillOval(cx - 12, cy - 12, 24, 24);
            g2.setColor(Color.BLACK);
            g2.drawOval(cx - 12, cy - 12, 24, 24);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            String label = String.valueOf(playerNumber);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, cx - fm.stringWidth(label) / 2, cy + fm.getAscent() / 2 - 2);
        }
    }

    private int getPlayerNumber(Player player) {
        if (gameManager == null) {
            return 1;
        }
        List<Player> players = gameManager.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) == player) {
                return i + 1;
            }
        }
        return 1;
    }

    private Color getPlayerColor(int playerNumber) {
        return getPlayerColorForNumber(playerNumber);
    }

    public static Color getPlayerColorForNumber(int playerNumber) {
        switch (playerNumber) {
            case 1:
                return new Color(255, 80, 80);
            case 2:
                return new Color(80, 140, 255);
            case 3:
                return new Color(80, 200, 120);
            default:
                return new Color(255, 200, 70);
        }
    }

    private void drawText(Graphics2D g2, String text, int x, int y, int width, int height) {
        String[] lines = text.split("\\n");
        Font originalFont = g2.getFont();
        float fontSize = originalFont.getSize2D();
        Font fittedFont = originalFont;
        FontMetrics fm = g2.getFontMetrics(fittedFont);

        while (fontSize > 8f && !textFits(lines, fm, width - 8, height - 6)) {
            fontSize -= 1f;
            fittedFont = originalFont.deriveFont(fontSize);
            fm = g2.getFontMetrics(fittedFont);
        }
        g2.setFont(fittedFont);

        int lineHeight = fm.getHeight();
        int totalTextHeight = lines.length * lineHeight;
        int startY = y + (height - totalTextHeight) / 2 + fm.getAscent();

        g2.setColor(Color.BLACK);

        for (int i = 0; i < lines.length; i++) {
            int textWidth = fm.stringWidth(lines[i]);
            int textX = x + (width - textWidth) / 2;
            int textY = startY + i * lineHeight;
            g2.drawString(lines[i], textX, textY);
        }
        g2.setFont(originalFont);
    }

    private boolean textFits(String[] lines, FontMetrics metrics, int width, int height) {
        if (lines.length * metrics.getHeight() > height) {
            return false;
        }
        for (String line : lines) {
            if (metrics.stringWidth(line) > width) {
                return false;
            }
        }
        return true;
    }

    private void drawRotatedText(Graphics2D g2, String text, int x, int y, int width, int height, boolean clockwise) {
        Graphics2D copy = (Graphics2D) g2.create();
        FontMetrics fm = copy.getFontMetrics();
        int textWidth = fm.stringWidth(text);

        if (clockwise) {
            copy.rotate(Math.PI / 2);
            int textX = y + (height - textWidth) / 2;
            int textY = -x - (width - fm.getAscent()) / 2;
            copy.drawString(text, textX, textY);
        } else {
            copy.rotate(-Math.PI / 2);
            int textX = -y - (height + textWidth) / 2;
            int textY = x + (width + fm.getAscent()) / 2;
            copy.drawString(text, textX, textY);
        }
        copy.dispose();
    }

    private boolean hasPropertyHeader(String name) {
        String cleanName = cleanName(name);

        return !cleanName.equals("RANDOM SIDE QUEST")
                && !cleanName.equals("ΠΡΟΣΤΙΜΟ ΟΑΣΘ");
    }

    private Color getHeaderColor(String name) {
        String cleanName = cleanName(name);

        if (cleanName.equals("ΚΑΜΑΡΑ") || cleanName.equals("ΡΟΤΟΝΤΑ")) {
            return new Color(128, 0, 128);
        }

        if (cleanName.contains("ΑΡΙΣΤΟΤΕΛΕΙΟ") || cleanName.contains("ΠΑΝΕΠΙΣΤΗΜΙΟ ΜΑΚΕΔΟΝΙΑΣ")) {
            return new Color(135, 206, 250);
        }

        if (cleanName.contains("ΠΛΑΤΕΙΑ ΑΡΙΣΤΟΤΕΛΟΥΣ") || cleanName.contains("ΠΛΑΤΕΙΑ ΝΑΥΑΡΙΝΟΥ")) {
            return new Color(255, 105, 180);
        }

        if (cleanName.contains("ΝΕΑ ΠΑΡΑΛΙΑ") || cleanName.contains("ΑΝΩ-ΠΟΛΗ")) {
            return new Color(255, 180, 90);
        }

        if (cleanName.equals("ΛΑΔΑΔΙΚΑ") || cleanName.equals("ΔΕΘ")) {
            return Color.RED;
        }

        if (cleanName.equals("ΚΑΛΑΜΑΡΙΑ") || cleanName.equals("ΤΟΥΜΠΑ")) {
            return Color.YELLOW;
        }

        if (cleanName.contains("ΛΕΥΚΟΣ ΠΥΡΓΟΣ") || cleanName.contains("ΠΕΖΟΔΡΟΜΟΣ ΑΓΙΑΣ ΣΟΦΙΑΣ")) {
            return Color.GREEN;
        }

        if (cleanName.contains("ΛΕΩΦΟΡΟΣ ΝΙΚΗΣ") || cleanName.contains("ΟΔΟΣ ΤΣΙΜΙΣΚΗ")) {
            return Color.BLUE;
        }

        return Color.WHITE;
    }

    private boolean isMetro(String name) {
        return cleanName(name).startsWith("ΜΕΤΡΟ");
    }

    private String getMetroStationName(String name) {
        return cleanName(name).replace("ΜΕΤΡΟ", "").trim();
    }

    private String cleanName(String name) {
        return name.replace("\n", " ").trim();
    }

    public Square getSquare(int index) {
        if (index < 0 || index >= squares.size()) {
            throw new IndexOutOfBoundsException("Δεν υπάρχει τετράγωνο στη θέση " + index);
        }
        return squares.get(index);
    }

    public void setHighlightedSquare(int squareIndex) {
        highlightedSquare = squareIndex;
        repaint();
    }

    public static Color getBoardBackgroundColor() {
        return BOARD_GREEN;
    }

    public int getTotalSquares() {
        return squares.size();
    }

    public int findSquareIndexByName(String name) {
        for (Square square : squares) {
            if (square.getName().equals(name)) {
                return square.getIndex();
            }
        }
        return -1;
    }

    private static class DiceOverlayPanel extends JPanel {
        private int leftValue = 1;
        private int rightValue = 1;
        private boolean showPair;
        private boolean animating;
        private boolean showResult;

        DiceOverlayPanel() {
            setOpaque(false);
        }

        void update(int value, boolean animating, boolean showResult) {
            this.leftValue = value;
            this.rightValue = value;
            this.showPair = false;
            this.animating = animating;
            this.showResult = showResult;
        }

        void updatePair(int leftValue, int rightValue, boolean animating, boolean showResult) {
            this.leftValue = leftValue;
            this.rightValue = rightValue;
            this.showPair = true;
            this.animating = animating;
            this.showResult = showResult;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!isVisible() || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

            g2.setColor(new Color(0, 0, 0, animating ? 140 : 165));
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (showPair) {
                drawPair(g2);
            } else {
                drawSingle(g2, leftValue);
            }

            g2.dispose();
        }

        private void drawSingle(Graphics2D g2, int faceValue) {
            int diceSize = Math.min(200, Math.min(getWidth(), getHeight()) / 2);
            int diceX = (getWidth() - diceSize) / 2;
            int diceY = (getHeight() - diceSize) / 2 - (showResult ? 24 : 0);

            Graphics2D diceG2 = (Graphics2D) g2.create();
            diceG2.translate(diceX + diceSize / 2.0, diceY + diceSize / 2.0);
            applyMotion(diceG2, 0);
            diceG2.translate(-diceSize / 2.0, -diceSize / 2.0);
            drawDiceBody(diceG2, faceValue, 0, 0, diceSize);
            diceG2.dispose();

            drawCaption(g2, diceX, diceY, diceSize, diceSize, "Έφερες " + faceValue);
        }

        private void drawPair(Graphics2D g2) {
            int diceSize = Math.min(155, Math.min(getWidth(), getHeight()) / 4);
            int gap = Math.max(18, diceSize / 4);
            int totalWidth = diceSize * 2 + gap;
            int startX = (getWidth() - totalWidth) / 2;
            int diceY = (getHeight() - diceSize) / 2 - (showResult ? 20 : 0);

            drawDieAt(g2, leftValue, startX, diceY, diceSize, -1);
            drawDieAt(g2, rightValue, startX + diceSize + gap, diceY, diceSize, 1);

            String caption;
            if (showResult) {
                if (leftValue == rightValue) {
                    caption = "Διπλά! " + leftValue + " και " + rightValue;
                } else {
                    caption = "Έφερες " + leftValue + " + " + rightValue + " = " + (leftValue + rightValue);
                }
            } else {
                caption = "Ρίψη ζαριών...";
            }
            drawCaption(g2, startX, diceY, totalWidth, diceSize, caption);
        }

        private void drawDieAt(Graphics2D g2, int faceValue, int x, int y, int size, int tiltDirection) {
            Graphics2D diceG2 = (Graphics2D) g2.create();
            diceG2.translate(x + size / 2.0, y + size / 2.0);
            applyMotion(diceG2, tiltDirection);
            diceG2.translate(-size / 2.0, -size / 2.0);
            drawDiceBody(diceG2, faceValue, 0, 0, size);
            diceG2.dispose();
        }

        private void applyMotion(Graphics2D diceG2, int tiltDirection) {
            if (animating) {
                double time = System.nanoTime() / 1_000_000_000.0;
                double wobble = Math.sin(time * 10.0 + tiltDirection) * 0.22;
                double scale = 1.0 + Math.sin(time * 13.0 + tiltDirection) * 0.05;
                diceG2.rotate(wobble);
                diceG2.scale(scale, scale);
            } else if (showResult) {
                diceG2.rotate(Math.toRadians(tiltDirection < 0 ? -5 : 5));
                diceG2.scale(1.02, 1.02);
            }
        }

        private void drawCaption(Graphics2D g2, int diceX, int diceY, int width, int diceHeight, String caption) {
            if (showResult || animating) {
                g2.setFont(new Font("Arial", Font.BOLD, Math.max(18, getWidth() / 28)));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int textX = diceX + (width - fm.stringWidth(caption)) / 2;
                int textY = diceY + diceHeight + fm.getAscent() + 18;
                g2.drawString(caption, textX, textY);
            }
        }

        private void drawDiceBody(Graphics2D g2, int faceValue, int x, int y, int size) {
            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillRoundRect(x + 8, y + 10, size, size, 24, 24);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, size, size, 24, 24);
            g2.setColor(new Color(160, 170, 178));
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(x, y, size, size, 24, 24);

            drawDiceFace(g2, faceValue, x, y, size);
        }

        private void drawDiceFace(Graphics2D g2, int faceValue, int x, int y, int size) {
            int pad = size / 5;
            int dotR = Math.max(7, size / 10);
            int[][] positions = getDiceDotPositions(faceValue);
            g2.setColor(new Color(34, 51, 59));

            for (int[] pos : positions) {
                int cx = x + pad + pos[0] * (size - 2 * pad) / 4;
                int cy = y + pad + pos[1] * (size - 2 * pad) / 4;
                g2.fillOval(cx - dotR, cy - dotR, dotR * 2, dotR * 2);
            }
        }

        private int[][] getDiceDotPositions(int faceValue) {
            switch (faceValue) {
                case 1:
                    return new int[][]{{2, 2}};
                case 2:
                    return new int[][]{{0, 0}, {4, 4}};
                case 3:
                    return new int[][]{{0, 0}, {2, 2}, {4, 4}};
                case 4:
                    return new int[][]{{0, 0}, {4, 0}, {0, 4}, {4, 4}};
                case 5:
                    return new int[][]{{0, 0}, {4, 0}, {2, 2}, {0, 4}, {4, 4}};
                default:
                    return new int[][]{{0, 0}, {0, 2}, {0, 4}, {4, 0}, {4, 2}, {4, 4}};
            }
        }
    }
}
