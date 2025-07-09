package gg.mylittleplanet.toolkit.config;

import java.lang.annotation.*;

/**
 * This annotation is used to mark a class as a holder of {@link ConfigProperty} fields.
 */
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ConfigPropertyClass {
}
