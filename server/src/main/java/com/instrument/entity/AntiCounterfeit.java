package com.instrument.entity;

import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "anti_counterfeit")
public class AntiCounterfeit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @NotBlank(message = "防伪号不能为空")
    @Size(max = 50, message = "防伪号长度不能超过50个字符")
    @Column(name = "code", unique = true, nullable = false)
    private String code;

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100, message = "产品名称长度不能超过100个字符")
    @Column(name = "product_name", nullable = false)
    private String productName;

    @Size(max = 50, message = "姓名长度不能超过50个字符")
    @Column(name = "username")
    private String username;

    @NotBlank(message = "品牌不能为空")
    @Size(max = 50, message = "品牌长度不能超过50个字符")
    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "query_count", nullable = false)
    private Integer queryCount = 0;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private AntiCounterfeitStatus status = AntiCounterfeitStatus.NORMAL;

    @Size(max = 500, message = "备注信息长度不能超过500个字符")
    @Column(name = "remarks")
    private String remarks;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Integer getQueryCount() { return queryCount; }
    public void setQueryCount(Integer queryCount) { this.queryCount = queryCount; }

    public AntiCounterfeitStatus getStatus() { return status; }
    public void setStatus(AntiCounterfeitStatus status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    /**
     * @author Generated manually to bypass Lombok issues
     */
    public enum AntiCounterfeitStatus {
        NORMAL("正常"),
        WARNING("需关注"),
        ABNORMAL("异常");

        private final String displayName;

        AntiCounterfeitStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}