package com.foodloop.config;

import com.foodloop.entity.Role;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Put this on a controller method (or a whole controller) to protect it.
 *   @RequireRole                 -> any logged-in user
 *   @RequireRole(Role.DONOR)     -> only donors
 *   @RequireRole({Role.NGO, Role.ADMIN}) -> NGOs and admins
 * Methods without this annotation are public.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    Role[] value() default {};
}
