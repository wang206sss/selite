// API 配置 - 前端与后端通信的基础 URL
// 当在 port 3000 运行时，需要指向后端的 8081 端口
(function() {
    // 自动检测：如果当前页面是从 8081 加载的（Thymeleaf），则使用相对路径
    // 如果是从 3000 或其他地方加载的（纯静态前端），则指向后端 API
    var currentPort = window.location.port;
    if (currentPort === '8081' || currentPort === '') {
        // 从后端 Thymeleaf 加载的页面，使用相对路径即可
        window.API_BASE_URL = '';
    } else {
        // 从独立前端加载，需要明确指向后端
        window.API_BASE_URL = 'http://localhost:8081';
    }
    console.log('API Base URL:', window.API_BASE_URL || '(relative)');
})();
