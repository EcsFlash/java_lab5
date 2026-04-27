package com.ecsclown;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Properties;

/**
 * This class for dependency injection
 * It finds fields marked with @AutoInjectable annotation and injects implementations
 * via configuration in injector.properties file
 */
public class Injector {
    private final Properties properties = new Properties();

    /**
     * Constructor loads configuration from injector.properties file
     * @throws RuntimeException if file not found or cant be read
     */
    public Injector() {
        try (FileInputStream fis = new FileInputStream("injector.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Something wrong with properties file");
        }
    }

    /**
     * This method injects dependencies into object
     * It uses reflection to find all fields annotated with @AutoInjectable
     * reads implementation class name from properties file using interface name as key
     * creates new instance of implementation class and sets it to the field
     *
     * @param <T> type of the object
     * @param obj object to inject dependencies into
     * @return the same object with injected fields
     * @throws RuntimeException if injection fails for any reason
     */
    public <T> T inject(T obj) {
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(AutoInjectable.class)) {
                String interfaceName = field.getType().getName();
                String implClassName = properties.getProperty(interfaceName);

                if (implClassName == null || implClassName.trim().isEmpty()) {
                    throw new RuntimeException("No implementation found for interface: " + interfaceName);
                }

                try {
                    Class<?> implClass = Class.forName(implClassName.trim());
                    var constructor = implClass.getDeclaredConstructor();
                    constructor.setAccessible(true);
                    Object implInstance = constructor.newInstance();

                    field.setAccessible(true);
                    field.set(obj, implInstance);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to inject field " + field.getName() + " of type " + interfaceName, e);
                }
            }
        }
        return obj;
    }
}
