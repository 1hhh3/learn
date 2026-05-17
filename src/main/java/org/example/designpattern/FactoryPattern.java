package org.example.designpattern;

/**
 * 工厂模式 - 简单工厂 + 工厂方法 + 抽象工厂
 */
public class FactoryPattern {

    // ===== 产品接口 =====
    interface Shape {
        void draw();
    }

    static class Circle implements Shape {
        @Override public void draw() { System.out.println("绘制圆形"); }
    }

    static class Rectangle implements Shape {
        @Override public void draw() { System.out.println("绘制矩形"); }
    }

    static class Triangle implements Shape {
        @Override public void draw() { System.out.println("绘制三角形"); }
    }

    // ===== 1. 简单工厂 =====
    static class SimpleFactory {
        public static Shape createShape(String type) {
            return switch (type) {
                case "circle" -> new Circle();
                case "rectangle" -> new Rectangle();
                case "triangle" -> new Triangle();
                default -> throw new IllegalArgumentException("未知形状: " + type);
            };
        }
    }

    // ===== 2. 工厂方法 =====
    interface ShapeFactory {
        Shape create();
    }

    static class CircleFactory implements ShapeFactory {
        @Override public Shape create() { return new Circle(); }
    }

    static class RectangleFactory implements ShapeFactory {
        @Override public Shape create() { return new Rectangle(); }
    }

    // ===== 3. 抽象工厂 =====
    interface Color {
        void fill();
    }

    static class Red implements Color {
        @Override public void fill() { System.out.println("填充红色"); }
    }

    static class Blue implements Color {
        @Override public void fill() { System.out.println("填充蓝色"); }
    }

    interface AbstractFactory {
        Shape createShape();
        Color createColor();
    }

    static class RedCircleFactory implements AbstractFactory {
        @Override public Shape createShape() { return new Circle(); }
        @Override public Color createColor() { return new Red(); }
    }

    static class BlueRectangleFactory implements AbstractFactory {
        @Override public Shape createShape() { return new Rectangle(); }
        @Override public Color createColor() { return new Blue(); }
    }

    public static void main(String[] args) {
        // 简单工厂
        System.out.println("===== 简单工厂 =====");
        SimpleFactory.createShape("circle").draw();
        SimpleFactory.createShape("rectangle").draw();

        // 工厂方法
        System.out.println("\n===== 工厂方法 =====");
        new CircleFactory().create().draw();
        new RectangleFactory().create().draw();

        // 抽象工厂
        System.out.println("\n===== 抽象工厂 =====");
        AbstractFactory factory = new RedCircleFactory();
        factory.createShape().draw();
        factory.createColor().fill();

        factory = new BlueRectangleFactory();
        factory.createShape().draw();
        factory.createColor().fill();
    }
}
