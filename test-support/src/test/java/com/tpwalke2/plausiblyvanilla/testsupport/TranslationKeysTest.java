package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tpwalke2.plausiblyvanilla.testsupport.fixture.MachineTitles;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TranslationKeysTest {
    @Test
    void findsOwnKeysInEveryClassAndNothingElse() {
        assertEquals(Set.of("container.mymod.kiln", "gui.mymod.kiln/hint_2"),
                TranslationKeys.inCode(MachineTitles.class.getPackageName(), "mymod"));
    }
}
