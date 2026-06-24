(function() {
    'use strict';

    // 配置
    var SELECTORS = {
        mobileMenu: '#mobileMenu',
        menuBtn: '#menuBtn',
        closeMenuBtn: '#closeMenuBtn',
        menuPanel: '#menuPanel',
        menuBackdrop: '#menuBackdrop',
        dropdownBtn: '#dropdownBtn',
        dropdownMenu: '#dropdownMenu',
        navLinks: '.menu-link'
    };

    // 日志
    function log() {
        // 生产环境可关闭
        // console.log.apply(console, arguments);
    }

    // 初始化 - 确保移动菜单功能完善
    function init() {
        log('[MobileMenu] Initializing...');

        var mobileMenu = document.querySelector(SELECTORS.mobileMenu);
        var menuBtn = document.querySelector(SELECTORS.menuBtn);
        var closeMenuBtn = document.querySelector(SELECTORS.closeMenuBtn);
        var menuPanel = document.querySelector(SELECTORS.menuPanel);
        var menuBackdrop = document.querySelector(SELECTORS.menuBackdrop);

        // 如果关键元素缺失，延迟重试
        if (!mobileMenu || !menuPanel) {
            log('[MobileMenu] Elements not ready, retrying...');
            setTimeout(init, 100);
            return;
        }

        // 如果 inline script 已经绑定了菜单按钮，我们只补充未覆盖的功能
        // 检测 inline script 是否已初始化（通过检查是否有全局标志）
        if (window.__headerMenuInitialized) {
            log('[MobileMenu] Header inline script already initialized, skipping duplicate bindings');
            exposeAPI();
            return;
        }

        // 跟踪关闭超时 ID，防止竞态条件
        var closeTimeoutId = null;

        // 打开菜单
        function openMenu() {
            log('[MobileMenu] Opening menu');
            // 清除之前未完成的关闭超时
            if (closeTimeoutId) {
                clearTimeout(closeTimeoutId);
                closeTimeoutId = null;
            }
            mobileMenu.classList.add('active');
            menuPanel.classList.add('active');
            menuPanel.style.transform = 'translateX(0)';
            if (menuBackdrop) menuBackdrop.classList.remove('hidden');
            document.body.style.overflow = 'hidden';
        }

        // 关闭菜单
        function closeMenu() {
            log('[MobileMenu] Closing menu');
            menuPanel.classList.remove('active');
            menuPanel.style.transform = 'translateX(100%)';
            if (menuBackdrop) menuBackdrop.classList.add('hidden');
            // 跟踪关闭超时，防止后续 open 被旧 close 影响
            closeTimeoutId = setTimeout(function() {
                mobileMenu.classList.remove('active');
                document.body.style.overflow = '';
                closeTimeoutId = null;
            }, 300);
        }

        // 绑定菜单按钮
        if (menuBtn) {
            menuBtn.addEventListener('click', function(e) {
                e.stopPropagation();
                if (mobileMenu.classList.contains('active')) {
                    closeMenu();
                } else {
                    openMenu();
                }
            });
        }

        if (closeMenuBtn) {
            closeMenuBtn.addEventListener('click', function(e) {
                e.stopPropagation();
                closeMenu();
            });
        }

        if (menuBackdrop) {
            menuBackdrop.addEventListener('click', closeMenu);
        }

        // 关于我们移动端子菜单
        var dropdownBtn = document.querySelector(SELECTORS.dropdownBtn);
        var dropdownMenu = document.querySelector(SELECTORS.dropdownMenu);
        if (dropdownBtn && dropdownMenu) {
            dropdownBtn.addEventListener('click', function(e) {
                e.stopPropagation();
                var isHidden = dropdownMenu.classList.contains('hidden');
                dropdownMenu.classList.toggle('hidden');
                var icon = dropdownBtn.querySelector('i');
                if (icon) {
                    if (isHidden) icon.classList.add('rotate-180');
                    else icon.classList.remove('rotate-180');
                }
            });
        }

        // 导航链接点击关闭菜单并跳转
        var navLinks = document.querySelectorAll(SELECTORS.navLinks);
        navLinks.forEach(function(link) {
            link.addEventListener('click', function(e) {
                e.preventDefault();
                var target = link.getAttribute('href');
                if (mobileMenu.classList.contains('active')) {
                    closeMenu();
                    setTimeout(function() {
                        window.location.href = target;
                    }, 300);
                } else {
                    window.location.href = target;
                }
            });
        });

        // 标记已初始化
        window.__headerMenuInitialized = true;
        exposeAPI();

        log('[MobileMenu] Initialization complete');
    }

    // 暴露公共API
    function exposeAPI() {
        var mobileMenu = document.querySelector(SELECTORS.mobileMenu);
        var menuPanel = document.querySelector(SELECTORS.menuPanel);
        var menuBackdrop = document.querySelector(SELECTORS.menuBackdrop);
        var apiCloseTimeoutId = null;

        function open() {
            if (!mobileMenu || !menuPanel) return;
            // 清除之前未完成的关闭超时
            if (apiCloseTimeoutId) {
                clearTimeout(apiCloseTimeoutId);
                apiCloseTimeoutId = null;
            }
            mobileMenu.classList.add('active');
            menuPanel.classList.add('active');
            menuPanel.style.transform = 'translateX(0)';
            if (menuBackdrop) menuBackdrop.classList.remove('hidden');
            document.body.style.overflow = 'hidden';
        }

        function close() {
            if (!mobileMenu || !menuPanel) return;
            menuPanel.classList.remove('active');
            menuPanel.style.transform = 'translateX(100%)';
            if (menuBackdrop) menuBackdrop.classList.add('hidden');
            // 跟踪关闭超时
            apiCloseTimeoutId = setTimeout(function() {
                mobileMenu.classList.remove('active');
                document.body.style.overflow = '';
                apiCloseTimeoutId = null;
            }, 300);
        }

        window.MobileMenu = {
            open: open,
            close: close,
            isOpen: function() {
                return mobileMenu && mobileMenu.classList.contains('active');
            }
        };
    }

    // DOM 加载完成后初始化
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
