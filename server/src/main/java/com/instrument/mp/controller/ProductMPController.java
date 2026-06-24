package com.instrument.mp.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.mp.config.LanguageContext;
import com.instrument.mp.dto.CreateProductDTO;
import com.instrument.mp.dto.ProductPageQuery;
import com.instrument.mp.dto.UpdateProductDTO;
import com.instrument.mp.service.ProductBizService;
import com.instrument.mp.vo.ProductDetailVO;
import com.instrument.mp.vo.ProductListVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 商品 REST API — 多语言支持
 * 请求示例见文件底部注释
 */
@RestController
@RequestMapping("/api/mp/products")
public class ProductMPController {

    private final ProductBizService productService;

    public ProductMPController(ProductBizService productService) {
        this.productService = productService;
    }

    // ===== 1. 新增商品 =====
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateProductDTO dto) {
        Long id = productService.create(dto);
        return ResponseEntity.ok(Map.of("code", 200, "message", "创建成功", "productId", id));
    }

    // ===== 2. 修改商品 =====
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateProductDTO dto) {
        productService.update(id, dto);
        return ResponseEntity.ok(Map.of("code", 200, "message", "更新成功"));
    }

    // ===== 3. 删除商品 =====
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(Map.of("code", 200, "message", "删除成功"));
    }

    // ===== 4. 分页列表 =====
    @GetMapping
    public ResponseEntity<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {

        ProductPageQuery query = new ProductPageQuery();
        query.setPage(page); query.setSize(size);
        query.setCategory(category); query.setBrand(brand);
        query.setStatus(status); query.setKeyword(keyword);

        Page<ProductListVO> result = productService.page(query);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", result.getRecords(),
                "total", result.getTotal(),
                "page", result.getCurrent(),
                "size", result.getSize(),
                "lang", LanguageContext.get()
        ));
    }

    // ===== 5. 单条详情 =====
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id) {
        ProductDetailVO vo = productService.detail(id);
        if (vo == null) {
            return ResponseEntity.status(404).body(Map.of("code", 404, "message", "商品不存在"));
        }
        return ResponseEntity.ok(Map.of("code", 200, "data", vo));
    }
}

/*
==================== 接口调用示例 ====================

### 1. 新增商品（POST /api/mp/products）
curl -X POST http://localhost:8081/api/mp/products \
  -H "Content-Type: application/json" \
  -d '{
    "category": "中音萨克斯",
    "brand": "Rollins",
    "model": "PRO-A1",
    "price": 12800.00,
    "originalPrice": 15800.00,
    "stockQuantity": 50,
    "inStock": true,
    "imageUrl": "https://picsum.photos/400/400",
    "featured": true,
    "sortOrder": 1,
    "status": "published",
    "translations": [
      {
        "langCode": "zh_CN",
        "name": "Rollins 专业中音萨克斯 PRO-A1",
        "subtitle": "旗舰级演奏神器",
        "brief": "采用ACX合金技术，音色温暖饱满，响应迅速",
        "detail": "<p>详细描述HTML...</p>"
      },
      {
        "langCode": "en",
        "name": "Rollins Professional Alto Saxophone PRO-A1",
        "subtitle": "Flagship Performance Instrument",
        "brief": "ACX alloy technology for warm, responsive tone",
        "detail": "<p>Detailed description...</p>"
      }
    ]
  }'

返回:
{
  "code": 200,
  "message": "创建成功",
  "productId": 1
}

### 2. 修改商品（PUT /api/mp/products/1）
curl -X PUT http://localhost:8081/api/mp/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "price": 11800.00,
    "stockQuantity": 30,
    "translations": [
      {
        "langCode": "en",
        "name": "Rollins PRO-A1 Alto Sax (Updated)"
      }
    ]
  }'

### 3. 删除商品（DELETE /api/mp/products/1）
curl -X DELETE http://localhost:8081/api/mp/products/1

### 4. 分页列表（GET /api/mp/products?page=1&size=12&lang=en&status=published）
curl "http://localhost:8081/api/mp/products?page=1&size=12&lang=en&category=中音萨克斯"

返回:
{
  "code": 200,
  "data": [ { "id": 1, "name": "Rollins Professional Alto...", ... } ],
  "total": 25,
  "page": 1,
  "size": 12,
  "lang": "en"
}

### 5. 单条详情（GET /api/mp/products/1?lang=en）
curl "http://localhost:8081/api/mp/products/1?lang=en"

返回:
{
  "code": 200,
  "data": {
    "id": 1,
    "name": "Rollins Professional Alto Saxophone PRO-A1",
    "detail": "<p>Detailed description...</p>",
    "langCode": "en",
    "price": 12800.00,
    ...
  }
}
*/
