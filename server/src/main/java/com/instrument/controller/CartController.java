package com.instrument.controller;

import com.instrument.dto.CartItem;
import com.instrument.entity.Product;
import com.instrument.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.util.*;

@Controller
public class CartController {

    private static final String CART_SESSION_KEY = "user_cart";
    private final ProductService productService;

    public CartController(ProductService productService) {
        this.productService = productService;
    }

    // ==================== 页面 ====================

    @GetMapping("/cart")
    public String cartPage(Model model, HttpSession session) {
        List<CartItem> cart = getCart(session);
        DecimalFormat df = new DecimalFormat("#,##0.00");

        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        model.addAttribute("cartItems", cart);
        model.addAttribute("cartTotal", "¥" + df.format(total));
        model.addAttribute("cartCount", cart.size());
        model.addAttribute("isEmpty", cart.isEmpty());
        return "cart";
    }

    // ==================== API ====================

    @PostMapping("/api/cart/add")
    @ResponseBody
    public Map<String, Object> addToCart(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Long productId = Long.valueOf(body.get("productId").toString());
            int quantity = body.containsKey("quantity") ? Integer.parseInt(body.get("quantity").toString()) : 1;
            String specValue = body.getOrDefault("specValue", "").toString();

            Product product = productService.getProductById(productId);
            if (product == null) {
                result.put("success", false);
                result.put("message", "产品不存在");
                return result;
            }

            // 获取价格：如果有specValue，从priceInventory找对应价格
            double price = product.getPrice();
            int stock = product.getStockQuantity();
            String imageUrl = (product.getImageUrl() != null) ? product.getImageUrl() : "";

            if (!specValue.isEmpty()) {
                price = parseSkuPrice(product.getPriceInventoryData(), specValue, product.getPrice());
                stock = parseSkuStock(product.getPriceInventoryData(), specValue, product.getStockQuantity());
            }

            // 取第一张主图（兼容JSON数组和逗号分隔两种格式）
            String mainImages = product.getMainImages();
            if (mainImages != null && !mainImages.isEmpty()) {
                String firstImg = null;
                String trimmed = mainImages.trim();
                if (trimmed.startsWith("[")) {
                    try {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        java.util.List<String> list = mapper.readValue(trimmed, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<String>>(){});
                        if (!list.isEmpty()) firstImg = list.get(0);
                    } catch (Exception e) {
                        // JSON解析失败，回退逗号分割
                        String[] imgs = trimmed.split(",");
                        if (imgs.length > 0) firstImg = imgs[0];
                    }
                } else {
                    firstImg = trimmed.split(",")[0];
                }
                if (firstImg != null && !firstImg.trim().isEmpty()) {
                    imageUrl = firstImg.trim();
                }
            }

            List<CartItem> cart = getCart(session);
            // 查找是否已有相同产品和规格
            boolean found = false;
            for (CartItem item : cart) {
                if (item.getProductId().equals(productId)
                    && Objects.equals(item.getSpecValue(), specValue)) {
                    item.setQuantity(item.getQuantity() + quantity);
                    if (item.getQuantity() > stock && stock > 0) item.setQuantity(stock);
                    found = true;
                    break;
                }
            }
            if (!found) {
                cart.add(new CartItem(productId, product.getName(), imageUrl,
                    specValue, price, Math.min(quantity, stock > 0 ? stock : quantity), stock));
            }
            saveCart(session, cart);

            result.put("success", true);
            result.put("message", "已加入购物车");
            result.put("cartCount", cart.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/cart/update")
    @ResponseBody
    public Map<String, Object> updateCart(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int index = Integer.parseInt(body.get("index").toString());
            int quantity = Integer.parseInt(body.get("quantity").toString());
            List<CartItem> cart = getCart(session);
            if (index >= 0 && index < cart.size()) {
                CartItem item = cart.get(index);
                if (quantity <= 0) {
                    cart.remove(index);
                } else {
                    if (quantity > item.getStock() && item.getStock() > 0) quantity = item.getStock();
                    item.setQuantity(quantity);
                }
            }
            saveCart(session, cart);

            DecimalFormat df = new DecimalFormat("#,##0.00");
            double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
            result.put("success", true);
            result.put("cartTotal", "¥" + df.format(total));
            result.put("cartCount", cart.size());
            if (index < cart.size()) {
                result.put("subtotal", "¥" + df.format(cart.get(index).getSubtotal()));
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/cart/remove")
    @ResponseBody
    public Map<String, Object> removeFromCart(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int index = Integer.parseInt(body.get("index").toString());
            List<CartItem> cart = getCart(session);
            if (index >= 0 && index < cart.size()) {
                cart.remove(index);
            }
            saveCart(session, cart);

            DecimalFormat df = new DecimalFormat("#,##0.00");
            double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
            result.put("success", true);
            result.put("cartTotal", "¥" + df.format(total));
            result.put("cartCount", cart.size());
            result.put("isEmpty", cart.isEmpty());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/api/cart/data")
    @ResponseBody
    public Map<String, Object> getCartData(HttpSession session) {
        List<CartItem> cart = getCart(session);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", cart);
        result.put("count", cart.size());
        result.put("total", "¥" + df.format(total));
        result.put("isEmpty", cart.isEmpty());
        return result;
    }

    // ==================== 工具方法 ====================

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
        }
        return cart;
    }

    private void saveCart(HttpSession session, List<CartItem> cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    private double parseSkuPrice(String priceInventoryJson, String specValue, double defaultPrice) {
        if (priceInventoryJson == null || priceInventoryJson.isEmpty() || "[]".equals(priceInventoryJson)) {
            return defaultPrice;
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<Map<String, Object>> list = mapper.readValue(priceInventoryJson, List.class);
            for (Map<String, Object> entry : list) {
                Object specsObj = entry.get("specs");
                if (specsObj instanceof List) {
                    for (Object s : (List<?>) specsObj) {
                        String spec = s.toString();
                        int colonIdx = spec.indexOf(':');
                        String sv = colonIdx >= 0 ? spec.substring(colonIdx + 1) : spec;
                        if (sv.equals(specValue)) {
                            Object priceObj = entry.get("price");
                            if (priceObj != null) return Double.parseDouble(priceObj.toString());
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return defaultPrice;
    }

    private int parseSkuStock(String priceInventoryJson, String specValue, int defaultStock) {
        if (priceInventoryJson == null || priceInventoryJson.isEmpty() || "[]".equals(priceInventoryJson)) {
            return defaultStock;
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<Map<String, Object>> list = mapper.readValue(priceInventoryJson, List.class);
            for (Map<String, Object> entry : list) {
                Object specsObj = entry.get("specs");
                if (specsObj instanceof List) {
                    for (Object s : (List<?>) specsObj) {
                        String spec = s.toString();
                        int colonIdx = spec.indexOf(':');
                        String sv = colonIdx >= 0 ? spec.substring(colonIdx + 1) : spec;
                        if (sv.equals(specValue)) {
                            Object stockObj = entry.get("stock");
                            if (stockObj instanceof Number) return ((Number) stockObj).intValue();
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return defaultStock;
    }
}
