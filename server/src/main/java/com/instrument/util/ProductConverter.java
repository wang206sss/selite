package com.instrument.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.instrument.entity.Product;
import com.instrument.vo.ProductDetailVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class ProductConverter {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductConverter.class);
    private final ObjectMapper objectMapper;
    
    public ProductConverter() {
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 将Product对象转换为ProductDetailVO对象
     * @param product 产品实体对象
     * @return 转换后的VO对象
     */
    public ProductDetailVO convertToProductDetailVO(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductDetailVO vo = new ProductDetailVO();
        
        // 设置基本属性
        vo.setId(product.getId());
        vo.setName(product.getName());
        vo.setCategory(product.getCategory());
        vo.setPrice(product.getPrice());
        vo.setDescription(product.getDescription());
        vo.setModel(product.getModel());
        vo.setCreatedAt(product.getCreatedAt());
        vo.setUpdatedAt(product.getUpdatedAt());
        vo.setFeatured(product.isFeatured());
        vo.setRating(product.getRating());
        
        // 转换图片数据
        vo.setImages(parseImages(product.getMainImages()));
        
        // 转换规格类型数据
        vo.setSpecTypes(parseSpecTypes(product.getSpecTypesData()));
        
        // 转换规格值数据
        vo.setSpecValues(parseSpecValues(product.getSpecValuesData()));
        
        // 转换价格库存数据
        vo.setPriceInventory(parsePriceInventory(product.getPriceInventoryData()));
        
        // 设置显示价格
        vo.setDisplayPrice(product.getDisplayPrice());
        
        return vo;
    }
    
    /**
     * 解析逗号分隔的图片URL字符串为List<String>
     * @param mainImages 逗号分隔的图片URL字符串
     * @return 图片URL列表
     */
    private List<String> parseImages(String mainImages) {
        if (mainImages == null || mainImages.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        List<String> images = new ArrayList<>();
        try {
            // 简单地按逗号分割字符串
            String[] urlArray = mainImages.split(",");
            for (String url : urlArray) {
                String trimmedUrl = url.trim();
                if (!trimmedUrl.isEmpty()) {
                    images.add(trimmedUrl);
                }
            }
        } catch (Exception e) {
            logger.error("解析图片数据失败: {}", e.getMessage());
        }
        
        return images;
    }
    
    /**
     * 解析JSON格式的规格类型数据
     * @param specTypesData JSON格式的规格类型数据
     * @return 规格类型列表
     */
    private List<ProductDetailVO.SpecType> parseSpecTypes(String specTypesData) {
        List<ProductDetailVO.SpecType> specTypes = new ArrayList<>();
        
        if (specTypesData == null || specTypesData.trim().isEmpty() || "[]".equals(specTypesData.trim())) {
            return specTypes;
        }
        
        try {
            List<Map<String, Object>> rawSpecTypes = objectMapper.readValue(specTypesData, List.class);
            for (Map<String, Object> rawSpecType : rawSpecTypes) {
                ProductDetailVO.SpecType specType = new ProductDetailVO.SpecType();
                
                // 处理可能的Double转Long问题
                specType.setId(convertToLong(rawSpecType.get("id")));
                specType.setName((String) rawSpecType.get("name"));
                specType.setLevel(((Number) rawSpecType.get("level")).intValue());
                specType.setParentId(convertToLong(rawSpecType.get("parentId")));
                
                // 处理children字段
                if (rawSpecType.get("children") instanceof List) {
                    List<Object> rawChildren = (List<Object>) rawSpecType.get("children");
                    List<Long> children = new ArrayList<>();
                    for (Object child : rawChildren) {
                        children.add(convertToLong(child));
                    }
                    specType.setChildren(children);
                }
                
                // 处理values字段
                if (rawSpecType.get("values") instanceof List) {
                    List<Object> rawValues = (List<Object>) rawSpecType.get("values");
                    List<Long> values = new ArrayList<>();
                    for (Object value : rawValues) {
                        values.add(convertToLong(value));
                    }
                    specType.setValues(values);
                }
                
                specTypes.add(specType);
            }
        } catch (IOException e) {
            logger.error("解析规格类型数据失败: {}", e.getMessage());
        }
        
        return specTypes;
    }
    
    /**
     * 解析JSON格式的规格值数据
     * @param specValuesData JSON格式的规格值数据
     * @return 规格值列表
     */
    private List<ProductDetailVO.SpecValue> parseSpecValues(String specValuesData) {
        List<ProductDetailVO.SpecValue> specValues = new ArrayList<>();
        
        if (specValuesData == null || specValuesData.trim().isEmpty() || "[]".equals(specValuesData.trim())) {
            return specValues;
        }
        
        try {
            List<Map<String, Object>> rawSpecValues = objectMapper.readValue(specValuesData, List.class);
            for (Map<String, Object> rawSpecValue : rawSpecValues) {
                ProductDetailVO.SpecValue specValue = new ProductDetailVO.SpecValue();
                
                // 处理可能的Double转Long问题
                specValue.setId(convertToLong(rawSpecValue.get("id")));
                specValue.setTypeId(convertToLong(rawSpecValue.get("typeId")));
                specValue.setValue((String) rawSpecValue.get("value"));
                
                specValues.add(specValue);
            }
        } catch (IOException e) {
            logger.error("解析规格值数据失败: {}", e.getMessage());
        }
        
        return specValues;
    }
    
    /**
     * 解析JSON格式的价格库存数据
     * @param priceInventoryData JSON格式的价格库存数据
     * @return 价格库存列表
     */
    private List<ProductDetailVO.PriceInventory> parsePriceInventory(String priceInventoryData) {
        List<ProductDetailVO.PriceInventory> priceInventory = new ArrayList<>();
        
        if (priceInventoryData == null || priceInventoryData.trim().isEmpty() || "[]".equals(priceInventoryData.trim())) {
            return priceInventory;
        }
        
        try {
            List<Map<String, Object>> rawPriceInventory = objectMapper.readValue(priceInventoryData, List.class);
            for (Map<String, Object> rawItem : rawPriceInventory) {
                ProductDetailVO.PriceInventory item = new ProductDetailVO.PriceInventory();
                
                // 处理可能的Double转Long问题
                item.setId(convertToLong(rawItem.get("id")));
                
                // 处理价格
                if (rawItem.get("price") instanceof Number) {
                    item.setPrice(((Number) rawItem.get("price")).doubleValue());
                }
                
                // 处理库存
                if (rawItem.get("stock") instanceof Number) {
                    item.setStock(((Number) rawItem.get("stock")).intValue());
                }
                
                if (rawItem.get("availableStock") instanceof Number) {
                    item.setAvailableStock(((Number) rawItem.get("availableStock")).intValue());
                }
                
                if (rawItem.get("reservedStock") instanceof Number) {
                    item.setReservedStock(((Number) rawItem.get("reservedStock")).intValue());
                }
                
                // 处理specValueIds
                if (rawItem.get("specValueIds") instanceof Map) {
                    Map<String, Object> rawSpecValueIds = (Map<String, Object>) rawItem.get("specValueIds");
                    Map<Long, Long> specValueIds = new java.util.HashMap<>();
                    
                    for (Map.Entry<String, Object> entry : rawSpecValueIds.entrySet()) {
                        try {
                            Long key = Long.parseLong(entry.getKey());
                            Long value = convertToLong(entry.getValue());
                            specValueIds.put(key, value);
                        } catch (NumberFormatException e) {
                            logger.warn("无效的规格值ID键: {}", entry.getKey());
                        }
                    }
                    
                    item.setSpecValueIds(specValueIds);
                }
                
                priceInventory.add(item);
            }
        } catch (IOException e) {
            logger.error("解析价格库存数据失败: {}", e.getMessage());
        }
        
        return priceInventory;
    }
    
    /**
     * 将对象转换为Long类型，处理可能的Double值
     * @param obj 要转换的对象
     * @return 转换后的Long值，或null
     */
    private Long convertToLong(Object obj) {
        if (obj == null) {
            return null;
        }
        
        if (obj instanceof Number) {
            // 处理可能的Double值，例如前端生成的ID通常是double类型
            double doubleValue = ((Number) obj).doubleValue();
            return (long) doubleValue;
        } else if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException e) {
                logger.warn("无法将字符串转换为Long: {}", obj);
            }
        }
        
        return null;
    }
}