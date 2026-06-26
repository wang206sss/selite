/**
 * Toast Notification System — Rollins Saxophone
 * 统一消息提示：支持 success / error / warning / info
 * 用法：window.toast('消息', 'success')
 *       window.toast.success('操作成功')
 *       window.toast.error('操作失败')
 *       window.toast.warning('请注意')
 *       window.toast.info('提示信息')
 */
(function () {
  'use strict';

  var CONFIG = {
    maxVisible: 5,
    defaultDuration: 3500,
  };

  var ICONS = {
    success: '<i class="fa-solid fa-circle-check"></i>',
    error: '<i class="fa-solid fa-circle-xmark"></i>',
    warning: '<i class="fa-solid fa-triangle-exclamation"></i>',
    info: '<i class="fa-solid fa-circle-info"></i>',
    loading: '<i class="fa fa-spinner fa-spin"></i>',
  };

  var COLORS = {
    success: { bg: '#f0fdf4', border: '#22c55e', text: '#166534', icon: '#16a34a' },
    error: { bg: '#fef2f2', border: '#ef4444', text: '#991b1b', icon: '#dc2626' },
    warning: { bg: '#fffbeb', border: '#f59e0b', text: '#92400e', icon: '#d97706' },
    info: { bg: '#eff6ff', border: '#3b82f6', text: '#1e40af', icon: '#2563eb' },
    loading: { bg: '#f8fafc', border: '#64748b', text: '#334155', icon: '#475569' },
  };

  var container = null;

  function ensureContainer() {
    if (container) return container;
    container = document.createElement('div');
    container.id = 'toast-container';
    container.style.cssText =
      'position:fixed;top:20px;right:20px;z-index:99999;display:flex;flex-direction:column;gap:10px;pointer-events:none;max-width:420px;';
    document.body.appendChild(container);
    return container;
  }

  /**
   * 检测当前是否在管理后台页面
   */
  function isAdminPage() {
    return (
      window.location.pathname.indexOf('/rollins-waimao') === 0 ||
      document.querySelector('.sidebar') !== null
    );
  }

  /**
   * 创建单个 toast 元素
   */
  function createToastElement(msg, type, duration) {
    var c = COLORS[type] || COLORS.info;
    var iconHtml = ICONS[type] || ICONS.info;

    var el = document.createElement('div');
    el.className = 'toast-item';
    el.style.cssText =
      'pointer-events:auto;display:flex;align-items:flex-start;gap:10px;padding:12px 16px;background:' +
      c.bg +
      ';border-left:4px solid ' +
      c.border +
      ';border-radius:10px;box-shadow:0 4px 20px rgba(0,0,0,0.08),0 1px 3px rgba(0,0,0,0.04);font-size:14px;line-height:1.5;color:' +
      c.text +
      ';min-width:280px;transform:translateX(120%);opacity:0;transition:transform 0.35s cubic-bezier(0.4,0,0.2,1),opacity 0.3s ease;';

    var iconSpan = document.createElement('span');
    iconSpan.style.cssText =
      'flex-shrink:0;width:20px;height:20px;display:flex;align-items:center;justify-content:center;font-size:15px;color:' + c.icon + ';';
    iconSpan.innerHTML = iconHtml;

    var textSpan = document.createElement('span');
    textSpan.style.cssText = 'flex:1;word-break:break-word;';
    if (typeof msg === 'string') {
      textSpan.textContent = msg;
    } else {
      textSpan.innerHTML = msg;
    }

    var closeBtn = document.createElement('button');
    closeBtn.style.cssText =
      'flex-shrink:0;background:none;border:none;cursor:pointer;color:#9ca3af;padding:0;font-size:14px;line-height:1;opacity:0.6;transition:opacity 0.2s;';
    closeBtn.innerHTML = '<i class="fa-solid fa-xmark" style="font-size:12px;"></i>';
    closeBtn.onmouseenter = function () { closeBtn.style.opacity = '1'; };
    closeBtn.onmouseleave = function () { closeBtn.style.opacity = '0.6'; };
    closeBtn.onclick = function () { removeToast(el); };

    el.appendChild(iconSpan);
    el.appendChild(textSpan);
    el.appendChild(closeBtn);

    return el;
  }

  /**
   * 移除 toast（带动画）
   */
  function removeToast(el) {
    if (el._removed) return;
    el._removed = true;
    el.style.transform = 'translateX(120%)';
    el.style.opacity = '0';
    setTimeout(function () {
      if (el.parentNode) el.parentNode.removeChild(el);
    }, 350);
  }

  /**
   * 主方法
   */
  function showToast(msg, type, duration) {
    var c = ensureContainer();
    type = type || 'info';
    duration = typeof duration === 'number' ? duration : CONFIG.defaultDuration;

    // 限制同时显示的 toast 数量
    var items = c.querySelectorAll('.toast-item');
    while (items.length >= CONFIG.maxVisible) {
      removeToast(items[0]);
      items = c.querySelectorAll('.toast-item');
    }

    var el = createToastElement(msg, type, duration);
    c.appendChild(el);

    // 入场动画（下一帧触发）
    requestAnimationFrame(function () {
      requestAnimationFrame(function () {
        el.style.transform = 'translateX(0)';
        el.style.opacity = '1';
      });
    });

    // 自动消失
    if (duration > 0) {
      el._timer = setTimeout(function () {
        removeToast(el);
      }, duration);
    }

    return el;
  }

  // ========== 公开 API ==========
  var api = function (msg, type) {
    // 兼容旧版调用：toast('消息')          → info
    //              toast('消息', true)    → success
    //              toast('消息', false)   → error
    if (typeof type === 'boolean') {
      type = type ? 'success' : 'error';
    }
    if (!type || typeof type !== 'string') {
      type = 'info';
    }
    return showToast(msg, type);
  };

  api.success = function (msg, duration) { return showToast(msg, 'success', duration); };
  api.error = function (msg, duration) { return showToast(msg, 'error', duration); };
  api.warning = function (msg, duration) { return showToast(msg, 'warning', duration); };
  api.info = function (msg, duration) { return showToast(msg, 'info', duration); };
  api.loading = function (msg) { return showToast(msg, 'loading', 0); };
  api.dismiss = function (el) { removeToast(el); };
  api.dismissAll = function () {
    var c = ensureContainer();
    c.querySelectorAll('.toast-item').forEach(function (item) {
      removeToast(item);
    });
  };

  // ========== 导出到全局 ==========
  window.toast = api;
  window.showToast = api;
})();
