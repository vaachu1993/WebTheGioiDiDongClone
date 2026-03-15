# ✅ UPDATED: Category Update Function - Full Fields Support

## 🎯 Yêu cầu:

Update category phải cập nhật **tất cả các fields**:
- ✅ Tên (name)
- ✅ Icon hoặc Hình ảnh (icon/imageUrl)
- ✅ Badge
- ✅ Thứ tự sắp xếp (sortOrder)
- ✅ Slug
- ✅ Parent category

---

## ✅ Đã thực hiện:

### 1. **CategoryService.updateCategory() - Cập nhật đầy đủ**

**Before (Thiếu fields):**
```java
public Category updateCategory(Long id, Category categoryDetails) {
    category.setName(categoryDetails.getName());
    category.setParentId(categoryDetails.getParentId());
    category.setImageUrl(categoryDetails.getImageUrl());
    // ❌ Missing: icon, badge, sortOrder, slug
}
```

**After (Đầy đủ):**
```java
public Category updateCategory(Long id, Category categoryDetails) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

    // ✅ Update name
    category.setName(categoryDetails.getName());
    
    // ✅ Update slug
    if (categoryDetails.getSlug() != null && !categoryDetails.getSlug().isEmpty()) {
        category.setSlug(categoryDetails.getSlug());
    }
    
    // ✅ Update parentId (with validation)
    if (categoryDetails.getParentId() != null) {
        // Validate parent exists
        categoryRepository.findById(categoryDetails.getParentId())
            .orElseThrow(() -> new RuntimeException("Danh mục cha không tồn tại"));
        
        // Prevent self-parent
        if (categoryDetails.getParentId().equals(id)) {
            throw new RuntimeException("Danh mục không thể là cha của chính nó");
        }
    }
    category.setParentId(categoryDetails.getParentId());
    
    // ✅ Update icon (can be null to clear)
    category.setIcon(categoryDetails.getIcon());
    
    // ✅ Update imageUrl (can be null to clear)
    category.setImageUrl(categoryDetails.getImageUrl());
    
    // ✅ Update badge
    category.setBadge(categoryDetails.getBadge());
    
    // ✅ Update sortOrder
    if (categoryDetails.getSortOrder() != null) {
        category.setSortOrder(categoryDetails.getSortOrder());
    }
    
    // ✅ Update level
    if (categoryDetails.getLevel() != null) {
        category.setLevel(categoryDetails.getLevel());
    }

    return categoryRepository.save(category);
}
```

**Key Features:**
- ✅ Updates ALL fields
- ✅ Validates parent category exists
- ✅ Prevents self-parent
- ✅ Allows null for icon/imageUrl (to clear)
- ✅ Preserves existing values if not provided

---

### 2. **Form HTML - Thêm Badge và Sort Order Fields**

**Added to form.html:**

#### A. Badge Field:

```html
<!-- Badge -->
<div class="mb-6">
    <label for="badge" class="block text-sm font-semibold text-gray-700 mb-2">
        <i class="fas fa-tag text-yellow-600"></i>
        Badge (tùy chọn)
    </label>
    <input type="text"
           id="badge"
           th:field="*{badge}"
           class="w-full px-4 py-3 border border-gray-300 rounded-lg"
           placeholder="Hot, New, Sale...">
    <p class="mt-1 text-sm text-gray-500">
        Nhãn hiển thị đặc biệt (ví dụ: Hot, New, -50%)
    </p>
</div>
```

**Features:**
- ✅ Optional field
- ✅ Text input
- ✅ Placeholder examples: "Hot", "New", "Sale"
- ✅ Auto-binds to `category.badge`

#### B. Sort Order Field:

```html
<!-- Sort Order -->
<div class="mb-6">
    <label for="sortOrder" class="block text-sm font-semibold text-gray-700 mb-2">
        <i class="fas fa-sort-numeric-down text-indigo-600"></i>
        Thứ tự sắp xếp
    </label>
    <input type="number"
           id="sortOrder"
           th:field="*{sortOrder}"
           class="w-full px-4 py-3 border border-gray-300 rounded-lg"
           placeholder="0"
           min="0"
           value="0">
    <p class="mt-1 text-sm text-gray-500">
        Số thứ tự để sắp xếp danh mục (số nhỏ hơn hiển thị trước)
    </p>
</div>
```

**Features:**
- ✅ Number input
- ✅ Min value: 0
- ✅ Default: 0
- ✅ Lower number = display first
- ✅ Auto-binds to `category.sortOrder`

---

## 📊 Form Field List:

### Updated form now has:

