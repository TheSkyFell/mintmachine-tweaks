package net.frostytrix.fletcherstrestle.component;

import java.util.Optional;

/** Fletcher's Trestle 1.21.1-2.10.1 */
public record BowAssembly(String limbMaterial, Optional<String> secondLimb, String riserMaterial, String stringMaterial, float tuning) {
    public BowAssembly withTuning(float tuning) {
        throw new UnsupportedOperationException();
    }
}
