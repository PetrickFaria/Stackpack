package br.com.petrickfaria.stackpack.compat;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;

public final class ArcaneSortCompatibility {
    private static final String PACKAGE = "br/com/petrick/bausarcanos/";
    private static final String SCREEN_BASE = "net/minecraft/client/gui/screens/inventory/AbstractContainerScreen";

    // The sorter writes straight to the backing store. Check its layout, ownership and capacity
    // rules as well as the shadow signatures so a semantic change can fail closed.
    private static final List<Contract> STORAGE = List.of(
        new Contract("ArcaneMenu", Set.of("pos", "playerInv", "chest", "dummy", "data", "scroll", "viewport",
            "<init>", "client", "tier", "channel", "visibleRows", "storage",
            "m_6875_", "m_38946_", "m_6366_"), "67b69e4225584260a6b74c76f350ef6179d8b0063c1161169a43d657f538b0ee"),
        new Contract("ArcaneMenu$1", Set.of(), "2e1c4421821b206693cff79e86d118e1bef272bac7ab635c97f1d4575ef3b573"),
        new Contract("ArcaneMenu$ViewSlot", Set.of(), "cf6c52862dd0b5ee3648efaf6225adad7a5c288aee727e07140a89ea42f8a66e"),
        new Contract("ArcaneChest", Set.of("local", "channel", "handler", "<init>", "tier",
            "m_7208_", "m_183515_", "m_142466_", "getCapability", "invalidateCaps", "reviveCaps",
            "lambda$new$0", "lambda$new$1", "lambda$reviveCaps$2"), "58a2c3ffd46403e3b177e88654da0f7f6f4f366b4c23a0c6371997cf8bb81f07"),
        new Contract("ArcaneChest$1", Set.of(), "0d7fa0991fd0b1346fa493fe9536f76dc91e122f63cb0ac1dfd174f13d6c1edb"),
        new Contract("ArcaneChest$2", Set.of(), "043406e556dbcb65d73b7e17c01799ad4ba6ce83491187943bd74a00949f479c"),
        new Contract("EnderStorage", Set.of(), "8066673704d2900bc6447604bb3de1cef145465c662a27c1a499760cacc99a5d"),
        new Contract("Tier", Set.of("rows", "ENDER", "<init>", "<clinit>", "$values", "capacity"), "17223754851a00fcbabfe8a274e07634dbe354ce2e151bcfb3e2385fd79717ce")
    );
    private static final List<Contract> SLOT_LAYOUT = List.of(
        new Contract("ArcaneScreen", Set.of("geometry", "m_7286_", "TEX"),
            "8b907a4b399220e5f6e298ccbb910f62994e1be719361c4f794a8666e42d5ef2"),
        new Contract("ArcaneMenu", Set.of("layout", "inventoryY", "height"),
            "0f3a59d6e459151b3992aa1991adb5ded66be8b458d99cb40b94b328aff09316")
    );

    private ArcaneSortCompatibility() {}

    public static boolean supportsInstalled() {
        var files = arcaneFiles();
        return files != null && supports(files);
    }

    static boolean needsSlotAlignment() {
        var files = arcaneFiles();
        try {
            // Apply the offset only while the upstream screen still draws the affected layout.
            return files != null && supports(files) && matches(files, SLOT_LAYOUT);
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException invalidClass) {
            return false;
        }
    }

    private static ClassFiles arcaneFiles() {
        var arcane = FMLLoader.getCurrent().getLoadingModList().getModFileById("bausarcanos");
        return arcane == null ? null : name -> {
            var resource = arcane.getFile().getContents().get(PACKAGE + name + ".class");
            if (resource == null) {
                throw new IOException("Missing Arcane Chests class: " + name);
            }
            try (var input = resource.open()) {
                return input.readAllBytes();
            }
        };
    }

    static boolean supports(ClassFiles files) {
        try {
            var screen = read(files, "ArcaneScreen");
            if (!SCREEN_BASE.equals(screen.superName) || screen.methods.stream().noneMatch(method ->
                method.name.equals("<init>") && method.desc.startsWith("(L" + PACKAGE + "ArcaneMenu;"))) {
                return false;
            }
            return matches(files, STORAGE);
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException invalidClass) {
            return false;
        }
    }

    private static boolean matches(ClassFiles files, List<Contract> contracts) throws IOException {
        for (var contract : contracts) {
            if (!contract.digest.equals(fingerprint(read(files, contract.name), contract.members))) {
                return false;
            }
        }
        return true;
    }

    private static ClassNode read(ClassFiles files, String name) throws IOException {
        var node = new ClassNode();
        new ClassReader(files.read(name)).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        if (!node.name.equals(PACKAGE + name)) {
            throw new IOException("Unexpected class name: " + node.name);
        }
        return node;
    }

    static String fingerprint(ClassNode node, Set<String> members) {
        // ASM rebuilds the constant pool from just the selected members. Debug tables, class file
        // version, resource entries and unrelated methods do not affect this comparison.
        var writer = new ClassWriter(0);
        writer.visit(Opcodes.V17, node.access, node.name, null, node.superName,
            node.interfaces.toArray(String[]::new));
        node.fields.stream().filter(field -> members.isEmpty() || members.contains(field.name))
            .sorted(Comparator.comparing((FieldNode field) -> field.name).thenComparing(field -> field.desc))
            .forEach(field -> field.accept(writer));
        node.methods.stream().filter(method -> members.isEmpty() || members.contains(method.name))
            .sorted(Comparator.comparing((MethodNode method) -> method.name).thenComparing(method -> method.desc))
            .forEach(method -> method.accept(writer));
        writer.visitEnd();
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(writer.toByteArray()));
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    @FunctionalInterface
    interface ClassFiles {
        byte[] read(String className) throws IOException;
    }

    private record Contract(String name, Set<String> members, String digest) {}
}
