package com.instrument.mp.dto;

/** 商品分页查询参数 */
public class ProductPageQuery {

    private Integer page = 1;
    private Integer size = 12;
    private String category;        // 分类ID或名称
    private String brand;
    private String status = "published"; // published / draft / null=全部
    private String keyword;         // 模糊搜索(名称)
    private String sortField = "sort_order";
    private Boolean sortAsc = true;

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getSortField() { return sortField; }
    public void setSortField(String sortField) { this.sortField = sortField; }
    public Boolean getSortAsc() { return sortAsc; }
    public void setSortAsc(Boolean sortAsc) { this.sortAsc = sortAsc; }
}
