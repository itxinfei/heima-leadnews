/* 心飞系列演示页渲染器：读取 #demo-data JSON，按 mode 渲染 */
(function () {
  var raw = document.getElementById('demo-data');
  if (!raw) return;
  var d = JSON.parse(raw.textContent);
  var root = document.getElementById('app');
  var brand = d.brand || '#2F80ED';
  document.documentElement.style.setProperty('--brand', brand);

  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }
  function glyph(extra) {
    var g = d.glyph || d.project.slice(0, 2).toUpperCase();
    var len = g.length;
    var cls = len >= 6 ? 'g6' : len === 5 ? 'g5' : len === 4 ? 'g4' : '';
    return '<div class="glyph ' + cls + ' ' + (extra || '') + '">' + esc(g) + '</div>';
  }
  function badge(v) {
    if (v && typeof v === 'object') {
      return '<span class="badge ' + esc(v.tone || 'mute') + '">' + esc(v.t) + '</span>';
    }
    return esc(v);
  }
  function kpis(list) {
    return '<div class="kpis">' + list.map(function (k) {
      var delta = k.delta ? '<div class="kpi-delta ' + esc(k.tone || '') + '">' + esc(k.delta) + '</div>' : '';
      return '<div class="kpi"><div class="kpi-label">' + esc(k.label) + '</div>' +
        '<div class="kpi-value">' + esc(k.value) + (k.unit ? '<span>' + esc(k.unit) + '</span>' : '') + '</div>' + delta + '</div>';
    }).join('') + '</div>';
  }
  function chart(c) {
    if (!c) return '';
    var max = Math.max.apply(null, c.bars.map(function (b) { return b.v; }));
    var body = c.bars.map(function (b) {
      var h = Math.max(6, Math.round((b.v / max) * 118));
      return '<div class="bar"><div class="bar-cap">' + esc(b.v) + '</div>' +
        '<div class="bar-fill" style="height:' + h + 'px"></div>' +
        '<div class="bar-label">' + esc(b.l) + '</div></div>';
    }).join('');
    return '<div class="panel"><div class="panel-head"><h3>' + esc(c.title) + '</h3><span class="note">' + esc(c.note || '') + '</span></div><div class="bars">' + body + '</div></div>';
  }
  function lines(l) {
    if (!l) return '';
    return '<div class="panel"><div class="panel-head"><h3>' + esc(l.title) + '</h3><span class="note">' + esc(l.note || '') + '</span></div><div class="lines">' +
      l.items.map(function (it) {
        return '<div class="line-row"><div class="line-main"><div class="line-title">' + esc(it.title) + '</div>' +
          (it.meta ? '<div class="line-meta">' + esc(it.meta) + '</div>' : '') + '</div>' +
          '<div class="line-time">' + esc(it.time) + '</div></div>';
      }).join('') + '</div></div>';
  }
  function table(t) {
    if (!t) return '';
    return '<div class="panel span2"><div class="panel-head"><h3>' + esc(t.title) + '</h3><span class="note">' + esc(t.note || '') + '</span></div>' +
      '<div class="table-wrap"><table><thead><tr>' + t.cols.map(function (c) { return '<th>' + esc(c) + '</th>'; }).join('') + '</tr></thead><tbody>' +
      t.rows.map(function (r) {
        return '<tr>' + r.map(function (c) { return '<td>' + badge(c) + '</td>'; }).join('') + '</tr>';
      }).join('') + '</tbody></table></div></div>';
  }

  function renderAdmin() {
    var views = d.views || [];
    var cur = 0;
    function shell() {
      var v = views[cur] || views[views.length - 1] || { title: d.title, kpis: [], table: null };
      var menu = (d.menu || []).map(function (m, i) {
        return '<div class="nav-item' + (i === cur ? ' is-on' : '') + '" data-i="' + i + '">' + esc(m) + '</div>';
      }).join('');
      return '<div class="admin-shell"><aside class="sidebar">' +
        '<div class="brand-block">' + glyph() + '<div class="min0"><div class="brand-name">' + esc(d.name) + '</div><div class="brand-sub">' + esc(d.subtitle || '演示环境') + '</div></div></div>' +
        '<nav class="nav">' + menu + '</nav>' +
        '<div class="nav-foot">演示环境 · 数据虚构<br>账号 admin · 租户 DEMO</div>' +
        '</aside><div class="min0">' +
        '<div class="topbar">' + glyph() + '<div class="topbar-title">' + esc(d.name) + ' · ' + esc(d.module || '管理后台') + '</div>' +
        '<div class="topbar-right"><span class="env-tag">演示环境</span><span class="avatar">A</span></div></div>' +
        '<div class="main"><div class="page-head"><div><h1>' + esc(v.title || d.title) + '</h1>' +
        '<div class="sub">' + esc(v.sub || '') + '</div></div><span class="page-note">' + esc(d.updated || '') + '</span></div>' +
        kpis(v.kpis || []) +
        '<div class="panels">' + chart(v.chart) + lines(v.lines) + table(v.table) + '</div></div></div></div>' +
        '<div class="watermark">演示环境 · 数据虚构</div>';
    }
    function paint() {
      root.innerHTML = shell();
      Array.prototype.forEach.call(root.querySelectorAll('.nav-item'), function (el) {
        el.addEventListener('click', function () { cur = +el.dataset.i; paint(); });
      });
    }
    paint();
  }

  function renderMobile() {
    var cards = d.cards || [];
    var tabs = d.tabs || [];
    var active = tabs[0] || '';
    function cardHtml(c) {
      var rows = (c.rows || []).map(function (r) {
        return '<div class="m-row"><span>' + esc(r[0]) + '</span><span>' + esc(r[1]) + '</span></div>';
      }).join('');
      var acts = (c.actions || []).map(function (a, i) {
        return '<button class="m-btn' + (i === (c.primary || 0) ? ' primary' : '') + '">' + esc(a) + '</button>';
      }).join('');
      return '<div class="m-card"><div class="m-card-head"><span>' + esc(c.title) + '</span>' +
        (c.status ? '<span class="badge ' + esc(c.tone || 'mute') + '">' + esc(c.status) + '</span>' : '') + '</div>' +
        (c.meta ? '<div class="m-meta">' + esc(c.meta) + '</div>' : '') +
        (rows ? '<div class="m-rows">' + rows + '</div>' : '') +
        (acts ? '<div class="m-actions">' + acts + '</div>' : '') + '</div>';
    }
    function groups() {
      if (!tabs.length) return [{ name: '', list: cards }];
      var rest = cards.filter(function (c) { return !c.tab; });
      var gs = tabs.map(function (t) {
        return { name: t, list: cards.filter(function (c) { return c.tab === t || (Array.isArray(c.tab) && c.tab.indexOf(t) > -1); }) };
      });
      if (rest.length && gs.length) gs[0].list = rest.concat(gs[0].list);
      return gs.filter(function (g) { return g.list.length; });
    }
    function paint() {
      var body = groups().map(function (g) {
        return '<div class="m-group" data-g="' + esc(g.name) + '">' +
          (g.name ? '<div class="m-group-title">' + esc(g.name) + '</div>' : '') +
          g.list.map(cardHtml).join('') + '</div>';
      }).join('') || '<div class="m-card"><div class="m-meta">当前没有记录</div></div>';
      root.innerHTML = '<div class="phone"><div class="statusbar"><span>' + esc(d.clock || '9:41') + '</span><span>DEMO</span></div>' +
        '<div class="appbar">' + glyph() + '<h1>' + esc(d.page || d.name) + '</h1></div>' +
        (tabs.length ? '<div class="seg">' + tabs.map(function (t) {
          return '<div class="seg-item' + (t === active ? ' is-on' : '') + '" data-t="' + esc(t) + '">' + esc(t) + '</div>';
        }).join('') + '</div>' : '') +
        '<div class="m-cards">' + body + '</div>' +
        '<div class="tabbar">' + (d.tabbar || []).map(function (t, i) {
          return '<div class="' + (i === 0 ? 'on' : '') + '">' + esc(t) + '</div>';
        }).join('') + '</div></div>' +
        '<div class="watermark">演示环境 · 数据虚构</div>';
      Array.prototype.forEach.call(root.querySelectorAll('.seg-item'), function (el) {
        el.addEventListener('click', function () {
          active = el.dataset.t;
          Array.prototype.forEach.call(root.querySelectorAll('.seg-item'), function (x) {
            x.classList.toggle('is-on', x.dataset.t === active);
          });
          var g = root.querySelector('.m-group[data-g="' + active + '"]');
          if (g) g.scrollIntoView({ behavior: 'smooth', block: 'start' });
        });
      });
    }
    paint();
  }

  function renderDesktop() {
    if (d.layout === 'editor') return editorView();
    if (d.layout === 'chat') return chatView();
    return lotteryView();
  }

  function chatView() {
    var chats = d.chats || [];
    var cur = 0;
    function paint() {
      var c = chats[cur] || {};
      root.innerHTML = '<div class="window"><div class="titlebar"><div class="dots"><i class="dot"></i><i class="dot"></i><i class="dot"></i></div>' +
        '<span class="win-title">' + esc(d.title) + '</span><span class="env-tag ml-auto">演示环境</span></div>' +
        '<div class="win-body"><aside class="win-side">' + (d.side || []).map(function (s, i) {
          return '<div class="win-side-item' + (i === 0 ? ' is-on' : '') + '">' + esc(s) + '</div>';
        }).join('') + '</aside><div class="win-main"><div class="win-bar"><h2>' + esc(d.name) + '</h2><span class="m-meta is-flat">' + esc(d.subtitle || '') + '</span></div>' +
        '<div class="win-content"><div class="chat-wrap"><div class="chat-list">' + chats.map(function (x, i) {
          return '<div class="chat-item' + (i === cur ? ' is-on' : '') + '" data-i="' + i + '"><div class="n">' + esc(x.name) + '<span>' + esc(x.time) + '</span></div>' +
            '<div class="l">' + esc(x.last) + '</div>' + (x.unread ? '<span class="badge brand">' + x.unread + ' 条未读</span>' : '') + '</div>';
        }).join('') + '</div><div class="chat-pane"><div class="chat-head">' + esc(c.name || '会话') + '</div>' +
        '<div class="msgs">' + (d.messages || []).map(function (m) {
          return '<div class="msg ' + (m.from === 'me' ? 'me' : '') + '">' +
            (m.from === 'me' ? '' : '<div class="who">' + esc(m.name || '对方') + '</div>') +
            '<div class="bubble">' + esc(m.text) + '</div><div class="t">' + esc(m.time) + '</div></div>';
        }).join('') + '</div><div class="composer"><input class="input" placeholder="输入消息，演示环境不发送" /><button class="send">发送</button></div></div></div></div></div></div>' +
        '<div class="watermark">演示环境 · 数据虚构</div>';
      Array.prototype.forEach.call(root.querySelectorAll('.chat-item'), function (el) {
        el.addEventListener('click', function () { cur = +el.dataset.i; paint(); });
      });
    }
    paint();
  }

  function editorView() {
    var docs = d.docs || [];
    var cur = 0;
    function paint() {
      var doc = docs[cur] || { name: '', time: '', html: '' };
      root.innerHTML = '<div class="window"><div class="titlebar"><div class="dots"><i class="dot"></i><i class="dot"></i><i class="dot"></i></div>' +
        '<span class="win-title">' + esc(d.title) + '</span><span class="env-tag ml-auto">演示环境</span></div>' +
        '<div class="win-body"><aside class="win-side">' + docs.map(function (x, i) {
          return '<div class="win-side-item' + (i === cur ? ' is-on' : '') + '" data-i="' + i + '">' + esc(x.name) + '</div>';
        }).join('') + '</aside><div class="win-main"><div class="win-bar"><h2>' + esc(d.title) + '</h2><span class="m-meta is-flat">' + esc(d.subtitle || '') + '</span></div>' +
        '<div class="win-content"><div class="editor-split"><div class="doc-tree">' + docs.map(function (x, i) {
          return '<div class="doc-item' + (i === cur ? ' is-on' : '') + '" data-i="' + i + '"><span>' + esc(x.name) + '</span><span class="t">' + esc(x.time || '') + '</span></div>';
        }).join('') + '</div><div class="md-pane">' + (doc.html || '<p class="m-meta">选择左侧文稿查看内容</p>') + '</div></div></div></div></div></div>' +
        '<div class="watermark">演示环境 · 数据虚构</div>';
      Array.prototype.forEach.call(root.querySelectorAll('[data-i]'), function (el) {
        el.addEventListener('click', function () { cur = +el.dataset.i; paint(); });
      });
    }
    paint();
  }

  function lotteryView() {
    root.innerHTML = '<div class="window"><div class="titlebar"><div class="dots"><i class="dot"></i><i class="dot"></i><i class="dot"></i></div>' +
      '<span class="win-title">' + esc(d.title) + '</span><span class="env-tag ml-auto">演示环境</span></div>' +
      '<div class="win-body"><aside class="win-side">' + (d.side || []).map(function (s, i) {
        return '<div class="win-side-item' + (i === 0 ? ' is-on' : '') + '">' + esc(s) + '</div>';
      }).join('') + '</aside><div class="win-main"><div class="win-bar"><h2>' + esc(d.title) + '</h2></div>' +
      '<div class="win-content"><div class="lottery-wrap"><div><div class="prize-grid">' +
      (d.prizes || []).map(function (p, i) {
        return '<div class="prize' + (i === 0 ? ' hero' : '') + '"><div class="prize-name">' + esc(p.name) + '</div><div class="prize-val">' + esc(p.value) + '</div></div>';
      }).join('') + '</div><div class="roll-list">' + (d.rolls || []).map(function (r, i) {
        return '<div class="roll-row' + (i === 0 ? ' on' : '') + '"><span>' + esc(r.no) + '</span><span>' + esc(r.name) + '</span></div>';
      }).join('') + '</div></div><div class="panel"><div class="panel-head"><h3>' + esc(d.recentTitle || '中奖记录') + '</h3></div>' +
      '<div class="lines">' + (d.recent || []).map(function (r) {
        return '<div class="line-row"><div class="line-main"><div class="line-title">' + esc(r.name) + '</div><div class="line-meta">' + esc(r.prize) + '</div></div><div class="line-time">' + esc(r.time) + '</div></div>';
      }).join('') + '</div></div></div></div></div></div></div>' +
      '<div class="watermark">演示环境 · 数据虚构</div>';

    var rows = root.querySelectorAll('.roll-row');
    var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (rows.length > 1 && !reduce) {
      var idx = 0;
      setInterval(function () {
        rows[idx].classList.remove('on');
        idx = (idx + 1) % rows.length;
        rows[idx].classList.add('on');
      }, 1200);
    }
  }

  document.body.className = 'mode-' + (d.mode || 'admin');
  if (d.mode === 'mobile') renderMobile();
  else if (d.mode === 'desktop') renderDesktop();
  else renderAdmin();
})();
