package com.dubaichocolate.craft.dungeon;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reglas puras para exportar una zona construida como plantilla del mod.
 * El comando las usa antes de capturar la zona y guardar el archivo NBT.
 */
public final class TemplateExportRules {
    public static final int MAX_SIDE = 128;
    public static final int MAX_VOLUME = 1_000_000;
    public static final String TEMPLATE_NAMESPACE = "dubaichocolate_craft";

    private static final Pattern NAME = Pattern.compile("^[a-z0-9_]{1,64}$");

    private TemplateExportRules() {
    }

    /** Errores de forma del nombre de familia; una lista vacía significa que vale. */
    public static List<String> validateName(String name) {
        List<String> errors = new ArrayList<>();
        if (name == null || name.isBlank()) {
            errors.add("El nombre de la familia no puede estar vacío");
            return errors;
        }
        if (!NAME.matcher(name).matches()) {
            errors.add("El nombre de la familia solo puede usar minúsculas, números y guion bajo (máximo 64 caracteres)");
            return errors;
        }
        if (DungeonFamilies.find(name).isPresent() || "campamento".equals(name)) {
            errors.add("El nombre '" + name + "' ya es una familia del mod");
        }
        return errors;
    }

    /** Errores de tamaño de la zona; una lista vacía significa que vale. */
    public static List<String> validateRegion(int sizeX, int sizeY, int sizeZ) {
        List<String> errors = new ArrayList<>();
        if (sizeX < 1 || sizeY < 1 || sizeZ < 1) {
            errors.add("La zona debe tener al menos un bloque en cada eje");
            return errors;
        }
        if (sizeX > MAX_SIDE || sizeY > MAX_SIDE || sizeZ > MAX_SIDE) {
            errors.add("La zona mide " + sizeX + " x " + sizeY + " x " + sizeZ
                    + " y el m\u00e1ximo por lado es " + MAX_SIDE);
        }
        long volume = (long) sizeX * sizeY * sizeZ;
        if (volume > MAX_VOLUME) {
            errors.add("La zona tiene " + volume + " bloques y el m\u00e1ximo es " + MAX_VOLUME);
        }
        return errors;
    }

    /** Id de plantilla que corresponde a una familia exportada: {@code dubaichocolate_craft:<familia>/start}. */
    public static String templateId(String family) {
        return TEMPLATE_NAMESPACE + ":" + family + "/start";
    }
}
