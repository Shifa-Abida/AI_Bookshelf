
package com.Organise.AI_Bookshelf.service;

import com.Organise.AI_Bookshelf.dto.ToolRequestDto;
import com.Organise.AI_Bookshelf.dto.ToolResponseDto;
import com.Organise.AI_Bookshelf.dto.ToolSummaryDto;
import com.Organise.AI_Bookshelf.entity.CategoryEntity;
import com.Organise.AI_Bookshelf.entity.ToolEntity;
import com.Organise.AI_Bookshelf.entity.UserEntity;
import com.Organise.AI_Bookshelf.exception.ToolAlreadyExistsException;
import com.Organise.AI_Bookshelf.exception.ToolNotFoundException;
import com.Organise.AI_Bookshelf.projection.ToolSummaryProjection;
import com.Organise.AI_Bookshelf.repository.CategoryRepository;
import com.Organise.AI_Bookshelf.repository.ToolRepository;
import com.Organise.AI_Bookshelf.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ToolService {

    private final ToolRepository toolRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final CategoryRepository categoryRepository;

    // Find a user or reject the request
    private UserEntity getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found with id: " + userId
                        )
                );
    }

    // Find a tool only if it belongs to the requested user
    private ToolEntity getUserTool(Long id, Long userId) {
        return toolRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() ->
                        new ToolNotFoundException(
                                "Tool not found with id: " + id
                        )
                );
    }

    // Find an existing shared category or create it
    private CategoryEntity getOrCreateCategory(String categoryName) {
        return categoryRepository.findByName(categoryName)
                .orElseGet(() -> {
                    CategoryEntity newCategory = new CategoryEntity();
                    newCategory.setName(categoryName);
                    return categoryRepository.save(newCategory);
                });
    }

    // Convert entity into response DTO
    private ToolResponseDto mapToResponse(ToolEntity toolEntity) {

        ToolResponseDto response = new ToolResponseDto();

        response.setId(toolEntity.getId());
        response.setName(toolEntity.getName());
        response.setDescription(toolEntity.getDescription());
        response.setCategory(toolEntity.getCategory().getName());
        response.setWebsiteUrl(toolEntity.getWebsiteUrl());
        response.setPricing(toolEntity.getPricing());

        return response;
    }

    // Save a tool for a specific user
    public ToolResponseDto saveTool(Long userId, ToolEntity toolEntity) {

        UserEntity user = getUser(userId);
        toolEntity.setUser(user);

        return mapToResponse(toolRepository.save(toolEntity));
    }

    // Get all tools belonging to a user
    public Page<ToolResponseDto> getAllTools(
            Long userId,
            Pageable pageable
    ) {
        Page<ToolEntity> tools =
                toolRepository.findAllByUser_Id(userId, pageable);

        return tools.map(this::mapToResponse);
    }

    // Interface-based projection
    public List<ToolSummaryProjection> getAllToolSummaries(Long userId) {
        return toolRepository.findToolSummariesByUserId(userId);
    }

    // DTO-based projection
    public List<ToolSummaryDto> getAllToolSummariesUsingDto(Long userId) {
        return toolRepository.findToolSummariesUsingDtoByUserId(userId);
    }

    // Dynamic projection
    public <T> List<T> searchToolSummaries(
            Long userId,
            String keyword,
            Class<T> projectionType
    ) {
        return toolRepository.findByUser_IdAndNameContainingIgnoreCase(
                userId,
                keyword,
                projectionType
        );
    }

    // Search by name, description, or category
    public Page<ToolResponseDto> searchTools(
            Long userId,
            String keyword,
            Pageable pageable
    ) {
        Page<ToolEntity> tools =
                toolRepository.searchUserTools(userId, keyword, pageable);

        return tools.map(this::mapToResponse);
    }

    // Get one tool by ID, belonging to the specified user
    public ResponseEntity<ToolResponseDto> getToolById(
            Long userId,
            Long id
    ) {
        ToolEntity tool = getUserTool(id, userId);

        return ResponseEntity.ok(mapToResponse(tool));
    }

    // Create a new tool for a user
    public ToolResponseDto createTool(
            Long userId,
            ToolRequestDto toolDto
    ) {

        UserEntity user = getUser(userId);

        // Check duplicate name within this user's bookshelf
        if (toolRepository.existsByUser_IdAndName(
                userId, toolDto.getName())) {

            throw new ToolAlreadyExistsException(
                    "You already have a tool with this name."
            );
        }

        // Check duplicate website URL within this user's bookshelf
        if (toolDto.getWebsiteUrl() != null
                && !toolDto.getWebsiteUrl().isBlank()
                && toolRepository.existsByUser_IdAndWebsiteUrl(
                userId, toolDto.getWebsiteUrl())) {

            throw new ToolAlreadyExistsException(
                    "You already have a tool with this website URL."
            );
        }

        ToolEntity tool = new ToolEntity();

        tool.setUser(user);
        tool.setName(toolDto.getName());
        tool.setDescription(toolDto.getDescription());
        tool.setWebsiteUrl(toolDto.getWebsiteUrl());
        tool.setPricing(toolDto.getPricing());

        CategoryEntity category =
                getOrCreateCategory(toolDto.getCategory());

        tool.setCategory(category);

        ToolEntity savedTool = toolRepository.save(tool);

        return mapToResponse(savedTool);
    }

    // Update a tool only if it belongs to the specified user
    public ToolResponseDto updateTool(
            Long userId,
            Long id,
            ToolRequestDto toolDto
    ) {

        ToolEntity existingTool = getUserTool(id, userId);

        // Check duplicate name within this user's bookshelf
        if (toolRepository.existsByUser_IdAndNameAndIdNot(
                userId, toolDto.getName(), id)) {

            throw new ToolAlreadyExistsException(
                    "Another tool with this name already exists in your bookshelf."
            );
        }

        // Check duplicate website URL within this user's bookshelf
        if (toolDto.getWebsiteUrl() != null
                && !toolDto.getWebsiteUrl().isBlank()
                && toolRepository.existsByUser_IdAndWebsiteUrlAndIdNot(
                userId, toolDto.getWebsiteUrl(), id)) {

            throw new ToolAlreadyExistsException(
                    "Another tool with this website URL already exists in your bookshelf."
            );
        }

        existingTool.setName(toolDto.getName());
        existingTool.setDescription(toolDto.getDescription());
        existingTool.setWebsiteUrl(toolDto.getWebsiteUrl());
        existingTool.setPricing(toolDto.getPricing());

        CategoryEntity category =
                getOrCreateCategory(toolDto.getCategory());

        existingTool.setCategory(category);

        ToolEntity updatedTool = toolRepository.save(existingTool);

        return mapToResponse(updatedTool);
    }

    // Delete a tool only if it belongs to the specified user
    public void deleteTool(Long userId, Long id) {

        ToolEntity existingTool = getUserTool(id, userId);

        toolRepository.delete(existingTool);
    }

    // Get tools by category within one user's bookshelf
    public Page<ToolResponseDto> getToolsByCategory(
            Long userId,
            String categoryName,
            Pageable pageable
    ) {
        Page<ToolEntity> tools =
                toolRepository.findByUser_IdAndCategory_Name(
                        userId,
                        categoryName,
                        pageable
                );

        return tools.map(this::mapToResponse);
    }
}
