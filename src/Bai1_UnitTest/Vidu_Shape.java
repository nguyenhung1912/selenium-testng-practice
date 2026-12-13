package Bai1_UnitTest;

abstract class Shape {
    private String name;

    public Shape(String n) {
        name = n;
    }

    public String getName() {
        return name;
    }

    public void setName(String n) {
        name = n;
    }

    public abstract float getArea();
}

class Triangle extends Shape {
    private float base;
    private float height;

    public Triangle(String n) {
        super(n);
    }

    public Triangle(String n, float b, float h) {
        super(n);
        base = b;
        height = h;
    }

    public float getBase() {
        return base;
    }

    public float getHeight() {
        return height;
    }

    public void setBase(float b) {
        base = b;
    }

    public void setHeight(float h) {
        height = h;
    }

    @Override
    public float getArea() {
        return ((float) 0.5 * base * height);
    }
}

class Circle extends Shape {
    private float radius;

    public Circle(String n) {
        super(n);
    }

    public Circle(String n, float r) {
        super(n);
        radius = r;
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float r) {
        radius = r;
    }

    @Override
    public float getArea() {
        return ((float) Math.PI * radius * radius);
    }
}

public class Vidu_Shape {
}
