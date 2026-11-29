package com.umlviz.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MethodInfoTest {

    private MethodInfo feed() {
        return new MethodInfo("feed", "void", List.of(new ParameterInfo("food", "Food")),
                Visibility.PUBLIC, false, false, false);
    }

    @Test
    void toStringShowsParametersAndReturnType() {
        assertEquals("+ feed(food : Food) : void", feed().toString());
    }

    @Test
    void constructorsHaveNoReturnTypeInTheirText() {
        MethodInfo constructor = new MethodInfo("Dog", "", List.of(), Visibility.PUBLIC, false, false, true);
        assertEquals("+ Dog()", constructor.toString());
    }

    @Test
    void parameterListCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class,
                () -> feed().getParameters().add(new ParameterInfo("x", "int")));
    }

    @Test
    void changingTheOriginalListDoesNotAffectTheMethod() {
        List<ParameterInfo> params = new ArrayList<>();
        params.add(new ParameterInfo("a", "int"));
        MethodInfo method = new MethodInfo("m", "void", params, Visibility.PUBLIC, false, false, false);
        params.add(new ParameterInfo("b", "int"));
        assertEquals(1, method.getParameters().size());
    }
}
