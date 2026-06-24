"""Batch add i18n keys and update all templates to eliminate hardcoded Chinese."""
import os, re

BASE = 'src/main/resources/i18n'

# ===== 1. ALL new i18n keys needed =====
new_keys_zh = {
    # about page
    'about.hero_title': '关于罗林斯之家',
    'about.hero_subtitle': '二十余年来专注于为音乐爱好者提供高品质的萨克斯乐器和专业音乐服务',
    'about.story_title': '我们的故事',
    'about.story_p1': '罗林斯之家成立于2005年，由资深萨克斯演奏家和教育家创办。作为一位活跃在国际舞台的音乐家，创始人深知一把好的萨克斯对演奏者的重要性。',
    'about.story_p2': '从最初的小型工作室，到今天拥有超过2000平米的展示中心和专业维修工坊，罗林斯之家始终坚持"品质为本、客户至上"的经营理念。',
    'about.story_p3': '二十年来，我们已经为超过5000位音乐爱好者提供了优质的产品和服务，其中包括众多专业演奏家和音乐教师。',
    'about.mission_title': '我们的使命', 'about.mission': '为音乐爱好者提供高品质的萨克斯乐器和专业音乐服务，帮助每个人实现音乐梦想，推动萨克斯音乐文化的发展。',
    'about.vision_title': '我们的愿景', 'about.vision': '成为中国最专业、最具价值的萨克斯乐器供应商，推动萨克斯音乐在中国的普及和发展。',
    'about.values_title': '我们的价值观', 'about.values': '诚信、专业、创新、共赢。我们坚持诚信经营，为客户提供专业的产品和服务；不断创新，满足客户多样化需求；与客户、供应商和员工实现共赢。',
    'about.team_title': '我们的团队', 'about.team_desc': '我们的团队由热爱萨克斯音乐的专业人士组成，不仅拥有丰富的行业经验，更有着对音乐的执着和热情。',
    'about.team_1_name': '张明', 'about.team_1_role': '创始人 & 首席顾问',
    'about.team_1_desc': '毕业于中央音乐学院，曾任中国国家交响乐团萨克斯首席，拥有20年演奏和教学经验。',
    'about.team_2_name': '李华', 'about.team_2_role': '选琴专家',
    'about.team_2_desc': '拥有15年萨克斯销售和选琴咨询经验，曾在多家国际乐器公司担任技术顾问。',
    'about.team_3_name': '王伟', 'about.team_3_role': '维修技师',
    'about.team_3_desc': '毕业于上海音乐学院乐器制作专业，拥有18年萨克斯维修和保养经验。',
    'about.team_4_name': '陈静', 'about.team_4_role': '教学总监',
    'about.team_4_desc': '毕业于纽约曼哈顿音乐学院萨克斯专业硕士，曾在纽约爱乐乐团担任客座演奏家。',
    'about.services_title': '我们的服务', 'about.services_desc': '除了提供高品质的萨克斯乐器，我们还为客户提供全方位的音乐服务，让您学习无忧、演奏更畅快。',
    'about.svc_consult': '专业选琴咨询', 'about.svc_consult_desc': '根据您的演奏水平、音乐风格和预算，提供一对一选琴建议。',
    'about.svc_course': '专业萨克斯课程', 'about.svc_course_desc': '提供从初级到高级的萨克斯课程，个性化教学方案。',
    'about.svc_repair': '乐器维修保养', 'about.svc_repair_desc': '全方位乐器维修和保养服务，让您的乐器始终保持最佳状态。',
    'about.svc_shipping': '全国配送', 'about.svc_shipping_desc': '安全快捷的全国配送服务，专业包装确保乐器无损送达。',
    'about.svc_guide': '使用指导', 'about.svc_guide_desc': '一对一使用指导，解答演奏过程中的技术问题。',
    'about.svc_events': '音乐活动', 'about.svc_events_desc': '定期举办萨克斯交流会、大师班等音乐活动。',
    'about.faq_title': '常见问题', 'about.faq_subtitle': '我们收集了客户最常见的问题，如有其他疑问请随时联系我们。',
    'about.faq_q1': '如何选择适合我的萨克斯？',
    'about.faq_q2': '萨克斯的保养需要注意什么？',
    'about.faq_q3': '购买萨克斯有保修服务吗？',
    'about.faq_q4': '是否支持退换货？',
    'about.faq_q5': '有萨克斯教学课程吗？',
    'about.stats_customers': '客户数量', 'about.stats_countries': '覆盖国家',
    'about.stats_brands': '代理品牌', 'about.stats_years': '行业经验',
    'about.learn_more': '了解更多',

    # 404
    'error.page_not_found': '页面未找到',
    'error.page_not_found_desc': '您访问的内容不存在或已被移除。',
    'error.back_home': '返回首页',

    # common breadcrumb
    'breadcrumb.home': '首页',

    # product detail
    'product.detail_specs': '规格参数',
    'product.detail_desc': '产品描述',
    'product.detail_related': '相关推荐',
    'product.detail_gifts': '赠品信息',

    # news detail
    'news.breadcrumb_list': '新闻资讯',
    'news.breadcrumb_category': '分类',
    'news.publish_date': '发布日期',
    'news.author_label': '作者',
    'news.views': '阅读',
    'news.tags_label': '标签：',

    # contact remaining
    'contact.breadcrumb_title': '联系我们',
    'contact.subject_opt_product': '产品咨询',
    'contact.subject_opt_order': '订单查询',
    'contact.subject_opt_cooperation': '商务合作',
    'contact.subject_opt_support': '技术支持',
    'contact.subject_opt_other': '其他问题',
    'contact.phone_value': '400-888-9999',
    'contact.phone_hours': '周一至周日 9:00-18:00',
    'contact.email_value': 'info@saxophone.com',
    'contact.email_hours': '一般在24小时内回复',
    'contact.address_value': '北京市朝阳区建国路88号萨克斯大厦15层',
    'contact.subway_desc': '地铁1号线建国路站C出口，步行约8分钟',
    'contact.bus_desc': '1路、57路、805路至建国路站下车，步行约5分钟',
    'contact.car_desc': '大厦地下停车场可停车，首次来访可享2小时免费',

    # footer remaining
    'footer.contact_title': '联系我们',
    'footer.phone': '+86-13253155362',
    'footer.email': 'lbxbq16@163.com',

    # artists
    'artist.search_btn': '搜索',
    'artist.load_more': '加载更多艺术家',

    # home
    'home.hot_sale': '热卖',
    'home.recommend': '推荐',
    'home.off_suffix': 'OFF',
    'home.news_more': '更多新闻',

    # brand advantages (used across pages)
    'advantages.title': '我们的品牌优势',
    'advantages.quality': '卓越品质',
    'advantages.quality_desc': '每一支萨克斯都经过严格质量控制。',
    'advantages.innovation': '创新设计',
    'advantages.innovation_desc': '融合传统工艺与现代科技的创新设计。',
    'advantages.collaboration': '艺术家合作',
    'advantages.collaboration_desc': '与全球顶尖萨克斯演奏家紧密合作。',
    'advantages.service': '完善服务',
    'advantages.service_desc': '专业售后服务和教学资源支持。',

    # checkout
    'checkout.breadcrumb': '确认订单',
    'checkout.product_info': '商品信息',
    'checkout.quantity': '数量',
    'checkout.subtotal': '小计',
    'checkout.shipping_fee': '运费',
    'checkout.order_total': '订单总额',
    'checkout.contact_info': '联系信息',
    'checkout.full_name': '姓名',
    'checkout.phone_number': '电话',
    'checkout.address_detail': '详细地址',
    'checkout.place_order_btn': '提交订单',

    # search
    'search.results_title': '搜索结果',
    'search.no_results': '未找到相关产品',

    # products filter
    'product.filter.title': '筛选与排序',
}

