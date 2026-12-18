package br.com.petrickfaria.stackpack.compat;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.nio.file.NoSuchFileException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ArcaneSortCompatibilityTest {
    private static final Set<String> STORAGE = Set.of("capacity");

    @Test
    void versionAndVisualChangesKeepTheStorageContract() {
        var original = inventory("1.0.6", Opcodes.ICONST_1);
        var visualUpdate = inventory("1.0.12", Opcodes.ICONST_1);
        visualUpdate.methods.add(method("render", "()I", Opcodes.ICONST_2));

        assertEquals(ArcaneSortCompatibility.fingerprint(original, STORAGE),
            ArcaneSortCompatibility.fingerprint(visualUpdate, STORAGE));
    }

    @Test
    void changedStorageSignatureOrCapacityInvalidatesTheContract() {
        var original = inventory("1.0.6", Opcodes.ICONST_1);
        var newCapacity = inventory("1.0.6", Opcodes.ICONST_2);
        var newSignature = inventory("1.0.6", Opcodes.ICONST_1);
        newSignature.methods.get(0).desc = "(I)I";

        var fingerprint = ArcaneSortCompatibility.fingerprint(original, STORAGE);
        assertNotEquals(fingerprint, ArcaneSortCompatibility.fingerprint(newCapacity, STORAGE));
        assertNotEquals(fingerprint, ArcaneSortCompatibility.fingerprint(newSignature, STORAGE));
    }

    @Test
    void missingOrUnrecognizableClassFilesDisableTheAdapter() {
        assertFalse(ArcaneSortCompatibility.supports(name -> { throw new NoSuchFileException(name); }));
        assertFalse(ArcaneSortCompatibility.supports(name -> new byte[0]));
    }

    private static ClassNode inventory(String version, int capacity) {
        var node = new ClassNode();
        node.access = Opcodes.ACC_PUBLIC;
        node.name = "ExampleStorage";
        node.superName = "java/lang/Object";
        node.sourceFile = "ExampleStorage-" + version + ".java";
        node.methods.add(method("capacity", "()I", capacity));
        return node;
    }

    private static MethodNode method(String name, String descriptor, int result) {
        var method = new MethodNode(Opcodes.ACC_PUBLIC, name, descriptor, null, null);
        method.instructions.add(new InsnNode(result));
        method.instructions.add(new InsnNode(Opcodes.IRETURN));
        method.maxStack = 1;
        method.maxLocals = 1;
        return method;
    }
}
