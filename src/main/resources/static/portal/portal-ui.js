(function () {
    var loginToast = document.querySelector('.login-success-toast');
    if (loginToast) window.setTimeout(function () { loginToast.remove(); }, 1300);
    function addPasswordLink(container, beforeElement, className) {
        if (!container || container.querySelector('[data-password-link]')) return;
        var link = document.createElement('a');
        link.href = '/account/password';
        link.setAttribute('data-password-link', 'true');
        if (className) link.className = className;
        link.innerHTML = '<span>⌘</span>修改密码';
        container.insertBefore(link, beforeElement || null);
    }

    document.querySelectorAll('.profile-links').forEach(function (links) {
        addPasswordLink(links, links.querySelector('.profile-logout'));
        if (!links.querySelector('[data-avatar-link]')) {
            var avatarLink = document.createElement('a');
            avatarLink.href = '/applicant/resume#basic-card';
            avatarLink.setAttribute('data-avatar-link', 'true');
            avatarLink.innerHTML = '<span>◉</span>上传/更换头像';
            var resumeLink = links.querySelector('a[href*="/applicant/resume"]');
            links.insertBefore(avatarLink, resumeLink || null);
        }
    });
    document.querySelectorAll('.personal-account-nav').forEach(function (links) {
        addPasswordLink(links, links.querySelector('.personal-logout'), 'personal-password');
    });

    document.querySelectorAll('form').forEach(function (form) {
        var action = form.getAttribute('action') || '';
        var needsCaptcha = (action.endsWith('/login') && !action.endsWith('/admin/login')) || action.endsWith('/applicant/register');
        if (!needsCaptcha || form.querySelector('input[name="captcha"]')) return;

        var label = document.createElement('label');
        label.className = 'verification-label';
        label.appendChild(document.createTextNode('验证码'));

        var row = document.createElement('div');
        row.className = 'verification-row';
        var input = document.createElement('input');
        input.name = 'captcha';
        input.maxLength = 4;
        input.required = true;
        input.autocomplete = 'off';
        input.placeholder = '输入右侧验证码';
        input.setAttribute('aria-label', '验证码');

        var refresh = document.createElement('button');
        refresh.type = 'button';
        refresh.className = 'verification-refresh';
        refresh.title = '点击生成新验证码';
        var image = document.createElement('img');
        image.alt = '验证码，点击可刷新';
        function refreshCaptcha() {
            image.src = '/applicant/captcha?t=' + Date.now();
        }
        refresh.addEventListener('click', refreshCaptcha);
        refresh.appendChild(image);
        row.appendChild(input);
        row.appendChild(refresh);
        label.appendChild(row);

        var submit = form.querySelector('button[type="submit"], button:not([type])');
        form.insertBefore(label, submit || null);
        refreshCaptcha();
    });
})();

