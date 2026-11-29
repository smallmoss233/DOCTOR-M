package doctor_m.client.screen;

import doctor_m.menu.SARGUI;
import doctor_m.recipe.AssemblyRecipe;
import doctor_m.recipe.ModRecipes;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;

import java.util.List;

public class SarWorkbenchScreen extends HandledScreen<SARGUI> {

    private List<AssemblyRecipe> recipeList = DefaultedList.of();
    private int selectedIndex = 0;
    private double recipeScrollAmount = 0.0;
    private double materialScrollAmount = 0.0;

    private static final int COLOR_BORDER = 0xFF111111;
    private static final int COLOR_TEXT = 0xFF000000;
    private static final int COLOR_TEXT_DIM = 0xFF444444;
    private static final int COLOR_SCROLL_BAR_BG = 0x66000000;
    private static final int COLOR_SCROLL_BAR_FG = 0xFF00BFFF;
    private static final int COLOR_HIGHLIGHT = 0xFF00BFFF;

    private int btnX, btnY, btnW, btnH;

    public SarWorkbenchScreen(SARGUI handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 460;
        this.backgroundHeight = 240;
    }

    @Override
    protected void init() {
        super.init();

        if (this.client != null && this.client.world != null) {
            this.recipeList = this.client.world.getRecipeManager().listAllOfType(ModRecipes.ASSEMBLY_TYPE);
        }

        int leftX = (this.width - this.backgroundWidth) / 2;
        int topY = (this.height - this.backgroundHeight) / 2;

        // 按钮在右侧面板（310~450）居中，宽度设为120
        btnX = leftX + 320;
        btnY = topY + 205;
        btnW = 120;
        btnH = 22;
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;

        // 整体背景
        context.fillGradient(x, y, x + backgroundWidth, y + backgroundHeight, 0xFFEEEEEE, 0xFFA0A0A0);
        context.drawBorder(x, y, backgroundWidth, backgroundHeight, COLOR_BORDER);

        // 1. 左侧面板 (10 ~ 150)
        context.fillGradient(x + 10, y + 10, x + 150, y + 230, 0xFFEEEEEE, 0xFFA0A0A0);
        context.drawBorder(x + 10, y + 10, 140, 220, COLOR_BORDER);
        drawAutoScaledText(context, Text.literal("A.T.C.L 合成终端"), x + 20, y + 20, 120, COLOR_TEXT);

        if (recipeList.isEmpty() || selectedIndex >= recipeList.size()) {
            drawAutoScaledText(context, Text.translatable("gui.doctor_m.sar_workbench.no_recipes"), x + 20, y + 100, 120, COLOR_TEXT_DIM);
            return;
        }

        AssemblyRecipe currentRecipe = recipeList.get(selectedIndex);

        context.getMatrices().push();
        context.getMatrices().translate(x + 80, y + 100, 0);
        context.getMatrices().scale(5.0F, 5.0F, 1.0F);
        context.drawItem(currentRecipe.getOutput(), -8, -8);
        context.getMatrices().pop();

        Text outputName = currentRecipe.getOutput().getName();
        int nameWidth = this.textRenderer.getWidth(outputName);
        int drawX = x + 80 - Math.min(nameWidth, 120) / 2;
        drawAutoScaledText(context, outputName, drawX, y + 150, 120, 0xFF00FFFF);


        // 2. 中间面板 (160 ~ 300)
        context.fillGradient(x + 160, y + 10, x + 300, y + 230, 0xFFEEEEEE, 0xFFA0A0A0);
        context.drawBorder(x + 160, y + 10, 140, 220, COLOR_BORDER);
        drawAutoScaledText(context, Text.literal("配方列表"), x + 170, y + 20, 120, COLOR_TEXT);

        int recipeListTop = y + 40;
        int recipeListBottom = y + 220;
        int recipeListHeight = recipeListBottom - recipeListTop;

        context.enableScissor(x + 160, recipeListTop, x + 300, recipeListBottom);

        int recipeY = recipeListTop - (int) recipeScrollAmount;
        for (int i = 0; i < recipeList.size(); i++) {
            AssemblyRecipe recipe = recipeList.get(i);
            boolean isSelected = (i == selectedIndex);

            if (recipeY + 20 >= recipeListTop && recipeY <= recipeListBottom) {
                int bgColor = isSelected ? 0x4400BFFF : 0;
                if (isSelected) {
                    context.fill(x + 162, recipeY, x + 298, recipeY + 20, bgColor);
                }

                context.drawItem(recipe.getOutput(), x + 165, recipeY + 2);

                String name = recipe.getOutput().getName().getString();
                if (this.textRenderer.getWidth(name) > 85) {
                    name = this.textRenderer.trimToWidth(name, 80) + "...";
                }
                context.drawText(this.textRenderer, name, x + 185, recipeY + 6, isSelected ? COLOR_HIGHLIGHT : COLOR_TEXT, false);
            }
            recipeY += 22;
        }

        context.disableScissor();

        // 配方滚动条
        int totalRecipeHeight = recipeList.size() * 22;
        if (totalRecipeHeight > recipeListHeight) {
            int scrollBarX = x + 292;
            int scrollBarWidth = 4;
            context.fill(scrollBarX, recipeListTop, scrollBarX + scrollBarWidth, recipeListBottom, COLOR_SCROLL_BAR_BG);

            float scrollProgress = (float) recipeScrollAmount / (totalRecipeHeight - recipeListHeight);
            if (scrollProgress < 0) scrollProgress = 0;
            if (scrollProgress > 1) scrollProgress = 1;

            int thumbHeight = Math.max(10, (int) (((float) recipeListHeight / totalRecipeHeight) * recipeListHeight));
            int thumbY = recipeListTop + (int) (scrollProgress * (recipeListHeight - thumbHeight));
            context.fill(scrollBarX, thumbY, scrollBarX + scrollBarWidth, thumbY + thumbHeight, COLOR_SCROLL_BAR_FG);
        }


        // 3. 右侧面板 (310 ~ 450)
        context.fillGradient(x + 310, y + 10, x + 450, y + 230, 0xFFEEEEEE, 0xFFA0A0A0);
        context.drawBorder(x + 310, y + 10, 140, 220, COLOR_BORDER);

        drawAutoScaledText(context, Text.translatable("gui.doctor_m.sar_workbench.materials"), x + 320, y + 20, 120, COLOR_TEXT_DIM);

        int matListTop = y + 40;
        int matListBottom = y + 195;
        int matListHeight = matListBottom - matListTop;

        context.enableScissor(x + 310, matListTop, x + 450, matListBottom);

        int materialY = matListTop - (int) materialScrollAmount;
        List<Ingredient> inputs = currentRecipe.getInputs();
        List<Integer> counts = currentRecipe.getInputCounts();

        for (int i = 0; i < inputs.size(); i++) {
            Ingredient ingredient = inputs.get(i);
            int reqCount = counts.get(i);

            ItemStack[] stacks = ingredient.getMatchingStacks();
            if (stacks.length > 0) {
                ItemStack inputStack = stacks[0];

                int playerHas = 0;
                if (this.client != null && this.client.player != null) {
                    for (int j = 0; j < this.client.player.getInventory().size(); j++) {
                        ItemStack stackInInv = this.client.player.getInventory().getStack(j);
                        if (ingredient.test(stackInInv)) {
                            playerHas += stackInInv.getCount();
                        }
                    }
                }

                boolean hasEnough = playerHas >= reqCount;
                int textColor = hasEnough ? COLOR_TEXT : 0xFFE50000;

                context.drawItem(inputStack, x + 320, materialY);

                Text reqText = Text.literal(inputStack.getName().getString() + " x" + reqCount);
                drawAutoScaledText(context, reqText, x + 340, materialY + 4, 90, textColor);

                materialY += 20;
            }
        }

        context.disableScissor();

        // 材料滚动条
        int totalMatHeight = inputs.size() * 20;
        if (totalMatHeight > matListHeight) {
            int scrollBarX = x + 442;
            int scrollBarWidth = 4;

            context.fill(scrollBarX, matListTop, scrollBarX + scrollBarWidth, matListBottom, COLOR_SCROLL_BAR_BG);

            float scrollProgress = (float) materialScrollAmount / (totalMatHeight - matListHeight);
            if (scrollProgress < 0) scrollProgress = 0;
            if (scrollProgress > 1) scrollProgress = 1;

            int thumbHeight = Math.max(10, (int) (((float) matListHeight / totalMatHeight) * matListHeight));
            int thumbY = matListTop + (int) (scrollProgress * (matListHeight - thumbHeight));

            context.fill(scrollBarX, thumbY, scrollBarX + scrollBarWidth, thumbY + thumbHeight, COLOR_SCROLL_BAR_FG);
        }

        // 底部制造按钮
        drawCustomButton(context, btnX, btnY, btnW, btnH, Text.translatable("gui.doctor_m.sar_workbench.craft"), mouseX, mouseY);
    }

