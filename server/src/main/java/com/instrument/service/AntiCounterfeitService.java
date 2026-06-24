package com.instrument.service;

import com.instrument.entity.AntiCounterfeit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;

public interface AntiCounterfeitService {

    /**
     * 带条件分页查询防伪数据
     */
    Page<AntiCounterfeit> findWithFilters(Map<String, Object> params, Pageable pageable);

    /**
     * 根据ID查询防伪数据
     */
    AntiCounterfeit findById(Long id);

    /**
     * 保存防伪数据（新增或更新）
     */
    AntiCounterfeit save(AntiCounterfeit antiCounterfeit);

    /**
     * 检查管体编码是否已存在（可排除特定ID）
     * @param code 管体编码
     * @param excludeId 排除的ID（用于编辑时排除自身）
     * @return 是否已存在
     */
    boolean isCodeExists(String code, Long excludeId);

    /**
     * 根据ID删除防伪数据
     */
    void deleteById(Long id);

    /**
     * 获取今日查询总量
     */
    long getTodayQueryCount();

    /**
     * 获取昨日查询总量
     */
    long getYesterdayQueryCount();

    /**
     * 获取异常数据数量
     */
    long getAbnormalItemCount();

    /**
     * 获取上周同期异常数据数量
     */
    long getLastWeekAbnormalCount();

    /**
     * 获取总记录数
     */
    long getTotalCount();

    /**
     * 获取上月同期总记录数
     */
    long getLastMonthTotalCount();

    /**
     * 导出数据到Excel
     */
    void exportData(HttpServletResponse response, Map<String, Object> params) throws IOException;

    /**
     * 从Excel导入数据
     */
    int importData(MultipartFile file) throws Exception;
    
    /**
     * 验证防伪码
     * @param code 防伪码
     * @return 包含验证结果和防伪码信息的Map
     */
    Map<String, Object> verifyAntiCounterfeitCode(String code);
    
    /**
     * 下载导入模板
     * @param response HttpServletResponse
     * @throws IOException 异常
     */
    void downloadTemplate(HttpServletResponse response) throws IOException;
}