package com.dubaichocolate.craft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dubaichocolate.craft.dungeon.ArenaGeometry;
import com.dubaichocolate.craft.dungeon.WardenRules;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class WardenRulesTest {
    @Test
    void laFaseDosEmpiezaEnLaMitadDeVida() {
        assertEquals(1, WardenRules.phaseFor(120.0F, 120.0F));
        assertEquals(1, WardenRules.phaseFor(60.5F, 120.0F));
        assertEquals(2, WardenRules.phaseFor(60.0F, 120.0F));
        assertEquals(2, WardenRules.phaseFor(1.0F, 120.0F));
    }

    @Test
    void laArenaSeReiniciaTrasDiezSegundosSinJugadores() {
        assertFalse(WardenRules.shouldReset(199));
        assertTrue(WardenRules.shouldReset(200));
        assertTrue(WardenRules.shouldReset(400));
    }

    @Test
    void losGuardiasInvocadosTienenTope() {
        assertTrue(WardenRules.canSummon(0));
        assertTrue(WardenRules.canSummon(1));
        assertFalse(WardenRules.canSummon(2));
    }

    @Test
    void losLimitesDeLaArenaSonUnRectanguloAlrededorDelJefe() {
        assertTrue(ArenaGeometry.isInside(0, 0, 0, 0));
        assertTrue(ArenaGeometry.isInside(ArenaGeometry.HALF_X, ArenaGeometry.HALF_Z, 0, 0));
        assertTrue(ArenaGeometry.isInside(-ArenaGeometry.HALF_X, -ArenaGeometry.HALF_Z, 0, 0));
        assertFalse(ArenaGeometry.isInside(ArenaGeometry.HALF_X + 1, 0, 0, 0));
        assertFalse(ArenaGeometry.isInside(0, -ArenaGeometry.HALF_Z - 1, 0, 0));
    }

    @Test
    void laPuertaDeLaArenaSeDetectaEnElMuroSur() {
        Set<BlockPos> air = arenaWithDoor();

        BiPredicate<ArenaGeometry.Column, Integer> isAir = (column, y) ->
                air.contains(new BlockPos(column.x(), y, column.z()));
        Predicate<ArenaGeometry.Column> hasFloor = column -> true;

        List<BlockPos> doorway = ArenaGeometry.findDoorwayBlocks(0, 0, 0, isAir, hasFloor);

        assertEquals(3 * ArenaGeometry.DOOR_HEIGHT, doorway.size());
        for (BlockPos pos : doorway) {
            assertEquals(-ArenaGeometry.HALF_Z, pos.getZ());
            assertTrue(pos.getX() >= -1 && pos.getX() <= 1);
            assertTrue(pos.getY() >= 0 && pos.getY() < ArenaGeometry.DOOR_HEIGHT);
        }
    }

    @Test
    void sinMurosAlrededorNoSeColocanBarreras() {
        BiPredicate<ArenaGeometry.Column, Integer> alwaysAir = (column, y) -> true;
        Predicate<ArenaGeometry.Column> hasFloor = column -> true;

        assertTrue(ArenaGeometry.findDoorwayBlocks(0, 0, 0, alwaysAir, hasFloor).isEmpty());
    }

    private static Set<BlockPos> arenaWithDoor() {
        Set<BlockPos> air = new HashSet<>();
        for (int x = -(ArenaGeometry.HALF_X - 1); x <= ArenaGeometry.HALF_X - 1; x++) {
            for (int z = -(ArenaGeometry.HALF_Z - 1); z <= ArenaGeometry.HALF_Z - 1; z++) {
                for (int y = 0; y <= 5; y++) {
                    air.add(new BlockPos(x, y, z));
                }
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -ArenaGeometry.HALF_Z - 2; z <= -ArenaGeometry.HALF_Z; z++) {
                for (int y = 0; y < ArenaGeometry.DOOR_HEIGHT; y++) {
                    air.add(new BlockPos(x, y, z));
                }
            }
        }
        return air;
    }
}