/* Lightweight native adaptation of the supplied OGL Particles component. */
(function () {
    var hero = document.querySelector('.landing-hero');
    if (document.body && document.body.classList.contains('home-layout-page')) return;
    if (!hero || matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    var canvas = document.createElement('canvas');
    canvas.className = 'hero-particles-canvas';
    canvas.setAttribute('aria-hidden', 'true');
    hero.prepend(canvas);
    var ctx = canvas.getContext('2d');
    if (!ctx) return;
    var particles = [], mouse = { x: -9999, y: -9999 }, ratio = 1;
    var colors = ['#ffffff', '#d8b4fe', '#c084fc', '#f0abfc'];
    function resize() {
        var rect = hero.getBoundingClientRect();
        ratio = Math.min(devicePixelRatio || 1, 2);
        canvas.width = rect.width * ratio; canvas.height = rect.height * ratio;
        ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
        var count = Math.min(150, Math.max(70, Math.floor(rect.width * rect.height / 9000)));
        particles = Array.from({ length: count }, function () {
            return { x: Math.random() * rect.width, y: Math.random() * rect.height, z: .35 + Math.random() * .9,
                vx: (Math.random() - .5) * .16, vy: (Math.random() - .5) * .16, r: .7 + Math.random() * 1.8,
                color: colors[Math.floor(Math.random() * colors.length)], phase: Math.random() * 6.28 };
        });
    }
    function move(e) { var rect = hero.getBoundingClientRect(); mouse.x = e.clientX - rect.left; mouse.y = e.clientY - rect.top; }
    function draw(ms) {
        var rect = hero.getBoundingClientRect(), t = ms * .001;
        ctx.clearRect(0, 0, rect.width, rect.height);
        particles.forEach(function (p) {
            p.x += p.vx + Math.sin(t * .7 + p.phase) * .08; p.y += p.vy + Math.cos(t * .55 + p.phase) * .08;
            if (p.x < -8) p.x = rect.width + 8; if (p.x > rect.width + 8) p.x = -8;
            if (p.y < -8) p.y = rect.height + 8; if (p.y > rect.height + 8) p.y = -8;
            var dx = p.x - mouse.x, dy = p.y - mouse.y, distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < 150) { p.x += dx / Math.max(distance, 1) * .45; p.y += dy / Math.max(distance, 1) * .45; }
            ctx.globalAlpha = .35 + p.z * .4; ctx.fillStyle = p.color; ctx.beginPath(); ctx.arc(p.x, p.y, p.r * p.z, 0, Math.PI * 2); ctx.fill();
        });
        ctx.globalAlpha = 1; requestAnimationFrame(draw);
    }
    hero.addEventListener('mousemove', move, { passive: true });
    hero.addEventListener('mouseleave', function () { mouse.x = -9999; mouse.y = -9999; });
    addEventListener('resize', resize); resize(); requestAnimationFrame(draw);
})();

/* Native WebGL adaptation of the supplied OGL SoftAurora component. */
(function () {
    if (document.body && document.body.classList.contains('home-layout-page')) return;
    if (!document.body || document.body.dataset.auroraReady) return;
    document.body.dataset.auroraReady = 'true';
    var canvas = document.createElement('canvas');
    canvas.className = 'aurora-webgl-canvas';
    canvas.setAttribute('aria-hidden', 'true');
    document.body.prepend(canvas);
    var gl = canvas.getContext('webgl', { alpha: true, premultipliedAlpha: false });
    if (!gl) return;
    document.body.classList.add('aurora-webgl');
    var vertex = 'attribute vec2 p; void main(){gl_Position=vec4(p,0.0,1.0);}';
    var fragment = 'precision highp float; uniform float t; uniform vec2 r; uniform vec2 m;'
        + 'float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}'
        + 'float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}'
        + 'float fbm(vec2 p){float v=0.0,a=.5;for(int i=0;i<4;i++){v+=a*noise(p);p=p*2.02+13.7;a*=.5;}return v;}'
        + 'void main(){vec2 uv=gl_FragCoord.xy/r;vec2 p=uv*1.7;float n=fbm(p+vec2(t*.035,-t*.02));float band=exp(-9.0*abs(uv.y-.52-.12*sin(uv.x*5.0+t*.18+n*2.0)));float band2=exp(-13.0*abs(uv.y-.72-.1*sin(uv.x*7.0-t*.13+n*3.0)));float mouse=1.0+.25*exp(-12.0*distance(uv,m));vec3 c=mix(vec3(.22,.10,.61),vec3(.66,.20,.97),n);c+=vec3(.66,.33,.98)*band*.75*mouse;c+=vec3(.25,.12,.82)*band2*.6;float a=clamp(max(band,band2)*.9,0.0,.82);gl_FragColor=vec4(c*a,a);}' ;
    function shader(type, source) { var s=gl.createShader(type); gl.shaderSource(s,source); gl.compileShader(s); return s; }
    var program=gl.createProgram(); gl.attachShader(program,shader(gl.VERTEX_SHADER,vertex)); gl.attachShader(program,shader(gl.FRAGMENT_SHADER,fragment)); gl.linkProgram(program); gl.useProgram(program);
    var buffer=gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER,buffer); gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,-1,1,1,-1,1,1]),gl.STATIC_DRAW);
    var loc=gl.getAttribLocation(program,'p'); gl.enableVertexAttribArray(loc); gl.vertexAttribPointer(loc,2,gl.FLOAT,false,0,0);
    var timeLoc=gl.getUniformLocation(program,'t'), resLoc=gl.getUniformLocation(program,'r'), mouseLoc=gl.getUniformLocation(program,'m'), mouse=[.5,.5], target=[.5,.5];
    function resize(){var d=Math.min(window.devicePixelRatio||1,2);canvas.width=innerWidth*d;canvas.height=innerHeight*d;canvas.style.width='100%';canvas.style.height='100%';gl.viewport(0,0,canvas.width,canvas.height);gl.uniform2f(resLoc,canvas.width,canvas.height);}
    function move(e){target[0]=e.clientX/innerWidth;target[1]=1-e.clientY/innerHeight;}
    function draw(ms){mouse[0]+=(target[0]-mouse[0])*.04;mouse[1]+=(target[1]-mouse[1])*.04;gl.uniform1f(timeLoc,ms*.001);gl.uniform2f(mouseLoc,mouse[0],mouse[1]);gl.drawArrays(gl.TRIANGLES,0,6);requestAnimationFrame(draw);}
    addEventListener('resize',resize); addEventListener('mousemove',move,{passive:true}); resize(); requestAnimationFrame(draw);
})();

