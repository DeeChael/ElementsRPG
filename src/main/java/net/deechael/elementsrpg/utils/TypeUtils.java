package net.deechael.elementsrpg.utils;

public final class TypeUtils {

    public static <O, I extends O> O implementationToOriginal(I implementation) {
        return implementation;
    }

    private TypeUtils() {
    }

}
