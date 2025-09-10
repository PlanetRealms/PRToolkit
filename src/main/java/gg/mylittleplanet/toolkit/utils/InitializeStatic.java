package gg.mylittleplanet.toolkit.utils;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

/**
 * Utility class to initialize static fields of a class
 */
@UtilityClass
public class InitializeStatic {

    /**
     * Initializes all static fields of the given class and its subclasses
     *
     * @param clazz Class to initialize
     */
    public static void initializeAll(@NotNull Class<?> clazz) {
        initialize(clazz);

        // Initialize static subclasses
        Class<?>[] subclasses = clazz.getDeclaredClasses();
        for (Class<?> subclass : subclasses) {
            initializeAll(subclass);
        }
    }

    /**
     * Initializes all static fields of the given class and invokes its no-args constructor
     *
     * @param clazz Class to initialize
     * @see #initializeAll(Class)
     */
    @SneakyThrows
    public static void initialize(@NotNull Class<?> clazz) {
        // Load the class to initialize static fields
        Class.forName(clazz.getName());

        // Invoke the no-args constructor
        try {
            clazz.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Class doesn't have a no-args constructor, just continue
        } catch (Exception e) {
            // Wrap other exceptions in runtime exception
            throw new RuntimeException("Failed to invoke no-args constructor for " + clazz.getName(), e);
        }
    }
}