package game;

class MyRunnable implements Runnable {
    String name;
    public MyRunnable(String name) {
        this.name = name;
    }
    @Override
    public void run() {
        // 미니게임 실행 과정 코드 or 메소드
    }

}

public class GameThread {
    public static void main(String[] args) {
        Thread player1 = new Thread(new MyRunnable("player 1"));
        Thread player2 = new Thread(new MyRunnable("player 2"));

        player1.start();
        player2.start();
    }

}