package com.ntmprogression.data;

import java.util.ArrayList;
import java.util.List;

public class QuestDefinition {
    public String id;
    public String title;
    public String branch = "foundations";
    public String description = "";
    public int x = 0;
    public int y = 0;
    public String icon = "minecraft:book";
    public List<String> prerequisites = new ArrayList<>();
    public List<TaskDef> tasks = new ArrayList<>();
    public RewardDef rewards = new RewardDef();

    public static class TaskDef {
        public String type = "ITEM_HAVE";
        public String target = "";
        public int amount = 1;
        public boolean consume = false;
        public String label = "";
    }

    public static class RewardDef {
        public int skillPoints = 1;
        public int xpLevels = 0;
        public List<ItemReward> items = new ArrayList<>();
    }

    public static class ItemReward {
        public String item = "";
        public int count = 1;
        public int meta = 0;
    }
}
