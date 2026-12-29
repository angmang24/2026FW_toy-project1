package gui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/** 결과 화면. 이긴 눈사람은 시상대 위에, 진 눈사람은 옆에 나온다. Enter를 누르면 처음으로 돌아간다. */
public class ResultPanel extends ScreenPanel {
    private int winner = 1;
    private int winnerRole = RoleSelectPanel.NONE;
    private int loserRole = RoleSelectPanel.NONE;

    public ResultPanel(Runnable onRestart) {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) onRestart.run();
            }
        });
    }

    public void setResult(int winner, int winnerRole, int loserRole) {
        this.winner = winner;
        this.winnerRole = winnerRole;
        this.loserRole = loserRole;
        repaint();
    }

    @Override
    void draw(Graphics2D g) {
        g.setStroke(new BasicStroke(2.4f));
        SnowArt.ground(g, 178);

        int[][] hearts = {{642, 116}, {935, 155}, {471, 257}, {1060, 276}, {625, 342}, {492, 571}, {1016, 561}};
        for (int[] h : hearts) SnowArt.heart(g, h[0], h[1]);

        // 시상대와 이름표
        SnowArt.shape(g, new Rectangle(595, 654, 446, 191), new Color(0x9FC5E8));
        Area plaque = new Area(new Rectangle(644, 691, 347, 116));
        for (int x : new int[] {644, 991}) {
            for (int y : new int[] {691, 807}) {
                plaque.subtract(new Area(new Ellipse2D.Double(x - 19, y - 19, 38, 38)));
            }
        }
        SnowArt.shape(g, plaque, new Color(0xFFD966));
        SnowArt.shape(g, new RoundRectangle2D.Double(672, 704, 291, 87, 28, 28), Color.WHITE);
        SnowArt.text(g, winner + "P 우승!", 818, 762, 38, SnowArt.LINE);

        SnowArt.snowman(g, 818, 654, 1.31, winnerRole, SnowArt.Arms.OPEN, false);
        SnowArt.snowman(g, 1222, 827, 0.88, loserRole, SnowArt.Arms.DOWN, false);
        SnowArt.tear(g, 1241, 634);
        SnowArt.tear(g, 1247, 703);
        SnowArt.tear(g, 1247, 761);

        SnowArt.text(g, "Enter 키를 누르면 처음으로 돌아갑니다", W / 2, 965, 30, SnowArt.LINE);
    }
}
