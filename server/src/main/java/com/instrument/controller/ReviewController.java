package com.instrument.controller;

import com.instrument.entity.Comment;
import com.instrument.entity.Product;
import com.instrument.repository.CommentRepository;
import com.instrument.service.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final CommentRepository commentRepo;
    private final ProductService productService;

    public ReviewController(CommentRepository commentRepo, ProductService productService) {
        this.commentRepo = commentRepo;
        this.productService = productService;
    }

    /** 随机获取全部已发布评价，供首页展示 */
    @GetMapping("/shuffle")
    public List<Map<String, Object>> shuffleReviews() {
        List<Comment> all = new ArrayList<>(commentRepo
            .findByTargetTypeOrderByCreateTimeDesc("product", PageRequest.of(0, 500))
            .stream().filter(c -> "PUBLISHED".equals(c.getStatus())).toList());
        Collections.shuffle(all);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Comment c : all) {
            Product p = productService.getProductById(c.getTargetId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("author", c.getAuthor());
            item.put("content", c.getContent());
            item.put("rating", c.getRating() != null ? c.getRating() : 5);
            item.put("productId", p != null ? p.getId() : null);
            item.put("productName", p != null ? p.getName() : null);
            list.add(item);
        }
        return list;
    }

    /** 通过Spring Security获取当前登录用户名，未登录返回null */
    private String getLoginUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return null;
    }

    // 获取产品评价列表
    // 可见性规则:
    //   - 已发布( PUBLISHED ) → 所有人可见
    //   - 待审核( PENDING )   → 游客(未登录)全部可见 / 登录用户仅自己的待审核可见
    @GetMapping("/product/{productId}")
    public Map<String, Object> getReviews(@PathVariable Long productId,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "6") int size,
                                          @RequestParam(required = false) String myPending) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        var comments = commentRepo.findByTargetTypeAndTargetIdAndStatusOrderByCreateTimeDesc("product", productId, "PUBLISHED", pageable);
        long totalPublished = commentRepo.countByTargetTypeAndTargetIdAndStatus("product", productId, "PUBLISHED");

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> items = new ArrayList<>();

        String loginUser = getLoginUsername();
        boolean isGuest = (loginUser == null || loginUser.isEmpty());

        // ===== 待审核评论（插入到列表头部） =====
        if (isGuest) {
            // 游客：可以看到所有待审核评论
            var pendingComments = commentRepo.findByTargetTypeAndTargetIdAndStatusOrderByCreateTimeDesc(
                "product", productId, "PENDING",
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createTime")));
            for (Comment c : pendingComments) {
                Map<String, Object> item = mapComment(c);
                item.put("pending", true);
                items.add(0, item);
            }
        } else {
            // 登录用户：仅能看到自己发布的待审核评论
            List<String> authorNames = new ArrayList<>();
            if (loginUser != null && !loginUser.isEmpty()) {
                authorNames.add(loginUser);
            }
            // 同时兼容游客提交时通过 sessionStorage 传递的 myPending 参数
            if (myPending != null && !myPending.isEmpty() && !authorNames.contains(myPending)) {
                authorNames.add(myPending);
            }
            for (String author : authorNames) {
                commentRepo.findByTargetTypeAndTargetIdAndStatusOrderByCreateTimeDesc(
                    "product", productId, "PENDING",
                    PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createTime")))
                    .forEach(c -> {
                        if (c.getAuthor() != null && c.getAuthor().equals(author)) {
                            Map<String, Object> item = mapComment(c);
                            item.put("pending", true);
                            items.add(0, item);
                        }
                    });
            }
        }

        // ===== 已发布评论 =====
        for (Comment c : comments) {
            items.add(mapComment(c));
        }

        // 游客统计包含待审核数，登录用户只统计已发布
        long total = totalPublished;
        if (isGuest) {
            long pendingCount = commentRepo.countByTargetTypeAndTargetIdAndStatus("product", productId, "PENDING");
            total = totalPublished + pendingCount;
        }

        result.put("items", items);
        result.put("total", total);
        result.put("page", page);
        result.put("totalPages", Math.max(1, (int) Math.ceil((double) total / size)));
        return result;
    }

    private Map<String, Object> mapComment(Comment c) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", c.getId());
        item.put("author", c.getAuthor());
        item.put("content", c.getContent());
        item.put("rating", c.getRating() != null ? c.getRating() : 5);
        item.put("userType", c.getUserType() != null ? c.getUserType() : "guest");
        item.put("createTime", c.getCreateTime() != null ? c.getCreateTime().toString().replace("T", " ") : "");
        return item;
    }

    // 提交评价
    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitReview(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Long productId = Long.valueOf(body.get("productId").toString());
            String content = body.getOrDefault("content", "").toString().trim();
            int rating = body.containsKey("rating") ? Integer.parseInt(body.get("rating").toString()) : 5;

            if (content.isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入评价内容");
                return ResponseEntity.badRequest().body(result);
            }
            if (rating < 1 || rating > 5) {
                result.put("success", false);
                result.put("message", "评分需在1-5之间");
                return ResponseEntity.badRequest().body(result);
            }

            Comment comment = new Comment();
            comment.setTargetType("product");
            comment.setTargetId(productId);
            comment.setContent(content);
            comment.setRating(rating);

            // 判断是否登录用户（通过Spring Security，而非裸session属性）
            String loginUser = getLoginUsername();
            if (loginUser != null && !loginUser.isEmpty()) {
                comment.setAuthor(loginUser);
                comment.setUserType("registered");
            } else {
                String nickname = body.getOrDefault("nickname", "匿名用户").toString().trim();
                if (nickname.isEmpty()) nickname = "匿名用户";
                comment.setAuthor(nickname);
                comment.setUserType("guest");
            }

            // 提交后设为待审核
            comment.setStatus("PENDING");
            commentRepo.save(comment);

            // 记住该评论ID，让作者能看到自己的待审核评论
            result.put("success", true);
            result.put("message", "评价已提交，审核通过后将公开展示");
            result.put("commentId", comment.getId());
            result.put("author", comment.getAuthor());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "提交失败: " + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }
}
