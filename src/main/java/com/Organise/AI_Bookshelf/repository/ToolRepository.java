
package com.Organise.AI_Bookshelf.repository;

import com.Organise.AI_Bookshelf.dto.ToolSummaryDto;
import com.Organise.AI_Bookshelf.entity.ToolEntity;
import com.Organise.AI_Bookshelf.projection.ToolSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ToolRepository extends JpaRepository<ToolEntity, Long> {

    Optional<ToolEntity> findByIdAndUser_Id(Long id, Long userId);

    // Duplicate checks within one user's bookshelf
    boolean existsByUser_IdAndName(Long userId, String name);

    boolean existsByUser_IdAndWebsiteUrl(Long userId, String websiteUrl);

    boolean existsByUser_IdAndNameAndIdNot(
            Long userId, String name, Long id
    );

    boolean existsByUser_IdAndWebsiteUrlAndIdNot(
            Long userId, String websiteUrl, Long id
    );

    // Get all tools belonging to one user
    Page<ToolEntity> findAllByUser_Id(Long userId, Pageable pageable);

    // Filter by category within one user's bookshelf
    Page<ToolEntity> findByUser_IdAndCategory_Name(
            Long userId,
            String categoryName,
            Pageable pageable
    );

    // Search within one user's bookshelf
    @Query("""
        SELECT t
        FROM ToolEntity t
        JOIN t.category c
        WHERE t.user.id = :userId
        AND (
            LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
    """)
    Page<ToolEntity> searchUserTools(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // Interface-based projection
    @Query("""
        SELECT
            t.name AS name,
            t.websiteUrl AS websiteUrl,
            c.name AS categoryName
        FROM ToolEntity t
        JOIN t.category c
        WHERE t.user.id = :userId
    """)
    List<ToolSummaryProjection> findToolSummariesByUserId(
            @Param("userId") Long userId
    );

    // DTO-based projection
    @Query("""
        SELECT new com.Organise.AI_Bookshelf.dto.ToolSummaryDto(
            t.name,
            t.websiteUrl,
            c.name
        )
        FROM ToolEntity t
        JOIN t.category c
        WHERE t.user.id = :userId
    """)
    List<ToolSummaryDto> findToolSummariesUsingDtoByUserId(
            @Param("userId") Long userId
    );

    // Dynamic projection within one user's bookshelf
    <T> List<T> findByUser_IdAndNameContainingIgnoreCase(
            Long userId,
            String name,
            Class<T> type
    );
}
