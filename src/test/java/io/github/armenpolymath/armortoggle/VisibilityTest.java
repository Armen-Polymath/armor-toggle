package io.github.armenpolymath.armortoggle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Set;

import static io.github.armenpolymath.armortoggle.Mode.*;
import static io.github.armenpolymath.armortoggle.Visibility.Piece;
import static org.junit.jupiter.api.Assertions.*;

class VisibilityTest {
    @TempDir Path temp;

    @Test
    void cycleAndIndependentToggles() {
        Mode current = Visibility.DEFAULT.mode();
        for (Mode mode : new Mode[]{SHOW_ALL, HIDE_SELF, HIDE_OTHERS, HIDE_ALL}) {
            assertEquals(mode, current);
            assertNotEquals(mode.hides(true), mode.toggleSelf().hides(true));
            assertEquals(mode.hides(false), mode.toggleSelf().hides(false));
            assertNotEquals(mode.hides(false), mode.toggleOthers().hides(false));
            assertEquals(mode.hides(true), mode.toggleOthers().hides(true));
            assertEquals(mode, mode.toggleSelf().toggleSelf());
            assertEquals(mode, mode.toggleOthers().toggleOthers());
            current = mode.next();
        }
        assertEquals(SHOW_ALL, current);
    }

    @Test
    void allSlotSelectionsAndModesSurviveReload() {
        Path path = temp.resolve("config/armor_toggle.json");
        var file = new ConfigFile(path);
        assertEquals(Visibility.DEFAULT, file.load());
        assertTrue(Files.isRegularFile(path));
        for (int mask = 0; mask < 16; mask++) {
            Visibility selected = Visibility.DEFAULT;
            var expected = EnumSet.noneOf(Piece.class);
            for (Piece piece : Piece.values()) {
                boolean included = (mask & (1 << piece.ordinal())) != 0;
                if (included) expected.add(piece);
                selected = selected.withSlot(piece, included);
            }
            for (boolean wings : new boolean[]{true, false}) {
                for (Mode mode : Mode.values()) {
                    var value = selected.withMode(mode).withElytraHidden(wings);
                    assertEquals(mode == HIDE_SELF || mode == HIDE_ALL ? expected : Set.of(), value.hiddenSlots(true));
                    assertEquals(mode == HIDE_OTHERS || mode == HIDE_ALL ? expected : Set.of(), value.hiddenSlots(false));
                    assertEquals(wings, value.hideElytra());
                    file.save(value);
                    assertEquals(value, new ConfigFile(path).load());
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "null", "{", "{}", "{\"mode\":\"HIDE_ALL\"}",
            "{\"mode\":\"TYPO\",\"slots\":[]}", "{\"mode\":\"HIDE_SELF\",\"slots\":[\"TYPO\"]}"})
    void malformedFilesArePreserved(String invalid) throws IOException {
        Path path = temp.resolve("armor_toggle.json");
        Files.writeString(path, invalid);
        assertEquals(Visibility.DEFAULT, new ConfigFile(path).load());
        try (var files = Files.list(temp)) {
            var backup = files.filter(p -> !p.equals(path)).findFirst().orElseThrow();
            assertEquals(invalid, Files.readString(backup));
        }
        assertEquals(Visibility.DEFAULT, new ConfigFile(path).load());
    }
}
