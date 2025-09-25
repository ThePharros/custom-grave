package com.customgrave;

import lombok.Getter;

@Getter
public enum GraveType {
    NONE("None", -1),
    DEFAULT("Default", 40589),
    ANGEL("Angel", 40590),
    SMALL("Small", 1367),
    LARGE("Large", 1363),
    LARGE_BASE("Large (base)", 1370),
    LARGE_BASE_DARK("Large (base, dark)", 35289),
    CROSS("Cross", 1368),
    MARKER("Marker", 1366),
    BASIC("Basic", 1369),
    LONG_GRAY("Long (gray)", 30519),
    //LONG_OLIVE("Long (olive)", 14668), //RECOLORED IN CACHE
    GRAVEDIGGER_A("Gravedigger A", 13378),
    GRAVEDIGGER_B("Gravedigger B", 13379),
    GRAVEDIGGER_C("Gravedigger C", 13380),
    WILD_A("Wild A", 14665),
    WILD_B("Wild B", 14666),
    WILD_C("Wild C", 14667),
    WILD_D("Wild D", 14668),
    MEIYER_LAB_CROSS("Meiyer lab cross", 39807),
    //MEIYER_LAB_B("Meiyer lab B", 14667), //RECOLORED IN CACHE
    ICYENE_A("Icyene A", 40395),
    ICYENE_B("Icyene B", 40399),
    ICYENE_C("Icyene C", 40407),
    ICYENE_D("Icyene D", 40416),
    ICYENE_E("Icyene E", 40409),
    SOUL_WARS_A("Soul Wars A", 41299, 41282),
    SOUL_WARS_B("Soul Wars B", 41315, 41308),
    SOUL_WARS_C("Soul Wars C", 41288, 41302),
    SOUL_WARS_D("Soul Wars D", 41280),
    SOUL_WARS_E("Soul Wars E", 41299, 41301),
    SOUL_WARS_F("Soul Wars F", 41288, 41287),
    AUBURNVALE_LONE_GRAVE("Lone grave", 42459),
    FENKENSTRAIN("Fenkenstrain", 5165),
    ARCEUUS_LONG("Arceuus long", 30498),
    GUY("Guy's", 2218),
    JARVIS("Jarvis's", 34100),
    BOB("Bob's", 34822),
    OLAF("Olaf's", 24096);

    private final String name;
    private final int[] modelIds;

    GraveType(String name, int... modelIds)
    {
        this.name = name;
        this.modelIds = modelIds;
    }

    @Override
    public String toString()
    {
        return name;
    }
}
