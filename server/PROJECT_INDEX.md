# 项目代码索引

## 项目结构
```
├── .gitignore
├── .hintrc
├── .trae\
│   └── rules\
│       └── project_rules.md
├── .vscode\
│   └── settings.json
├── PROJECT_INDEX.md
├── TestPassword.java
├── insert-users.sql
├── pom.xml
├── src\
│   ├── main\
│   │   ├── java\
│   │   │   └── com\
│   │   │       └── instrument\
│   │   └── resources\
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       ├── data.sql
│   │       └── templates\
│   │           ├── about.html #关于我们
│   │           ├── admin\
│   │           │   ├── anti-counterfeit.html
│   │           │   ├── artist-details.html
│   │           │   ├── artists.html
│   │           │   ├── categories.html
│   │           │   ├── contact-messages.html
│   │           │   ├── dashboard.html
│   │           │   ├── featured-products.html
│   │           │   ├── forms.html
│   │           │   ├── login-test.html
│   │           │   ├── new-categories.html
│   │           │   ├── news-form.html
│   │           │   ├── news.html
│   │           │   ├── orders.html
│   │           │   ├── product-edit-simple.html
│   │           │   ├── product-edit.html
│   │           │   ├── products.html
│   │           │   ├── settings.html
│   │           │   └── users.html
│   │           ├── artists-collection.html 
│   │           ├── auth\
│   │           ├── authentication.html #产品防伪
│   │           ├── company-profile.html #公司介绍
│   │           ├── contact.html #联系我们
│   │           ├── contactbk.html
│   │           ├── executive-detail.html #管理人员详情页
│   │           ├── footer.html
│   │           ├── fragments\
│   │           ├── header.html
│   │           ├── index.html #首页
│   │           ├── news-detail.html #企业资讯详情页
│   │           ├── news.html #企业资讯列表页
│   │           ├── products.html #产品列表页
│   │           ├── saxophone-product.html #产品详情页
│   │           ├── saxophone_artists.html #艺术家介绍页
│   │           ├── yishujia.html #艺术家
│   └── test\
│       └── java\
│           └── com\
│               └── instrument\
└── target\
    ├── classes\
    │   ├── application.properties
    │   ├── application-dev.properties
    │   ├── com\
    │   ├── data.sql
    │   ├── node\
    │   ├── package-lock.json
    │   ├── static\
    │   └── templates\
    ├── generated-sources\
    │   └── annotations\
    ├── generated-test-sources\
    │   └── test-annotations\
    ├── instrument-website-0.0.1-SNAPSHOT.jar
    ├── instrument-website-0.0.1-SNAPSHOT.jar.original
    ├── maven-archiver\
    │   └── pom.properties
    ├── maven-status\
    │   └── maven-compiler-plugin\
    └── test-classes\
        └── com\
```

## 核心目录说明
- **src/main/java**: Java源代码目录
- **src/main/resources**: 资源文件目录
  - **templates**: HTML模板文件
    - **admin**: 管理员相关页面模板
      - **anti-counterfeit.html**: 防伪管理页面
      - **artist-details.html**: 艺术家详情管理页面
      - **artists.html**: 艺术家管理页面
      - **categories.html**: 分类管理页面
      - **contact-messages.html**: 联系信息管理页面
      - **dashboard.html**: 管理仪表盘
      - **featured-products.html**: 特色产品管理页面
      - **forms.html**: 表单页面
      - **login-test.html**: 登录测试页面
      - **new-categories.html**: 新增分类页面
      - **news-form.html**: 新闻表单页面
      - **news.html**: 新闻管理页面
      - **orders.html**: 订单管理页面
      - **product-edit-simple.html**: 简化版产品编辑页面
      - **product-edit-test.html**: 产品编辑测试页面
      - **product-edit-test10.html**: 产品编辑测试页面10
      - **product-edit-test2.html**: 产品编辑测试页面2
      - **product-edit-test3.html**: 产品编辑测试页面3
      - **product-edit-test4.html**: 产品编辑测试页面4
      - **product-edit-test5.html**: 产品编辑测试页面5
      - **product-edit-test6.html**: 产品编辑测试页面6
      - **product-edit-test7.html**: 产品编辑测试页面7
      - **product-edit-test8.html**: 产品编辑测试页面8
      - **product-edit-test9.html**: 产品编辑测试页面9
      - **product-edit.html**: 产品编辑页面
      - **products.html**: 产品管理页面
      - **settings.html**: 设置页面
      - **users.html**: 用户管理页面
  - **static**: 静态资源文件目录
    - **js**: JavaScript文件，包含移动端菜单逻辑等交互脚本
- **target**: 编译输出目录
- **pom.xml**: Maven配置文件