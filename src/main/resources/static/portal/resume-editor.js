/* Hallmark - macrostructure: Workbench - tone: professional resume editor - anchor hue: deep teal */
(function () {
    if (!document.body || !document.body.classList.contains('resume-editor-page')) return;

    var form = document.getElementById('resumeForm');
    var paper = document.getElementById('resumePreviewPaper');
    if (!form || !paper || form.dataset.resumeEditorReady) return;
    form.dataset.resumeEditorReady = 'true';

    var syncState = document.getElementById('previewSyncState');
    var avatarInput = document.getElementById('avatarFile');
    var previewPdfButton = document.getElementById('previewPdfButton');
    var exportPdfButton = document.getElementById('exportPdfButton');
    var previewPdfTopButton = document.getElementById('previewPdfTopButton');
    var exportPdfTopButton = document.getElementById('exportPdfTopButton');
    var saveStatus = document.getElementById('saveStatus');
    var localAvatarUrl = null;
    var pdfObjectUrl = null;
    var pdfBusy = false;
    var debounceTimer = null;

    var resumeState = {
        realname: '',
        gender: '',
        birthday: '',
        currentLoc: '',
        residentLoc: '',
        telephone: '',
        email: '',
        jobIntension: '',
        careerCategory: '',
        personalAdvantage: '',
        jobExperience: '',
        projectExperience: '',
        educationSchool: '',
        educationLevel: '',
        educationMajor: '',
        educationStart: '',
        educationEnd: '',
        campusExperience: '',
        skills: '',
        certificates: '',
        trainingExperience: '',
        avatar: ''
    };

    function valueOf(id) {
        var node = document.getElementById(id);
        return node ? (node.value || '').trim() : '';
    }

    function readStateFromForm() {
        Object.keys(resumeState).forEach(function (key) {
            if (key !== 'avatar') resumeState[key] = '';
        });
        form.querySelectorAll('input,select,textarea').forEach(function (field) {
            if (!field || field.type === 'file') return;
            var key = field.dataset.resumeKey || field.name || field.id;
            if (!key || !(key in resumeState)) return;
            resumeState[key] = (field.value || '').trim();
        });
        var avatar = document.getElementById('avatarPreview');
        if (avatar && avatar.getAttribute('src')) {
            resumeState.avatar = avatar.getAttribute('src');
        }
    }

    function setText(selector, text, fallback) {
        var node = paper.querySelector(selector);
        if (!node) return;
        node.textContent = text || fallback || '';
        node.classList.toggle('is-placeholder', !text);
    }

    function setSync(text) {
        if (!syncState) return;
        syncState.textContent = text;
    }

    function appendText(parent, text, className) {
        var node = document.createElement('p');
        if (className) node.className = className;
        node.textContent = text;
        parent.appendChild(node);
        return node;
    }

    function clear(node) {
        if (!node) return;
        while (node.firstChild) node.removeChild(node.firstChild);
    }

    function linesOf(value) {
        return (value || '')
            .split(/\n+/)
            .map(function (line) { return line.trim(); })
            .filter(Boolean);
    }

    function sentencesOf(value) {
        var direct = linesOf(value);
        if (direct.length > 1) return direct;
        return (value || '')
            .split(/[；;。]/)
            .map(function (line) { return line.trim(); })
            .filter(Boolean);
    }

    function renderListBlock(key, placeholder, options) {
        var parent = paper.querySelector('[data-preview-block="' + key + '"]');
        if (!parent) return;
        clear(parent);
        var lines = (options && options.sentences ? sentencesOf(resumeState[key]) : linesOf(resumeState[key]));
        if (!lines.length) {
            appendText(parent, placeholder, 'resume-template-empty');
            return;
        }
        var list = document.createElement('ul');
        list.className = 'resume-template-list';
        lines.forEach(function (line, index) {
            var item = document.createElement('li');
            item.dataset.id = key + '-' + index;
            item.textContent = line;
            list.appendChild(item);
        });
        parent.appendChild(list);
    }

    function renderParagraphBlock(key, placeholder) {
        var parent = paper.querySelector('[data-preview-block="' + key + '"]');
        if (!parent) return;
        clear(parent);
        var text = resumeState[key] || '';
        if (!text) {
            appendText(parent, placeholder, 'resume-template-empty');
            return;
        }
        linesOf(text).forEach(function (line) { appendText(parent, line); });
    }

    function renderContact() {
        var parent = paper.querySelector('[data-preview-list="contact"]');
        if (!parent) return;
        clear(parent);
        var items = [
            resumeState.telephone,
            resumeState.email,
            resumeState.currentLoc,
            resumeState.gender,
            resumeState.educationLevel,
            resumeState.careerCategory
        ].filter(Boolean);
        if (!items.length) items = ['联系电话', '联系邮箱', '现居城市'];
        items.forEach(function (item, index) {
            var span = document.createElement('span');
            span.dataset.id = 'contact-' + index;
            span.textContent = item;
            if (!resumeState.telephone && !resumeState.email && !resumeState.currentLoc) {
                span.className = 'is-placeholder';
            }
            parent.appendChild(span);
        });
    }

    function renderEducation() {
        var parent = paper.querySelector('[data-preview-block="education"]');
        if (!parent) return;
        clear(parent);
        var hasEducation = resumeState.educationSchool || resumeState.educationMajor
            || resumeState.educationLevel || resumeState.educationStart || resumeState.educationEnd;
        if (!hasEducation) {
            appendText(parent, '填写学校、专业、学历和起止时间后，将生成教育背景。', 'resume-template-empty');
            return;
        }
        var row = document.createElement('div');
        row.className = 'resume-template-item';
        row.dataset.id = 'education-main';

        var title = document.createElement('div');
        title.className = 'resume-template-item-title';
        var school = document.createElement('strong');
        school.textContent = resumeState.educationSchool || '毕业院校';
        var period = document.createElement('span');
        period.textContent = formatPeriod(resumeState.educationStart, resumeState.educationEnd);
        title.appendChild(school);
        title.appendChild(period);

        var meta = document.createElement('p');
        meta.className = 'resume-template-meta';
        meta.textContent = [resumeState.educationMajor, resumeState.educationLevel].filter(Boolean).join(' / ') || '专业 / 学历';

        row.appendChild(title);
        row.appendChild(meta);
        parent.appendChild(row);
    }

    function formatPeriod(start, end) {
        if (!start && !end) return '起止时间';
        return (start || '开始时间') + ' - ' + (end || '至今');
    }

    function renderAvatar() {
        var img = paper.querySelector('[data-preview-field="avatar"]');
        var placeholder = paper.querySelector('[data-preview-field="avatarPlaceholder"]');
        if (!img || !placeholder) return;
        if (resumeState.avatar) {
            img.src = resumeState.avatar;
            img.hidden = false;
            placeholder.hidden = true;
        } else {
            img.hidden = true;
            img.removeAttribute('src');
            placeholder.hidden = false;
            placeholder.textContent = (resumeState.realname || '人').slice(0, 1);
        }
    }

    function renderSummary() {
        var parent = paper.querySelector('[data-preview-block="summary"]');
        if (!parent) return;
        clear(parent);
        var summary = resumeState.personalAdvantage || resumeState.jobIntension || '';
        appendText(parent, summary || '可在个人优势中补充自我评价、职业目标和核心竞争力。', summary ? '' : 'resume-template-empty');
    }

    function updateSectionVisibility() {
        paper.querySelectorAll('[data-preview-section]').forEach(function (section) {
            section.hidden = false;
        });
    }

    function renderPreview() {
        setText('[data-preview-field="realname"]', resumeState.realname, '姓名');
        setText('[data-preview-field="jobIntension"]',
            [resumeState.jobIntension, resumeState.careerCategory].filter(Boolean).join(' / '),
            '求职意向');
        renderAvatar();
        renderContact();
        renderParagraphBlock('personalAdvantage', '填写个人优势后，会在这里展示你的核心竞争力。');
        renderEducation();
        renderListBlock('jobExperience', '填写实习或工作经历后，会按条目展示职责与成果。');
        renderListBlock('projectExperience', '填写项目经历后，会按条目展示项目背景、职责和成果。');
        renderListBlock('campusExperience', '填写校园经历后，会展示社团、竞赛或志愿服务经历。');
        renderListBlock('skills', '填写专业技能后，会展示技术栈、工具和能力关键词。', { sentences: true });
        renderListBlock('certificates', '填写证书内容后，会展示证书、奖项或认证。', { sentences: true });
        renderListBlock('trainingExperience', '填写培训经历后，会展示课程、训练营和成果证明。');
        renderSummary();
        updateSectionVisibility();
        setSync('已同步');
    }

    function schedulePreview() {
        readStateFromForm();
        setSync('同步中...');
        window.clearTimeout(debounceTimer);
        debounceTimer = window.setTimeout(renderPreview, 220);
    }

    function exportPayload() {
        readStateFromForm();
        var payload = {};
        Object.keys(resumeState).forEach(function (key) {
            if (key !== 'avatar') payload[key] = resumeState[key];
        });
        if (form.dataset.basicinfoId) payload.basicinfoId = Number(form.dataset.basicinfoId);
        return payload;
    }

    function setSaveStatus(text, state) {
        if (!saveStatus) return;
        saveStatus.textContent = text;
        saveStatus.className = 'save-status' + (state ? ' ' + state : '');
    }

    function setPdfBusy(busy) {
        pdfBusy = busy;
        [previewPdfButton, exportPdfButton, previewPdfTopButton, exportPdfTopButton].forEach(function (button) {
            if (button) button.disabled = busy;
        });
    }

    function filenameFromDisposition(disposition) {
        if (!disposition) return '个人简历.pdf';
        var utf8Match = disposition.match(/filename\*=UTF-8''([^;]+)/i);
        if (utf8Match) return decodeURIComponent(utf8Match[1]);
        var match = disposition.match(/filename="?([^";]+)"?/i);
        return match ? match[1] : '个人简历.pdf';
    }

    function fetchPdf() {
        if (pdfBusy) return Promise.reject(new Error('PDF 正在生成中'));
        setPdfBusy(true);
        setSaveStatus('正在生成 PDF...', 'saving');
        return fetch('/api/resume/export/pdf', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(exportPayload())
        }).then(function (response) {
            if (!response.ok) {
                return response.text().then(function (text) {
                    var message = 'PDF 生成失败，请稍后重试';
                    try {
                        var data = JSON.parse(text);
                        if (data && data.message) message = data.message;
                    } catch (ignored) {
                        if (text) message = text;
                    }
                    throw new Error(message);
                });
            }
            return response.blob().then(function (blob) {
                return {
                    blob: blob,
                    filename: filenameFromDisposition(response.headers.get('Content-Disposition'))
                };
            });
        }).finally(function () {
            setPdfBusy(false);
        });
    }

    function previewPdf() {
        fetchPdf().then(function (result) {
            if (pdfObjectUrl) URL.revokeObjectURL(pdfObjectUrl);
            pdfObjectUrl = URL.createObjectURL(result.blob);
            window.open(pdfObjectUrl, '_blank', 'noopener');
            setSaveStatus('PDF 预览已生成', 'saved');
        }).catch(function (error) {
            setSaveStatus(error.message, 'failed');
        });
    }

    function downloadPdf() {
        fetchPdf().then(function (result) {
            var url = URL.createObjectURL(result.blob);
            var link = document.createElement('a');
            link.href = url;
            link.download = result.filename || '个人简历.pdf';
            document.body.appendChild(link);
            link.click();
            link.remove();
            window.setTimeout(function () { URL.revokeObjectURL(url); }, 0);
            setSaveStatus('PDF 已导出', 'saved');
        }).catch(function (error) {
            setSaveStatus(error.message, 'failed');
        });
    }

    form.addEventListener('input', schedulePreview);
    form.addEventListener('change', schedulePreview);

    if (avatarInput) {
        avatarInput.addEventListener('change', function () {
            if (!avatarInput.files || !avatarInput.files[0]) return;
            if (localAvatarUrl) URL.revokeObjectURL(localAvatarUrl);
            localAvatarUrl = URL.createObjectURL(avatarInput.files[0]);
            resumeState.avatar = localAvatarUrl;
            window.setTimeout(function () {
                renderAvatar();
                setSync('已同步');
            }, 0);
        });
    }

    if (previewPdfButton) previewPdfButton.addEventListener('click', previewPdf);
    if (exportPdfButton) exportPdfButton.addEventListener('click', downloadPdf);
    if (previewPdfTopButton) previewPdfTopButton.addEventListener('click', previewPdf);
    if (exportPdfTopButton) exportPdfTopButton.addEventListener('click', downloadPdf);

    window.addEventListener('beforeunload', function () {
        if (localAvatarUrl) URL.revokeObjectURL(localAvatarUrl);
        if (pdfObjectUrl) URL.revokeObjectURL(pdfObjectUrl);
    });

    readStateFromForm();
    renderPreview();
    window.resumeState = resumeState;
    window.resumeEditor = {
        getState: function () {
            return exportPayload();
        }
    };
})();
