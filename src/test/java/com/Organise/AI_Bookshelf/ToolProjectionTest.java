
package com.Organise.AI_Bookshelf;

import com.Organise.AI_Bookshelf.entity.CategoryEntity;
import com.Organise.AI_Bookshelf.entity.ToolEntity;
import com.Organise.AI_Bookshelf.entity.UserEntity;
import com.Organise.AI_Bookshelf.projection.ToolSummaryProjection;

import com.Organise.AI_Bookshelf.repository.ToolRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import com.Organise.AI_Bookshelf.dto.ToolSummaryDto;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ToolProjectionTest {

    @Autowired
    private ToolRepository toolRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldReturnToolSummaryProjection() {

        // 1. Create a user
        UserEntity user = new UserEntity();
        user.setName("Projection Test User");
        user.setEmail("projection-test@example.com");
        user.setPassword("test-password");

        entityManager.persist(user);

        // 2. Create a category
        CategoryEntity category = new CategoryEntity();
        category.setName("Projection Test Category");

        entityManager.persist(category);

        // 3. Create a tool
        ToolEntity tool = new ToolEntity();
        tool.setName("ChatGPT");
        tool.setWebsiteUrl("https://chatgpt.com");
        tool.setDescription("AI assistant");
        tool.setUser(user);
        tool.setCategory(category);

        entityManager.persist(tool);

        // Ensure entities are written to the database
        entityManager.flush();

        // 4. Retrieve the projection
        List<ToolSummaryProjection> summaries =
                toolRepository.findToolSummariesByUserId(user.getId());

        // 5. Verify the result
        assertThat(summaries).hasSize(1);

        ToolSummaryProjection result = summaries.get(0);

        assertThat(result.getName()).isEqualTo("ChatGPT");
        assertThat(result.getWebsiteUrl())
                .isEqualTo("https://chatgpt.com");
        assertThat(result.getCategoryName())
                .isEqualTo("Projection Test Category");
    }

    @Test
    void shouldReturnToolSummaryDto() {

        // 1. Create a user
        UserEntity user = new UserEntity();
        user.setName("DTO Test User");
        user.setEmail("dto-test@example.com");
        user.setPassword("test-password");

        entityManager.persist(user);

        // 2. Create a category
        CategoryEntity category = new CategoryEntity();
        category.setName("DTO Test Category");

        entityManager.persist(category);

        // 3. Create a tool
        ToolEntity tool = new ToolEntity();
        tool.setName("Claude");
        tool.setWebsiteUrl("https://claude.ai");
        tool.setDescription("AI assistant");
        tool.setUser(user);
        tool.setCategory(category);

        entityManager.persist(tool);

        entityManager.flush();

        // 4. Retrieve DTO projection
        List<ToolSummaryDto> summaries =
                toolRepository.findToolSummariesUsingDtoByUserId(user.getId());

        // 5. Verify results
        assertThat(summaries).hasSize(1);

        ToolSummaryDto result = summaries.get(0);

        assertThat(result.name()).isEqualTo("Claude");
        assertThat(result.websiteUrl()).isEqualTo("https://claude.ai");
        assertThat(result.categoryName()).isEqualTo("DTO Test Category");
    }

    @Test
    void shouldReturnDynamicProjection() {

        // 1. Create user
        UserEntity user = new UserEntity();
        user.setName("Dynamic Test User");
        user.setEmail("dynamic-test@example.com");
        user.setPassword("test-password");
        entityManager.persist(user);

        // 2. Create category
        CategoryEntity category = new CategoryEntity();
        category.setName("Dynamic Test Category");
        entityManager.persist(category);

        // 3. Create tool
        ToolEntity tool = new ToolEntity();
        tool.setName("ChatGPT");
        tool.setWebsiteUrl("https://chatgpt.com");
        tool.setDescription("AI assistant");
        tool.setUser(user);
        tool.setCategory(category);
        entityManager.persist(tool);

        entityManager.flush();

        // 4. Request projection dynamically
        List<ToolSummaryProjection> results =
                toolRepository.findByUser_IdAndNameContainingIgnoreCase(
                        user.getId(),
                        "chat",
                        ToolSummaryProjection.class
                );

        // 5. Verify
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("ChatGPT");
        assertThat(results.get(0).getWebsiteUrl())
                .isEqualTo("https://chatgpt.com");
    }

    @Test
    void shouldReturnOnlyToolsBelongingToRequestedUser() {

        // Create User A
        UserEntity userA = new UserEntity();
        userA.setName("User A");
        userA.setEmail("user-a@example.com");
        userA.setPassword("test-password");
        entityManager.persist(userA);

        // Create User B
        UserEntity userB = new UserEntity();
        userB.setName("User B");
        userB.setEmail("user-b@example.com");
        userB.setPassword("test-password");
        entityManager.persist(userB);

        // Create category
        CategoryEntity category = new CategoryEntity();
        category.setName("Isolation Test Category");
        entityManager.persist(category);

        // User A's tool
        ToolEntity toolA = new ToolEntity();
        toolA.setName("ChatGPT");
        toolA.setWebsiteUrl("https://chatgpt.com");
        toolA.setUser(userA);
        toolA.setCategory(category);
        entityManager.persist(toolA);

        // User B's tool
        ToolEntity toolB = new ToolEntity();
        toolB.setName("Claude");
        toolB.setWebsiteUrl("https://claude.ai");
        toolB.setUser(userB);
        toolB.setCategory(category);
        entityManager.persist(toolB);

        entityManager.flush();

        // Fetch only User A's tools
        List<ToolSummaryProjection> results =
                toolRepository.findToolSummariesByUserId(userA.getId());

        // Verify isolation
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("ChatGPT");
    }

    @Test
    void shouldReturnOnlyToolsMatchingKeyword() {

        UserEntity user = new UserEntity();
        user.setName("Search Test User");
        user.setEmail("search-test@example.com");
        user.setPassword("test-password");
        entityManager.persist(user);

        CategoryEntity category = new CategoryEntity();
        category.setName("Search Test Category");
        entityManager.persist(category);

        String[] toolNames = {"ChatGPT", "Claude", "Gemini"};

        for (String name : toolNames) {
            ToolEntity tool = new ToolEntity();
            tool.setName(name);
            tool.setWebsiteUrl("https://" + name.toLowerCase() + ".com");
            tool.setUser(user);
            tool.setCategory(category);
            entityManager.persist(tool);
        }

        entityManager.flush();

        List<ToolSummaryProjection> results =
                toolRepository.findByUser_IdAndNameContainingIgnoreCase(
                        user.getId(),
                        "chat",
                        ToolSummaryProjection.class
                );

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("ChatGPT");
    }

}
