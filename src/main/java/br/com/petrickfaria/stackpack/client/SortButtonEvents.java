package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.client.access.ContainerScreenLabels;
import br.com.petrickfaria.stackpack.client.access.SophisticatedSettingsTabBounds;
import br.com.petrickfaria.stackpack.client.access.SophisticatedWidgetBounds;
import br.com.petrickfaria.stackpack.sort.SortConfig;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import br.com.petrickfaria.stackpack.sort.SortSlots;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.EventPriority;
import br.com.petrickfaria.stackpack.client.access.RecipeBookVisibility;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.common.EventBusSubscriber;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Stackpack.ID, value = Dist.CLIENT)
public final class SortButtonEvents {
    private static final Component LABEL = Component.translatable("screen.stackpack.sort_inventory");
    private static boolean pending;

    private SortButtonEvents() {}

    @SubscribeEvent
    public static void init(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        event.addListener(new SortButton(screen));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void position(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen) {
            for (var child : screen.children()) {
                if (child instanceof SortButton button) {
                    button.place();
                }
            }
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        complete();
    }

    public static boolean isPending() {
        return pending;
    }

    public static void complete() {
        pending = false;
    }

    private static void request(AbstractContainerScreen<?> screen) {
        var player = Minecraft.getInstance().player;
        var menu = screen.getMenu();
        if (pending || player == null || player.containerMenu != menu || !menu.getCarried().isEmpty()) {
            return;
        }
        long locked = menu == player.inventoryMenu ? IpnLocks.read() : 0;
        pending = true;
        SortNetwork.request(menu, SortConfig.INCLUDE_HOTBAR.get(), locked);
    }

    private static final class SortButton extends AbstractButton {
        private static final float ICON_SCALE = 0.75F;
        private static final float ICON_INSET = (SortButtonBounds.SIZE - 13 * ICON_SCALE) / 2;
        private final AbstractContainerScreen<?> screen;
        private SortButtonBounds bounds;

        SortButton(AbstractContainerScreen<?> screen) {
            super(0, 0, SortButtonBounds.SIZE, SortButtonBounds.SIZE, LABEL);
            setTooltip(Tooltip.create(LABEL));
            this.screen = screen;
            visible = false;
        }

        void place() {
            active = !pending && screen.getMenu().getCarried().isEmpty();
            visible = false;
            var player = Minecraft.getInstance().player;
            if (player == null || !SortConfig.SHOW_BUTTON.get() || screen instanceof InventoryScreen
                && ((RecipeBookVisibility) screen).stackpack$recipeBook().isVisible() && screen.width < 379) {
                return;
            }
            Slot anchor = SortSlots.topRight(screen.getMenu(), player);
            if (anchor == null) {
                return;
            }
            int left = screen.getGuiLeft();
            int top = screen.getGuiTop();
            var obstacles = new ArrayList<SortButtonBounds.Area>();
            for (var child : screen.children()) {
                if (child != this && child instanceof AbstractWidget widget && widget.visible) {
                    obstacles.add(new SortButtonBounds.Area(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()));
                } else if (child instanceof SophisticatedWidgetBounds widget && widget.stackpack$isVisible()) {
                    if (widget instanceof SophisticatedSettingsTabBounds tabs) {
                        for (var tab : tabs.stackpack$getTabRectangles()) {
                            // Sophisticated Core draws a three-pixel frame to the left of each tab rectangle.
                            int frame = 3;
                            obstacles.add(new SortButtonBounds.Area(tab.getX() - frame, tab.getY(),
                                tab.getWidth() + frame, tab.getHeight()));
                        }
                    } else {
                        obstacles.add(new SortButtonBounds.Area(widget.stackpack$x(), widget.stackpack$y(),
                            widget.stackpack$width(), widget.stackpack$height()));
                    }
                }
            }
            for (Slot slot : screen.getMenu().slots) {
                if (slot.isActive()) {
                    obstacles.add(new SortButtonBounds.Area(left + slot.x - 1, top + slot.y - 1, 18, 18));
                }
            }
            var labels = (ContainerScreenLabels) screen;
            var font = Minecraft.getInstance().font;
            obstacles.add(new SortButtonBounds.Area(left + labels.stackpack$titleX(), top + labels.stackpack$titleY(),
                font.width(screen.getTitle()), font.lineHeight));
            if (!(screen instanceof InventoryScreen)) {
                obstacles.add(new SortButtonBounds.Area(left + labels.stackpack$inventoryX(), top + labels.stackpack$inventoryY(),
                    font.width(labels.stackpack$inventoryTitle()), font.lineHeight));
            }
            if ((FMLLoader.getCurrent().getLoadingModList().getModFileById("inventoryprofilesnext") != null)) {
                IpnWidgets.addBounds(screen, obstacles);
            }
            int slotX = left + anchor.x;
            int slotY = top + anchor.y;
            bounds = SortButtonBounds.above(slotX, slotY, Math.max(0, left),
                Math.min(screen.width, left + screen.getXSize()), screen.height, obstacles);
            if (bounds == null && (FMLLoader.getCurrent().getLoadingModList().getModFileById("jei") == null || JeiOverlayBounds.addTo(obstacles))) {
                // A tall storage grid can fill the viewport and use its entire header for controls and its title.
                bounds = SortButtonBounds.above(slotX, slotY, 0, screen.width, screen.height, obstacles);
            }
            visible = bounds != null;
            if (visible) {
                setPosition(bounds.x(), bounds.y());
            }
        }

        @Override
        public void onPress(InputWithModifiers input) {
            request(screen);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }

        @Override
        protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int x = getX();
            int y = getY();
            int right = x + SortButtonBounds.SIZE;
            int bottom = y + SortButtonBounds.SIZE;
            boolean highlighted = active && isHoveredOrFocused();
            // Draw at native GUI resolution so the outline keeps all four edges.
            graphics.fill(x, y, right, bottom, highlighted ? 0xFFFFFFFF : 0xFF000000);
            graphics.fill(x + 1, y + 1, right - 1, bottom - 1, active ? 0xFF555555 : 0xFF282828);
            int light = active ? 0xFFAAAAAA : 0xFF484848;
            graphics.fill(x + 1, y + 1, right - 2, y + 2, light);
            graphics.fill(x + 1, y + 2, x + 2, bottom - 2, light);
            graphics.fill(x + 2, y + 2, right - 2, bottom - 2, active ? 0xFF707070 : 0xFF303030);

            // Keep the approved glyph's geometry, scale and colors.
            var pose = graphics.pose();
            pose.pushMatrix();
            pose.translate(x + ICON_INSET, y + ICON_INSET);
            pose.scale(ICON_SCALE, ICON_SCALE);
            int color = active ? 0xFFF0F0F0 : 0xFFAAAAAA;
            graphics.fill(3, 3, 10, 4, color);
            graphics.fill(3, 5, 8, 6, color);
            graphics.fill(3, 7, 6, 8, color);
            graphics.fill(9, 5, 10, 10, color);
            graphics.fill(8, 8, 11, 9, color);
            pose.popMatrix();
        }
    }

