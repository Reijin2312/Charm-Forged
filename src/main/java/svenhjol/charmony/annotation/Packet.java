package svenhjol.charmony.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import svenhjol.charmony.enums.PacketDirection;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Packet {
   String id() default "";

   String description() default "";

   PacketDirection direction();
}
