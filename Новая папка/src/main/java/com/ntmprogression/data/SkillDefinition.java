package com.ntmprogression.data;

import java.util.ArrayList;
import java.util.List;

public class SkillDefinition {
    public String id;
    public String title;
    public String branch = "general";
    public String description = "";
    public int x = 0;
    public int y = 0;
    public int cost = 1;
    public String icon = "minecraft:nether_star";
    public List<String> prerequisites = new ArrayList<>();
    public String effectType = "MAX_HEALTH";
    public double effectValue = 2.0;
}
