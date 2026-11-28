import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class BoardScreenshotExporter {
    public static void main(String[] args) throws Exception {
        Board board = new Board();
        GameManager gm = new GameManager(board);
        board.setGameManager(gm);
        gm.startGame(2);
        board.setSize(Board.WIDTH, Board.HEIGHT);

        BufferedImage image = new BufferedImage(Board.WIDTH, Board.HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        board.paint(g2);
        g2.dispose();
        ImageIO.write(image, "png", new File("board_screenshot.png"));
        System.out.println("Δημιουργήθηκε το board_screenshot.png");
    }
}
