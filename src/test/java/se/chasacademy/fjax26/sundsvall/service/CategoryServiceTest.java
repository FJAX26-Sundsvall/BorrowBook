package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryServiceTest {

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @Test
    public void shouldReturnImmutableSet() {
        // Arrange
        ActivityService activityService = new ActivityService(new InMemoryActivityRepository());
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, activityService);

        // Act
        List<Category> immutableMap = categoryService.getAll();
    
        // Assert
        assertThrows(UnsupportedOperationException.class, immutableMap::removeFirst);
    
    }

    @Test
    public void shouldCreateCategory() {
        // Arrange
        UserRepository userRepository = new InMemoryUserRepository();
        ActivityService activityService = new ActivityService(new InMemoryActivityRepository());
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, activityService);

        String idName = "SKOR";
        String displayName = "Skor";

        // Act
        categoryService.createCategory(defaultUser, idName, displayName, userRepository.generateRandomId(), null);
        List<Category> categories = categoryService.getAll();

        // Assert
        assertEquals(idName, categoryService.getCategoryById(idName).id());
        assertEquals(displayName, categoryService.getCategoryById(idName).displayName());

    }

}
