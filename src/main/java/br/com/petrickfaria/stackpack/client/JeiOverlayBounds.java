package br.com.petrickfaria.stackpack.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

/** Optional bounds for the adjacent JEI panels when a container's header has no free space. */
final class JeiOverlayBounds {
    private static final Access ACCESS = find();

    private JeiOverlayBounds() {}

    static boolean addTo(List<SortButtonBounds.Area> obstacles) {
        if (ACCESS == null) {
            return false;
        }
        try {
            Optional<?> runtime = (Optional<?>) ACCESS.runtime.invoke(null);
            if (runtime.isPresent()) {
                Object jei = runtime.get();
                addOverlay(ACCESS.ingredients.invoke(jei), ACCESS.ingredientOverlay, obstacles);
                addOverlay(ACCESS.bookmarks.invoke(jei), ACCESS.bookmarkOverlay, obstacles);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unsupportedVersion) {
            return false;
        }
    }

    private static void addOverlay(Object overlay, Overlay access, List<SortButtonBounds.Area> obstacles)
        throws ReflectiveOperationException {
        if (!(boolean) access.displayed.invoke(overlay)) {
            return;
        }
        Object contents = access.contents.get(overlay);
        for (Method method : ACCESS.areas) {
            Object area = method.invoke(contents);
            obstacles.add(new SortButtonBounds.Area((int) ACCESS.x.invoke(area), (int) ACCESS.y.invoke(area),
                (int) ACCESS.width.invoke(area), (int) ACCESS.height.invoke(area)));
        }
    }

    private static Access find() {
        try {
            var internal = Class.forName("mezz.jei.common.Internal");
            var runtime = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            var contents = Class.forName("mezz.jei.gui.overlay.ingredients.IngredientGridWithNavigation");
            var rectangle = Class.forName("mezz.jei.common.util.ImmutableRect2i");
            return new Access(internal.getMethod("getOptionalJeiRuntime"), runtime.getMethod("getIngredientListOverlay"),
                runtime.getMethod("getBookmarkOverlay"), overlay("mezz.jei.gui.overlay.IngredientListOverlay"),
                overlay("mezz.jei.gui.overlay.bookmarks.BookmarkOverlay"), List.of(contents.getMethod("getBackgroundArea"),
                    contents.getMethod("getIngredientGridArea"), contents.getMethod("getNextPageButtonArea"),
                    contents.getMethod("getBackButtonArea")),
                rectangle.getMethod("x"), rectangle.getMethod("y"), rectangle.getMethod("width"), rectangle.getMethod("height"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unsupportedVersion) {
            return null;
        }
    }

    private static Overlay overlay(String className) throws ReflectiveOperationException {
        var type = Class.forName(className);
        var contents = type.getDeclaredField("contents");
        contents.setAccessible(true);
        return new Overlay(type.getMethod("isListDisplayed"), contents);
    }

    private record Overlay(Method displayed, Field contents) {}

    private record Access(Method runtime, Method ingredients, Method bookmarks, Overlay ingredientOverlay,
                          Overlay bookmarkOverlay, List<Method> areas, Method x, Method y, Method width, Method height) {}
}
