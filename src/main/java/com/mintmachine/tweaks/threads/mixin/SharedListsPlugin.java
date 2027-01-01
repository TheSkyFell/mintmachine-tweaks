package com.mintmachine.tweaks.threads.mixin;

import com.mintmachine.tweaks.threads.SharedListsTable;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Wherever a class of {@link SharedListsTable} fills a field named there, the collection first goes through
 * {@link com.mintmachine.tweaks.threads.SharedLists}. A field that has another name or type in a later version of the
 * mod is left alone and logged.
 */
public final class SharedListsPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("Pack Tweaks");
    private static final String SHARED_LISTS = "com/mintmachine/tweaks/threads/SharedLists";
    private static final String MAP = "Ljava/util/Map;";
    /** The types SharedLists.share takes. */
    private static final Set<String> TYPES = Set.of(
            MAP,
            "Ljava/util/List;",
            "Ljava/util/Set;",
            "Ljava/util/Deque;",
            "Ljava/util/ArrayDeque;",
            "Ljava/util/WeakHashMap;",
            "Lit/unimi/dsi/fastutil/objects/Object2ObjectArrayMap;",
            "Lit/unimi/dsi/fastutil/longs/Long2ObjectOpenHashMap;",
            "Lcom/google/common/collect/Table;",
            "Lcom/google/common/collect/Multimap;");

    @Override
    public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        Map<String, Boolean> fields = SharedListsTable.fields().getOrDefault(target, Map.of());
        fields.forEach((field, deep) -> {
            if (!share(node, field, deep)) {
                LOGGER.warn("[Pack Tweaks] {}.{} isn't there any more or has another type; left as it is for threads",
                        target, field);
            }
        });
    }

    /** False if nothing fills the field, or its type isn't one SharedLists takes. */
    static boolean share(ClassNode node, String field, boolean deep) {
        boolean found = false;
        for (MethodNode method : node.methods) {
            for (AbstractInsnNode step : method.instructions.toArray()) {
                if (step instanceof FieldInsnNode put
                        && (put.getOpcode() == Opcodes.PUTSTATIC || put.getOpcode() == Opcodes.PUTFIELD)
                        && put.name.equals(field)
                        && TYPES.contains(put.desc)) {
                    String name = deep && put.desc.equals(MAP) ? "shareDeep" : "share";
                    method.instructions.insertBefore(put, new MethodInsnNode(
                            Opcodes.INVOKESTATIC, SHARED_LISTS, name, "(" + put.desc + ")" + put.desc, false));
                    found = true;
                }
            }
        }
        return found;
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> ours, Set<String> others) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