/* Native MagicBento-style cursor spotlight, card glow, particles and click ripple. */
(function () {
    if (matchMedia('(max-width: 768px), (prefers-reduced-motion: reduce)').matches) return;
    if (document.body && (document.body.classList.contains('login-page') || document.body.classList.contains('home-layout-page'))) return;
    var cards = document.querySelectorAll('.hot-job-card,.company-filter-card,.category-directory,.resume-prompt-card,.result-job-card,.job-result-main,.company-result-side,.panel,.application-card,.resume-sheet,.completion-panel,.profile-panel,.auth-card,.login-card,.welcome,.stats article,.panels>article,.company-image-panel');
    if (!cards.length) return;
    var spotlight = document.createElement('div');
    spotlight.className = 'magic-pointer-spotlight';
    document.body.appendChild(spotlight);
    cards.forEach(function (card) { card.classList.add('magic-glow-card'); });
    var lastParticle = 0;
    document.addEventListener('mousemove', function (event) {
        spotlight.style.setProperty('--pointer-x', event.clientX + 'px');
        spotlight.style.setProperty('--pointer-y', event.clientY + 'px');
        spotlight.classList.add('visible');
        cards.forEach(function (card) {
            var rect = card.getBoundingClientRect();
            var x = event.clientX - rect.left, y = event.clientY - rect.top;
            var near = x > -180 && x < rect.width + 180 && y > -180 && y < rect.height + 180;
            card.style.setProperty('--glow-x', x + 'px');
            card.style.setProperty('--glow-y', y + 'px');
            card.style.setProperty('--glow-opacity', near ? '1' : '0');
        });
        if (performance.now() - lastParticle > 90) {
            lastParticle = performance.now();
            var particle = document.createElement('i');
            particle.className = 'cursor-particle';
            particle.style.left = event.clientX + 'px'; particle.style.top = event.clientY + 'px';
            document.body.appendChild(particle);
            setTimeout(function () { particle.remove(); }, 650);
        }
    }, { passive: true });
    document.addEventListener('mouseleave', function () { spotlight.classList.remove('visible'); });
    cards.forEach(function (card) {
        card.addEventListener('click', function (event) {
            var rect = card.getBoundingClientRect(), ripple = document.createElement('span');
            ripple.className = 'magic-click-ripple';
            ripple.style.left = (event.clientX - rect.left) + 'px'; ripple.style.top = (event.clientY - rect.top) + 'px';
            card.appendChild(ripple); setTimeout(function () { ripple.remove(); }, 700);
        });
    });
})();
