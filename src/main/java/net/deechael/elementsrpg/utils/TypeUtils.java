package net.deechael.elementsrpg.utils;

import java.util.Optional;

public final class TypeUtils {

    public static <O, I extends O> O implementationToOriginal(I implementation) {
        return implementation;
    }

    public static <O, I extends O> Optional<O> implementationToOriginal(Optional<I> implementation) {
        return Optional.ofNullable(implementation.orElse(null));
    }

    private TypeUtils() {
    }

}
