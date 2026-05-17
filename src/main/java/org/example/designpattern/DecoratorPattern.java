package org.example.designpattern;

/**
 * 装饰器模式 - 动态地给对象添加额外职责
 */
public class DecoratorPattern {

    // 抽象组件
    interface Coffee {
        String getDescription();
        double getCost();
    }

    // 具体组件
    static class SimpleCoffee implements Coffee {
        @Override public String getDescription() { return "简单咖啡"; }
        @Override public double getCost() { return 10.0; }
    }

    // 装饰器基类
    static abstract class CoffeeDecorator implements Coffee {
        protected Coffee coffee;
        public CoffeeDecorator(Coffee coffee) { this.coffee = coffee; }
    }

    // 具体装饰器
    static class MilkDecorator extends CoffeeDecorator {
        public MilkDecorator(Coffee coffee) { super(coffee); }
        @Override public String getDescription() { return coffee.getDescription() + " + 牛奶"; }
        @Override public double getCost() { return coffee.getCost() + 3.0; }
    }

    static class SugarDecorator extends CoffeeDecorator {
        public SugarDecorator(Coffee coffee) { super(coffee); }
        @Override public String getDescription() { return coffee.getDescription() + " + 糖"; }
        @Override public double getCost() { return coffee.getCost() + 1.0; }
    }

    static class WhipCreamDecorator extends CoffeeDecorator {
        public WhipCreamDecorator(Coffee coffee) { super(coffee); }
        @Override public String getDescription() { return coffee.getDescription() + " + 奶油"; }
        @Override public double getCost() { return coffee.getCost() + 5.0; }
    }

    public static void main(String[] args) {
        Coffee coffee = new SimpleCoffee();
        System.out.println(coffee.getDescription() + " => ¥" + coffee.getCost());

        coffee = new MilkDecorator(coffee);
        System.out.println(coffee.getDescription() + " => ¥" + coffee.getCost());

        coffee = new SugarDecorator(coffee);
        System.out.println(coffee.getDescription() + " => ¥" + coffee.getCost());

        coffee = new WhipCreamDecorator(coffee);
        System.out.println(coffee.getDescription() + " => ¥" + coffee.getCost());

        // 一步到位
        System.out.println("\n===== 组合装饰 =====");
        Coffee latte = new WhipCreamDecorator(new MilkDecorator(new MilkDecorator(new SimpleCoffee())));
        System.out.println(latte.getDescription() + " => ¥" + latte.getCost());
    }
}
