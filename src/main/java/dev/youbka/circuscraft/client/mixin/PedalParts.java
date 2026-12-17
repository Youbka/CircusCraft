package dev.youbka.circuscraft.client.mixin;
import java.util.WeakHashMap;
import net.minecraft.client.model.geom.ModelPart;
public final class PedalParts {
    private static final WeakHashMap<ModelPart, ModelPart> PARTS = new WeakHashMap<>();
    public static void replace(ModelPart original, ModelPart replacement) {
        if (replacement == null) PARTS.remove(original); else PARTS.put(original, replacement);
    }
    public static ModelPart get(ModelPart original) { return PARTS.get(original); }
}
