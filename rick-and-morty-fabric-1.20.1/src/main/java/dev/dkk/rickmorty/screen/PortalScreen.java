package dev.dkk.rickmorty.screen;

import dev.dkk.rickmorty.network.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class PortalScreen extends Screen {
    public record PointView(String name, String dimension, double x, double y, double z, float yaw, float pitch) {}
    private final List<PointView> points;
    private int selected;
    private TextFieldWidget nameField;
    private int panelX, panelY, panelW, panelH;

    public PortalScreen(List<PointView> points, int selected) {
        super(Text.literal("Портальная пушка / координаты"));
        this.points = points;
        this.selected = selected;
    }

    @Override
    protected void init() {
        panelW = Math.max(180, Math.min(350, width - 16));
        panelH = Math.max(150, Math.min(height - 16, 300));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        int rowH = 22;
        int maxRows = Math.max(1, Math.min(7, (panelH - 122) / rowH));
        for (int i = 0; i < Math.min(points.size(), maxRows); i++) {
            final int index = i;
            PointView point = points.get(i);
            String label = (i == selected ? "▶ " : "") + point.name() + " [" + shortDimension(point.dimension()) + "] "
                    + (int) point.x() + " " + (int) point.y() + " " + (int) point.z();
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> sendIndex(ModNetworking.SELECT_PORTAL, index))
                    .dimensions(panelX + 10, panelY + 45 + i * rowH, panelW - 20, 20).build());
        }
        int bottomY = panelY + panelH - 66;
        nameField = new TextFieldWidget(textRenderer, panelX + 10, bottomY, panelW - 20, 20, Text.literal("Название точки"));
        nameField.setMaxLength(28);
        nameField.setPlaceholder(Text.literal("Название новой точки"));
        addDrawableChild(nameField);
        int buttonW = (panelW - 30) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить здесь"), b -> {
            var buf = PacketByteBufs.create(); buf.writeString(nameField.getText().isBlank() ? "Новая точка" : nameField.getText(), 64);
            ClientPlayNetworking.send(ModNetworking.SAVE_PORTAL, buf);
        }).dimensions(panelX + 10, bottomY + 25, buttonW, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Удалить выбранную"), b -> sendIndex(ModNetworking.DELETE_PORTAL, selected))
                .dimensions(panelX + 20 + buttonW, bottomY + 25, buttonW, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(panelX + panelW - 82, panelY + panelH - 15, 72, 18).build());
    }

    private void sendIndex(net.minecraft.util.Identifier channel, int index) {
        if (index < 0) return;
        var buf = PacketByteBufs.create(); buf.writeVarInt(index); ClientPlayNetworking.send(channel, buf);
    }

    private String shortDimension(String dimension) {
        if (dimension.endsWith("overworld")) return "Мир";
        if (dimension.endsWith("the_nether")) return "Незер";
        if (dimension.endsWith("the_end")) return "Энд";
        return dimension;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xEE101719);
        context.fill(panelX, panelY, panelX + panelW, panelY + 3, 0xFF72F542);
        context.fill(panelX, panelY, panelX + 3, panelY + panelH, 0xFF72F542);
        context.fill(panelX + panelW - 3, panelY, panelX + panelW, panelY + panelH, 0xFF72F542);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("PORTAL DESTINATIONS"), width / 2, panelY + 12, 0xFF9BFF74);
        if (points.isEmpty()) context.drawCenteredTextWithShadow(textRenderer, Text.literal("Нет сохранённых точек"), width / 2, panelY + 55, 0xFFB7C7C4);
        else context.drawTextWithShadow(textRenderer, Text.literal("Выбери точку для следующего выстрела"), panelX + 10, panelY + 33, 0xFFB7C7C4);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
