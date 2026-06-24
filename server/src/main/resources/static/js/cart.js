// 购物车实时更新
(function() {
    'use strict';

    function refreshCartUI() {
        fetch('/api/cart/data')
            .then(function(r) { return r.json(); })
            .then(function(data) {
                var count = data.count || 0;
                var total = data.total || '¥0.00';
                var countText = count > 99 ? '99+' : count;

                // 桌面 badge
                var badge = document.getElementById('cart-badge');
                if (badge) {
                    badge.textContent = countText;
                    if (count > 0) {
                        badge.classList.remove('hidden');
                        badge.classList.add('flex');
                    } else {
                        badge.classList.add('hidden');
                        badge.classList.remove('flex');
                    }
                }

                // 移动端 badge（在grid中的购物车链接旁）
                var mBadge = document.getElementById('mobile-cart-badge');
                if (mBadge) {
                    mBadge.textContent = count > 0 ? '(' + count + ')' : '';
                }

                // 桌面购物车下拉
                updateDesktopDropdown(data, count, total);

                // 移动端购物车下拉（如果存在）
                updateMobileDropdown(data, count, total);
            })
            .catch(function() {
                // 静默处理网络错误
            });
    }

    function updateDesktopDropdown(data, count, total) {
        var dd = document.getElementById('cart-dropdown');
        if (!dd) return;

        // 更新标题中的数量
        var countEl = document.getElementById('cart-dropdown-count');
        if (countEl) {
            countEl.textContent = count;
        }

        // 更新商品列表
        var itemsEl = document.getElementById('cart-dropdown-items');
        if (!itemsEl) return;

        if (data.isEmpty || !data.items || data.items.length === 0) {
            itemsEl.innerHTML = '<p class="text-sm text-neutral-500 text-center py-4">购物车是空的</p>';
        } else {
            var html = '';
            var maxItems = 5;
            data.items.slice(0, maxItems).forEach(function(item) {
                var img = item.imageUrl || 'https://picsum.photos/id/1091/60/60';
                html += '<div class="flex items-center gap-3 pb-3 border-b border-neutral-100 cart-item">';
                html += '<img src="' + img + '" class="w-12 h-12 rounded-lg object-cover" alt="' + item.name + '" onerror="this.src=\'https://picsum.photos/id/1091/60/60\'">';
                html += '<div class="flex-1 min-w-0">';
                html += '<p class="text-sm font-medium text-neutral-800 truncate">' + item.name + '</p>';
                if (item.specValue) {
                    html += '<p class="text-xs text-neutral-500">' + item.specValue + '</p>';
                }
                html += '<p class="text-sm text-primary font-medium">¥' + (item.price * item.quantity).toFixed(2) + ' x' + item.quantity + '</p>';
                html += '</div></div>';
            });
            if (data.items.length > maxItems) {
                html += '<p class="text-xs text-neutral-500 text-center pt-2">...还有' + (data.items.length - maxItems) + '件</p>';
            }
            itemsEl.innerHTML = html;
        }

        // 更新合计
        var totalEl = document.getElementById('cart-dropdown-total');
        if (totalEl) {
            totalEl.textContent = total;
        }
    }

    function updateMobileDropdown(data, count, total) {
        var mdd = document.getElementById('mobile-cart-dropdown');
        if (!mdd) return; // 移动端没有单独的购物车下拉（直接链接到/cart）

        // 如果存在移动端下拉，更新之
        var mItemsEl = document.getElementById('mobile-cart-dropdown-items');
        var mTotalEl = document.getElementById('mobile-cart-dropdown-total');
        var h4 = mdd.querySelector('h4');
        if (h4) h4.textContent = '购物车 (' + count + ')';
        if (mTotalEl) mTotalEl.textContent = total;
        if (!mItemsEl) return;

        if (data.isEmpty || !data.items || data.items.length === 0) {
            mItemsEl.innerHTML = '<p class="text-sm text-neutral-500 text-center py-4">购物车是空的</p>';
        } else {
            var html = '';
            var maxItems = 3;
            data.items.slice(0, maxItems).forEach(function(item) {
                var img = item.imageUrl || 'https://picsum.photos/id/1091/60/60';
                html += '<div class="flex items-center gap-3 pb-3 border-b border-neutral-100">';
                html += '<img src="' + img + '" class="w-12 h-12 rounded-lg object-cover" alt="' + item.name + '" onerror="this.src=\'https://picsum.photos/id/1091/60/60\'">';
                html += '<div class="flex-1 min-w-0">';
                html += '<p class="text-sm font-medium text-neutral-800 truncate">' + item.name + '</p>';
                if (item.specValue) {
                    html += '<p class="text-xs text-neutral-500">' + item.specValue + '</p>';
                }
                html += '<p class="text-sm text-primary font-medium">¥' + (item.price * item.quantity).toFixed(2) + ' x' + item.quantity + '</p>';
                html += '</div></div>';
            });
            if (data.items.length > maxItems) {
                html += '<p class="text-xs text-neutral-500 text-center pt-2">...还有' + (data.items.length - maxItems) + '件</p>';
            }
            mItemsEl.innerHTML = html;
        }
    }

    // 页面加载时刷新
    refreshCartUI();

    // 点击购物车按钮时刷新
    document.addEventListener('DOMContentLoaded', function() {
        var ct = document.getElementById('cart-toggle');
        if (ct) {
            ct.addEventListener('click', function() {
                setTimeout(refreshCartUI, 150);
            });
        }
        // 移动端购物车按钮（如果存在）
        var mct = document.getElementById('mobile-cart-toggle');
        if (mct) {
            mct.addEventListener('click', function() {
                setTimeout(refreshCartUI, 150);
            });
        }
    });

    // 暴露全局API
    window.refreshCartUI = refreshCartUI;
})();
