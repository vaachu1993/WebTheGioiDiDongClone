package com.example.webbanhangthegioididong.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên là bắt buộc")
    private String name;

    // URL-friendly slug for SEO
    @Column(name = "slug")
    private String slug;

    // Parent category ID for hierarchical structure
    // null = parent category (level 1)
    // non-null = child category (level 2+)
    @Column(name = "parent_id")
    private Long parentId;

    // FontAwesome icon class (e.g., "fas fa-mobile-alt")
    @Column(name = "icon")
    private String icon;

    // Image URL for category thumbnail (alternative to icon)
    @Column(name = "image_url")
    private String imageUrl;

    // Category level (1 = parent, 2 = child, etc.)
    @Column(name = "level")
    private Integer level;

    // Sort order for display
    @Column(name = "sort_order")
    private Integer sortOrder;

    // Helper method to check if this is a parent category
    @Transient
    public boolean isParent() {
        return parentId == null;
    }

    // Helper method to check if this is a child category
    @Transient
    public boolean isChild() {
        return parentId != null;
    }

    // Get level badge (L1, L2, L3, etc.)
    @Transient
    public String getLevelBadge() {
        if (level != null) {
            return "L" + level;
        }
        return isParent() ? "L1" : "L2";
    }

    // Check if has icon
    @Transient
    public boolean hasIcon() {
        return icon != null && !icon.isEmpty();
    }

    // Check if has image
    @Transient
    public boolean hasImage() {
        return imageUrl != null && !imageUrl.isEmpty();
    }
}

