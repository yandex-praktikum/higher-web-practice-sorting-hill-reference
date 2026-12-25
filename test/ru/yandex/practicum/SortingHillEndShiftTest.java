/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.SortingHandler;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingHillEndShiftTest {

    @Test
    @SuppressWarnings("unchecked")
    void endShiftRemovesSeveralUnfinishedTrainsWithoutConcurrentModification() throws Exception {
        Constructor<SortingHill> hillConstructor = SortingHill.class.getDeclaredConstructor(int.class);
        hillConstructor.setAccessible(true);
        SortingHill hill = hillConstructor.newInstance(4);

        SortingHandler noOpWatcher = (SortingHandler) Proxy.newProxyInstance(
                SortingHandler.class.getClassLoader(),
                new Class<?>[]{SortingHandler.class},
                (proxy, method, args) -> {
                    Class<?> returnType = method.getReturnType();
                    if (returnType == boolean.class) {
                        return false;
                    }
                    if (returnType == int.class) {
                        return 0;
                    }
                    if (returnType == long.class) {
                        return 0L;
                    }
                    if (Map.class.isAssignableFrom(returnType)) {
                        return Collections.emptyMap();
                    }
                    return null;
                });
        setField(hill, "hiddenWatchHandler", noOpWatcher);

        Map<Integer, String> assignedPaths = (Map<Integer, String>) getField(hill, "assignedPaths");
        Map<String, List<String>> trainsFormed =
                (Map<String, List<String>>) getField(hill, "trainsFormed");
        assignedPaths.put(1, "0001");
        assignedPaths.put(2, "0002");
        assignedPaths.put(3, "0003");
        assignedPaths.put(4, null);
        trainsFormed.put("0001", new ArrayList<>(List.of("ЭВЛ-16")));
        trainsFormed.put("0002", new ArrayList<>(List.of("ЭВЛ-16")));
        trainsFormed.put("0003", new ArrayList<>());

        Method handleEvent = SortingHill.class.getDeclaredMethod("handleEvent", String.class);
        handleEvent.setAccessible(true);

        assertDoesNotThrow(() -> handleEvent.invoke(hill, "окончание работ"));
        assertTrue(assignedPaths.isEmpty());
        assertTrue(trainsFormed.isEmpty());
    }

    private static Object getField(SortingHill hill, String name) throws Exception {
        Field field = SortingHill.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(hill);
    }

    private static void setField(SortingHill hill, String name, Object value) throws Exception {
        Field field = SortingHill.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(hill, value);
    }
}
