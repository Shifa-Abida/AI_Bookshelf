
package com.Organise.AI_Bookshelf.controller;

import com.Organise.AI_Bookshelf.dto.ToolRequestDto;
import com.Organise.AI_Bookshelf.dto.ToolResponseDto;
import com.Organise.AI_Bookshelf.dto.ToolSummaryDto;
import com.Organise.AI_Bookshelf.projection.ToolSummaryProjection;
import com.Organise.AI_Bookshelf.service.ToolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ToolController {

    private final ToolService toolService;

    // Search tools
    @GetMapping("/api/tools/search")
    public ResponseEntity<?> searchTools(
            @RequestParam Long userId,
            @RequestParam String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            Pageable pageable
    ) {

        if (keyword.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Search keyword cannot be blank.");
        }

        if (page != null && page < 0) {
            return ResponseEntity.badRequest()
                    .body("Page number cannot be negative.");
        }

        if (size != null && size <= 0) {
            return ResponseEntity.badRequest()
                    .body("Page size must be greater than zero.");
        }

        return ResponseEntity.ok(
                toolService.searchTools(userId, keyword.trim(), pageable)
        );
    }

    // Create a tool
    @PostMapping("/api/tools")
    public ToolResponseDto createTool(
            @RequestParam Long userId,
            @Valid @RequestBody ToolRequestDto toolDto
    ) {
        return toolService.createTool(userId, toolDto);
    }

    // Interface-based projection
    @GetMapping("/api/tools/summaries")
    public ResponseEntity<List<ToolSummaryProjection>> getAllToolSummaries(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                toolService.getAllToolSummaries(userId)
        );
    }

    // DTO-based projection
    @GetMapping("/api/tools/summaries/dto")
    public ResponseEntity<List<ToolSummaryDto>> getAllToolSummariesUsingDto(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
                toolService.getAllToolSummariesUsingDto(userId)
        );
    }

    // Dynamic projection
    @GetMapping("/api/tools/dynamic-summary")
    public ResponseEntity<List<ToolSummaryDto>> searchDynamicSummary(
            @RequestParam Long userId,
            @RequestParam String keyword
    ) {
        return ResponseEntity.ok(
                toolService.searchToolSummaries(
                        userId,
                        keyword,
                        ToolSummaryDto.class
                )
        );
    }

    // Get all tools or filter by category
    @GetMapping("/api/tools")
    public ResponseEntity<?> getAllTools(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String category,
            Pageable pageable
    ) {

        if (page != null && page < 0) {
            return ResponseEntity.badRequest()
                    .body("Page number cannot be negative.");
        }

        if (size != null && size <= 0) {
            return ResponseEntity.badRequest()
                    .body("Page size must be greater than zero.");
        }

        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(
                    toolService.getToolsByCategory(
                            userId,
                            category,
                            pageable
                    )
            );
        }

        return ResponseEntity.ok(
                toolService.getAllTools(userId, pageable)
        );
    }

    // Get a tool by ID
    @GetMapping("/api/tools/{id}")
    public ResponseEntity<ToolResponseDto> getToolById(
            @RequestParam Long userId,
            @PathVariable Long id
    ) {
        return toolService.getToolById(userId, id);
    }

    // Update a tool
    @PutMapping("/api/tools/{id}")
    public ToolResponseDto updateTool(
            @RequestParam Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ToolRequestDto toolDto
    ) {
        return toolService.updateTool(userId, id, toolDto);
    }

    // Delete a tool
    @DeleteMapping("/api/tools/{id}")
    public ResponseEntity<String> deleteTool(
            @RequestParam Long userId,
            @PathVariable Long id
    ) {
        toolService.deleteTool(userId, id);

        return ResponseEntity.ok("Tool deleted successfully");
    }
}
