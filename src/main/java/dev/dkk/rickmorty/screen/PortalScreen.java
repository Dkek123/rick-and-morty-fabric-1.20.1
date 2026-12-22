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
import java.util.Locale;

public class PortalScreen extends Screen {
    public record PointView(String name, String dimension, double x, double y, double z, float yaw, float pitch) {}

    private final List<PointView> points;
    private final int selected;
    private final String currentDimension;
    private final double currentX, currentY, currentZ;
    private final int requestedFirstIndex;
    private TextFieldWidget nameField;
    private TextFieldWidget xField, yField, zField;
    private int dimensionIndex;
    private static final String[] DIMENSION_IDS = {
            "minecraft:overworld", "minecraft:the_nether", "minecraft:the_end",
            "rick_and_morty:citadel_fringe", "rick_and_morty:cronenberg_wastes"
    };
    private static final String[] DIMENSION_NAMES = {
            "Обычный мир", "Незер", "Энд", "Окраина Цитадели", "Кроненбергские пустоши"
    };
    private int panelX, panelY, panelW, panelH;
    private int firstIndex;
    private int pageSize = 1;

    public PortalScreen(List<PointView> points, int selected, String dimension, double x, double y, double z) {
        this(points, selected, dimension, x, y, z, -1);
    }

    private PortalScreen(List<PointView> points, int selected, String dimension, double x, double y, double z,
                         int firstIndex) {
        super(Text.literal("Портальная пушка / координаты"));
        this.points = points;
        this.selected = selected;
        this.currentDimension = dimension;
        this.currentX = x;
        this.currentY = y;
        this.currentZ = z;
        this.requestedFirstIndex = firstIndex;
    }

