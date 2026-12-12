import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты перечисления {@link Category}: требование задания — не менее десяти категорий.
 */
public class CategoryTest {

    /**
     * Категорий не меньше десяти.
     */
    @Test
    @DisplayName("Категорий не меньше десяти")
    void atLeastTenCategories() {
        assertTrue(Category.values().length >= 10);
    }

    /**
     * У каждой категории есть непустое название, и все названия различны.
     */
    @Test
    @DisplayName("У каждой категории есть уникальное непустое название")
    void titlesAreNotEmptyAndUnique() {
        Set<String> titles = new HashSet<>();
        for (Category category : Category.values()) {
            assertFalse(category.getTitle().trim().isEmpty());
            titles.add(category.getTitle());
        }

        assertEquals(Category.values().length, titles.size());
    }

    /**
     * Строковое представление совпадает с названием, а не с именем константы.
     */
    @Test
    @DisplayName("toString возвращает русское название")
    void toStringReturnsTitle() {
        assertEquals("Продукты", Category.FOOD.toString());
    }
}
