package zoo;

public class Dog extends Animal implements Pet {
    private String name;
    private Owner owner;

    public Dog(String name) {
        this.name = name;
    }

    @Override
    public void makeSound() {
        System.out.println(name + " says woof");
    }

    @Override
    public void play() {
        System.out.println(name + " plays fetch");
    }

    public void eat(Food food) {
        System.out.println(name + " eats " + food.getName());
    }
}