    private void drawCustomButton(DrawContext context, int x, int y, int w, int h, Text text, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;

        int bgColor = hovered ? 0xFFFFFFFF : 0xFFC4C4C4;
        context.fill(x, y, x + w, y + h, bgColor);

        int borderColor = hovered ? COLOR_HIGHLIGHT : COLOR_BORDER;
        context.drawBorder(x, y, w, h, borderColor);

        int textColor = hovered ? COLOR_HIGHLIGHT : COLOR_TEXT;

        int textWidth = this.textRenderer.getWidth(text);
        float scale = 1.0F;
        if (textWidth > w - 6) {
            scale = (float) (w - 6) / textWidth;
            textWidth = w - 6;
        }

        context.getMatrices().push();
        context.getMatrices().translate(x + (w - textWidth) / 2.0F, y + (h - 8) / 2.0F + 1, 0);
        context.getMatrices().scale(scale, scale, 1.0F);
        context.drawText(this.textRenderer, text, 0, 0, textColor, false);
        context.getMatrices().pop();
    }

    private void drawAutoScaledText(DrawContext context, Text text, int x, int y, int maxWidth, int color) {
        int width = this.textRenderer.getWidth(text);
        if (width > maxWidth) {
            float scale = (float) maxWidth / width;
            context.getMatrices().push();
            context.getMatrices().translate(x, y, 0);
            context.getMatrices().scale(scale, scale, 1.0F);
            context.drawText(this.textRenderer, text, 0, 0, color, false);
            context.getMatrices().pop();
        } else {
            context.drawText(this.textRenderer, text, x, y, color, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = (this.width - this.backgroundWidth) / 2;
            int y = (this.height - this.backgroundHeight) / 2;

            // 点击制造按钮
            if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                if (this.client != null && this.client.interactionManager != null) {
                    if (!recipeList.isEmpty() && selectedIndex >= 0 && selectedIndex < recipeList.size()) {
                        int recipeHash = recipeList.get(selectedIndex).getId().toString().hashCode();
                        this.client.interactionManager.clickButton(this.handler.syncId, recipeHash);
                    }
                }
                return true;
            }

            // 点击中间的配方列表
            if (mouseX >= x + 160 && mouseX <= x + 300 && mouseY >= y + 40 && mouseY <= y + 220) {
                int relativeY = (int) (mouseY - (y + 40) + recipeScrollAmount);
                int clickedIndex = relativeY / 22;

                if (clickedIndex >= 0 && clickedIndex < recipeList.size()) {
                    if (selectedIndex != clickedIndex) {
                        selectedIndex = clickedIndex;
                        materialScrollAmount = 0;
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;

        // 滚动配方列表
        if (mouseX >= x + 160 && mouseX <= x + 300 && mouseY >= y + 40 && mouseY <= y + 220) {
            int recipeListHeight = 180;
            int totalRecipeHeight = recipeList.size() * 22;
            int maxScroll = Math.max(0, totalRecipeHeight - recipeListHeight);

            if (maxScroll > 0) {
                recipeScrollAmount -= amount * 15;
                if (recipeScrollAmount < 0) recipeScrollAmount = 0;
                if (recipeScrollAmount > maxScroll) recipeScrollAmount = maxScroll;
                return true;
            }
        }

        // 滚动材料列表
        if (mouseX >= x + 310 && mouseX <= x + 450 && mouseY >= y + 40 && mouseY <= y + 195) {
            if (!recipeList.isEmpty() && selectedIndex < recipeList.size()) {
                AssemblyRecipe currentRecipe = recipeList.get(selectedIndex);
                int totalHeight = currentRecipe.getInputs().size() * 20;
                int listHeight = 155;
                int maxScroll = Math.max(0, totalHeight - listHeight);

                if (maxScroll > 0) {
                    materialScrollAmount -= amount * 15;
                    if (materialScrollAmount < 0) materialScrollAmount = 0;
                    if (materialScrollAmount > maxScroll) materialScrollAmount = maxScroll;
                    return true;
                }
            }
        }

        return super.mouseScrolled(mouseX, mouseY, amount);
    }
}