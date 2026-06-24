package com.instrument.mp.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.mp.config.LanguageContext;
import com.instrument.mp.dto.ArticlePageQuery;
import com.instrument.mp.dto.CreateArticleDTO;
import com.instrument.mp.dto.UpdateArticleDTO;
import com.instrument.mp.service.ArticleBizService;
import com.instrument.mp.vo.ArticleAllLangsVO;
import com.instrument.mp.vo.ArticleDetailVO;
import com.instrument.mp.vo.ArticleListVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mp/articles")
public class ArticleMPController {

    private final ArticleBizService articleService;

    public ArticleMPController(ArticleBizService articleService) {
        this.articleService = articleService;
    }

    /** 1. 新增文章 */
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateArticleDTO dto) {
        Long id = articleService.create(dto);
        return ResponseEntity.ok(Map.of("code", 200, "message", "创建成功", "articleId", id));
    }

    /** 2. 修改文章 */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateArticleDTO dto) {
        articleService.update(id, dto);
        return ResponseEntity.ok(Map.of("code", 200, "message", "更新成功"));
    }

    /** 3. 删除文章 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        articleService.delete(id);
        return ResponseEntity.ok(Map.of("code", 200, "message", "删除成功"));
    }

    /** 4. 分页列表 */
    @GetMapping
    public ResponseEntity<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean published,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String keyword) {

        ArticlePageQuery query = new ArticlePageQuery();
        query.setPage(page); query.setSize(size);
        query.setCategory(category); query.setPublished(published);
        query.setFeatured(featured); query.setKeyword(keyword);

        Page<ArticleListVO> result = articleService.page(query);
        return ResponseEntity.ok(Map.of(
                "code", 200, "data", result.getRecords(),
                "total", result.getTotal(), "page", result.getCurrent(),
                "size", result.getSize(), "lang", LanguageContext.get()
        ));
    }

    /** 5. 单条详情 */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id) {
        ArticleDetailVO vo = articleService.detail(id);
        if (vo == null) return ResponseEntity.status(404).body(Map.of("code", 404, "message", "文章不存在"));
        return ResponseEntity.ok(Map.of("code", 200, "data", vo));
    }

    /** 6. 管理端全语种详情（回显用） */
    @GetMapping("/{id}/all-langs")
    public ResponseEntity<Map<String, Object>> allLangs(@PathVariable Long id) {
        ArticleAllLangsVO vo = articleService.allLangs(id);
        if (vo == null) return ResponseEntity.status(404).body(Map.of("code", 404, "message", "文章不存在"));
        return ResponseEntity.ok(Map.of("code", 200, "data", vo));
    }
}

/*
### 6. 管理端全语种详情（GET /api/mp/articles/1/all-langs）
curl "http://localhost:8081/api/mp/articles/1/all-langs"

返回:
{
  "code": 200,
  "data": {
    "id": 1, "author": "Admin", "category": "企业动态",
    "translations": [
      {"langCode": "zh_CN", "title": "Rollins发布新品", "summary": "...", "content": "<p>...</p>"},
      {"langCode": "en_US", "title": "Rollins Launches...", "summary": "...", "content": "<p>...</p>"},
      {"langCode": "ja_JP", "title": "Rollinsが新製品を発表", "summary": "...", "content": "<p>...</p>"}
    ]
  }
}
==================== 接口调用示例 ====================

### 1. 新增文章（POST /api/mp/articles）
curl -X POST http://localhost:8081/api/mp/articles \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Admin",
    "category": "企业动态",
    "imageUrl": "https://picsum.photos/600/400",
    "tags": "萨克斯,新品",
    "published": true,
    "featured": false,
    "sortOrder": 1,
    "translations": [
      {
        "langCode": "zh_CN",
        "title": "Rollins发布全新ACX系列萨克斯",
        "summary": "采用革命性ACX合金技术的新品正式发布",
        "content": "<p>详细内容HTML...</p>"
      },
      {
        "langCode": "en",
        "title": "Rollins Launches New ACX Series Saxophone",
        "summary": "Revolutionary ACX alloy technology officially released",
        "content": "<p>Detailed content...</p>"
      }
    ]
  }'
返回: {"code":200,"message":"创建成功","articleId":1}

### 2. 修改文章（PUT /api/mp/articles/1）
curl -X PUT http://localhost:8081/api/mp/articles/1 \
  -H "Content-Type: application/json" \
  -d '{
    "featured": true,
    "sortOrder": 0,
    "translations": [
      {"langCode": "en", "title": "Updated English Title"}
    ]
  }'

### 3. 删除文章（DELETE /api/mp/articles/1）
curl -X DELETE http://localhost:8081/api/mp/articles/1

### 4. 分页列表（GET /api/mp/articles?page=1&size=10&lang=en）
curl "http://localhost:8081/api/mp/articles?page=1&size=10&lang=en&category=企业动态"

返回:
{"code":200,"data":[{"id":1,"title":"Rollins Launches...","summary":"...","category":"企业动态","author":"Admin","publishDate":"2026-06-18","viewCount":0}],"total":25,"page":1,"size":10,"lang":"en"}

### 5. 单条详情（GET /api/mp/articles/1?lang=en）
curl "http://localhost:8081/api/mp/articles/1?lang=en"

返回:
{"code":200,"data":{"id":1,"title":"Rollins Launches New ACX Series...","summary":"...","content":"<p>Detailed content...</p>","langCode":"en","author":"Admin",...}}
*/
