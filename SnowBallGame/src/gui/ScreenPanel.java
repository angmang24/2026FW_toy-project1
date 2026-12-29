package gui;

import java.awt.*;
import javax.swing.*;

/**
 * 모든 화면의 부모 클래스.
 * 1800 x 1020 좌표로 그리면 창 크기에 맞게 자동으로 확대/축소된다.
 */
abstract class ScreenPanel extends JPanel {
    static final int W = 1800, H = 1020;

    ScreenPanel() {
        setPreferredSize(new Dimension(1200, 680));
        setBackground(Color.WHITE);
        setFocusable(true);
        enableInputMethods(false);   // 한글 입력 상태에서도 W, A, S, D가 눌리도록
    }

    abstract void draw(Graphics2D g);

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double scale = Math.min(getWidth() / (double) W, getHeight() / (double) H);
        g.translate((getWidth() - W * scale) / 2, (getHeight() - H * scale) / 2);
        g.scale(scale, scale);
        draw(g);
        g.dispose();
    }

    /** 화면은 Swing 전용 스레드에서만 바꿔야 하므로, 다른 스레드에서 부르면 그쪽으로 넘긴다. */
    static void onUi(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) action.run();
        else SwingUtilities.invokeLater(action);
    }
}