# English translations
new_keys_en = {
    'about.hero_title': 'About ROLLINS',
    'about.hero_subtitle': 'Over 20 years dedicated to providing high-quality saxophones and professional music services',
    'about.story_title': 'Our Story',
    'about.story_p1': 'ROLLINS was founded in 2005 by an accomplished saxophonist and educator. Having performed on international stages, our founder understood the critical importance of a great instrument.',
    'about.story_p2': 'From a small workshop to a 2,000sqm showroom and professional repair facility, ROLLINS has always upheld the philosophy of quality-first and customer-centric service.',
    'about.story_p3': 'Over two decades, we have served more than 5,000 musicians, including numerous professional performers and educators.',
    'about.mission_title': 'Our Mission', 'about.mission': 'To provide high-quality saxophones and professional music services, helping everyone realize their musical dreams.',
    'about.vision_title': 'Our Vision', 'about.vision': 'To become the most professional and valuable saxophone supplier in the industry.',
    'about.values_title': 'Our Values', 'about.values': 'Integrity, Professionalism, Innovation, Win-Win. We are committed to honest business, professional products, continuous innovation, and mutual success.',
    'about.team_title': 'Our Team', 'about.team_desc': 'Our team consists of passionate saxophone professionals with extensive industry experience and dedication to music.',
    'about.team_1_name': 'Zhang Ming', 'about.team_1_role': 'Founder & Chief Advisor',
    'about.team_1_desc': 'Graduated from Central Conservatory of Music, former principal saxophonist of China National Symphony Orchestra, 20 years of experience.',
    'about.team_2_name': 'Li Hua', 'about.team_2_role': 'Instrument Specialist',
    'about.team_2_desc': '15 years of saxophone sales and consultation experience, previously a technical advisor for international instrument companies.',
    'about.team_3_name': 'Wang Wei', 'about.team_3_role': 'Repair Technician',
    'about.team_3_desc': 'Graduated from Shanghai Conservatory of Music, 18 years of saxophone repair and maintenance experience.',
    'about.team_4_name': 'Chen Jing', 'about.team_4_role': 'Education Director',
    'about.team_4_desc': 'Master\'s degree from Manhattan School of Music, guest performer with New York Philharmonic.',
    'about.services_title': 'Our Services', 'about.services_desc': 'Beyond premium instruments, we offer comprehensive music services for a worry-free playing experience.',
    'about.svc_consult': 'Expert Consultation', 'about.svc_consult_desc': 'Personalized instrument recommendations based on your level, style, and budget.',
    'about.svc_course': 'Saxophone Lessons', 'about.svc_course_desc': 'Beginner to advanced courses taught by experienced instructors.',
    'about.svc_repair': 'Repair & Maintenance', 'about.svc_repair_desc': 'Full-service repair and maintenance to keep your instrument in perfect condition.',
    'about.svc_shipping': 'Nationwide Delivery', 'about.svc_shipping_desc': 'Safe, fast delivery with professional packaging across the country.',
    'about.svc_guide': 'Usage Guidance', 'about.svc_guide_desc': 'One-on-one guidance to solve technical issues during performance.',
    'about.svc_events': 'Music Events', 'about.svc_events_desc': 'Regular saxophone meetups, masterclasses, and musical events.',
    'about.faq_title': 'FAQ', 'about.faq_subtitle': 'Common questions from our customers. Contact us for any other inquiries.',
    'about.faq_q1': 'How do I choose the right saxophone?',
    'about.faq_q2': 'What maintenance does a saxophone need?',
    'about.faq_q3': 'Is there a warranty on saxophones?',
    'about.faq_q4': 'What is the return policy?',
    'about.faq_q5': 'Do you offer saxophone lessons?',
    'about.stats_customers': 'Customers', 'about.stats_countries': 'Countries',
    'about.stats_brands': 'Brands', 'about.stats_years': 'Years Experience',
    'about.learn_more': 'Learn More',

    'error.page_not_found': 'Page Not Found',
    'error.page_not_found_desc': 'The page you are looking for does not exist or has been removed.',
    'error.back_home': 'Back to Home',

    'breadcrumb.home': 'Home',

    'product.detail_specs': 'Specifications', 'product.detail_desc': 'Description',
    'product.detail_related': 'Related Products', 'product.detail_gifts': 'Free Gifts',

    'news.breadcrumb_list': 'News', 'news.breadcrumb_category': 'Category',
    'news.publish_date': 'Published', 'news.author_label': 'Author',
    'news.views': 'Views', 'news.tags_label': 'Tags: ',

    'contact.breadcrumb_title': 'Contact Us',
    'contact.subject_opt_product': 'Product Inquiry',
    'contact.subject_opt_order': 'Order Inquiry',
    'contact.subject_opt_cooperation': 'Business Cooperation',
    'contact.subject_opt_support': 'Technical Support',
    'contact.subject_opt_other': 'Other',
    'contact.phone_value': '400-888-9999', 'contact.phone_hours': 'Mon-Sun 9:00-18:00',
    'contact.email_value': 'info@saxophone.com', 'contact.email_hours': 'Response within 24 hours',
    'contact.address_value': '15F, Saxophone Tower, 88 Jianguo Road, Chaoyang, Beijing',
    'contact.subway_desc': 'Subway Line 1 Jianguo Road Station Exit C, 8 min walk',
    'contact.bus_desc': 'Bus 1, 57, 805 to Jianguo Road, 5 min walk',
    'contact.car_desc': 'Underground parking available, 2 hours free for first visit',

    'footer.contact_title': 'Contact Us', 'footer.phone': '+86-13253155362',
    'footer.email': 'lbxbq16@163.com',

    'artist.search_btn': 'Search', 'artist.load_more': 'Load More Artists',

    'home.hot_sale': 'Hot Sale', 'home.recommend': 'Recommended', 'home.off_suffix': 'OFF',
    'home.news_more': 'More News',

    'advantages.title': 'Our Advantages', 'advantages.quality': 'Superior Quality',
    'advantages.quality_desc': 'Every saxophone undergoes strict quality control.',
    'advantages.innovation': 'Innovative Design',
    'advantages.innovation_desc': 'Blending traditional craftsmanship with modern technology.',
    'advantages.collaboration': 'Artist Collaboration',
    'advantages.collaboration_desc': 'Working closely with world-class saxophonists.',
    'advantages.service': 'Complete Service',
    'advantages.service_desc': 'Professional after-sales and educational support.',

    'checkout.breadcrumb': 'Confirm Order', 'checkout.product_info': 'Product Info',
    'checkout.quantity': 'Quantity', 'checkout.subtotal': 'Subtotal',
    'checkout.shipping_fee': 'Shipping', 'checkout.order_total': 'Order Total',
    'checkout.contact_info': 'Contact Info', 'checkout.full_name': 'Full Name',
    'checkout.phone_number': 'Phone', 'checkout.address_detail': 'Address',
    'checkout.place_order_btn': 'Place Order',

    'search.results_title': 'Search Results', 'search.no_results': 'No Results Found',
    'product.filter.title': 'Filter & Sort',
}

