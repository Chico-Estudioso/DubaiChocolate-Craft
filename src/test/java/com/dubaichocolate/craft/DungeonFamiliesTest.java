package com.dubaichocolate.craft;

import com.dubaichocolate.craft.dungeon.DungeonFamilies;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DungeonFamiliesTest {
    @Test
    void findsBastionFamily() {
        var family = DungeonFamilies.find("bastion_alba");
        assertTrue(family.isPresent());
        assertEquals("dubaichocolate_craft:bastion_alba", family.get().structureId());
        assertEquals("dubaichocolate_craft:bastion_alba/start", family.get().templateId());
    }

    @Test
    void findsNestFamily() {
        var family = DungeonFamilies.find("nido_hilandera");
        assertTrue(family.isPresent());
        assertEquals("dubaichocolate_craft:nido_hilandera", family.get().structureId());
        assertEquals("dubaichocolate_craft:nido_hilandera/start", family.get().templateId());
    }

    @Test
    void unknownFamilyIsEmpty() {
        assertTrue(DungeonFamilies.find("otra").isEmpty());
        assertTrue(DungeonFamilies.find(null).isEmpty());
        assertFalse(DungeonFamilies.all().isEmpty());
    }
}
