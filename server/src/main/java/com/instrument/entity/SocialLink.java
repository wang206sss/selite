package com.instrument.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "social_links")
public class SocialLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String platform; // weixin, weibo, instagram, youtube, facebook, twitter, tiktok, etc.

    @Column(nullable = false)
    private String url; // 链接地址

    @Column(nullable = false)
    private String iconClass; // Font Awesome 图标类名，如 fa fa-weixin

    @Column(nullable = false)
    private boolean visible = true; // 是否显示

    @Column(nullable = false)
    private int sortOrder = 0; // 排序序号

    public SocialLink() {}

    public SocialLink(String platform, String url, String iconClass) {
        this.platform = platform;
        this.url = url;
        this.iconClass = iconClass;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getIconClass() { return iconClass; }
    public void setIconClass(String iconClass) { this.iconClass = iconClass; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
