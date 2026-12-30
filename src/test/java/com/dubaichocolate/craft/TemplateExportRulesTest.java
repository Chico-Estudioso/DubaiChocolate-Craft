package com.dubaichocolate.craft;

import com.dubaichocolate.craft.dungeon.DungeonFamilies;
import com.dubaichocolate.craft.dungeon.TemplateExportRules;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemplateExportRulesTest {
    @Test
    void aceptaUnNombreNuevoDeFamilia() {
        assertTrue(TemplateExportRules.validateName("mi_dungeon").isEmpty());
        assertTrue(TemplateExportRules.validateName("dungeon_2").isEmpty());
    }

    @Test
    void rechazaNombresConMayusculasEspaciosOVacios() {
        assertFalse(TemplateExportRules.validateName("MiDungeon").isEmpty());
        assertFalse(TemplateExportRules.validateName("mi dungeon").isEmpty());
        assertFalse(TemplateExportRules.validateName("mi-dungeon").isEmpty());
        assertFalse(TemplateExportRules.validateName("").isEmpty());
        assertFalse(TemplateExportRules.validateName(null).isEmpty());
        assertFalse(TemplateExportRules.validateName("a".repeat(65)).isEmpty());
    }

    @Test
    void rechazaFamiliasYaExistentesYElCampamento() {
        assertFalse(TemplateExportRules.validateName("bastion_alba").isEmpty());
        assertFalse(TemplateExportRules.validateName("campamento").isEmpty());
    }

    @Test
    void aceptaUnaZonaDentroDeLosLimites() {
        assertTrue(TemplateExportRules.validateRegion(1, 1, 1).isEmpty());
        assertTrue(TemplateExportRules.validateRegion(33, 13, 45).isEmpty());
        assertTrue(TemplateExportRules.validateRegion(128, 128, 61).isEmpty());
    }

    @Test
    void rechazaZonasDemasiadoGrandesOVacias() {
        assertFalse(TemplateExportRules.validateRegion(129, 1, 1).isEmpty());
        assertFalse(TemplateExportRules.validateRegion(1, 129, 1).isEmpty());
        assertFalse(TemplateExportRules.validateRegion(1, 1, 129).isEmpty());
        assertFalse(TemplateExportRules.validateRegion(101, 100, 100).isEmpty());
        assertFalse(TemplateExportRules.validateRegion(0, 1, 1).isEmpty());
    }

    @Test
    void elIdDePlantillaCoincideConElDeLasFamilias() {
        for (DungeonFamilies.Family family : DungeonFamilies.all()) {
            assertEquals(family.templateId(), TemplateExportRules.templateId(family.id()));
        }
    }

    @Test
    void validaElVolumenMaximo() {
        List<String> errors = TemplateExportRules.validateRegion(TemplateExportRules.MAX_SIDE,
                TemplateExportRules.MAX_SIDE, TemplateExportRules.MAX_SIDE);
        assertFalse(errors.isEmpty());
    }
}
