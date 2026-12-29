package Setting;



public class Player {
	double HP;
	double c_speed;
	double arrow_speed;
	double snowb_size;
	double snowb_power;
	boolean is_freezed;
	boolean freeze;
	
	
	
	public Player(){
		HP = 100;
		c_speed = 10;
		arrow_speed = 10;
		snowb_size = snowb_power = 1;
		is_freezed = false;
		freeze = false;
	}
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		System.out.println("플레이어 생성");
	}

}
class C1 extends Player{
	//carrot
	C1(){
		super();
		arrow_speed = 7;//당근코의 경우 화살표가 조금 느려짐
		
	}

}
class C2 extends Player{
	//furryhat
	C2(){
		super();
		c_speed = 15;//눈 덩이 회피 속도가 빠름 
	}
}

class C3 extends Player{
	//rudolph nose
	C3(){
		super();
		HP = 110;//체력이 더 높게 시작
		
	}
}class C4 extends Player{
	//button
	C4(){
		super();
		snowb_power = snowb_size*1.15;
	}
}class C5 extends Player{
	//furryhat
	C5(){
		super();
		freeze = true;
	}
}

