package gui;

import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;

/**
 * 게임 창. 네 개의 화면(시작, 캐릭터 선택, 전투, 결과)을 바꿔 가며 보여준다.
 * 플레이어 번호는 모두 1 또는 2를 사용한다.
 */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final StartPanel startPanel = new StartPanel(this::showRoleSelect);
    private final RoleSelectPanel roleSelectPanel = new RoleSelectPanel(this::startBattle);
    private final BattlePanel battlePanel = new BattlePanel();
    private final ResultPanel resultPanel = new ResultPanel(this::showStart);

    private int p1Role = RoleSelectPanel.NONE;
    private int p2Role = RoleSelectPanel.NONE;
    private BiConsumer<Integer, Integer> onBattleStart;

    public MainFrame() {
        super("배틀! 눈사람");
        root.add(startPanel, "start");
        root.add(roleSelectPanel, "role");
        root.add(battlePanel, "battle");
        root.add(resultPanel, "result");
        add(root);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    public void showStart() {
        show("start", startPanel);
    }

    public void showRoleSelect() {
        roleSelectPanel.reset();
        show("role", roleSelectPanel);
    }

    /** 결과 화면을 보여준다. winner는 이긴 플레이어 번호(1 또는 2). */
    public void showResult(int winner) {
        ScreenPanel.onUi(() -> {
            if (winner == 1) resultPanel.setResult(1, p1Role, p2Role);
            else resultPanel.setResult(2, p2Role, p1Role);
            show("result", resultPanel);
        });
    }

    /** 전투 화면이 열린 직후 실행할 코드를 등록한다. (1P 캐릭터, 2P 캐릭터)를 받는다. */
    public void setOnBattleStart(BiConsumer<Integer, Integer> action) {
        onBattleStart = action;
    }

    public BattlePanel getBattlePanel() {
        return battlePanel;
    }

    private void startBattle(int role1, int role2) {
        p1Role = role1;
        p2Role = role2;
        battlePanel.reset(role1, role2);
        show("battle", battlePanel);
        if (onBattleStart != null) onBattleStart.accept(role1, role2);
    }

    private void show(String name, JPanel panel) {
        ScreenPanel.onUi(() -> {
            cards.show(root, name);
            panel.requestFocusInWindow();   // 키 입력을 지금 화면이 받도록
        });
    }

    /** 화면만 확인할 때 실행한다. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
