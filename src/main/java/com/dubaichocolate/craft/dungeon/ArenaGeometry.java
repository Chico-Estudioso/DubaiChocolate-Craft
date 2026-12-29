package com.dubaichocolate.craft.dungeon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;

/**
 * Geometría de la arena de jefe: rectángulo horizontal alrededor del punto de
 * aparición del jefe y detección de huecos en su muro perimetral (la puerta)
 * para cerrarlos con barreras mientras dura la pelea.
 */
public final class ArenaGeometry {
    public static final int HALF_X = 12;
    public static final int HALF_Z = 6;
    public static final int DOOR_HEIGHT = 4;
    /** Fracción mínima del perímetro con muro para considerar la arena cerrada. */
    public static final double MIN_SEALED_FRACTION = 0.75;

    public record Column(int x, int z) {
    }

    public static boolean isInside(int x, int z, int homeX, int homeZ) {
        return Math.abs(x - homeX) <= HALF_X && Math.abs(z - homeZ) <= HALF_Z;
    }

    public static List<Column> borderColumns(int homeX, int homeZ) {
        List<Column> columns = new ArrayList<>();
        int minX = homeX - HALF_X;
        int maxX = homeX + HALF_X;
        int minZ = homeZ - HALF_Z;
        int maxZ = homeZ + HALF_Z;
        for (int x = minX; x <= maxX; x++) {
            columns.add(new Column(x, minZ));
            columns.add(new Column(x, maxZ));
        }
        for (int z = minZ + 1; z < maxZ; z++) {
            columns.add(new Column(minX, z));
            columns.add(new Column(maxX, z));
        }
        return columns;
    }

    /**
     * Devuelve las celdas de la puerta que hay que cerrar. Si el perímetro no
     * tiene muro suficiente (por ejemplo, un jefe invocado en campo abierto),
     * devuelve una lista vacía para no llenar el mundo de barreras.
     */
    public static List<BlockPos> findDoorwayBlocks(int homeX, int feetY, int homeZ,
            BiPredicate<Column, Integer> isAir, Predicate<Column> hasFloor) {
        List<Column> border = borderColumns(homeX, homeZ);
        int sealed = 0;
        for (Column column : border) {
            if (!isAir.test(column, feetY + 1)) {
                sealed++;
            }
        }
        if (border.isEmpty() || sealed < Math.ceil(border.size() * MIN_SEALED_FRACTION)) {
            return List.of();
        }

        int minX = homeX - HALF_X;
        int maxX = homeX + HALF_X;
        int minZ = homeZ - HALF_Z;
        int maxZ = homeZ + HALF_Z;
        List<BlockPos> blocks = new ArrayList<>();
        for (Column column : border) {
            if (!hasFloor.test(column) || !isAir.test(column, feetY) || !isAir.test(column, feetY + 1)) {
                continue;
            }
            boolean onXEdge = column.x() == minX || column.x() == maxX;
            boolean onZEdge = column.z() == minZ || column.z() == maxZ;
            if (onXEdge == onZEdge) {
                // Esquina del muro: no es un hueco de paso.
                continue;
            }
            Column inside;
            Column outside;
            if (onZEdge) {
                int dz = column.z() == minZ ? 1 : -1;
                inside = new Column(column.x(), column.z() + dz);
                outside = new Column(column.x(), column.z() - dz);
            } else {
                int dx = column.x() == minX ? 1 : -1;
                inside = new Column(column.x() + dx, column.z());
                outside = new Column(column.x() - dx, column.z());
            }
            if (!isAir.test(inside, feetY + 1) || !isAir.test(outside, feetY + 1)) {
                continue;
            }
            for (int y = feetY; y < feetY + DOOR_HEIGHT; y++) {
                if (isAir.test(column, y)) {
                    blocks.add(new BlockPos(column.x(), y, column.z()));
                }
            }
        }
        return blocks;
    }

    private ArenaGeometry() {
    }
}
