package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

/**
 * 전투 화면. 그리기만 담당하고 게임 규칙은 계산하지 않는다.
 * 게임 코드에서 아래 public 메서드를 부르면 화면이 바뀐다. (어느 스레드에서 불러도 된다)
 * 키 입력은 addKeyListener로 등록해서 받는다.
 */
public class BattlePanel extends ScreenPanel {
    private static final int FLY_MS = 600;    // 눈덩이가 날아가는 시간
    private static final int HIT_MS = 400;    // 맞은 표시가 보이는 시간

    /** 플레이어 한 명의 화면 정보 */
    private static class View {
        int role = RoleSelectPanel.NONE;
        double hp = 1, maxHp = 1;
        int stage = 0;                        // 0이면 눈덩이 없음
        double arrow = 0, zoneStart = 0, zoneWidth = 0;
        long hitUntil = 0;
    }

    /** 날아가는 눈덩이 */
    private record Flying(int from, int stage, long startTime, Runnable onHit) { }

    private final View[] views = {new View(), new View()};
    private final List<Flying> flying = new ArrayList<>();
    private final Timer animation = new Timer(16, e -> animate());

    /** 새 게임을 시작할 때 화면을 처음 상태로 되돌린다. */
    public void reset(int p1Role, int p2Role) {
        onUi(() -> {
            animation.stop();
            flying.clear();
            views[0] = new View();
            views[1] = new View();
            views[0].role = p1Role;
            views[1].role = p2Role;
            repaint();
        });
    }

    public void setHp(int player, double hp, double maxHp) {
        onUi(() -> {
            view(player).hp = hp;
            view(player).maxHp = maxHp;
            repaint();
        });
    }

    /** 손에 든 눈덩이 단계(1~10). 0이면 눈덩이가 없는 상태. */
    public void setSnowBall(int player, int stage) {
        onUi(() -> {
            view(player).stage = stage;
            repaint();
        });
    }

    /** 미니게임 화살표 위치. 0.0은 왼쪽 끝, 1.0은 오른쪽 끝. */
    public void setArrow(int player, double position) {
        onUi(() -> {
            view(player).arrow = clamp(position);
            repaint();
        });
    }

    /** 미니게임 성공 구간. 시작 위치와 길이를 막대 전체에 대한 비율(0.0~1.0)로 넣는다. */
    public void setTargetZone(int player, double start, double width) {
        onUi(() -> {
            view(player).zoneStart = clamp(start);
            view(player).zoneWidth = Math.min(clamp(width), 1 - clamp(start));
            repaint();
        });
    }

    /** 손에 든 눈덩이를 상대에게 던진다. 상대에게 닿는 순간 onHit이 실행된다. 눈덩이가 없으면 무시한다. */
    public void throwSnowBall(int player, Runnable onHit) {
        onUi(() -> {
            View me = view(player);
            if (me.stage == 0) return;
            flying.add(new Flying(player, me.stage, System.currentTimeMillis(), onHit));
            me.stage = 0;
            animation.start();
        });
    }

    private void animate() {
        long now = System.currentTimeMillis();
        List<Flying> landed = new ArrayList<>();
        for (Flying f : flying) {
            if (now - f.startTime >= FLY_MS) landed.add(f);
        }
        flying.removeAll(landed);
        for (Flying f : landed) view(3 - f.from).hitUntil = now + HIT_MS;

        boolean showingHit = now < views[0].hitUntil || now < views[1].hitUntil;
        if (flying.isEmpty() && !showingHit) animation.stop();
        repaint();
        for (Flying f : landed) {
            if (f.onHit != null) f.onHit.run();
        }
    }

    private View view(int player) {
        if (player != 1 && player != 2) throw new IllegalArgumentException("플레이어 번호는 1 또는 2: " + player);
        return views[player - 1];
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    private static double ballSize(int stage) {
        return 62 + stage * 10;
    }

    @Override
    void draw(Graphics2D g) {
        g.setStroke(new BasicStroke(2.4f));
        SnowArt.ground(g, 0);
        drawPlayer(g, 1, 313, 678);
        drawPlayer(g, 2, 1514, 699);
        drawHpBar(g, 1, 42);
        drawHpBar(g, 2, 95);
        drawGauge(g, 1, 52);
        drawGauge(g, 2, 1124);
        SnowArt.text(g, "W 던지기   S 멈추기", 365, 945, 28, SnowArt.LINE);
        SnowArt.text(g, "↑ 던지기   ↓ 멈추기", 1437, 945, 28, SnowArt.LINE);
        for (Flying f : flying) drawFlying(g, f);
    }

    private void drawPlayer(Graphics2D g, int player, int x, int y) {
        View v = view(player);
        SnowArt.snowman(g, x, y, 1, v.role, SnowArt.Arms.THROW, player == 2);
        SnowArt.text(g, "p" + player, x, y - 405, 28, SnowArt.LINE);
        if (v.stage > 0) {
            double size = ballSize(v.stage);
            SnowArt.ball(g, handX(player), handY(player) - size / 2, size);
            SnowArt.text(g, v.stage + "단계", (int) handX(player), (int) (handY(player) - size - 14), 24, SnowArt.LINE);
        }
        if (System.currentTimeMillis() < v.hitUntil) SnowArt.bolt(g, x + 55, y - 300);
    }

    private static double handX(int player) {
        return player == 1 ? 502 : 1325;
    }

    private static double handY(int player) {
        return player == 1 ? 530 : 551;
    }

    private void drawFlying(Graphics2D g, Flying f) {
        double t = Math.min(1, (System.currentTimeMillis() - f.startTime) / (double) FLY_MS);
        double size = ballSize(f.stage);
        double startX = handX(f.from), startY = handY(f.from) - size / 2;
        double endX = f.from == 1 ? 1514 : 313, endY = f.from == 1 ? 464 : 443;
        double x = startX + (endX - startX) * t;
        double y = startY + (endY - startY) * t - 4 * 260 * t * (1 - t);   // 포물선
        SnowArt.ball(g, x, y, size);
    }

    private void drawHpBar(Graphics2D g, int player, int y) {
        View v = view(player);
        double ratio = v.maxHp <= 0 ? 0 : clamp(v.hp / v.maxHp);
        SnowArt.text(g, "p" + player, 1200, y + 27, 26, SnowArt.LINE);
        SnowArt.shape(g, new Rectangle(1247, y, 517, 35), SnowArt.SNOW);
        g.setColor(SnowArt.PINK);
        g.fillRect(1249, y + 2, (int) Math.round(513 * ratio), 31);
    }

    private void drawGauge(Graphics2D g, int player, int x) {
        View v = view(player);
        int width = 626, y = 822, height = 54;
        SnowArt.shape(g, new Rectangle(x, y, width, height), new Color(0xEAD1DC));
        if (v.zoneWidth > 0) {
            int zoneX = x + (int) Math.round(width * v.zoneStart);
            SnowArt.shape(g, new Rectangle(zoneX, y, (int) Math.round(width * v.zoneWidth), height), new Color(0xA64D79));
        }
        int ax = x + (int) Math.round(width * v.arrow);
        SnowArt.shape(g, SnowArt.polygon(ax, y + 13, ax + 11, y + 24, ax + 11, y + 67, ax - 11, y + 67, ax - 11, y + 24), Color.RED);
    }
}
