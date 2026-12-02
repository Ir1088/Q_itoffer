// 侧边栏菜单交互
function toggleMenu(el) {
    var group = el.parentElement;
    var isOpen = group.classList.contains('open');

    // 关闭所有菜单组，重置所有箭头
    document.querySelectorAll('.menu-group').forEach(function(g) {
        g.classList.remove('open');
        var arrow = g.querySelector('.menu-arrow');
        if (arrow) arrow.textContent = '▸';
    });

    // 切换当前
    if (!isOpen) {
        group.classList.add('open');
        var arrow = group.querySelector('.menu-arrow');
        if (arrow) arrow.textContent = '▼';
    }
}

// 页面加载时根据URL设置激活状态
(function() {
    var path = window.location.pathname;

    // 二级菜单激活
    document.querySelectorAll('.submenu-item').forEach(function(item) {
        var page = item.getAttribute('data-page');
        if (page && path.indexOf('/admin/' + page) >= 0) {
            item.classList.add('active');
            var group = item.closest('.menu-group');
            if (group) {
                group.classList.add('open');
                var arrow = group.querySelector('.menu-arrow');
                if (arrow) arrow.textContent = '▼';
            }
        }
    });

    // 一级菜单激活（无子菜单的链接项）
    document.querySelectorAll('.menu-item[data-page]').forEach(function(item) {
        var pages = item.getAttribute('data-page').split(',');
        for (var i = 0; i < pages.length; i++) {
            if (path.indexOf('/admin/' + pages[i].trim()) >= 0) {
                item.classList.add('active');
                break;
            }
        }
    });
})();