    /** Inventory Profiles Next renders its controls outside the vanilla Screen.children() list. */
    private record IpnWidgets(Object handler, Method widgets, Method screen, Method children, Method visible,
                              Method bounds, Class<?> button, Method x, Method y, Method width, Method height) {
        private static final IpnWidgets ACCESS = find();

        static void addBounds(AbstractContainerScreen<?> screen, List<SortButtonBounds.Area> areas) {
            if (ACCESS == null) {
                return;
            }
            try {
                if (ACCESS.widgets.invoke(ACCESS.handler) instanceof Iterable<?> widgets) {
                    for (Object widget : widgets) {
                        if (ACCESS.screen.invoke(widget) == screen) {
                            ACCESS.collect(widget, areas);
                        }
                    }
                }
            } catch (ReflectiveOperationException | LinkageError unsupportedVersion) {
                // Other versions still use the ordinary screen collision checks.
            }
        }

        private void collect(Object widget, List<SortButtonBounds.Area> areas) throws ReflectiveOperationException {
            if (!(boolean) visible.invoke(widget)) {
                return;
            }
            if (button.isInstance(widget)) {
                Object rectangle = bounds.invoke(widget);
                areas.add(new SortButtonBounds.Area((int) x.invoke(rectangle), (int) y.invoke(rectangle),
                    (int) width.invoke(rectangle), (int) height.invoke(rectangle)));
            }
            for (Object child : (Iterable<?>) children.invoke(widget)) {
                collect(child, areas);
            }
        }

        private static IpnWidgets find() {
            try {
                var handler = Class.forName("org.anti_ad.mc.ipnext.gui.inject.ContainerScreenEventHandler");
                var root = Class.forName("org.anti_ad.mc.ipnext.gui.inject.base.InsertableWidget");
                var widget = Class.forName("org.anti_ad.mc.common.gui.widgets.Widget");
                var button = Class.forName("org.anti_ad.mc.common.gui.widgets.IPNButtonWidget");
                var rectangle = Class.forName("org.anti_ad.mc.common.math2d.Rectangle");
                return new IpnWidgets(handler.getField("INSTANCE").get(null), handler.getMethod("getCurrentWidgets"),
                    root.getMethod("getScreen"), widget.getMethod("getChildren"), widget.getMethod("getVisible"),
                    widget.getMethod("getAbsoluteBounds"), button, rectangle.getMethod("getX"), rectangle.getMethod("getY"),
                    rectangle.getMethod("getWidth"), rectangle.getMethod("getHeight"));
            } catch (ReflectiveOperationException | LinkageError unsupportedVersion) {
                return null;
            }
        }
    }

    private static final class IpnLocks {
        private static long read() {
            if (FMLLoader.getCurrent().getLoadingModList().getModFileById("inventoryprofilesnext") == null) {
                return 0;
            }
            try {
                var type = Class.forName("org.anti_ad.mc.ipnext.event.LockSlotsHandler");
                var locked = (Iterable<?>) type.getMethod("getLockedInvSlots").invoke(type.getField("INSTANCE").get(null));
                long mask = 0;
                for (Object slot : locked) {
                    if (slot instanceof Integer index && index >= 0 && index < 36) {
                        mask |= 1L << index;
                    }
                }
                return mask;
            } catch (ReflectiveOperationException | ClassCastException | LinkageError unsupportedVersion) {
                // Preserve potentially locked personal slots if an unverified IPN version changes its interface.
                return -1L;
            }
        }
    }
}