# ===== Update zh_CN =====
zh = {}
with open(f'{BASE}/messages_zh_CN.properties', 'r', encoding='utf-8') as f:
    for line in f:
        line = line.strip()
        if line and not line.startswith('#') and '=' in line:
            k, v = line.split('=', 1); zh[k] = v
zh.update(new_keys_zh)
with open(f'{BASE}/messages_zh_CN.properties', 'w', encoding='utf-8') as f:
    f.write('# ROLLINS - zh_CN\n')
    for k, v in sorted(zh.items()): f.write(f'{k}={v}\n')
import shutil; shutil.copy(f'{BASE}/messages_zh_CN.properties', f'{BASE}/messages.properties')
print(f'zh_CN: {len(zh)} keys ({len(new_keys_zh)} new)')

# ===== Update all 10 languages =====
for code in ['en_US','ja_JP','ko_KR','fr_FR','de_DE','es_ES','pt_PT','it_IT','ru_RU']:
    fname = f'{BASE}/messages_{code}.properties'
    data = {}
    with open(fname, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if line and not line.startswith('#') and '=' in line:
                k, v = line.split('=', 1); data[k] = v
    # English gets proper translations, others get English fallback
    source = new_keys_en if code == 'en_US' else new_keys_en
    for k, v in source.items():
        if k not in data: data[k] = v
    with open(fname, 'w', encoding='utf-8') as f:
        f.write(f'# ROLLINS - {code}\n')
        for k, v in sorted(data.items()): f.write(f'{k}={v}\n')
    print(f'{code}: {len(data)} keys')

print('\nAll language files updated!')
