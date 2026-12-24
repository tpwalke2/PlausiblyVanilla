package com.tpwalke2.plausiblyvanilla.testsupport;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.StringEntry;
import java.net.URI;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Finds the translation keys a mod's compiled classes use, such as menu titles. */
public final class TranslationKeys {
    private TranslationKeys() {}

    /**
     * String constants shaped {@code <type>.<modId>.<name>} in classes under {@code rootPackage}. A key built at
     * runtime from non-constant parts is not found.
     */
    public static Set<String> inCode(String rootPackage, String modId) {
        Pattern ownKey = Pattern.compile("[a-z_]+\\." + Pattern.quote(modId) + "\\.[a-z0-9_./-]+");
        Set<String> keys = new TreeSet<>();
        for (JavaClass type : new ClassFileImporter().importPackages(rootPackage)) {
            type.getSource().ifPresent(source -> {
                for (PoolEntry entry : ClassFile.of().parse(bytes(source.getUri())).constantPool()) {
                    if (entry instanceof StringEntry string && ownKey.matcher(string.stringValue()).matches()) {
                        keys.add(string.stringValue());
                    }
                }
            });
        }
        return keys;
    }

    private static byte[] bytes(URI classFile) {
        try (InputStream in = classFile.toURL().openStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
