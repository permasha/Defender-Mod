package ru.permasha.defender.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class ToggleButton extends AbstractWidget {
    private boolean state; // Текущее состояние кнопки (вкл/выкл)
    private final ResourceLocation backgroundTexture; // Текстура фона
    private final ResourceLocation toggleTexture; // Текстура переключателя
    private final ResourceLocation toggleTextureLight;

    private final OnPress onPress;
    private Runnable onUpdate; // Обработчик нажатия

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {

    }

    // Интерфейс для обработчика нажатия
    @FunctionalInterface
    public interface OnPress {
        void onPress(ToggleButton button);
    }

    public ToggleButton(int x, int y, int width, int height, ResourceLocation backgroundTexture, ResourceLocation toggleTexture, ResourceLocation toggleTextureLight, OnPress onPress) {
        super(x, y, width, height, Component.empty());
        this.state = false; // По умолчанию кнопка выключена
        this.backgroundTexture = backgroundTexture;
        this.toggleTexture = toggleTexture;
        this.toggleTextureLight = toggleTextureLight;
        this.onPress = onPress; // Устанавливаем обработчик
    }

    // Метод для отрисовки кнопки
    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        if (onUpdate != null) {
            onUpdate.run(); // Обновляем положение кнопки перед рендерингом
        }
        // Отрисовка фона
        RenderSystem.setShaderTexture(0, backgroundTexture);
        blit(poseStack, this.x, this.y, 0, 0, this.width, this.height, this.width, this.height);

        // Отрисовка переключателя
        if (isHovered(mouseX, mouseY)) {
            RenderSystem.setShaderTexture(0, toggleTextureLight);
        } else {
            RenderSystem.setShaderTexture(0, toggleTexture);
        }
        int toggleX = this.state ? this.x + this.width / 2 - 2 : this.x; // Если вкл., смещаем вправо
        blit(poseStack, toggleX, this.y, 0, 0, 14, 18, 14, 18);

        if (isHovered(mouseX, mouseY)) {
            renderToolTip(poseStack, mouseX, mouseY);
        }
    }


    @Override
    public void renderToolTip(PoseStack poseStack, int x, int y) {
        List<Component> tooltip = new ArrayList<>();
        if (state) {
            tooltip.add(Component.literal("Защита вкл").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("Защита выкл").withStyle(ChatFormatting.RED));
        }
        tooltip.add(Component.literal("Нажмите, чтобы изменить").withStyle(ChatFormatting.WHITE));
        // Отображаем подсказку
            Screen screen = Minecraft.getInstance().screen;
            if (screen != null) {
                screen.renderComponentTooltip(poseStack, tooltip, x, y);
        }

        super.renderToolTip(poseStack, x, y);
    }

    private boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= this.x && mouseX < this.x + this.width &&
                mouseY >= this.y && mouseY < this.y + this.height;
    }

    // Логика нажатия
    @Override
    public void onClick(double mouseX, double mouseY) {
        this.toggle(); // Переключаем состояние
        if (this.onPress != null) {
            this.onPress.onPress(this); // Вызываем обработчик, если он установлен
        }

        this.visible = false;
        this.visible = true;
    }

    // Переключение состояния
    public void toggle() {
        this.state = !this.state; // Меняем значение на противоположное
    }

    // Получение текущего состояния кнопки
    public boolean getState() {
        return this.state;
    }

    // Установка состояния кнопки
    public void setState(boolean state) {
        this.state = state;
    }

    public void setOnUpdate(Runnable onUpdate) {
        this.onUpdate = onUpdate;
    }
}
