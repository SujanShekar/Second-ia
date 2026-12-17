public class App {

    // Calculate area of a circle
    public double circle(double radius) {
        return 3.14 * radius * radius;
    }

    // Calculate area of a square
    public double square(double side) {
        return side * side;
    }

    public static void main(String[] args) {
        App obj = new App();

        System.out.println("Area of Circle = " + obj.circle(5));
        System.out.println("Area of Square = " + obj.square(4));
    }
}