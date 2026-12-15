package br.com.petrickfaria.stackpack.client;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SortButtonMixinLinkageTest {
    @Test
    void renderCodeDoesNotLinkToRegisteredMixinClasses() throws IOException {
        assertNoMixinReferences("SortButtonEvents");
        assertNoMixinReferences("SortButtonEvents$SortButton");
    }

    private static void assertNoMixinReferences(String className) throws IOException {
        try (var bytecode = SortButtonMixinLinkageTest.class.getResourceAsStream(className + ".class")) {
            assertNotNull(bytecode, className);
            var verifier = new ClassRemapper(new ClassWriter(0), new Remapper() {
                @Override
                public String map(String name) {
                    assertFalse(name.startsWith("br/com/petrickfaria/stackpack/mixin/"),
                        () -> className + " links directly to the Mixin " + name);
                    return name;
                }
            });
            new ClassReader(bytecode).accept(verifier, 0);
        }
    }
}
