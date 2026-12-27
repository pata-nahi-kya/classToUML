package testproject;

public class Dog extends Animal implements Printable {

    @Override
    public void speak() {

        Logger.log("Bark");

    }

    @Override
    public void print() {

        System.out.println(name);

    }
}