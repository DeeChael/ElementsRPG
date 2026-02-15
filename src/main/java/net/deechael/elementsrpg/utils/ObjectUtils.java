package net.deechael.elementsrpg.utils;

public final class ObjectUtils {

    public static boolean allNull(Object... objs) {
        for (Object obj : objs) {
            if (obj != null)
                return false;
        }
        return true;
    }

    private ObjectUtils() {
    }

}
