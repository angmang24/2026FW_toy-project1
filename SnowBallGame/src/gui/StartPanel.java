package gui;

import java.awt.*;
import java.awt.event.*;

/** 시작 화면. Enter를 누르거나 화면을 클릭하면 다음으로 넘어간다. */
public class StartPanel extends ScreenPanel {

    public StartPanel(Runnable onStart) {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) onStart.run();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onStart.run();
            }
        });
    }

    @Override
    void draw(Graphics2D g) {
        g.setStroke(new BasicStroke(2.4f));
        SnowArt.ground(g, -60);
        SnowArt.snowman(g, 595, 599, 1, RoleSelectPanel.NONE, SnowArt.Arms.THROW, false);
        SnowArt.snowman(g, 1153, 584, 1, RoleSelectPanel.NONE, SnowArt.Arms.THROW, true);

        int[][] balls = {{789, 348}, {856, 198}, {948, 126}, {1061, 154}, {1110, 236}};
        for (int[] b : balls) SnowArt.ball(g, b[0], b[1], 70);
        SnowArt.bolt(g, 1189, 248);

        SnowArt.text(g, "배틀! 눈사람", W / 2, 790, 115, SnowArt.PINK);
        SnowArt.text(g, "Enter 키를 누르면 시작합니다", W / 2, 890, 34, SnowArt.LINE);
    }
}
