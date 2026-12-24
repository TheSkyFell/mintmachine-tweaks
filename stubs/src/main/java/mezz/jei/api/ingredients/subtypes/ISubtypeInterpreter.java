package mezz.jei.api.ingredients.subtypes;

/** Stub of JEI 19.76.1.484 (only the public signatures the mod uses). */
public interface ISubtypeInterpreter<T> {
    Object getSubtypeData(T ingredient, UidContext context);

    @Deprecated
    String getLegacyStringSubtypeInfo(T ingredient, UidContext context);
}
