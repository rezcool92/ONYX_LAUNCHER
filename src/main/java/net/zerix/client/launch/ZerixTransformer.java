package net.zerix.client.launch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import net.minecraft.launchwrapper.IClassTransformer;

/**
 * Adds small, version-specific callbacks to Minecraft 1.8.9.
 * The callbacks are isolated from Minecraft classes so the client can compile
 * without redistributing Mojang or OptiFine classes.
 */
public final class ZerixTransformer implements IClassTransformer {
    private static final String RUNTIME = "net/zerix/client/launch/ZerixRuntime";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;
        String target = transformedName == null ? name : transformedName;
        boolean minecraft = "net.minecraft.client.Minecraft".equals(target) || "ave".equals(name);
        boolean inGameGui = "net.minecraft.client.gui.GuiIngame".equals(target) || "avo".equals(name);
        if (!minecraft && !inGameGui) return basicClass;

        try {
            ClassNode node = new ClassNode();
            new ClassReader(basicClass).accept(node, 0);
            boolean changed = false;
            for (MethodNode method : node.methods) {
                if (minecraft && isTickMethod(method)) {
                    changed |= inject(method, "onTick");
                } else if (inGameGui && isOverlayMethod(method)) {
                    changed |= inject(method, "onRender");
                }
            }
            if (!changed) return basicClass;
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            return writer.toByteArray();
        } catch (Throwable error) {
            System.err.println("[ZERIX] Transformer skipped " + target + ": " + error);
            return basicClass;
        }
    }

    private boolean isTickMethod(MethodNode method) {
        return "()V".equals(method.desc)
            && ("runTick".equals(method.name) || "s".equals(method.name));
    }

    private boolean isOverlayMethod(MethodNode method) {
        return "(F)V".equals(method.desc)
            && ("renderGameOverlay".equals(method.name) || "a".equals(method.name));
    }

    private boolean inject(MethodNode method, String callback) {
        for (AbstractInsnNode instruction = method.instructions.getFirst();
             instruction != null; instruction = instruction.getNext()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.owner.equals(RUNTIME) && call.name.equals(callback)) return false;
            }
        }
        InsnList hook = new InsnList();
        hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
        hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, RUNTIME, callback,
            "(Ljava/lang/Object;)V", false));
        method.instructions.insert(hook);
        return true;
    }
}
