package vn.automation.exercise.model;

public record Product(int id, String name, String price, String brand, String category) {
    @Override public String toString() { return id + " - " + name; }
}
