package com.instrument.config;

import com.instrument.entity.News;
import com.instrument.entity.SocialLink;
import com.instrument.repository.NewsRepository;
import com.instrument.repository.SocialLinkRepository;
import com.instrument.service.SeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private SocialLinkRepository socialLinkRepository;

    @Autowired
    private SeoService seoService;

    @Override
    public void run(String... args) throws Exception {
        // 初始化 SEO 默认配置
        seoService.initDefaults();
        // 检查是否已有新闻数据
        if (newsRepository.count() == 0) {
            createSampleNews();
        }
        // 检查是否已有社交链接数据
        if (socialLinkRepository.count() == 0) {
            createSampleSocialLinks();
        }
    }

    private void createSampleSocialLinks() {
        SocialLink weixin = new SocialLink();
        weixin.setPlatform("微信");
        weixin.setUrl("https://weixin.qq.com");
        weixin.setIconClass("fa fa-weixin");
        weixin.setVisible(true);
        weixin.setSortOrder(0);
        socialLinkRepository.save(weixin);

        SocialLink weibo = new SocialLink();
        weibo.setPlatform("微博");
        weibo.setUrl("https://weibo.com");
        weibo.setIconClass("fa fa-weibo");
        weibo.setVisible(true);
        weibo.setSortOrder(1);
        socialLinkRepository.save(weibo);

        SocialLink youtube = new SocialLink();
        youtube.setPlatform("YouTube");
        youtube.setUrl("https://youtube.com");
        youtube.setIconClass("fa fa-youtube-play");
        youtube.setVisible(true);
        youtube.setSortOrder(2);
        socialLinkRepository.save(youtube);

        SocialLink instagram = new SocialLink();
        instagram.setPlatform("Instagram");
        instagram.setUrl("https://instagram.com");
        instagram.setIconClass("fa fa-instagram");
        instagram.setVisible(true);
        instagram.setSortOrder(3);
        socialLinkRepository.save(instagram);

        System.out.println("默认社交链接数据创建完成！");
    }

    private void createSampleNews() {
        // 创建示例新闻数据
        News news1 = new News();
        news1.setTitle("全新升级的Professional Series萨克斯震撼上市");
        news1.setContent("我们很高兴宣布全新升级的Professional Series萨克斯正式上市！本次升级在保持原有经典设计的基础上，对按键系统、音色管等核心部件进行了优化，使演奏更加流畅，音色更加饱满。\n\n新系列产品采用了最新的合金材料，不仅提升了乐器的耐用性，还显著改善了音色的表现力。经过专业音乐家的测试，新系列在音色纯净度、响应速度和演奏舒适度方面都有显著提升。\n\n此次升级还包括了全新的外观设计，采用特殊的表面处理工艺，使乐器在保持专业性的同时，更具艺术美感。");
        news1.setSummary("全新升级的Professional Series萨克斯正式上市，采用最新合金材料，音色更加出众，演奏体验更佳。");
        news1.setAuthor("产品部");
        news1.setCategory("产品发布");
        news1.setImageUrl("https://picsum.photos/id/1005/600/400");
        news1.setTags("萨克斯,新品,专业级");
        news1.setPublished(true);
        news1.setFeatured(true);
        news1.setPublishDate(LocalDateTime.now().minusDays(1));
        news1.setViewCount(2300);
        news1.setCommentCount(24);
        newsRepository.save(news1);

        News news2 = new News();
        news2.setTitle("公司研发中心荣获\"国家级技术创新中心\"称号");
        news2.setContent("经过严格评审，我们公司的研发中心被国家科技部授予\"国家级技术创新中心\"称号。这一荣誉的获得，是对我们多年来在萨克斯研发领域持续投入和创新的高度肯定。\n\n我们的研发中心拥有国际一流的研发设备和专业团队，在萨克斯制造工艺、材料科学、声学设计等领域取得了多项重要突破。此次获得国家级认证，将进一步推动我们在技术创新方面的发展。\n\n未来，我们将继续加大研发投入，与国内外知名音乐学院和科研机构合作，为萨克斯乐器行业的发展贡献更多力量。");
        news2.setSummary("公司研发中心获得国家科技部认证，标志着我们在萨克斯研发领域的技术实力得到国家认可。");
        news2.setAuthor("技术部");
        news2.setCategory("企业动态");
        news2.setImageUrl("https://picsum.photos/id/325/600/400");
        news2.setTags("技术创新,研发中心,国家认证");
        news2.setPublished(true);
        news2.setFeatured(false);
        news2.setPublishDate(LocalDateTime.now().minusDays(3));
        news2.setViewCount(2700);
        news2.setCommentCount(31);
        newsRepository.save(news2);

        News news3 = new News();
        news3.setTitle("全球萨克斯市场报告：亚洲地区需求增长迅猛");
        news3.setContent("最新发布的全球萨克斯市场研究报告显示，亚洲地区已成为全球最大的萨克斯消费市场，年增长率达到8.5%。其中，中国市场表现尤为突出，不仅在乐器销售方面增长迅速，在萨克斯教育和演出市场也呈现蓬勃发展态势。\n\n报告指出，亚洲地区萨克斯市场的快速增长主要得益于以下几个方面：一是音乐教育的普及，越来越多的学校开设了萨克斯课程；二是中产阶级的扩大，对高品质乐器的需求增加；三是文化交流的深入，萨克斯音乐在亚洲地区越来越受欢迎。\n\n作为亚洲地区领先的萨克斯制造商，我们将继续关注市场动态，推出更多符合亚洲用户需求的产品。");
        news3.setSummary("全球萨克斯市场报告显示，亚洲地区年增长率达8.5%，中国市场表现突出。");
        news3.setAuthor("市场部");
        news3.setCategory("行业资讯");
        news3.setImageUrl("https://picsum.photos/id/433/600/400");
        news3.setTags("市场报告,亚洲市场,增长趋势");
        news3.setPublished(true);
        news3.setFeatured(true);
        news3.setPublishDate(LocalDateTime.now().minusDays(5));
        news3.setViewCount(4200);
        news3.setCommentCount(56);
        newsRepository.save(news3);

        News news4 = new News();
        news4.setTitle("全新Junior Series儿童萨克斯上市");
        news4.setContent("为了满足儿童学习萨克斯的需求，我们特别推出了Junior Series儿童萨克斯。该系列产品采用轻量化设计，按键间距更适合儿童小手型，同时保持了专业级的音色表现，是儿童学习萨克斯的理想选择。\n\nJunior Series儿童萨克斯的特点包括：\n1. 轻量化设计，重量比标准萨克斯轻30%\n2. 按键间距优化，适合儿童手型\n3. 音色纯净，便于儿童掌握正确的演奏技巧\n4. 耐用性强，适合初学者使用\n5. 价格亲民，降低学习门槛\n\n我们相信，Junior Series儿童萨克斯将为更多儿童开启音乐学习之旅。");
        news4.setSummary("专为儿童设计的Junior Series萨克斯上市，轻量化设计，适合儿童学习使用。");
        news4.setAuthor("产品部");
        news4.setCategory("产品发布");
        news4.setImageUrl("https://picsum.photos/id/342/600/400");
        news4.setTags("儿童萨克斯,轻量化,学习乐器");
        news4.setPublished(true);
        news4.setFeatured(false);
        news4.setPublishDate(LocalDateTime.now().minusDays(7));
        news4.setViewCount(3800);
        news4.setCommentCount(45);
        newsRepository.save(news4);

        News news5 = new News();
        news5.setTitle("公司与中央音乐学院达成战略合作");
        news5.setContent("我们与中央音乐学院正式签署战略合作协议，双方将在萨克斯教育、教材编写、师资培训等方面展开深度合作，共同推动中国萨克斯教育事业的发展，为培养更多优秀的萨克斯人才贡献力量。\n\n根据合作协议，我们将为中央音乐学院提供专业的萨克斯乐器，支持学院的教学和演出活动。同时，我们将与学院共同开发萨克斯教学教材，为全国萨克斯教育提供标准化教材。\n\n此外，我们还将定期举办萨克斯大师班和师资培训活动，邀请国际知名萨克斯演奏家来华交流，提升中国萨克斯教育的整体水平。");
        news5.setSummary("与中央音乐学院达成战略合作，共同推动中国萨克斯教育事业发展。");
        news5.setAuthor("公关部");
        news5.setCategory("企业动态");
        news5.setImageUrl("https://picsum.photos/id/1024/600/400");
        news5.setTags("战略合作,中央音乐学院,教育发展");
        news5.setPublished(true);
        news5.setFeatured(false);
        news5.setPublishDate(LocalDateTime.now().minusDays(9));
        news5.setViewCount(2500);
        news5.setCommentCount(28);
        newsRepository.save(news5);

        System.out.println("示例新闻数据创建完成！");
    }
} 