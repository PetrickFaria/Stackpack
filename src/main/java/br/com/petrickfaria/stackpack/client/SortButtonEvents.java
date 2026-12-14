package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.sort.SortConfig;
import br.com.petrickfaria.stackpack.sort.SortNetwork;
import br.com.petrickfaria.stackpack.sort.SortSlots;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Stackpack.ID, value = Dist.CLIENT)
public final class SortButtonEvents {
    private static final int SIZE = 13;
    private static final Component LABEL = Component.translatable("screen.stackpack.sort_inventory");
    private static boolean pending;

    private SortButtonEvents() {}

    @SubscribeEvent
    public static void init(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        var player = Minecraft.getInstance().player;
        if (player != null && !SortSlots.select(screen.getMenu(), player, SortConfig.INCLUDE_HOTBAR.get(), 0).isEmpty()) {
            var button = new SortButton(screen);
            button.place(screen);
            event.addListener(button);
        }
    }

    @SubscribeEvent
    public static void position(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen) {
            for (var child : screen.children()) {
                if (child instanceof SortButton button) {
                    button.place(screen);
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

    private static final class SortButton extends Button {
        SortButton(AbstractContainerScreen<?> screen) {
            super(0, 0, SIZE, SIZE, LABEL, button -> request(screen),
                (button, pose, mouseX, mouseY) -> screen.renderTooltip(pose, LABEL, mouseX, mouseY));
        }

        void place(AbstractContainerScreen<?> screen) {
            active = !pending && screen.getMenu().getCarried().isEmpty();
            visible = SortConfig.SHOW_BUTTON.get() && !(screen instanceof InventoryScreen inventory
                && inventory.getRecipeBookComponent().isVisible() && screen.width < 379);
            if (!visible) {
                return;
            }
            int left = screen.getGuiLeft();
            int top = screen.getGuiTop();
            for (int offset = 3; offset <= 35; offset += SIZE + 2) {
                int right = left + screen.getXSize() - SIZE - offset;
                if (fits(screen, right, top - SIZE - 2)) {
                    return;
                }
            }

            int right = left + screen.getXSize() - SIZE - 5;
            int titleEnd = left + 8 + Minecraft.getInstance().font.width(screen.getTitle());
            visible = right > titleEnd && fits(screen, right, top + 4);
        }

        private boolean fits(AbstractContainerScreen<?> screen, int left, int top) {
            if (left < 0 || top < 0 || left + SIZE > screen.width || top + SIZE > screen.height) {
                return false;
            }
            for (var child : screen.children()) {
                if (child != this && child instanceof AbstractWidget widget && widget.visible
                    && overlaps(left, top, widget.x, widget.y, widget.getWidth(), widget.getHeight())) {
                    return false;
                }
            }
            for (Slot slot : screen.getMenu().slots) {
                if (slot.isActive() && overlaps(left, top, screen.getGuiLeft() + slot.x - 1,
                    screen.getGuiTop() + slot.y - 1, 18, 18)) {
                    return false;
                }
            }
            x = left;
            y = top;
            return true;
        }

        private static boolean overlaps(int left, int top, int x, int y, int width, int height) {
            return left < x + width && left + SIZE > x && top < y + height && top + SIZE > y;
        }

        @Override
        public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTick) {
            setMessage(Component.empty());
            super.renderButton(pose, mouseX, mouseY, partialTick);
            setMessage(LABEL);
            int color = active ? 0xFFF0F0F0 : 0xFFAAAAAA;
            fill(pose, x + 3, y + 3, x + 10, y + 4, color);
            fill(pose, x + 3, y + 5, x + 8, y + 6, color);
            fill(pose, x + 3, y + 7, x + 6, y + 8, color);
            fill(pose, x + 9, y + 5, x + 10, y + 10, color);
            fill(pose, x + 8, y + 8, x + 11, y + 9, color);
        }
    }

    private static final class IpnLocks {
        private static long read() {
            if (!ModList.get().isLoaded("inventoryprofilesnext")) {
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
