package com.teamsi.cropdoctor.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class CropRegistry {
    private static final List<Crop> CROPS = Collections.unmodifiableList(
            Arrays.asList(new Banana(), new Calamansi(), new Coconut(), new Guava(), new Rice()));

    private CropRegistry() {}

    public static List<Crop> all() { return CROPS; }

    public static Crop find(String name) {
        for (Crop c : CROPS) {
            if (c.getName().equalsIgnoreCase(name)) return c;
        }
        return null;
    }
}