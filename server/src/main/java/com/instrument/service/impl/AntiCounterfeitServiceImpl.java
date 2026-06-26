package com.instrument.service.impl;

import com.instrument.entity.AntiCounterfeit;
import com.instrument.repository.AntiCounterfeitRepository;
import com.instrument.service.AntiCounterfeitService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AntiCounterfeitServiceImpl implements AntiCounterfeitService {

    private final AntiCounterfeitRepository antiCounterfeitRepository;

    @Autowired(required = false)
    private MessageSource messageSource;

    @Autowired(required = false)
    private LocaleResolver localeResolver;

    @Override
    public Page<AntiCounterfeit> findWithFilters(Map<String, Object> params, Pageable pageable) {
        String code = getStringParam(params, "code");
        String productName = getStringParam(params, "productName");
        String brand = getStringParam(params, "brand");
        String username = getStringParam(params, "username");
        Integer minQueries = getIntParam(params, "minQueries");
        Integer maxQueries = getIntParam(params, "maxQueries");

        Specification<AntiCounterfeit> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (code != null) predicates.add(cb.like(root.get("code"), "%" + code + "%"));
            if (productName != null) predicates.add(cb.like(root.get("productName"), "%" + productName + "%"));
            if (brand != null) predicates.add(cb.like(root.get("brand"), "%" + brand + "%"));
            if (username != null) predicates.add(cb.like(root.get("username"), "%" + username + "%"));
            if (minQueries != null) predicates.add(cb.ge(root.get("queryCount"), minQueries));
            if (maxQueries != null) predicates.add(cb.le(root.get("queryCount"), maxQueries));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return antiCounterfeitRepository.findAll(spec, pageable);
    }

    private String getStringParam(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return null;
        String s = val.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private Integer getIntParam(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return null;
        try {
            String s = val.toString().trim();
            if (s.isEmpty()) return null;
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public AntiCounterfeit findById(Long id) {
        return antiCounterfeitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid anti-counterfeit ID: " + id));
    }

    @Override
    public boolean isCodeExists(String code, Long excludeId) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        
        // 编辑时排除自身ID检查
        if (excludeId != null) {
            AntiCounterfeit existing = antiCounterfeitRepository.findByCode(code);
            return existing != null && !existing.getId().equals(excludeId);
        }
        
        // 新增时直接检查是否存在
        return antiCounterfeitRepository.existsByCode(code);
    }
    
    /**
     * 根据查询次数自动计算状态
     * 查询次数 < 5: 正常
     * 查询次数 < 10: 需关注
     * 查询次数 >= 10: 异常
     */
    private AntiCounterfeit.AntiCounterfeitStatus calculateStatusByQueryCount(Integer queryCount) {
        if (queryCount == null) {
            queryCount = 0;
        }
        if (queryCount < 5) {
            return AntiCounterfeit.AntiCounterfeitStatus.NORMAL;
        } else if (queryCount < 10) {
            return AntiCounterfeit.AntiCounterfeitStatus.WARNING;
        } else {
            return AntiCounterfeit.AntiCounterfeitStatus.ABNORMAL;
        }
    }

    @Override
    @Transactional
    public AntiCounterfeit save(AntiCounterfeit antiCounterfeit) {
        // 检查防伪号（管体编码）是否已存在
        if (antiCounterfeit.getCode() != null) {
            if (isCodeExists(antiCounterfeit.getCode(), antiCounterfeit.getId())) {
                throw new IllegalArgumentException("管体编码已存在: " + antiCounterfeit.getCode());
            }
        }
        
        // 根据查询次数自动设置状态
        antiCounterfeit.setStatus(calculateStatusByQueryCount(antiCounterfeit.getQueryCount()));
        
        return antiCounterfeitRepository.save(antiCounterfeit);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!antiCounterfeitRepository.existsById(id)) {
            throw new IllegalArgumentException("防伪数据不存在: ID = " + id);
        }
        // 执行物理删除，直接从数据库中移除记录
        antiCounterfeitRepository.deleteById(id);
        // 当前代码确实执行的是物理删除，没有软删除逻辑
    }

    @Override
    public long getTodayQueryCount() {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        return antiCounterfeitRepository.countByQueryCountGreaterThanAndCreateTimeAfter(0, startOfDay);
    }

    @Override
    public long getYesterdayQueryCount() {
        LocalDateTime start = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        return antiCounterfeitRepository.countByCreateTimeBetween(start, end);
    }

    @Override
    public long getAbnormalItemCount() {
        return antiCounterfeitRepository.countByStatus(AntiCounterfeit.AntiCounterfeitStatus.ABNORMAL);
    }

    @Override
    public long getLastWeekAbnormalCount() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusWeeks(1);
        return antiCounterfeitRepository.countByStatusAndCreateTimeBefore(
            AntiCounterfeit.AntiCounterfeitStatus.ABNORMAL,
            LocalDateTime.of(weekAgo, LocalTime.MAX)
        );
    }

    @Override
    public long getTotalCount() {
        return antiCounterfeitRepository.count();
    }

    @Override
    public long getLastMonthTotalCount() {
        LocalDateTime monthAgo = LocalDateTime.of(LocalDate.now().minusMonths(1), LocalTime.MAX);
        return antiCounterfeitRepository.countByCreateTimeBefore(monthAgo);
    }

    @Override
    public void exportData(HttpServletResponse response, Map<String, Object> params) throws IOException {
        // 查询所有符合条件的数据
        List<AntiCounterfeit> dataList = antiCounterfeitRepository.findAll();

        // 创建Excel工作簿
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("防伪数据");
            int rowNum = 0;

            // 创建表头
            Row headerRow = sheet.createRow(rowNum++);
            String[] headers = {"数据ID", "创建时间", "防伪号", "产品名称", "姓名", "品牌", "查询次数", "状态", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                // 设置表头样式
                CellStyle headerStyle = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                headerStyle.setFont(font);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            for (AntiCounterfeit item : dataList) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(item.getId() != null ? item.getId() : 0);
                row.createCell(1).setCellValue(item.getCreateTime() != null ? item.getCreateTime().toString() : "");
                row.createCell(2).setCellValue(item.getCode());
                row.createCell(3).setCellValue(item.getProductName());
                row.createCell(4).setCellValue(item.getUsername() != null ? item.getUsername() : "");
                row.createCell(5).setCellValue(item.getBrand());
                row.createCell(6).setCellValue(item.getQueryCount() != null ? item.getQueryCount() : 0);
                row.createCell(7).setCellValue(item.getStatus() != null ? item.getStatus().getDisplayName() : "");
                row.createCell(8).setCellValue(item.getRemarks() != null ? item.getRemarks() : "");
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" +
                    URLEncoder.encode("防伪数据_" + LocalDate.now() + ".xlsx", "UTF-8") + "\"");

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
            }
        }
    }
    
    @Override
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        // 创建Excel工作簿
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("防伪数据导入模板");
            int rowNum = 0;

            // 创建表头
            Row headerRow = sheet.createRow(rowNum++);
            // 导入模板只包含必要的字段，与importData方法的读取逻辑对应
            String[] headers = {"数据ID", "创建时间", "防伪号", "产品名称", "姓名", "品牌", "查询次数", "状态", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                // 设置表头样式
                CellStyle headerStyle = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                headerStyle.setFont(font);
                cell.setCellStyle(headerStyle);
            }
            
            // 添加示例数据行
            Row exampleRow = sheet.createRow(rowNum++);
            exampleRow.createCell(0).setCellValue("自动生成");
            exampleRow.createCell(1).setCellValue("自动生成");
            exampleRow.createCell(2).setCellValue("RSX-8729-1254");
            exampleRow.createCell(3).setCellValue("Rollins Alto Saxophone X7");
            exampleRow.createCell(4).setCellValue("张三");
            exampleRow.createCell(5).setCellValue("rollins");
            exampleRow.createCell(6).setCellValue(0);
            exampleRow.createCell(7).setCellValue("正常");
            exampleRow.createCell(8).setCellValue("示例数据");

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" +
                    URLEncoder.encode("防伪数据导入模板.xlsx", "UTF-8") + "\"");

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
            }
        }
    }

    @Override
    @Transactional
    public int importData(MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls")) {
            throw new IllegalArgumentException("请上传Excel文件");
        }

        int importedCount = 0;

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new IllegalArgumentException("Excel文件中没有工作表");
            }

            // 从第二行开始读取数据（第一行为表头）
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;

                // 验证关键列是否有数据
                Cell codeCell = row.getCell(2);
                Cell productNameCell = row.getCell(3);
                if (codeCell == null || productNameCell == null) continue;

                String code = getCellValue(codeCell);
                String productName = getCellValue(productNameCell);
                if (code.isEmpty() || productName.isEmpty()) continue;

                // 创建实体对象
                AntiCounterfeit item = new AntiCounterfeit();
                item.setCode(code);
                item.setProductName(productName);
                item.setUsername(getCellValue(row.getCell(4)));
                item.setBrand(getCellValue(row.getCell(5)));
                item.setQueryCount(parseIntCellValue(row.getCell(6)));
                item.setRemarks(getCellValue(row.getCell(8)));

                // 设置状态
                String statusValue = getCellValue(row.getCell(7));
                if (statusValue.contains("异常")) {
                    item.setStatus(AntiCounterfeit.AntiCounterfeitStatus.ABNORMAL);
                } else if (statusValue.contains("关注")) {
                    item.setStatus(AntiCounterfeit.AntiCounterfeitStatus.WARNING);
                } else {
                    item.setStatus(AntiCounterfeit.AntiCounterfeitStatus.NORMAL);
                }

                // 保存数据（如果防伪号不存在）
                if (!antiCounterfeitRepository.existsByCode(code)) {
                    antiCounterfeitRepository.save(item);
                    importedCount++;
                }
            }
        }

        return importedCount;
    }

    // 辅助方法：获取单元格值
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    // 辅助方法：解析整数单元格值
    private Integer parseIntCellValue(Cell cell) {
        if (cell == null) return 0;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return (int) cell.getNumericCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                return Integer.parseInt(cell.getStringCellValue().trim());
            }
        } catch (NumberFormatException e) {
            // 忽略格式错误，默认为0
        }
        return 0;
    }
    
    @Override
    @Transactional
    public Map<String, Object> verifyAntiCounterfeitCode(String code) {
        Map<String, Object> result = new HashMap<>();
        
        // 参数校验
        if (code == null || code.trim().isEmpty()) {
            result.put("valid", false);
            result.put("message", msg("ac.msg.empty", "防伪码不能为空"));
            return result;
        }
        
        // 查询防伪码
        AntiCounterfeit antiCounterfeit = antiCounterfeitRepository.findByCode(code);
        
        if (antiCounterfeit == null) {
            // 防伪码不存在
            result.put("valid", false);
            result.put("message", msg("ac.msg.not_found", "您输入的管体编码不存在，请重新输入。"));
        } else {
            // 防伪码存在，更新查询次数
            Integer queryCount = antiCounterfeit.getQueryCount();
            Integer newQueryCount = queryCount != null ? queryCount + 1 : 1;
            antiCounterfeit.setQueryCount(newQueryCount);
            // 根据新的查询次数重新计算状态
            antiCounterfeit.setStatus(calculateStatusByQueryCount(newQueryCount));
            antiCounterfeitRepository.save(antiCounterfeit);
            
            // 根据查询次数返回不同结果
            if (newQueryCount < 5) {
                // 查询次数小于5次，正常提示
                result.put("valid", true);
                result.put("message", msg("ac.msg.normal", "您的防伪编号码为{0}，产品名称为{1}，品牌为{2}，查询次数为{3}。", 
 antiCounterfeit.getCode(), antiCounterfeit.getProductName(), antiCounterfeit.getBrand(), String.valueOf(newQueryCount)));
            } else if (newQueryCount < 10) {
                // 查询次数大于5次，小于10次，警告提示
                result.put("valid", true);
                result.put("message", msg("ac.msg.warning", "您的防伪编号码为{0}，产品名称为{1}，品牌为{2}，查询次数为{3}。您的产品已经过多次查询，如果不是您本人查询，请联系客服提供订单。", 
 antiCounterfeit.getCode(), antiCounterfeit.getProductName(), antiCounterfeit.getBrand(), String.valueOf(newQueryCount)));
            } else {
                // 查询次数大于等于10次，异常提示
                result.put("valid", false);
                result.put("message", msg("ac.msg.blocked", "您的产品有过多次异常查询，为了保证您的产品管体编码不被盗用，影响售后，现已将您的管体编码暂时封存，如有问题，请提供您购买的订单联系客服。"));
            }
            
            // 添加产品信息
            result.put("productName", antiCounterfeit.getProductName());
            result.put("brand", antiCounterfeit.getBrand());
            result.put("queryCount", antiCounterfeit.getQueryCount());
        }
        
        return result;
    }

    /** 解析i18n消息（带Locale回退） */
    private String msg(String key, String fallback, Object... args) {
        try {
            if (messageSource != null) {
                java.util.Locale locale = java.util.Locale.SIMPLIFIED_CHINESE;
                if (localeResolver != null) {
                    try {
                        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                        if (attrs != null) {
                            HttpServletRequest request = attrs.getRequest();
                            locale = localeResolver.resolveLocale(request);
                        }
                    } catch (Exception ignored) {}
                }
                String pattern = messageSource.getMessage(key, null, fallback, locale);
                if (args.length > 0) {
                    return java.text.MessageFormat.format(pattern, args);
                }
                return pattern;
            }
        } catch (Exception e) {}
        if (args.length > 0) {
            return java.text.MessageFormat.format(fallback, args);
        }
        return fallback;
    }
}