(function() {
    'use strict';

    // 前端版本 - 选择器匹配 frontend/header.html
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

    function log() {
        // console.log.apply(console, arguments);
    }

    function init() {
        log('[MobileMenu] Initializing frontend...');

        var mobileMenu = document.querySelector(SELECTORS.mobileMenu);
        var menuBtn = document.querySelector(SELECTORS.menuBtn);
        var closeMenuBtn = document.querySelector(SELECTORS.closeMenuBtn);
        var menuPanel = document.querySelector(SELECTORS.menuPanel);
        var menuBackdrop = document.querySelector(SELECTORS.menuBackdrop);

        if (!mobileMenu || !menuPanel) {
            log('[MobileMenu] Elements not ready, retrying...');
            setTimeout(init, 100);
            return;
        }

        // 如果 header inline script 已经初始化，跳过重复绑定
        if (window.__headerMenuInitialized) {
            log('[MobileMenu] Already initialized by header, skipping');
            exposeAPI();
            return;
        }

        function openMenu() {
            log('[MobileMenu] Opening menu');
            mobileMenu.classList.add('active');
            menuPanel.classList.add('active');
            menuPanel.style.transform = 'translateX(0)';
            menuPanel.style.transition = 'transform 0.3s ease-in-out';
            if (menuBackdrop) menuBackdrop.classList.remove('hidden');
            document.body.style.overflow = 'hidden';
        }

        function closeMenu() {
            log('[MobileMenu] Closing menu');
            menuPanel.classList.remove('active');
            menuPanel.style.transform = 'translateX(100%)';
            menuPanel.style.transition = 'transform 0.3s ease-in-out';
            if (menuBackdrop) menuBackdrop.classList.add('hidden');
            setTimeout(function() {
                mobileMenu.classList.remove('active');
                document.body.style.overflow = '';
            }, 300);
        }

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

        // 关于我们子菜单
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

        // 导航链接点击
        var navLinks = document.querySelectorAll(SELECTORS.navLinks);
        navLinks.forEach(function(link) {
            link.addEventListener('click', function(e) {
                e.preventDefault();
                var target = link.getAttribute('href');
                closeMenu();
                setTimeout(function() {
                    window.location.href = target;
                }, 300);
            });
        });

        window.__headerMenuInitialized = true;
        exposeAPI();
        log('[MobileMenu] Frontend initialization complete');
    }

    function exposeAPI() {
        var mobileMenu = document.querySelector(SELECTORS.mobileMenu);
        var menuPanel = document.querySelector(SELECTORS.menuPanel);
        var menuBackdrop = document.querySelector(SELECTORS.menuBackdrop);

        function open() {
            if (!mobileMenu || !menuPanel) return;
            mobileMenu.classList.add('active');
            menuPanel.classList.add('active');
            menuPanel.style.transform = 'translateX(0)';
            menuPanel.style.transition = 'transform 0.3s ease-in-out';
            if (menuBackdrop) menuBackdrop.classList.remove('hidden');
            document.body.style.overflow = 'hidden';
        }

        function close() {
            if (!mobileMenu || !menuPanel) return;
            menuPanel.classList.remove('active');
            menuPanel.style.transform = 'translateX(100%)';
            menuPanel.style.transition = 'transform 0.3s ease-in-out';
            if (menuBackdrop) menuBackdrop.classList.add('hidden');
            setTimeout(function() {
                mobileMenu.classList.remove('active');
                document.body.style.overflow = '';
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

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
