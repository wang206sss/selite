package com.instrument.controller;

import com.instrument.dto.CartItem;
import com.instrument.entity.Order;
import com.instrument.entity.Product;
import com.instrument.entity.User;
import com.instrument.repository.OrderRepository;
import com.instrument.repository.UserRepository;
import com.instrument.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class CheckoutController {

    private static final String CART_SESSION_KEY = "user_cart";
    private final ProductService productService;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CheckoutController(ProductService productService, OrderRepository orderRepository, UserRepository userRepository) {
        this.productService = productService;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // 判断是否已登录
    private boolean isLoggedIn() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal());
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return null;
    }

    // ==================== 页面路由 ====================

    @GetMapping("/checkout")
    public String checkoutPage(Model model, HttpSession session) {
        List<CartItem> cart = getCart(session);

        // 如果是直接购买（非购物车进入），从session取临时商品
        @SuppressWarnings("unchecked")
        List<CartItem> directBuy = (List<CartItem>) session.getAttribute("direct_buy");
        if (directBuy != null && !directBuy.isEmpty()) {
            cart = directBuy;
            model.addAttribute("isDirectBuy", true);
        }

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        DecimalFormat df = new DecimalFormat("#,##0.00");
        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

        model.addAttribute("cartItems", cart);
        model.addAttribute("cartTotal", "¥" + df.format(total));
        model.addAttribute("itemCount", cart.size());
        model.addAttribute("shipping", "¥0.00");
        model.addAttribute("grandTotal", "¥" + df.format(total));

        // 统一模板，根据 isLoggedIn 显示不同内容
        model.addAttribute("isLoggedIn", isLoggedIn());
        if (isLoggedIn()) {
            model.addAttribute("username", currentUsername());
            // 预填登录用户信息
            try {
                var userOpt = userRepository.findByUsername(currentUsername());
                if (userOpt.isPresent()) {
                    User u = userOpt.get();
                    model.addAttribute("userRealName", u.getRealName() != null ? u.getRealName() : "");
                    model.addAttribute("userPhone", u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
                    model.addAttribute("userEmail", u.getEmail() != null ? u.getEmail() : "");
                }
            } catch (Exception ignored) {}
        }
        return "checkout";
    }

    @GetMapping("/checkout/direct")
    public String directBuy(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(defaultValue = "") String specValue,
                            HttpSession session) {
        Product product = productService.getProductById(productId);
        if (product == null) return "redirect:/products";

        double price = product.getPrice();
        int stock = product.getStockQuantity();
        String imageUrl = getFirstImage(product);

        if (!specValue.isEmpty()) {
            price = parseSkuPrice(product.getPriceInventoryData(), specValue, price);
            stock = parseSkuStock(product.getPriceInventoryData(), specValue, stock);
        }

        CartItem item = new CartItem(productId, product.getName(), imageUrl,
            specValue, price, Math.min(quantity, stock > 0 ? stock : quantity), stock);
        List<CartItem> directBuy = new ArrayList<>();
        directBuy.add(item);
        session.setAttribute("direct_buy", directBuy);

        return "redirect:/checkout";
    }

    @PostMapping("/checkout/submit")
    @ResponseBody
    public Map<String, Object> submitOrder(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String name = body.getOrDefault("name", "").toString();
            String phone = body.getOrDefault("phone", "").toString();
            String email = body.getOrDefault("email", "").toString();
            String address = body.getOrDefault("address", "").toString();
            String note = body.getOrDefault("note", "").toString();

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                result.put("success", false);
                result.put("message", "请填写完整的收货信息");
                return result;
            }

            // 获取购物车商品
            List<CartItem> cart = getCart(session);
            @SuppressWarnings("unchecked")
            List<CartItem> directBuy = (List<CartItem>) session.getAttribute("direct_buy");
            if (directBuy != null && !directBuy.isEmpty()) {
                cart = directBuy;
            }

            if (cart.isEmpty()) {
                result.put("success", false);
                result.put("message", "购物车为空");
                return result;
            }

            double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

            // 生成订单编号：ORD + 日期 + 随机数
            String orderNumber = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + String.format("%04d", (int)(Math.random() * 10000));

            // 构建订单
            Order order = new Order();
            order.setOrderNumber(orderNumber);
            order.setTotalAmount(total);
            order.setStatus(Order.OrderStatus.PENDING);
            order.setCustomerName(name);
            order.setCustomerPhone(phone);
            order.setShippingAddress(address);
            order.setPhoneNumber(phone);
            order.setEmail(email != null && !email.isEmpty() ? email : null);
            order.setNotes(note);

            // 尝试关联登录用户
            try {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                    var userOpt = userRepository.findByUsername(auth.getName());
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        order.setUser(user);
                        // 如果表单没填email，使用用户档案中的邮箱
                        if (order.getEmail() == null || order.getEmail().isEmpty()) {
                            order.setEmail(user.getEmail());
                        }
                    }
                }
            } catch (Exception ignored) {}

            // 序列化商品明细（清理过长的imageUrl，避免JSON过大）
            List<Map<String, Object>> cleanItems = new ArrayList<>();
            for (CartItem ci : cart) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("productId", ci.getProductId());
                item.put("name", ci.getName());
                item.put("specValue", ci.getSpecValue() != null ? ci.getSpecValue() : "");
                item.put("price", ci.getPrice());
                item.put("quantity", ci.getQuantity());
                // 只保留简短的图片URL（base64数据太长不存储）
                String img = ci.getImageUrl();
                if (img != null && img.length() > 500) {
                    img = "";
                }
                item.put("imageUrl", img != null ? img : "");
                cleanItems.add(item);
            }
            order.setItemsJson(objectMapper.writeValueAsString(cleanItems));

            orderRepository.save(order);

            // 清空购物车
            session.removeAttribute(CART_SESSION_KEY);
            session.removeAttribute("direct_buy");

            result.put("success", true);
            result.put("message", "订单提交成功！我们会尽快联系您确认订单。");
            result.put("orderId", order.getOrderNumber());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "提交失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 工具方法 ====================

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        return cart != null ? cart : new ArrayList<>();
    }

    private String getFirstImage(Product product) {
        String mainImages = product.getMainImages();
        if (mainImages != null && !mainImages.isEmpty()) {
            String trimmed = mainImages.trim();
            if (trimmed.startsWith("[")) {
                try {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    List<String> list = mapper.readValue(trimmed, new com.fasterxml.jackson.core.type.TypeReference<List<String>>(){});
                    if (!list.isEmpty()) return list.get(0);
                } catch (Exception ignored) {}
            }
            String[] parts = trimmed.split(",");
            if (parts.length > 0) return parts[0].trim();
        }
        return product.getImageUrl() != null ? product.getImageUrl() : "";
    }

    private double parseSkuPrice(String json, String specValue, double def) {
        if (json == null || json.isEmpty()) return def;
        try {
            com.fasterxml.jackson.databind.ObjectMapper m = new com.fasterxml.jackson.databind.ObjectMapper();
            for (Map<String, Object> e : (List<Map<String, Object>>) m.readValue(json, List.class)) {
                Object specs = e.get("specs");
                if (specs instanceof List) {
                    for (Object s : (List<?>) specs) {
                        String str = s.toString();
                        int idx = str.indexOf(':');
                        if ((idx >= 0 ? str.substring(idx + 1) : str).equals(specValue)) {
                            Object p = e.get("price");
                            if (p != null) return Double.parseDouble(p.toString());
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return def;
    }

    private int parseSkuStock(String json, String specValue, int def) {
        if (json == null || json.isEmpty()) return def;
        try {
            com.fasterxml.jackson.databind.ObjectMapper m = new com.fasterxml.jackson.databind.ObjectMapper();
            for (Map<String, Object> e : (List<Map<String, Object>>) m.readValue(json, List.class)) {
                Object specs = e.get("specs");
                if (specs instanceof List) {
                    for (Object s : (List<?>) specs) {
                        String str = s.toString();
                        int idx = str.indexOf(':');
                        if ((idx >= 0 ? str.substring(idx + 1) : str).equals(specValue)) {
                            Object st = e.get("stock");
                            if (st instanceof Number) return ((Number) st).intValue();
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return def;
    }
}
