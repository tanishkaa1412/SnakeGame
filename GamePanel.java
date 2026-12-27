import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.Toolkit;

public class GamePanel extends JPanel {

    int[] x = new int[100];
    int[] y = new int[100];
    int bodyParts = 3;

    int foodX, foodY;

    int score = 0;
    int bestScore = 0;

    boolean running = true;
    boolean foodVisible = true;

    char direction = 'R';

    Timer timer;
    int delay = 100;

    public GamePanel() {
        this.setPreferredSize(new Dimension(600, 600));
        this.setFocusable(true);
        this.setDoubleBuffered(true);

        this.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                switch(e.getKeyCode()) {
                    case KeyEvent.VK_UP: direction = 'U'; break;
                    case KeyEvent.VK_DOWN: direction = 'D'; break;
                    case KeyEvent.VK_LEFT: direction = 'L'; break;
                    case KeyEvent.VK_RIGHT: direction = 'R'; break;

                    case KeyEvent.VK_R:
                        if(!running) restartGame();
                        break;
                }
            }
        });

        for(int i = 0; i < bodyParts; i++) {
            x[i] = 100 - i * 20;
            y[i] = 150;
        }

        newFood();

        timer = new Timer(delay, e -> {
            move();
            checkFood();
            checkCollision();
            foodVisible = !foodVisible;
            repaint();
        });

        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 🌈 Gradient Background
        GradientPaint gp = new GradientPaint(
            0, 0, new Color(20, 20, 40),
            600, 600, new Color(10, 10, 20)
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        if(running) {

            // 🟪 Glass Top Bar
            g2.setColor(new Color(30, 30, 50, 200));
            g2.fillRoundRect(20, 10, 560, 60, 30, 30);

            // 🟢 Score Text
            g2.setColor(new Color(0, 255, 200));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Score: " + score, 60, 45);
            g2.drawString("Best: " + bestScore, 420, 45);

            // 🧱 Soft Grid
            g2.setColor(new Color(255, 255, 255, 20));
            for(int i = 0; i < 600; i += 20) {
                g2.drawLine(i, 80, i, 600);
                g2.drawLine(0, i, 600, i);
            }

            // 🍎 Glowing Food
            if(foodVisible) {
                g2.setColor(new Color(255, 80, 80));
                g2.fillOval(foodX, foodY, 20, 20);

                g2.setColor(new Color(255, 80, 80, 80));
                g2.drawOval(foodX-2, foodY-2, 24, 24);
            }

            // 🐍 Neon Snake
            for(int i = 0; i < bodyParts; i++) {
                if(i == 0)
                    g2.setColor(new Color(0, 255, 180));
                else
                    g2.setColor(new Color(0, 180, 120));

                g2.fillRoundRect(x[i], y[i], 20, 20, 10, 10);

                g2.setColor(new Color(0, 255, 180, 60));
                g2.drawRoundRect(x[i]-2, y[i]-2, 24, 24, 12, 12);
            }

        } else {
            gameOver(g2);
        }
    }

    public void move() {
        for(int i = bodyParts; i > 0; i--) {
            x[i] = x[i-1];
            y[i] = y[i-1];
        }

        switch(direction) {
            case 'U': y[0] -= 20; break;
            case 'D': y[0] += 20; break;
            case 'L': x[0] -= 20; break;
            case 'R': x[0] += 20; break;
        }
    }

    public void checkFood() {
        Rectangle head = new Rectangle(x[0], y[0], 20, 20);
        Rectangle food = new Rectangle(foodX, foodY, 20, 20);

        if(head.intersects(food)) {
            bodyParts++;
            score++;

            Toolkit.getDefaultToolkit().beep();

            if(score > bestScore) bestScore = score;

            if(delay > 50) {
                delay -= 2;
                timer.setDelay(delay);
            }

            newFood();
        }
    }

    public void newFood() {
        foodX = (int)(Math.random() * 30) * 20;
        foodY = (int)(Math.random() * 22) * 20 + 100;
    }

    public void checkCollision() {

        for(int i = bodyParts; i > 0; i--) {
            if(x[0] == x[i] && y[0] == y[i]) {
                running = false;
                timer.stop();
            }
        }

        if(x[0] < 0 || x[0] >= 600 || y[0] < 80 || y[0] >= 600) {
            running = false;
            timer.stop();
        }
    }

    public void gameOver(Graphics2D g2) {

        g2.setColor(new Color(255, 80, 120));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 40));
        g2.drawString("GAME OVER", 140, 300);

        g2.setColor(Color.white);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2.drawString("Score: " + score, 240, 350);
        g2.drawString("Best: " + bestScore, 240, 380);

        g2.setColor(new Color(0, 255, 180));
        g2.drawString("Press R to Restart", 190, 420);
    }

    public void restartGame() {
        bodyParts = 3;
        score = 0;
        direction = 'R';
        running = true;
        delay = 100;

        for(int i = 0; i < bodyParts; i++) {
            x[i] = 100 - i * 20;
            y[i] = 150;
        }

        newFood();
        timer.setDelay(delay);
        timer.start();
    }
}