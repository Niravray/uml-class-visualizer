package zoo;

import java.util.ArrayList;
import java.util.List;

public class Owner {
    private String name;
    private List<Dog> dogs = new ArrayList<>();

    public Owner(String name) {
        this.name = name;
    }

    public void adopt(Dog dog) {
        dogs.add(dog);
    }
}
