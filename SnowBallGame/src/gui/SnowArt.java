package gui;

import java.awt.*;
import java.awt.geom.*;

/** 여러 화면에서 함께 쓰는 그림 모음. */
class SnowArt {
    static final Color LINE = new Color(0x595959);
    static final Color SNOW = new Color(0xEEEEEE);
    static final Color BALL = new Color(0xCFE2F3);
    static final Color PINK = new Color(0xF76AB4);

    /** 팔 모양: 던지기 준비, 양팔 벌리기, 양팔 내리기 */
    enum Arms { THROW, OPEN, DOWN }

    /** (x, y)는 눈사람 바닥 가운데. mirror가 true면 왼쪽을 본다. */
    static void snowman(Graphics2D g0, double x, double y, double size, int role, Arms arms, boolean mirror) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        g.scale(mirror ? -size : size, size);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        shape(g, new Ellipse2D.Double(-101, -171, 202, 171), SNOW);   // 몸
        shape(g, new Ellipse2D.Double(-67, -302, 134, 132), SNOW);    // 머리
        shape(g, new Ellipse2D.Double(-28, -263, 14, 14), Color.LIGHT_GRAY);
        shape(g, new Ellipse2D.Double(14, -263, 14, 14), Color.LIGHT_GRAY);
        g.draw(new QuadCurve2D.Double(-36, -208, 0, -184, 36, -208));

        switch (arms) {
            case THROW -> {
                arm(g, 1, 102, -112, 165, -141, 173, -171, 192, -154, 200, -132);
                arm(g, 1, -13, -132, 15, -64, 56, -67, -5, -35, 27, -39);
            }
            case OPEN -> {
                arm(g, 1, 102, -112, 165, -141, 173, -171, 192, -154, 200, -132);
                arm(g, -1, 102, -112, 165, -141, 173, -171, 192, -154, 200, -132);
            }
            case DOWN -> {
                arm(g, 1, 85, -134, 126, -81, 163, -72, 145, -55, 120, -49);
                arm(g, -1, 85, -134, 126, -81, 163, -72, 145, -55, 120, -49);
            }
        }

        if (role == RoleSelectPanel.RUDOLPH) rudolph(g);
        else if (role == RoleSelectPanel.CARROT) shape(g, polygon(-4, -238, -4, -214, 52, -226), new Color(0xFF9900));
        else if (role == RoleSelectPanel.HAT) hat(g);
        g.dispose();
    }

    /** 어깨(x1, y1)에서 손목(x2, y2)까지의 팔과 손가락 세 개. side가 -1이면 반대쪽 팔. */
    private static void arm(Graphics2D g, int side, int x1, int y1, int x2, int y2, int... fingers) {
        g.setColor(LINE);
        g.drawLine(side * x1, y1, side * x2, y2);
        for (int i = 0; i < fingers.length; i += 2) {
            g.drawLine(side * x2, y2, side * fingers[i], fingers[i + 1]);
        }
    }

    private static void rudolph(Graphics2D g) {
        Stroke old = g.getStroke();
        g.setColor(new Color(0x783F04));
        g.setStroke(new BasicStroke(13, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int side = -1; side <= 1; side += 2) {
            g.drawLine(side * 62, -269, side * 102, -322);
            g.drawLine(side * 78, -296, side * 84, -327);
        }
        g.setStroke(old);
        shape(g, new Ellipse2D.Double(-16, -252, 32, 36), Color.RED);
    }

    private static void hat(Graphics2D g) {
        Area top = new Area(new Rectangle2D.Double(-67, -378, 134, 75));
        top.add(new Area(new Ellipse2D.Double(-67, -391, 134, 26)));
        shape(g, top, new Color(0xD5A6BD));

        Area fur = new Area(new Ellipse2D.Double(-75, -322, 150, 40));
        for (int i = 0; i < 6; i++) {
            fur.add(new Area(new Ellipse2D.Double(-92 + i * 28, -330, 44, 32)));
            fur.add(new Area(new Ellipse2D.Double(-88 + i * 27, -306, 42, 28)));
        }
        shape(g, fur, SNOW);
    }

    static void ball(Graphics2D g, double centerX, double centerY, double size) {
        shape(g, new Ellipse2D.Double(centerX - size / 2, centerY - size / 2, size, size), BALL);
    }

    /** 눈 덮인 땅의 선. dy만큼 위아래로 옮겨 그린다. */
    static void ground(Graphics2D g, int dy) {
        Path2D path = new Path2D.Double();
        path.moveTo(0, 668 + dy);
        path.curveTo(200, 658 + dy, 260, 684 + dy, 390, 655 + dy);
        path.curveTo(520, 630 + dy, 660, 664 + dy, 800, 663 + dy);
        path.curveTo(930, 660 + dy, 990, 638 + dy, 1130, 649 + dy);
        path.curveTo(1330, 662 + dy, 1450, 702 + dy, W, 713 + dy);
        g.setColor(LINE);
        g.draw(path);
    }

    private static final int W = ScreenPanel.W;

    /** 맞았을 때 나오는 빨간 번개. (x, y)는 뾰족한 끝. */
    static void bolt(Graphics2D g, double x, double y) {
        Shape bolt = polygon(0, 0, 28, -33, 33, -27, 51, -47, 57, -40, 77, -62, 95, -39, 68, -26, 64, -33, 42, -15, 37, -21);
        shape(g, AffineTransform.getTranslateInstance(x, y).createTransformedShape(bolt), Color.RED);
    }

    static void heart(Graphics2D g, double x, double y) {
        Path2D p = new Path2D.Double();
        p.moveTo(x, y - 18);
        p.curveTo(x + 14, y - 46, x + 44, y - 34, x + 40, y - 8);
        p.curveTo(x + 36, y + 14, x + 14, y + 26, x, y + 36);
        p.curveTo(x - 14, y + 26, x - 36, y + 14, x - 40, y - 8);
        p.curveTo(x - 44, y - 34, x - 14, y - 46, x, y - 18);
        shape(g, p, new Color(0xEA9999));
    }

    static void tear(Graphics2D g, double x, double y) {
        Path2D p = new Path2D.Double();
        p.moveTo(x, y - 22);
        p.curveTo(x + 2, y - 2, x + 12, y, x + 12, y + 11);
        p.curveTo(x + 12, y + 27, x - 12, y + 27, x - 12, y + 11);
        p.curveTo(x - 12, y, x - 2, y - 2, x, y - 22);
        shape(g, p, BALL);
    }

    /** 색을 채우고 테두리를 그린다. */
    static void shape(Graphics2D g, Shape s, Color fill) {
        g.setColor(fill);
        g.fill(s);
        g.setColor(LINE);
        g.draw(s);
    }

    static Shape polygon(int... xy) {
        Polygon p = new Polygon();
        for (int i = 0; i < xy.length; i += 2) p.addPoint(xy[i], xy[i + 1]);
        return p;
    }

    /** centerX를 가운데로 글자를 쓴다. y는 글자의 아래 기준선. */
    static void text(Graphics2D g, String s, int centerX, int y, int size, Color color) {
        g.setFont(new Font("맑은 고딕", Font.BOLD, size));
        g.setColor(color);
        g.drawString(s, centerX - g.getFontMetrics().stringWidth(s) / 2, y);
    }
}