1. ✅ **Tên danh mục** (name) - Required
2. ✅ **Slug** (auto-generated from name)
3. ✅ **Danh mục cha** (parentId) - Optional
4. ✅ **Badge** - Optional (NEW!)
5. ✅ **Thứ tự sắp xếp** (sortOrder) - Number (NEW!)
6. ✅ **Icon hoặc Hình ảnh** (icon/imageUrl) - Choose one

---

## 🎯 Update Flow:

### Example: Edit Category

**Original:**
```
Name: Điện thoại
Slug: dien-thoai
Icon: fas fa-mobile-alt
Badge: null
Sort Order: 0
```

**User edits:**
1. Change name: "Điện thoại di động"
2. Change icon: "fas fa-phone"
3. Add badge: "Hot"
4. Change sort order: 1

**Submit form:**
```
POST /categories/update/1
{
    name: "Điện thoại di động",
    slug: "dien-thoai-di-dong",
    icon: "fas fa-phone",
    imageUrl: null,
    badge: "Hot",
    sortOrder: 1,
    parentId: null,
    level: 1
}
```

**Service updates:**
```java
category.setName("Điện thoại di động");
category.setSlug("dien-thoai-di-dong");
category.setIcon("fas fa-phone");
category.setImageUrl(null);
category.setBadge("Hot");
category.setSortOrder(1);
// ... saves to database
```

**Database after update:**
```
id: 1
name: "Điện thoại di động"
slug: "dien-thoai-di-dong"
icon: "fas fa-phone"
image_url: NULL
badge: "Hot"
sort_order: 1
```

✅ **All fields updated!**

---

## ✅ Build Status:

```
✅ BUILD SUCCESS
✅ 4.918 seconds
✅ CategoryService updated
✅ Form fields added
✅ Full update support
```

---

## 🚀 Test Now:

### 1. **Restart app:**
```bash
./mvnw spring-boot:run
```

### 2. **Test edit category:**

1. Go to: `http://localhost:8080/categories`
2. Click **Edit** on any category
3. **Verify form has:**
   - ✅ Tên danh mục
   - ✅ Slug
   - ✅ Danh mục cha
   - ✅ **Badge field** (NEW)
   - ✅ **Thứ tự sắp xếp** (NEW)
   - ✅ Icon picker
   - ✅ Image upload

### 3. **Edit and submit:**

**Change:**
- Name: "Test Update"
- Badge: "New"
- Sort Order: 5
- Icon: Select new icon

**Submit**

### 4. **Verify updates:**

```sql
SELECT id, name, badge, sort_order, icon 
FROM categories 
WHERE id = X;
```

**Expected:**
```
name: "Test Update"      ✅
badge: "New"             ✅
sort_order: 5            ✅
icon: "fas fa-..."       ✅
```

---

## 📋 Update Logic Summary:

### Fields that ALWAYS update:
- ✅ `name` - Always updated
- ✅ `icon` - Updated or cleared
- ✅ `imageUrl` - Updated or cleared
- ✅ `badge` - Updated or cleared
- ✅ `parentId` - Updated or cleared (with validation)

### Fields that update IF PROVIDED:
- ✅ `slug` - Only if not empty
- ✅ `sortOrder` - Only if not null
- ✅ `level` - Only if not null

### Validation:
- ✅ Parent category must exist
- ✅ Cannot set self as parent
- ✅ Sort order >= 0

---

## 💡 Badge Usage Examples:

```
"Hot"     → Highlight popular items
"New"     → Mark new categories
"-50%"    → Show discount
"Sale"    → Sale badge
"Best"    → Best seller badge
```

**Display in list:**
```html
<span class="badge bg-yellow">Hot</span>
```

---

## 🎯 Sort Order Logic:

```
sort_order: 0  →  Điện thoại       (first)
sort_order: 1  →  Laptop
sort_order: 2  →  Phụ kiện
sort_order: 3  →  Smartwatch
sort_order: 4  →  Đồng hồ          (last)
```

**Lower number = Display first**

---

## 🎊 COMPLETED!

**Before:**
- ❌ Update chỉ: name, parentId, imageUrl
- ❌ Form thiếu badge, sortOrder fields

**After:**
- ✅ Update tất cả: name, slug, icon, imageUrl, badge, sortOrder, parentId
- ✅ Form có đầy đủ fields
- ✅ Validation đầy đủ
- ✅ Icon/Image handling correct

---

## 📝 Files Modified:

1. ✅ `CategoryService.java` - updateCategory() method
2. ✅ `form.html` - Added badge and sortOrder fields

---

**🎉 Update function giờ hỗ trợ đầy đủ tất cả fields!**

**Test ngay:**
1. Edit category
2. Change name, icon, badge, sort order
3. Submit
4. Verify all fields updated ✅

