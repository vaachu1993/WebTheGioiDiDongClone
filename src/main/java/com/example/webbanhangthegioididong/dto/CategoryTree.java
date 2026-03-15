package com.example.webbanhangthegioididong.dto;

import com.example.webbanhangthegioididong.model.Category;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CategoryTree {
    private Long id;
    private String name;
    private String slug;
    private String icon;
    private String imageUrl;
    private Integer level;
    private String badge;
    private Integer sortOrder;
    private List<CategoryTree> children;

    public CategoryTree(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.slug = category.getSlug();
        this.icon = category.getIcon();
        this.imageUrl = category.getImageUrl();
        this.level = category.getLevel();
        this.sortOrder = category.getSortOrder();
        this.children = new ArrayList<>();
    }

    public void addChild(CategoryTree child) {
        this.children.add(child);
    }

    public boolean hasIcon() {
        return icon != null && !icon.isEmpty();
    }

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.isEmpty();
    }

    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}

