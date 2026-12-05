package com.Organise.AI_Bookshelf.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "tools",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_tool_name",
                        columnNames = {"user_id", "name"}
                ),
                @UniqueConstraint(
                        name = "uk_user_tool_website",
                        columnNames = {"user_id", "website_url"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_tool_user_category",
                        columnList = "user_id, category_id"
                )
        }
)

@Getter
@Setter
public class ToolEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tool_user")
    )
    private UserEntity user;

    @Column(nullable = false, length = 150)
    private String name;
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @Column(name = "website_url")
    private String websiteUrl;
    private String pricing;

    @Column(name = "logo_url")
    private String logoUrl;

}