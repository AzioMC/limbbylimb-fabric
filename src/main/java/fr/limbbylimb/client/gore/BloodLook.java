package fr.limbbylimb.client.gore;

import fr.limbbylimb.LimbByLimb;
import fr.limbbylimb.limb.BodyKind;
import net.minecraft.resources.Identifier;

/**
 * What a body bleeds: the textures its wounds ({@link GoreMaterial}'s tiles) and its stains ({@link BloodPicture}'s pictures) are drawn
 * from, laid out alike, and what its skin soaked in it is multiplied by. All made by {@code tools/gore_textures.py}.
 */
public enum BloodLook {
    RED(GoreMaterial.TEXTURE, BloodPicture.TEXTURE, GoreTuning.STAIN_DEEP, GoreTuning.STAIN_LIGHT),
    /** Under a shell: pale flesh, dark green blood. */
    ICHOR(LimbByLimb.id("textures/entity/gore_ichor.png"), LimbByLimb.id("textures/entity/blood_ichor.png"), GoreTuning.ICHOR_DEEP, GoreTuning.ICHOR_LIGHT);

    private final Identifier gore;
    private final Identifier stains;
    private final int soakedDeep;
    private final int soakedLight;

    BloodLook(Identifier gore, Identifier stains, int soakedDeep, int soakedLight) {
        this.gore = gore;
        this.stains = stains;
        this.soakedDeep = soakedDeep;
        this.soakedLight = soakedLight;
    }

    public static BloodLook of(BodyKind kind) {
        return kind == BodyKind.CHITIN ? ICHOR : RED;
    }

    public Identifier gore() {
        return gore;
    }

    Identifier stains() {
        return stains;
    }

    /** RGB, near the tear. */
    int soakedDeep() {
        return soakedDeep;
    }

    /** RGB, at the soak's front. */
    int soakedLight() {
        return soakedLight;
    }
}
