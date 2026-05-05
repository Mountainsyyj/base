package cn.yyj.base;

import java.util.Random;

public class DemoDao {

    public int getDemoStatus() {
        return new Random().nextInt(100);
    }
}
