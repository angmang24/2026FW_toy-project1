package model;



public class Player {
	double HP;
	double arrow_speed;
	SnowBall snowball = new SnowBall();
	
	
	
	public Player(){
		HP = 100;
		arrow_speed = 10;
		snowball.size = snowball.damage = 1;

	}
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		System.out.println("플레이어 생성");
	}

}
class RudolphPlayer extends Player{
	RudolphPlayer(){
		super();
		arrow_speed = 7;//당근코의 경우 화살표가 조금 느려짐
		
	}

}

class CarrotPlayer extends Player{
	CarrotPlayer(){
		super();
		HP = 110;//체력이 더 높게 시작
		
	}
}class HatPlayer extends Player{
	HatPlayer(){
		super();
		snowball.damage = snowball.size*1.15;
	}

}
