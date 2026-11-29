package com.umlviz;

import com.umlviz.model.ClassInfo;
import com.umlviz.model.ClassKind;
import com.umlviz.model.FieldInfo;
import com.umlviz.model.MethodInfo;
import com.umlviz.model.ParameterInfo;
import com.umlviz.model.RelationType;
import com.umlviz.model.Relationship;
import com.umlviz.model.Visibility;

import java.util.ArrayList;
import java.util.List;

public class Demo {

    public static void main(String[] args) {
        List<String> interfaces = new ArrayList<>();
        interfaces.add("Pet");

        ClassInfo dog = new ClassInfo("Dog", "zoo", ClassKind.CLASS, "Animal", interfaces);

        FieldInfo name = new FieldInfo("name", "String", Visibility.PRIVATE, false, false);
        dog.addField(name);

        MethodInfo bark = new MethodInfo("bark", "void", new ArrayList<>(),
                Visibility.PUBLIC, false, false, false);
        dog.addMethod(bark);

        List<ParameterInfo> feedParameters = new ArrayList<>();
        feedParameters.add(new ParameterInfo("food", "Food"));
        MethodInfo feed = new MethodInfo("feed", "void", feedParameters,
                Visibility.PUBLIC, false, false, false);
        dog.addMethod(feed);

        System.out.println(dog);
        for (FieldInfo field : dog.getFields()) {
            System.out.println(field);
        }
        for (MethodInfo method : dog.getMethods()) {
            System.out.println(method);
        }

        Relationship parent = new Relationship("zoo.Dog", "zoo.Animal", RelationType.INHERITANCE);
        System.out.println(parent);
    }
}
