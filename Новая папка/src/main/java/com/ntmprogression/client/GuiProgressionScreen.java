package com.ntmprogression.client;

import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import com.ntmprogression.data.ProgressionRegistry;
import com.ntmprogression.data.QuestDefinition;
import com.ntmprogression.data.SkillDefinition;
import com.ntmprogression.handler.QuestLogic;
import com.ntmprogression.network.NetworkHandler;
import com.ntmprogression.network.PacketClaimQuest;
import com.ntmprogression.network.PacketUnlockSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.List;

public class GuiProgressionScreen extends GuiScreen {
    private static final int NODE_SIZE = 28;
    private static final int PANEL_WIDTH = 175;

    private boolean showSkillsTab = false;
    private int panX = 0;
    private int panY = 0;
    private boolean dragging = false;
    private int lastMouseX = 0;
    private int lastMouseY = 0;

    private String selectedId = "start_survey";
    private GuiButton btnQuests;
    private GuiButton btnSkills;
    private GuiButton btnAction;

    @Override
    public void initGui() {
        buttonList.clear();
        btnQuests = new GuiButton(1, 10, 10, 82, 20, I18n.format("ntmprog.gui.tab.quests"));
        btnSkills = new GuiButton(2, 96, 10, 82, 20, I18n.format("ntmprog.gui.tab.skills"));
        btnAction = new GuiButton(3, this.width - PANEL_WIDTH + 10, this.height - 34, PANEL_WIDTH - 20, 22, I18n.format("ntmprog.gui.claim"));
        buttonList.add(btnQuests);
        buttonList.add(btnSkills);
        buttonList.add(btnAction);
        panX = (this.width - PANEL_WIDTH) / 2 - 20;
        panY = this.height / 2 + 10;
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button == btnQuests) {
            showSkillsTab = false;
            selectedId = ProgressionRegistry.getQuests().isEmpty() ? null : ProgressionRegistry.getQuests().iterator().next().id;
        } else if (button == btnSkills) {
            showSkillsTab = true;
            selectedId = ProgressionRegistry.getSkills().isEmpty() ? null : ProgressionRegistry.getSkills().iterator().next().id;
        } else if (button == btnAction && selectedId != null) {
            if (!showSkillsTab) {
                NetworkHandler.CHANNEL.sendToServer(new PacketClaimQuest(selectedId));
            } else {
                NetworkHandler.CHANNEL.sendToServer(new PacketUnlockSkill(selectedId));
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseX >= this.width - PANEL_WIDTH) return;
        if (mouseButton != 0) return;

        // Hit-test nodes
        if (!showSkillsTab) {
            for (QuestDefinition q : ProgressionRegistry.getQuests()) {
                int nx = panX + q.x - NODE_SIZE / 2;
                int ny = panY + q.y - NODE_SIZE / 2;
                if (mouseX >= nx && mouseX <= nx + NODE_SIZE && mouseY >= ny && mouseY <= ny + NODE_SIZE) {
                    selectedId = q.id;
                    return;
                }
            }
        } else {
            for (SkillDefinition s : ProgressionRegistry.getSkills()) {
                int nx = panX + s.x - NODE_SIZE / 2;
                int ny = panY + s.y - NODE_SIZE / 2;
                if (mouseX >= nx && mouseX <= nx + NODE_SIZE && mouseY >= ny && mouseY <= ny + NODE_SIZE) {
                    selectedId = s.id;
                    return;
                }
            }
        }

        dragging = true;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging) {
            panX += (mouseX - lastMouseX);
            panY += (mouseY - lastMouseY);
            lastMouseX = mouseX;
            lastMouseY = mouseY;
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        dragging = false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        IPlayerProgress cap = CapabilityHandler.get(Minecraft.getMinecraft().player);
        if (cap == null) return;

        // Main graph background
        drawRect(0, 0, this.width - PANEL_WIDTH, this.height, 0xCC12161B);
        drawGrid();

        if (!showSkillsTab) {
            drawQuestGraph(cap);
        } else {
            drawSkillGraph(cap);
        }

        // Right-side inspector panel
        drawInspectorPanel(cap);

        // Header bar SP display
        String spText = I18n.format("ntmprog.gui.sp", cap.getSkillPoints());
        drawString(fontRenderer, spText, 190, 16, 0xFFD966);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawGrid() {
        int step = 32;
        int limitX = this.width - PANEL_WIDTH;
        for (int x = (panX % step); x < limitX; x += step) {
            drawVerticalLine(x, 0, this.height, 0x22FFFFFF);
        }
        for (int y = (panY % step); y < this.height; y += step) {
            drawHorizontalLine(0, limitX, y, 0x22FFFFFF);
        }
    }

    private void drawQuestGraph(IPlayerProgress cap) {
        // Draw edges first
        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            for (String preId : q.prerequisites) {
                QuestDefinition pre = ProgressionRegistry.getQuest(preId);
                if (pre != null) {
                    int color = cap.isQuestClaimed(preId) ? 0xFF4CD964 : 0xFF55606E;
                    drawLine(panX + pre.x, panY + pre.y, panX + q.x, panY + q.y, color);
                }
            }
        }
        // Draw nodes
        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            int cx = panX + q.x;
            int cy = panY + q.y;
            int borderColor;
            if (cap.isQuestClaimed(q.id)) borderColor = 0xFF2ECC71;
            else if (cap.isQuestCompleted(q.id)) borderColor = 0xFFF1C40F;
            else if (QuestLogic.prereqsMet(cap, q)) borderColor = 0xFF3498DB;
            else borderColor = 0xFF555E6B;

            drawNodeBox(cx, cy, borderColor, q.id.equals(selectedId), q.icon, q.title);
        }
    }

    private void drawSkillGraph(IPlayerProgress cap) {
        for (SkillDefinition s : ProgressionRegistry.getSkills()) {
            for (String preId : s.prerequisites) {
                SkillDefinition pre = ProgressionRegistry.getSkill(preId);
                if (pre != null) {
                    int color = cap.isSkillUnlocked(preId) ? 0xFF00D2FF : 0xFF55606E;
                    drawLine(panX + pre.x, panY + pre.y, panX + s.x, panY + s.y, color);
                }
            }
        }
        for (SkillDefinition s : ProgressionRegistry.getSkills()) {
            int cx = panX + s.x;
            int cy = panY + s.y;
            int borderColor;
            if (cap.isSkillUnlocked(s.id)) borderColor = 0xFF00E5FF;
            else if (QuestLogic.skillPrereqsMet(cap, s)) borderColor = 0xFF9B59B6;
            else borderColor = 0xFF555E6B;

            drawNodeBox(cx, cy, borderColor, s.id.equals(selectedId), s.icon, s.title);
        }
    }

    private void drawNodeBox(int cx, int cy, int borderColor, boolean selected, String iconId, String label) {
        int half = NODE_SIZE / 2;
        if (selected) {
            drawRect(cx - half - 3, cy - half - 3, cx + half + 3, cy + half + 3, 0xFFFFFFFF);
        }
        drawRect(cx - half, cy - half, cx + half, cy + half, borderColor);
        drawRect(cx - half + 2, cy - half + 2, cx + half - 2, cy + half - 2, 0xFF1F262E);

        Item iconItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation(iconId));
        if (iconItem == null) iconItem = Items.BOOK;
        RenderHelper.enableGUIStandardItemLighting();
        this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(iconItem), cx - 8, cy - 8);
        RenderHelper.disableStandardItemLighting();

        int lw = fontRenderer.getStringWidth(label);
        fontRenderer.drawStringWithShadow(label, cx - lw / 2, cy + half + 4, 0xE0E6ED);
    }

    private void drawInspectorPanel(IPlayerProgress cap) {
        int px = this.width - PANEL_WIDTH;
        drawRect(px, 0, this.width, this.height, 0xF0181E24);
        drawVerticalLine(px, 0, this.height, 0xFF3B4754);

        int y = 14;
        int wrapW = PANEL_WIDTH - 20;

        if (!showSkillsTab) {
            QuestDefinition q = selectedId != null ? ProgressionRegistry.getQuest(selectedId) : null;
            if (q == null) {
                btnAction.enabled = false;
                return;
            }
            drawString(fontRenderer, "§6" + q.title, px + 10, y, 0xFFFFFF);
            y += 12;
            drawString(fontRenderer, "§7Branch: " + q.branch, px + 10, y, 0xAAAAAA);
            y += 14;
            List<String> descLines = fontRenderer.listFormattedStringToWidth(q.description, wrapW);
            for (String line : descLines) {
                fontRenderer.drawString(line, px + 10, y, 0xDCE3EA);
                y += 10;
            }
            y += 8;
            fontRenderer.drawString("§eTasks:", px + 10, y, 0xFFFFFF);
            y += 12;
            for (int i = 0; i < q.tasks.size(); i++) {
                QuestDefinition.TaskDef t = q.tasks.get(i);
                int cur = cap.getTaskProgress(q.id, i);
                String tLabel = t.label.isEmpty() ? (t.type + ": " + t.target) : t.label;
                String color = cur >= t.amount ? "§a" : "§f";
                for (String line : fontRenderer.listFormattedStringToWidth(color + tLabel + " (" + cur + "/" + t.amount + ")", wrapW)) {
                    fontRenderer.drawString(line, px + 10, y, 0xFFFFFF);
                    y += 10;
                }
            }
            y += 8;
            fontRenderer.drawString("§bRewards: +" + q.rewards.skillPoints + " SP", px + 10, y, 0xFFFFFF);
            y += 11;
            if (q.rewards.xpLevels > 0) {
                fontRenderer.drawString("§a+" + q.rewards.xpLevels + " XP Levels", px + 10, y, 0xFFFFFF);
                y += 11;
            }

            if (cap.isQuestClaimed(q.id)) {
                btnAction.displayString = I18n.format("ntmprog.gui.claimed");
                btnAction.enabled = false;
            } else if (cap.isQuestCompleted(q.id)) {
                btnAction.displayString = I18n.format("ntmprog.gui.claim");
                btnAction.enabled = true;
            } else {
                btnAction.displayString = I18n.format("ntmprog.gui.locked");
                btnAction.enabled = false;
            }
        } else {
            SkillDefinition s = selectedId != null ? ProgressionRegistry.getSkill(selectedId) : null;
            if (s == null) {
                btnAction.enabled = false;
                return;
            }
            drawString(fontRenderer, "§b" + s.title, px + 10, y, 0xFFFFFF);
            y += 12;
            drawString(fontRenderer, "§7Cost: §e" + s.cost + " SP", px + 10, y, 0xAAAAAA);
            y += 14;
            for (String line : fontRenderer.listFormattedStringToWidth(s.description, wrapW)) {
                fontRenderer.drawString(line, px + 10, y, 0xDCE3EA);
                y += 10;
            }

            if (cap.isSkillUnlocked(s.id)) {
                btnAction.displayString = I18n.format("ntmprog.gui.unlocked");
                btnAction.enabled = false;
            } else if (QuestLogic.skillPrereqsMet(cap, s) && cap.getSkillPoints() >= s.cost) {
                btnAction.displayString = I18n.format("ntmprog.gui.unlock");
                btnAction.enabled = true;
            } else {
                btnAction.displayString = I18n.format("ntmprog.gui.locked");
                btnAction.enabled = false;
            }
        }
    }

    private void drawLine(int x1, int y1, int x2, int y2, int color) {
        float a = (color >> 24 & 255) / 255.0F;
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.color(r, g, b, a);
        GL11.glLineWidth(2.0F);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x2, y2);
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
