/*
 * Question: Design a class hierarchy: Vehicle -> Car -> ElectricCar. Implement multilevel inheritance with
 * attributes and methods. Demonstrate method overriding at each level, use of super keyword and
 * dynamic method dispatch. Add a final method in the base class and verify its behaviour.
 */
class Vehicle {
    protected String brand;
    protected int speed;
    Vehicle(String brand, int speed) { this.brand = brand; this.speed = speed; }
    void start() { System.out.println("Vehicle " + brand + " is starting"); }
    void showInfo() { System.out.println("Vehicle: " + brand + ", Speed: " + speed + " km/h"); }
    final void registration() {                       // final method - cannot be overridden
        System.out.println("Registration verified for " + brand + " (final method of Vehicle)");
    }
}
class Car extends Vehicle {
    protected int doors;
    Car(String brand, int speed, int doors) { super(brand, speed); this.doors = doors; }
    @Override void start() { super.start(); System.out.println("Car engine started with key"); }
    @Override void showInfo() { super.showInfo(); System.out.println("Car doors: " + doors); }
}
class ElectricCar extends Car {
    private int battery;
    ElectricCar(String brand, int speed, int doors, int battery) {
        super(brand, speed, doors); this.battery = battery;
    }
    @Override void start() { super.start(); System.out.println("Electric motor started silently"); }
    @Override void showInfo() { super.showInfo(); System.out.println("Battery: " + battery + " kWh"); }
}
public class Exp3 {
    public static void main(String[] args) {
        Vehicle v1 = new Vehicle("Generic", 80);
        Vehicle v2 = new Car("Honda City", 180, 4);
        Vehicle v3 = new ElectricCar("Tesla Model 3", 225, 4, 75);   // upcasting
        Vehicle[] list = {v1, v2, v3};
        for (Vehicle v : list) {                        // dynamic method dispatch
            System.out.println("Runtime type: " + v.getClass().getSimpleName());
            v.start();
            v.showInfo();
            v.registration();                           // inherited final method
            System.out.println("----------------------");
        }
    }
}

/*
class Vehicle { final void registration() { } }
class Car extends Vehicle {
    void registration() { }      // trying to override a final method
}
*/
