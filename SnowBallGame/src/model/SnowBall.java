package model;


public class SnowBall {
        int level;
        double size;
        double damage;

    SnowBall(){
        level = 1;
        size = 1;
    }

    int levelUp(){
        if(isMaxLevel()==true){
            System.out.println("최대 레벨입니다.");
            return 10;
        }
        else 
            return level+1;
    }

    double getDamage(){
        
        return 4.4;
    }

    boolean isMaxLevel(){
        if(level >= 10){
            return true;
        }
        else {
            return false;
        }
    }

}
