package com.instrument.controller;

import com.instrument.entity.News;
import com.instrument.entity.Product;
import com.instrument.repository.NewsRepository;
import com.instrument.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class SearchController {

    private static final int NEWS_PAGE_SIZE = 6;

    private final ProductRepository productRepository;
    private final NewsRepository newsRepository;

    @Autowired
    public SearchController(ProductRepository productRepository,
                           NewsRepository newsRepository) {
        this.productRepository = productRepository;
        this.newsRepository = newsRepository;
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false, defaultValue = "") String query,
                         @RequestParam(required = false) String type,
                         @RequestParam(required = false, defaultValue = "0") int newsPage,
                         Model model) {
        String keyword = query.trim();
        String keywordLower = keyword.toLowerCase();

        if (keyword.isEmpty()) {
            model.addAttribute("query", query);
            model.addAttribute("type", type);
            model.addAttribute("products", Collections.emptyList());
            model.addAttribute("newsPage", Page.empty());
            model.addAttribute("newsList", Collections.emptyList());
            model.addAttribute("newsTotalPages", 0);
            model.addAttribute("newsTotal", 0L);
            return "search";
        }

        // 搜索商品 — 内存过滤
        List<Product> products = "news".equals(type) ? Collections.emptyList() :
            productRepository.findAll().stream()
                .filter(p -> p.getName() != null && p.getName().toLowerCase().contains(keywordLower))
                .collect(Collectors.toList());

        // 搜索新闻 — 原生 SQL 按标题检索，手动分页
        if ("product".equals(type)) {
            model.addAttribute("newsPage", Page.empty());
            model.addAttribute("newsList", Collections.emptyList());
            model.addAttribute("newsTotalPages", 0);
            model.addAttribute("newsTotal", 0L);
        } else {
            List<News> fromDb = newsRepository.searchByTitleNative("%" + keyword + "%");
            int total = fromDb.size();
            int totalPages = Math.max(1, (int) Math.ceil((double) total / NEWS_PAGE_SIZE));
            int start = newsPage * NEWS_PAGE_SIZE;
            int end = Math.min(start + NEWS_PAGE_SIZE, total);
            List<News> paged = new ArrayList<>();
            for (int i = start; i < end; i++) {
                paged.add(fromDb.get(i));
            }
            model.addAttribute("newsList", paged);
            model.addAttribute("newsTotal", total);
            model.addAttribute("newsTotalPages", totalPages);
            model.addAttribute("newsPageNum", newsPage);
        }

        model.addAttribute("query", query);
        model.addAttribute("type", type);
        model.addAttribute("products", products);

        return "search";
    }
}
