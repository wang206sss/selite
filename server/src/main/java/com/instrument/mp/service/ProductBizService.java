package com.instrument.mp.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.instrument.mp.dto.CreateProductDTO;
import com.instrument.mp.dto.ProductPageQuery;
import com.instrument.mp.dto.UpdateProductDTO;
import com.instrument.mp.vo.ProductDetailVO;
import com.instrument.mp.vo.ProductListVO;

/** 商品业务接口 */
public interface ProductBizService {

    /** 新增商品 — 主表+附表事务写入 */
    Long create(CreateProductDTO dto);

    /** 修改商品 — 主表可选更新 + 指定语种翻译更新 */
    void update(Long id, UpdateProductDTO dto);

    /** 删除商品 — 主表+所有语种级联删除 */
    void delete(Long id);

    /** 分页列表 — 按当前语种返回 */
    Page<ProductListVO> page(ProductPageQuery query);

    /** 单条详情 — 当前语种，自动降级 zh_CN */
    ProductDetailVO detail(Long id);
}
