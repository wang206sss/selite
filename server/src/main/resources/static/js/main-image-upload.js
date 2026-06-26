// 主图上传功能模块
(function() {
    // 初始化函数
    function initMainImageUpload() {
        // 主图多图上传功能
        const maxImages = 5; // 已限制为5张
        let images = [];
        const mainImageList = document.getElementById('mainImageList');
        const mainImagesInput = document.getElementById('mainImagesInput');

        // 初始化已有图片（编辑时）
        if (mainImagesInput && mainImagesInput.value) {
            try {
                images = mainImagesInput.value.split(',').filter(url => url.trim() !== '');
            } catch (e) { images = []; }
        }

        // 图片验证函数 - 限制比例1:1和像素1200*1200
        function validateImage(file, callback) {
            // 检查文件类型
            if (!file.type.match('image.*')) {
                callback(false, '请选择图片文件');
                return;
            }

            // 检查图片尺寸和比例
            const img = new Image();
            img.onload = function() {
                const width = img.width;
                const height = img.height;

                // 检查像素是否超过1200*1200
                if (width > 1200 || height > 1200) {
                    callback(false, '图片像素不能超过1200×1200');
                    return;
                }

                // 检查比例是否为1:1 (允许1%的误差)
                const aspectRatio = width / height;
                if (Math.abs(aspectRatio - 1) > 0.01) {
                    callback(false, '图片比例必须为1:1');
                    return;
                }

                callback(true);
            };
            img.onerror = function() {
                callback(false, '无法读取图片信息');
            };
            img.src = URL.createObjectURL(file);
        }

        // 处理图片上传的统一函数
        function handleImageUpload(index) {
            const uploadInput = document.createElement('input');
            uploadInput.type = 'file';
            uploadInput.accept = 'image/*';
            uploadInput.style.display = 'none';

            uploadInput.onchange = function(e) {
                const file = e.target.files[0];
                if (!file) return;

                // 验证图片
                validateImage(file, function(valid, message) {
                    if (!valid) {
                        alert(message);
                        return;
                    }

                    // 找到对应的卡片并显示加载状态
                    const cards = mainImageList.querySelectorAll('.image-preview-card, .upload-placeholder-card');
                    const card = cards[index];
                    if (card) {
                        const originalContent = card.innerHTML;
                        card.innerHTML = `
                            <div class="w-full h-full flex items-center justify-center">
                                <div class="w-8 h-8 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
                            </div>
                        `;

                        const formData = new FormData();
                        formData.append('file', file);
                        fetch('/rollins-waimao/upload-image', {
                            method: 'POST',
                            body: formData
                        })
                            .then(res => res.json())
                            .then(data => {
                                if (data.success) {
                                    // 如果是替换已有图片
                                    if (index < images.length) {
                                        images[index] = data.url;
                                    } else {
                                        // 如果是新增图片
                                        images.push(data.url);
                                    }
                                    syncImages();
                                    renderImages();
                                } else {
                                    alert('上传失败: ' + data.message);
                                    card.innerHTML = originalContent;
                                }
                            })
                            .catch(() => {
                                alert('上传失败，请重试');
                                card.innerHTML = originalContent;
                            });
                    }
                });
            };

            document.body.appendChild(uploadInput);
            uploadInput.click();
            document.body.removeChild(uploadInput);
        }

        // renderImages函数 - 显示5个固定选择框
        function renderImages() {
            if (!mainImageList) return;

            mainImageList.innerHTML = '';

            // 显示5个固定卡片
            for (let idx = 0; idx < maxImages; idx++) {
                const url = images[idx] || null;
                const card = document.createElement('div');

                if (url) {
                    // 已上传图片的卡片样式
                    card.className = 'relative image-preview-card group transition-all duration-300 ease-in-out hover:shadow-lg transform hover:-translate-y-1';
                    card.setAttribute('draggable', 'true');
                    card.setAttribute('data-index', idx);

                    // 支持avif和webp格式的图片
                    const imageExtension = url.split('.').pop().toLowerCase();
                    let imageHtml = '';
                    if (['avif', 'webp'].includes(imageExtension)) {
                        imageHtml = `<img src="${url}" alt="主图${idx + 1}" class="w-full h-full object-contain transition-transform duration-300"/>`;
                    } else {
                        imageHtml = `<img src="${url}" alt="主图${idx + 1}" class="w-full h-full object-contain transition-transform duration-300"/>`;
                    }

                    card.innerHTML = `
                        ${imageHtml}
                        <div class="absolute inset-0 bg-gradient-to-t from-black/50 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-all duration-300 flex items-end justify-center p-2">
                            <div class="flex space-x-1">
                                <button type="button" class="bg-white/90 rounded-full p-1.5 text-gray-600 hover:bg-primary hover:text-white transition-all duration-300" title="编辑" data-idx="${idx}">
                                    <i class="fa fa-pencil text-xs"></i>
                                </button>
                                <button type="button" class="bg-white/90 rounded-full p-1.5 text-gray-600 hover:bg-red-500 hover:text-white transition-all duration-300" title="删除" data-idx="${idx}">
                                    <i class="fa fa-trash text-xs"></i>
                                </button>
                            </div>
                        </div>
                        <span class="absolute top-1 left-1 bg-primary/90 text-white text-xs px-1.5 py-0.5 rounded-full">${idx + 1}</span>
                    `;

                    // 删除按钮点击事件
                    const deleteBtn = card.querySelector('button[title="删除"]');
                    deleteBtn.onclick = function (e) {
                        e.stopPropagation();
                        // 添加删除动画
                        card.classList.add('opacity-0', 'scale-90');
                        setTimeout(() => {
                            images.splice(idx, 1);
                            syncImages();
                            renderImages();
                        }, 300);
                    };

                    // 编辑按钮点击事件
                    const editBtn = card.querySelector('button[title="编辑"]');
                    editBtn.onclick = function (e) {
                        e.stopPropagation();
                        handleImageUpload(idx);
                    };

                    // 点击卡片本身也触发编辑
                    card.addEventListener('click', function (e) {
                        if (!e.target.closest('button')) {
                            editBtn.click();
                        }
                    });

                    // 拖拽排序功能
                    let draggedIndex = null;

                    card.addEventListener('dragstart', function () {
                        draggedIndex = parseInt(this.getAttribute('data-index'));
                        setTimeout(() => this.classList.add('opacity-50'), 0);
                    });

                    card.addEventListener('dragover', function (e) {
                        e.preventDefault();
                        this.classList.add('border-2', 'border-primary', 'bg-primary/10');
                    });

                    card.addEventListener('dragleave', function () {
                        this.classList.remove('border-2', 'border-primary', 'bg-primary/10');
                    });

                    card.addEventListener('drop', function (e) {
                        e.preventDefault();
                        this.classList.remove('border-2', 'border-primary', 'bg-primary/10');

                        const dropIndex = parseInt(this.getAttribute('data-index'));
                        if (draggedIndex !== null && draggedIndex !== dropIndex) {
                            // 移动图片位置
                            const [removed] = images.splice(draggedIndex, 1);
                            images.splice(dropIndex, 0, removed);
                            syncImages();
                            renderImages();
                        }
                    });

                    card.addEventListener('dragend', function () {
                        draggedIndex = null;
                        this.classList.remove('opacity-50');
                    });
                } else {
                    // 未上传图片的卡片样式
                    card.className = 'relative border-2 border-dashed border-gray-300 rounded-lg overflow-hidden bg-gray-50 flex items-center justify-center h-full group transition-all duration-300 hover:border-primary hover:bg-primary/5 upload-placeholder-card';
                    card.setAttribute('data-index', idx);

                    card.innerHTML = `
                        <div class="text-center p-4">
                            <button type="button" class="w-12 h-12 mx-auto flex items-center justify-center rounded-full bg-white border border-gray-300 text-gray-400 hover:bg-primary hover:text-white hover:border-primary transition-all duration-300 group-hover:scale-110 mb-2" title="上传图片">
                                <i class="fa fa-plus"></i>
                            </button>
                            <p class="text-xs text-gray-500">${idx === 0 ? '上传主图' : '上传辅助图'}</p>
                            ${idx === 0 ? '<p class="text-xs text-red-500 mt-1">必填</p>' : ''}
                        </div>
                    `;

                    // 上传按钮点击事件
                    const uploadBtn = card.querySelector('button');
                    uploadBtn.onclick = function (e) {
                        e.stopPropagation();
                        handleImageUpload(idx);
                    };

                    // 点击卡片本身也触发上传
                    card.addEventListener('click', function (e) {
                        if (!e.target.closest('button')) {
                            uploadBtn.click();
                        }
                    });
                }

                mainImageList.appendChild(card);
            }

            // 隐藏原有的上传按钮
            const uploadBtn = document.getElementById('mainImageUploadButton');
            if (uploadBtn) {
                uploadBtn.style.display = 'none';
            }
        }

        function syncImages() {
            if (mainImagesInput) {
                mainImagesInput.value = images.join(',');
            }
        }

        // 初始化主图上传功能
        renderImages();
    }

    // 页面加载完成后初始化
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initMainImageUpload);
    } else {
        initMainImageUpload();
    }
})();