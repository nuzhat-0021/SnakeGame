package snakegame;

import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;
import javax.swing.*;

/** Snake: eat the apples, avoid the walls and your own tail. */
public class SnakeGame extends JPanel implements ActionListener {

    static final int CELL = 25;   // size of one square in pixels
    static final int CELLS = 20;  // the board is 20 x 20 squares

    // The snake is a list of squares. The first one is the head.
    private final LinkedList<Point> snake = new LinkedList<>();
    private final Random random = new Random();
    private final javax.swing.Timer timer = new javax.swing.Timer(130, this);

    private Point apple;
    private int dx, dy;           // current direction
    private boolean turned;       // allows only one turn per step
    private boolean gameOver;

    public SnakeGame() {
        setPreferredSize(new Dimension(CELL * CELLS, CELL * CELLS));
        setBackground(new Color(30, 40, 50));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
        });
        restart();
    }

    private void restart() {
        snake.clear();
        snake.add(new Point(5, 10));
        snake.add(new Point(4, 10));
        snake.add(new Point(3, 10));
        dx = 1;                   // start moving right
        dy = 0;
        turned = false;
        gameOver = false;
        placeApple();
        timer.start();
    }

    private void handleKey(int key) {
        if (gameOver) {
            if (key == KeyEvent.VK_ENTER) restart();
            return;
        }
        if (turned) return;
        // The snake cannot reverse straight into itself
        if (key == KeyEvent.VK_UP && dy == 0)         { dx = 0;  dy = -1; turned = true; }
        else if (key == KeyEvent.VK_DOWN && dy == 0)  { dx = 0;  dy = 1;  turned = true; }
        else if (key == KeyEvent.VK_LEFT && dx == 0)  { dx = -1; dy = 0;  turned = true; }
        else if (key == KeyEvent.VK_RIGHT && dx == 0) { dx = 1;  dy = 0;  turned = true; }
    }

    // Put the apple on a square the snake is not using
    private void placeApple() {
        do {
            apple = new Point(random.nextInt(CELLS), random.nextInt(CELLS));
        } while (snake.contains(apple));
    }

    // The game loop: runs on every timer tick
    @Override
    public void actionPerformed(ActionEvent e) {
        Point head = snake.getFirst();
        Point next = new Point(head.x + dx, head.y + dy);
        turned = false;

        boolean eating = next.equals(apple);
        if (!eating) snake.removeLast();   // move the tail forward

        boolean hitWall = next.x < 0 || next.y < 0 || next.x >= CELLS || next.y >= CELLS;
        if (hitWall || snake.contains(next)) {
            gameOver = true;
            timer.stop();
        } else {
            snake.addFirst(next);          // add the new head
            if (eating) placeApple();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.RED);
        g.fillOval(apple.x * CELL, apple.y * CELL, CELL, CELL);

        g.setColor(Color.GREEN);
        for (Point p : snake) {
            g.fillRect(p.x * CELL + 1, p.y * CELL + 1, CELL - 2, CELL - 2);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.drawString("Score: " + (snake.size() - 3), 10, 20);
        if (gameOver) {
            g.drawString("GAME OVER - press Enter", 125, 250);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake");
            SnakeGame game = new SnakeGame();
            frame.add(game);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
            game.requestFocusInWindow();
        });
    }
}