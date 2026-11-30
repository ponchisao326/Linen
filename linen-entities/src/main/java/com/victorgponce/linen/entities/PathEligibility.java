package com.victorgponce.linen.entities;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

public final class PathEligibility {

    private final Class<?> navigation;
    private final Class<?> pathFinder;
    private final Class<?> evaluator;
    private final Class<?> mobBase;
    private final String vanillaPrefix;
    private final String vanillaNamespace;
    private final Set<String> hookMethods;
    private final List<Class<?>> excludedMobs;
    private final ClassValue<Boolean> mobClasses = new ClassValue<>() {

        @Override
        protected Boolean computeValue(Class<?> type) {
            return acceptsMobClass(type);
        }
    };

    public PathEligibility(Class<?> navigation, Class<?> pathFinder, Class<?> evaluator, Class<?> mobBase, String vanillaPrefix, String vanillaNamespace, Set<String> hookMethods, List<Class<?>> excludedMobs) {
        this.navigation = navigation;
        this.pathFinder = pathFinder;
        this.evaluator = evaluator;
        this.mobBase = mobBase;
        this.vanillaPrefix = vanillaPrefix;
        this.vanillaNamespace = vanillaNamespace;
        this.hookMethods = Set.copyOf(hookMethods);
        this.excludedMobs = List.copyOf(excludedMobs);
    }

    public boolean accepts(Class<?> navigation, Class<?> pathFinder, Class<?> evaluator, Class<?> mob, int targets) {
        return targets == 1 && navigation == this.navigation && pathFinder == this.pathFinder && evaluator == this.evaluator && this.mobClasses.get(mob);
    }

    public boolean acceptsNamespace(String namespace) {
        return this.vanillaNamespace.equals(namespace);
    }

    private boolean acceptsMobClass(Class<?> type) {
        if (!type.getName().startsWith(this.vanillaPrefix) || !this.mobBase.isAssignableFrom(type)) {
            return false;
        }
        for (Class<?> excluded : this.excludedMobs) {
            if (excluded.isAssignableFrom(type)) {
                return false;
            }
        }
        for (Class<?> current = type; current != this.mobBase; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (this.hookMethods.contains(method.getName())) {
                    return false;
                }
            }
        }
        return true;
    }
}
