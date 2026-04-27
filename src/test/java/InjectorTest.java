import com.ecsclown.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.FileWriter;
import java.io.IOException;

class InjectorTest {

    private Injector injector;

    @BeforeEach
    void setUp() throws IOException {
        try (FileWriter writer = new FileWriter("injector.properties")) {
            writer.write("SomeInterface=SomeImpl\n");
            writer.write("SomeOtherInterface=SODoer\n");
        }
        injector = new Injector();
    }

    @Test
    void shouldInjectDependenciesAndCallMethods() {
        SomeBean bean = injector.inject(new SomeBean());
        assertNotNull(bean);
        bean.foo();
    }

    @Test
    void shouldInjectDifferentImplementation() throws IOException {
        try (FileWriter writer = new FileWriter("injector.properties")) {
            writer.write("SomeInterface=OtherImpl\n");
            writer.write("SomeOtherInterface=SODoer\n");
        }
        injector = new Injector();

        SomeBean bean = injector.inject(new SomeBean());
        bean.foo();
    }

    @Test
    void shouldThrowExceptionWhenNoImplementationFound() throws IOException {
        try (FileWriter writer = new FileWriter("injector.properties")) {
            writer.write("SomeOtherInterface=SODoer\n"); // без SomeInterface
        }
        injector = new Injector();

        SomeBean bean = new SomeBean();
        assertThrows(RuntimeException.class, () -> injector.inject(bean));
    }
}

interface SomeInterface {
    void doSomething();
}

interface SomeOtherInterface {
    void doSomeOther();
}

class SomeImpl implements SomeInterface {
    public void doSomething() {
        System.out.print("A");
    }
}

class OtherImpl implements SomeInterface {
    public void doSomething() {
        System.out.print("B");
    }
}

class SODoer implements SomeOtherInterface {
    public void doSomeOther() {
        System.out.print("C");
    }
}

class SomeBean {
    @AutoInjectable
    private SomeInterface field1;

    @AutoInjectable
    private SomeOtherInterface field2;

    public void foo() {
        field1.doSomething();
        field2.doSomeOther();
    }
}