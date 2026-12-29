package gui;

import java.awt.*;
import java.awt.event.*;
import java.util.function.BiConsumer;

/**
 * 캐릭터 선택 화면.
 * 1P는 A/D로 이동하고 W로 확정, 2P는 ←/→로 이동하고 ↑로 확정한다.
 */
public class RoleSelectPanel extends ScreenPanel {
    public static final int NONE = -1;
    public static final int RUDOLPH = 0;
    public static final int CARROT = 1;
    public static final int HAT = 2;

    private static final String[] NAMES = {"루돌프 코", "당근코", "털모자"};
    private static final String[] ABILITIES = {"체력 소폭 상승", "슬라이드 바 속도 느림", "추가 데미지 +1"};
    private static final Color[] PLAYER_COLORS = {new Color(0x3D85C6), new Color(0xE06666)};
    private static final int CARD_W = 374, CARD_H = 400, CARD_Y = 327;

    // 0번 칸은 1P, 1번 칸은 2P
    private final int[] cursor = new int[2];
    private final boolean[] confirmed = new boolean[2];
    private final BiConsumer<Integer, Integer> onSelected;

    /** onSelected는 두 명이 모두 확정하면 (1P 캐릭터, 2P 캐릭터)로 호출된다. */
    public RoleSelectPanel(BiConsumer<Integer, Integer> onSelected) {
        this.onSelected = onSelected;
        reset();
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_A -> moveCursor(0, -1);
                    case KeyEvent.VK_D -> moveCursor(0, 1);
                    case KeyEvent.VK_W -> confirm(0);
                    case KeyEvent.VK_LEFT -> moveCursor(1, -1);
                    case KeyEvent.VK_RIGHT -> moveCursor(1, 1);
                    case KeyEvent.VK_UP -> confirm(1);
                    default -> { }
                }
            }
        });
    }

    public void reset() {
        cursor[0] = RUDOLPH;
        cursor[1] = HAT;
        confirmed[0] = confirmed[1] = false;
        repaint();
    }

    private void moveCursor(int player, int direction) {
        if (confirmed[player]) return;
        cursor[player] = (cursor[player] + direction + NAMES.length) % NAMES.length;
        repaint();
    }

    private void confirm(int player) {
        if (confirmed[player]) return;
        confirmed[player] = true;
        repaint();
        if (confirmed[0] && confirmed[1]) onSelected.accept(cursor[0], cursor[1]);
    }

    @Override
    void draw(Graphics2D g) {
        SnowArt.text(g, "캐릭터를 고르세요!", W / 2, 200, 52, SnowArt.PINK);

        for (int role = 0; role < NAMES.length; role++) {
            int x = 239 + role * 474;
            int center = x + CARD_W / 2;
            g.setStroke(new BasicStroke(2));
            SnowArt.shape(g, new Rectangle(x, CARD_Y, CARD_W, CARD_H), new Color(0xFFF2CC));
            SnowArt.snowman(g, center, CARD_Y + 335, 0.74, role, SnowArt.Arms.OPEN, false);
            SnowArt.text(g, NAMES[role], center, CARD_Y + CARD_H + 55, 34, SnowArt.LINE);
            SnowArt.text(g, ABILITIES[role], center, CARD_Y + CARD_H + 98, 26, SnowArt.LINE);

            for (int player = 0; player < 2; player++) {
                if (cursor[player] != role) continue;
                int gap = player == 0 ? 6 : 16;   // 같은 캐릭터를 골라도 테두리가 겹치지 않게
                g.setColor(PLAYER_COLORS[player]);
                g.setStroke(new BasicStroke(8));
                g.drawRect(x - gap, CARD_Y - gap, CARD_W + gap * 2, CARD_H + gap * 2);
                String label = (player + 1) + "P" + (confirmed[player] ? " 확정!" : "");
                SnowArt.text(g, label, center + (player == 0 ? -95 : 95), CARD_Y - 32, 34, PLAYER_COLORS[player]);
            }
        }
        SnowArt.text(g, "1P : A / D 이동, W 확정", 520, 930, 30, PLAYER_COLORS[0]);
        SnowArt.text(g, "2P : ← / → 이동, ↑ 확정", 1280, 930, 30, PLAYER_COLORS[1]);
    }
}
