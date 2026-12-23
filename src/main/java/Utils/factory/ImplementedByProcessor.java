package Utils.factory;

import Utils.WrapperWebElementImpl.WrapperWebElement;
import Utils.annotation.ImplementedBy;

public final class ImplementedByProcessor {

    private ImplementedByProcessor() {
    }

    public static <T> Class<?> getWrapperClass(Class<T> iface) {
        if (iface.isAnnotationPresent(ImplementedBy.class)) {
            ImplementedBy annotation = iface.getAnnotation(ImplementedBy.class);
            Class<?> clazz = annotation.value();
            if (WrapperWebElement.class.isAssignableFrom(clazz)) {
                return clazz;
            }
        }
        throw new UnsupportedOperationException(
                "Apply @ImplementedBy annotation to your interface " + iface.getCanonicalName() + " to extend WrapperWebElement");
    }
}
