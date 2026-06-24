package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.entity.Product;
import com.instrument.service.CategoryService;
import com.instrument.service.I18nService;
import com.instrument.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/products")
public class FrontProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final I18nService i18nService;

    public FrontProductController(ProductService productService, CategoryService categoryService,
                                   I18nService i18nService) {
        this.productService = productService;
        this.i18nService = i18nService;
        this.categoryService = categoryService;
    }

    // 前台产品列表页面
    @GetMapping
    public String frontProductList(Model model,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "12") int size,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(required = false) String brand,
                                   @RequestParam(required = false) String priceRange,
                                   @RequestParam(required = false) String targetAudience,
                                   @RequestParam(defaultValue = "recommended") String sort) {
        Sort sortObj = Sort.by(Sort.Direction.DESC, "updatedAt");
        if ("price-low".equals(sort)) sortObj = Sort.by(Sort.Direction.ASC, "price");
        else if ("price-high".equals(sort)) sortObj = Sort.by(Sort.Direction.DESC, "price");
        else if ("newest".equals(sort)) sortObj = Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable pageable = PageRequest.of(page, size, sortObj);
        Page<Product> productsPage;

        // 按优先级应用筛选
        if (category != null && !category.isEmpty()) {
            productsPage = productService.getProductsByCategory(category, pageable);
        } else if (priceRange != null && !priceRange.isEmpty()) {
            productsPage = productService.getProductsByPriceRange(priceRange, pageable);
        } else {
            productsPage = productService.getAllProducts(pageable);
        }

        // 品牌和适用人群在内存中过滤（数据量不大）
        List<Product> products = productsPage.getContent();
        if (brand != null && !brand.isEmpty()) {
            products = products.stream()
                .filter(p -> brand.equals(p.getBrand()))
                .toList();
        }
        if (targetAudience != null && !targetAudience.isEmpty()) {
            products = products.stream()
                .filter(p -> targetAudience.equals(p.getTargetAudience()))
                .toList();
        }

        long totalProducts = productsPage.getTotalElements();

        // 多语言填充
        i18nService.fillProducts(products, i18nService.currentLang());

        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", (int) Math.ceil((double) totalProducts / size));
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("activePage", "products");

        // 筛选参数回显
        model.addAttribute("selectedCategory", category != null ? category : "");
        model.addAttribute("selectedBrand", brand != null ? brand : "");
        model.addAttribute("selectedPriceRange", priceRange != null ? priceRange : "");
        model.addAttribute("selectedAudience", targetAudience != null ? targetAudience : "");
        model.addAttribute("selectedSort", sort);

        // 动态下拉数据
        try {
            model.addAttribute("allCategories", categoryService.getCategoriesByType(Category.CategoryType.PRODUCT_CATEGORY));
        } catch (Exception e) { model.addAttribute("allCategories", List.of()); }
        try {
            model.addAttribute("allBrands", categoryService.getCategoriesByType(Category.CategoryType.BRAND));
        } catch (Exception e) { model.addAttribute("allBrands", List.of()); }

        // 推荐产品（取featured标记的，最多4个）
        List<Product> featuredList = productService.getFeaturedProducts();
        if (featuredList.size() > 4) featuredList = featuredList.subList(0, 4);
        i18nService.fillProducts(featuredList, i18nService.currentLang());
        model.addAttribute("featuredProducts", featuredList);

        return "products";
    }

    // 前台产品详情页面
    @GetMapping("/{id}")
    public String frontProductDetail(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);

        if (product != null) {
            // 多语言翻译产品名称、简要描述、详细描述
            String lang = i18nService.currentLang();
            i18nService.fillProduct(product, lang);
            model.addAttribute("product", product);

            // 解析主图列表供模板使用
            java.util.List<String> imageList = new java.util.ArrayList<>();
            String mainImages = product.getMainImages();
            if (mainImages != null && !mainImages.trim().isEmpty()) {
                String trimmed = mainImages.trim();
                // 支持JSON数组格式: ["url1","url2"] 或 base64数据
                if (trimmed.startsWith("[")) {
                    try {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        java.util.List<String> parsedList = mapper.readValue(trimmed,
                            new com.fasterxml.jackson.core.type.TypeReference<java.util.List<String>>(){});
                        for (String url : parsedList) {
                            if (url != null && !url.trim().isEmpty()) {
                                imageList.add(url.trim());
                            }
                        }
                    } catch (Exception e) {
                        // JSON解析失败，回退到简单逗号分割
                        for (String url : trimmed.split(",")) {
                            String t = url.trim();
                            if (!t.isEmpty() && !t.equals("[") && !t.equals("]")) {
                                imageList.add(t);
                            }
                        }
                    }
                } else {
                    // 普通逗号分隔的URL列表
                    for (String url : trimmed.split(",")) {
                        String t = url.trim();
                        if (!t.isEmpty()) {
                            imageList.add(t);
                        }
                    }
                }
            }
            // 如果主图列表为空，尝试用单张imageUrl兜底
            if (imageList.isEmpty() && product.getImageUrl() != null && !product.getImageUrl().trim().isEmpty()
                && !product.getImageUrl().startsWith("data:")) {
                imageList.add(product.getImageUrl());
            }
            model.addAttribute("imageList", imageList);

            // 解析规格数据 → 提取型号选项供模板使用
            java.util.List<java.util.Map<String, Object>> specOptions = new java.util.ArrayList<>();
            boolean hasSpecData = false;
            String priceRange = null;
            String priceInventoryJson = product.getPriceInventoryData();
            if (priceInventoryJson != null && !priceInventoryJson.trim().isEmpty()
                && !"[]".equals(priceInventoryJson.trim())) {
                try {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    // 先解析specValuesData构建规格值→图片的映射
                    java.util.Map<String, String> specImageMap = new java.util.LinkedHashMap<>();
                    String specValuesJson = product.getSpecValuesData();
                    if (specValuesJson != null && !specValuesJson.trim().isEmpty()
                        && !"[]".equals(specValuesJson.trim())) {
                        java.util.List<java.util.Map<String, Object>> specValuesList = mapper.readValue(
                            specValuesJson, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>(){});
                        for (java.util.Map<String, Object> sv : specValuesList) {
                            String value = sv.get("value") != null ? sv.get("value").toString() : "";
                            String image = sv.get("image") != null ? sv.get("image").toString() : "";
                            if (!value.isEmpty()) {
                                specImageMap.put(value, image);
                            }
                        }
                    }
                    // 解析priceInventory构建specOptions
                    java.util.List<java.util.Map<String, Object>> priceList = mapper.readValue(
                        priceInventoryJson, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>(){});
                    double minPrice = Double.MAX_VALUE, maxPrice = 0;
                    for (int i = 0; i < priceList.size(); i++) {
                        java.util.Map<String, Object> entry = priceList.get(i);
                        java.util.Map<String, Object> option = new java.util.LinkedHashMap<>();
                        // 从specs数组提取规格值（格式: "规格名:规格值"）
                        Object specsObj = entry.get("specs");
                        String specDisplay = "";
                        String specImage = "";
                        if (specsObj instanceof java.util.List) {
                            java.util.List<String> specs = (java.util.List<String>) specsObj;
                            java.util.List<String> specNames = new java.util.ArrayList<>();
                            for (String s : specs) {
                                int colonIdx = s.indexOf(':');
                                String sv = colonIdx >= 0 ? s.substring(colonIdx + 1) : s;
                                specNames.add(i18nService.translateText(sv, lang));
                                // 查找该规格值的图片
                                String img = specImageMap.get(sv);
                                if (img != null && !img.isEmpty()) {
                                    specImage = img;
                                }
                            }
                            specDisplay = String.join(" / ", specNames);
                        }
                        option.put("specValue", specDisplay.isEmpty() ? ("型号" + (i + 1)) : specDisplay);
                        option.put("specImage", specImage); // SKU专有图片（可能为空）
                        // 价格
                        Object priceObj = entry.get("price");
                        double skuPrice = product.getPrice();
                        if (priceObj != null) {
                            try { skuPrice = Double.parseDouble(priceObj.toString()); }
                            catch (NumberFormatException e) { }
                        }
                        option.put("price", skuPrice);
                        if (skuPrice < minPrice) minPrice = skuPrice;
                        if (skuPrice > maxPrice) maxPrice = skuPrice;
                        // 库存
                        Object stockObj = entry.get("stock");
                        if (stockObj instanceof Number) {
                            option.put("stock", ((Number) stockObj).intValue());
                        } else {
                            option.put("stock", product.getStockQuantity());
                        }
                        option.put("selected", false); // 默认全部不选中，显示价格区间
                        specOptions.add(option);
                    }
                    hasSpecData = !specOptions.isEmpty();
                    // 计算总库存：只要有一个SKU有库存就算有货
                    int totalSkuStock = 0;
                    for (java.util.Map<String, Object> opt : specOptions) {
                        Object s = opt.get("stock");
                        if (s instanceof Number && ((Number) s).intValue() > 0) {
                            totalSkuStock += ((Number) s).intValue();
                        }
                    }
                    model.addAttribute("hasAnySkuStock", totalSkuStock > 0);
                    model.addAttribute("totalSkuStock", totalSkuStock);
                    // 价格区间
                    if (hasSpecData) {
                        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");
                        if (minPrice == maxPrice) {
                            priceRange = "¥" + df.format(minPrice);
                        } else {
                            priceRange = "¥" + df.format(minPrice) + " - ¥" + df.format(maxPrice);
                        }
                    }
                } catch (Exception e) {
                    hasSpecData = false;
                }
            }
            model.addAttribute("specOptions", specOptions);
            model.addAttribute("hasSpecData", hasSpecData);
            model.addAttribute("priceRange", priceRange);

            // 解析赠品数据
            java.util.List<java.util.Map<String, String>> giftList = new java.util.ArrayList<>();
            String giftsJson = product.getGifts();
            if (giftsJson != null && !giftsJson.trim().isEmpty()) {
                try {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    java.util.List<java.util.Map<String, Object>> parsedGifts = mapper.readValue(
                        giftsJson, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>(){});
                    for (java.util.Map<String, Object> g : parsedGifts) {
                        java.util.Map<String, String> gift = new java.util.LinkedHashMap<>();
                        String giftName = g.get("name") != null ? g.get("name").toString() : "";
                        gift.put("name", i18nService.translateText(giftName, lang));
                        gift.put("image", g.get("image") != null ? g.get("image").toString() : "");
                        giftList.add(gift);
                    }
                } catch (Exception e) {
                    // JSON解析失败，忽略
                }
            }
            model.addAttribute("giftList", giftList);

            // 预计算评分星星数据
            double rating = product.getRating();
            int fullStars = (int) rating;
            boolean halfStar = (rating - fullStars) >= 0.5;
            model.addAttribute("fullStars", fullStars);
            model.addAttribute("halfStar", halfStar);

            // 预格式化价格
            model.addAttribute("displayPrice", product.getDisplayPrice());
            double origPrice = product.getOriginalPrice();
            model.addAttribute("hasDiscount", origPrice > 0 && origPrice > product.getPrice());

            return "product-detail";
        } else {
            return "404";
        }
    }

    // 相关产品推荐API
    @GetMapping("/related/{id}")
    @ResponseBody
    public java.util.List<java.util.Map<String, Object>> relatedProducts(@PathVariable Long id) {
        Product current = productService.getProductById(id);
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        if (current == null) return result;

        // 取同分类的其他产品，最多6个
        Pageable pageable = PageRequest.of(0, 6);
        Page<Product> related;
        if (current.getCategory() != null && !current.getCategory().isEmpty()) {
            related = productService.getProductsByCategory(current.getCategory(), pageable);
        } else {
            related = productService.getAllProducts(pageable);
        }

        // 批量翻译相关产品
        java.util.List<Product> relatedList = new java.util.ArrayList<>();
        for (Product p : related.getContent()) {
            if (!p.getId().equals(id)) relatedList.add(p);
        }
        i18nService.fillProducts(relatedList, i18nService.currentLang());

        for (Product p : relatedList) {
            java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("name", p.getName());
            item.put("price", p.getPrice());
            item.put("displayPrice", p.getDisplayPrice());
            item.put("model", p.getModel() != null ? p.getModel() : "");
            // 取第一张主图
            String img = p.getImageUrl();
            String mImages = p.getMainImages();
            if (mImages != null && !mImages.isEmpty()) {
                try {
                    if (mImages.startsWith("[")) {
                        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        var list = mapper.readValue(mImages, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<String>>(){});
                        if (!list.isEmpty() && !list.get(0).startsWith("data:")) img = list.get(0);
                    } else {
                        String first = mImages.split(",")[0].trim();
                        if (!first.startsWith("data:")) img = first;
                    }
                } catch (Exception e) {}
            }
            item.put("image", img != null ? img : "https://picsum.photos/id/1091/400/400");
            result.add(item);
        }
        return result;
    }

    // 前台产品列表（萨克斯专用）
    @GetMapping("/saxophone-products")
    public String saxophoneProducts(Model model) {
        Page<Product> saxophonesPage = productService.getProductsByCategory("萨克斯", Pageable.unpaged());
        List<Product> saxophones = saxophonesPage.getContent();
        i18nService.fillProducts(saxophones, i18nService.currentLang());
        model.addAttribute("products", saxophones);
        model.addAttribute("activePage", "products");

        return "products";
    }
}