    @Override
    protected void init() {
        panelW = Math.max(1, Math.min(420, width - 8));
        panelH = Math.max(1, Math.min(420, height - 8));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        boolean compact = panelW < 260 || panelH < 280;
        int left = compact ? 8 : 12;
        int innerWidth = Math.max(1, panelW - left * 2);
        int nameY = compact ? panelY + 25 : panelY + 43;
        nameField = new TextFieldWidget(textRenderer, panelX + left, nameY, innerWidth,
                compact ? 18 : 20, Text.literal("Название точки"));
        nameField.setMaxLength(28);
        nameField.setPlaceholder(Text.literal("Название точки, например: Дом"));
        addDrawableChild(nameField);

        int gap = compact ? 4 : 6;
        int coordinateWidth = Math.max(1, (innerWidth - gap * 2) / 3);
        int coordinateY = compact ? panelY + 48 : panelY + 68;
        int fieldHeight = compact ? 18 : 20;
        xField = coordinateField("X", currentX, panelX + left, coordinateY, coordinateWidth, fieldHeight);
        yField = coordinateField("Y", currentY, panelX + left + coordinateWidth + gap, coordinateY, coordinateWidth, fieldHeight);
        zField = coordinateField("Z", currentZ, panelX + left + (coordinateWidth + gap) * 2, coordinateY, coordinateWidth, fieldHeight);

        int dimensionY = compact ? panelY + 70 : panelY + 93;
        dimensionIndex = 0;
        for (int i = 0; i < DIMENSION_IDS.length; i++) if (DIMENSION_IDS[i].equals(currentDimension)) dimensionIndex = i;
        int worldGap = 2;
        int worldButtonWidth = Math.max(1, (innerWidth - worldGap * (DIMENSION_IDS.length - 1)) / DIMENSION_IDS.length);
        final ButtonWidget[] worldButtons = new ButtonWidget[DIMENSION_IDS.length];
        for (int i = 0; i < DIMENSION_IDS.length; i++) {
            final int selectedWorld = i;
            worldButtons[i] = ButtonWidget.builder(dimensionButtonLabel(i, compact), button -> {
                dimensionIndex = selectedWorld;
                for (int j = 0; j < worldButtons.length; j++) {
                    if (worldButtons[j] != null) worldButtons[j].setMessage(dimensionButtonLabel(j, compact));
                }
            }).dimensions(panelX + left + i * (worldButtonWidth + worldGap), dimensionY,
                    worldButtonWidth, fieldHeight).build();
            addDrawableChild(worldButtons[i]);
        }

        int saveY = compact ? panelY + 91 : panelY + 118;
        addDrawableChild(ButtonWidget.builder(Text.literal("СОХРАНИТЬ КООРДИНАТЫ"), button -> saveCoordinates())
                .dimensions(panelX + left, saveY, innerWidth, compact ? 18 : 22).build());

        int listLabelY = compact ? panelY + 113 : panelY + 147;
        int listTop = compact ? panelY + 130 : panelY + 151;
        int bottomButtonsY = panelY + panelH - (compact ? 22 : 27);
        int listBottom = bottomButtonsY - 5;
        int rowHeight = compact ? 18 : 21;
        pageSize = Math.max(0, Math.min(10, (listBottom - listTop) / rowHeight));
        int maxFirst = Math.max(0, ((Math.max(1, points.size()) - 1) / Math.max(1, pageSize)) * Math.max(1, pageSize));
        int desired = requestedFirstIndex >= 0 ? requestedFirstIndex : Math.max(0, selected / Math.max(1, pageSize) * Math.max(1, pageSize));
        firstIndex = Math.max(0, Math.min(maxFirst, desired / Math.max(1, pageSize) * Math.max(1, pageSize)));

        int arrowY = compact ? panelY + 110 : panelY + 143;
        addDrawableChild(ButtonWidget.builder(Text.literal("‹"), button -> changePage(firstIndex - Math.max(1, pageSize)))
                .dimensions(panelX + panelW - 58, arrowY, 22, 16).build()).active = firstIndex > 0;
        addDrawableChild(ButtonWidget.builder(Text.literal("›"), button -> changePage(firstIndex + Math.max(1, pageSize)))
                .dimensions(panelX + panelW - 32, arrowY, 22, 16).build()).active = firstIndex + Math.max(1, pageSize) < points.size();

        int shown = Math.min(pageSize, Math.max(0, points.size() - firstIndex));
        for (int i = 0; i < shown; i++) {
            final int index = firstIndex + i;
            PointView point = points.get(index);
            String label = (index == selected ? "◆ " : "◇ ") + point.name() + "  " + shortDimension(point.dimension())
                    + "  " + compact(point.x()) + ", " + compact(point.y()) + ", " + compact(point.z());
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> sendIndex(ModNetworking.SELECT_PORTAL, index))
                    .dimensions(panelX + left, listTop + i * rowHeight, innerWidth, rowHeight - 1).build());
        }

        int deleteWidth = Math.max(60, panelW / 2 - left - 3);
        addDrawableChild(ButtonWidget.builder(Text.literal("Удалить выбранную"), button -> sendIndex(ModNetworking.DELETE_PORTAL, selected))
                .dimensions(panelX + left, bottomButtonsY, deleteWidth, compact ? 17 : 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(panelX + panelW - (compact ? 66 : 86), bottomButtonsY, compact ? 58 : 74, compact ? 17 : 18).build());
    }

    private void changePage(int nextFirstIndex) {
        if (client != null) {
            client.setScreen(new PortalScreen(points, selected, currentDimension, currentX, currentY, currentZ,
                    Math.max(0, nextFirstIndex)));
        }
    }

    private TextFieldWidget coordinateField(String placeholder, double value, int x, int y, int width, int height) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, width, height, Text.literal(placeholder));
        field.setMaxLength(24);
        field.setText(String.format(Locale.ROOT, "%.2f", value));
        field.setPlaceholder(Text.literal(placeholder));
        addDrawableChild(field);
        return field;
    }

    private Text dimensionButtonLabel(int index, boolean compact) {
        String[] shortNames = {"МИР", "НЕЗ", "ЭНД", "ЦИТ", "КРОН"};
        return Text.literal((dimensionIndex == index ? "✓ " : "") +
                (compact ? shortNames[index] : DIMENSION_NAMES[index]));
    }

    private String compact(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private void saveCoordinates() {
        try {
            String dimension = DIMENSION_IDS[dimensionIndex];
            double x = Double.parseDouble(xField.getText().trim().replace(',', '.'));
            double y = Double.parseDouble(yField.getText().trim().replace(',', '.'));
            double z = Double.parseDouble(zField.getText().trim().replace(',', '.'));
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
                throw new IllegalArgumentException("invalid");
            }
            var buf = PacketByteBufs.create();
            buf.writeString(nameField.getText().isBlank() ? "Новая точка" : nameField.getText(), 64);
            buf.writeString(dimension, 128);
            buf.writeDouble(x);
            buf.writeDouble(y);
            buf.writeDouble(z);
            ClientPlayNetworking.send(ModNetworking.SAVE_PORTAL, buf);
        } catch (RuntimeException exception) {
            if (client != null && client.player != null) {
                client.player.sendMessage(Text.literal("§cПроверь значения X, Y и Z."), true);
            }
        }
    }

    private void sendIndex(net.minecraft.util.Identifier channel, int index) {
        if (index < 0) return;
        var buf = PacketByteBufs.create();
        buf.writeVarInt(index);
        ClientPlayNetworking.send(channel, buf);
    }

    private String shortDimension(String dimension) {
        if (dimension.endsWith("overworld")) return "МИР";
        if (dimension.endsWith("the_nether")) return "НЕЗЕР";
        if (dimension.endsWith("the_end")) return "ЭНД";
        if (dimension.endsWith("citadel_fringe")) return "ЦИТ";
        if (dimension.endsWith("cronenberg_wastes")) return "КРОН";
        return dimension;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF20B1117);
        context.fill(panelX, panelY, panelX + panelW, panelY + 3, 0xFF75FF42);
        context.fill(panelX, panelY, panelX + 3, panelY + panelH, 0xFF75FF42);
        context.fill(panelX + panelW - 3, panelY, panelX + panelW, panelY + panelH, 0xFF75FF42);
        context.fill(panelX, panelY + panelH - 3, panelX + panelW, panelY + panelH, 0xFF75FF42);
        boolean compact = panelW < 260 || panelH < 280;
        int left = compact ? 8 : 12;
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("RICK'S PORTAL NAVIGATOR"), width / 2, panelY + (compact ? 6 : 12), 0xFFADFF8A);
        if (!compact) {
            context.drawTextWithShadow(textRenderer, Text.literal("Имя точки"), panelX + left, panelY + 32, 0xFF9AB7B3);
            context.drawTextWithShadow(textRenderer, Text.literal("X                 Y                 Z"), panelX + left, panelY + 58, 0xFF9AB7B3);
            context.drawTextWithShadow(textRenderer, Text.literal("ВЫБЕРИ ИЗМЕРЕНИЕ КНОПКОЙ НИЖЕ"), panelX + left, panelY + 83, 0xFF9AB7B3);
        } else {
            context.drawTextWithShadow(textRenderer, Text.literal("X                 Y                 Z"), panelX + left, panelY + 37, 0xFF9AB7B3);
        }
        int routeY = compact ? 114 : 147;
        context.drawTextWithShadow(textRenderer, Text.literal("МАРШРУТЫ " + (points.isEmpty() ? "0/0" : (firstIndex + 1) + "–" + Math.min(points.size(), firstIndex + pageSize) + "/" + points.size())), panelX + left, panelY + routeY, 0xFF9AB7B3);
        if (points.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("Пока нет сохранённых точек"), width / 2, panelY + (compact ? 137 : 174), 0xFFB7C7C4);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
