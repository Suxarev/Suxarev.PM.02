package rostelikom;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.Graphics;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;

public class Rostelikom extends JFrame {
    
    private static Rostelikom game_window;
    private static long last_frame_time;
    private static Image rostellkom_bg;
    private static Image snowflake;
    private static Image christmas_tree;
    private static final int SNOWFLAKE_COUNT = 35;
    private static float[] snow_x = new float[SNOWFLAKE_COUNT];
    private static float[] snow_y = new float[SNOWFLAKE_COUNT];
    private static float[] snow_speed = new float[SNOWFLAKE_COUNT];
    private static float[] snow_size = new float[SNOWFLAKE_COUNT];
    private static float[] snow_sway = new float[SNOWFLAKE_COUNT];
    
    // Переменные для анимации гирлянды
    private static long last_garland_time;
    private static boolean garland_lit = true;
    private static final long GARLAND_INTERVAL = 500; // 500 мс между переключениями
    
    public static void main(String[] args) throws IOException {
        rostellkom_bg = ImageIO.read(Rostelikom.class.getResourceAsStream("Rostelikom.png"));
        snowflake = ImageIO.read(Rostelikom.class.getResourceAsStream("snow_more.png"));
        christmas_tree = ImageIO.read(Rostelikom.class.getResourceAsStream("christmas_tree.png"));
        
        game_window = new Rostelikom();
        game_window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        game_window.setTitle("Ростеликом - Максим Сухарев");
        game_window.setLocation(100, 50);
        game_window.setSize(1200, 700);
        game_window.setResizable(false);
        
        last_frame_time = System.nanoTime();
        last_garland_time = System.currentTimeMillis();
        GameField game_field = new GameField();
        game_window.add(game_field);
        
        initializeSnowflakes();
        
        game_window.setVisible(true);
    }
    
    private static void initializeSnowflakes() {
        for (int i = 0; i < SNOWFLAKE_COUNT; i++) {
            snow_x[i] = (float)(Math.random() * 1200);
            snow_y[i] = (float)(-100 - Math.random() * 500);
            snow_speed[i] = (float)(50 + Math.random() * 100);
            snow_size[i] = (float)(0.3 + Math.random() * 0.7);
            snow_sway[i] = (float)(Math.random() * Math.PI * 2);
        }
    }
    
    private static void onRepaint(Graphics g, int panelWidth, int panelHeight) {
        long current_time = System.nanoTime();
        float delta_time = (current_time - last_frame_time) * 0.000000001f;
        last_frame_time = current_time;
        
        // Обновление состояния гирлянды
        long current_garland_time = System.currentTimeMillis();
        if (current_garland_time - last_garland_time > GARLAND_INTERVAL) {
            garland_lit = !garland_lit;
            last_garland_time = current_garland_time;
        }
        
        double bgAspectRatio = 1280.0 / 720.0;
        int bgWidth = panelWidth;
        int bgHeight = (int)(bgWidth / bgAspectRatio);
        
        if (bgHeight > panelHeight) {
            bgHeight = panelHeight;
            bgWidth = (int)(bgHeight * bgAspectRatio);
        }
        
        int bgX = (panelWidth - bgWidth) / 2;
        int bgY = (panelHeight - bgHeight) / 2;
        
        g.drawImage(rostellkom_bg, bgX, bgY, bgWidth, bgHeight, null);
        
        // Рисуем снежинки
        for (int i = 0; i < SNOWFLAKE_COUNT; i++) {
            snow_y[i] += snow_speed[i] * delta_time;
            snow_sway[i] += delta_time * 2;
            
            float swayOffset = (float)(Math.sin(snow_sway[i]) * 30);
            
            if (snow_y[i] > panelHeight + 100) {
                snow_y[i] = -100;
                snow_x[i] = (float)(Math.random() * panelWidth);
            }
            
            int flakeSize = (int)(96 * snow_size[i]);
            int drawX = (int)(snow_x[i] + swayOffset);
            int drawY = (int)snow_y[i];
            
            g.drawImage(snowflake, drawX, drawY, flakeSize, flakeSize, null);
        }
        
        // Рисуем ёлочку с гирляндой
        if (christmas_tree != null) {
            int treeWidth = 300;
            int treeHeight = 400;
            int treeX = panelWidth - treeWidth - 50;
            int treeY = panelHeight - treeHeight - 50;
            
            g.drawImage(christmas_tree, treeX, treeY, treeWidth, treeHeight, null);
            
            // Рисуем гирлянду (мигающие огоньки)
            if (garland_lit) {
                // Красные шарики на ёлке
                g.setColor(java.awt.Color.RED);
                g.fillOval(treeX + 120, treeY + 100, 20, 20);
                g.fillOval(treeX + 180, treeY + 150, 20, 20);
                g.fillOval(treeX + 80, treeY + 200, 20, 20);
                g.fillOval(treeX + 160, treeY + 250, 20, 20);
                g.fillOval(treeX + 100, treeY + 300, 20, 20);
                
                // Желтые шарики
                g.setColor(java.awt.Color.YELLOW);
                g.fillOval(treeX + 150, treeY + 120, 18, 18);
                g.fillOval(treeX + 90, treeY + 170, 18, 18);
                g.fillOval(treeX + 190, treeY + 220, 18, 18);
                g.fillOval(treeX + 70, treeY + 270, 18, 18);
                g.fillOval(treeX + 140, treeY + 320, 18, 18);
            }
        }
    }
    
    public static class GameField extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g, getWidth(), getHeight());
            repaint();
        }
    }
}