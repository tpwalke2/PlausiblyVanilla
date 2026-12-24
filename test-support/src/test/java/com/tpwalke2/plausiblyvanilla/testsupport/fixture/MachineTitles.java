package com.tpwalke2.plausiblyvanilla.testsupport.fixture;

/** Classes for {@code TranslationKeysTest}: own keys, a vanilla key, and look-alikes that are not keys. */
public final class MachineTitles {
    private static final String MOD_ID = "mymod";
    private static final String KILN = "container." + MOD_ID + ".kiln";

    private MachineTitles() {}

    public static String[] titles() {
        return new String[] {KILN, "container.crafting", "com.example.mymod.Kiln", "see container.mymod.kiln", MOD_ID};
    }

    public static final class Nested {
        private Nested() {}

        public static String hint() {
            return "gui.mymod.kiln/hint_2";
        }
    }
}
