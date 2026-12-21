/* Tente Algo Novo · versão web
 * Copyright (C) 2023-2026 Wallace Entringer Bottacin e colaboradores. GPL-3.0-or-later.
 * Tudo roda no navegador. As atividades incluídas e as marcadas como feitas ficam no localStorage deste aparelho.
 */
(function () {
  'use strict';
  var CHAVE = 'tentealgonovo_v1';
  var BASE = (window.ATIVIDADES || []).slice();
  var estado = carregar();

  function carregar() {
    var vazio = { minhas: [], feitas: [], vistas: [] };
    try {
      var s = JSON.parse(localStorage.getItem(CHAVE) || 'null');
      if (!s || typeof s !== 'object') return vazio;
      var lista = function (x) { return Array.isArray(x) ? x.filter(function (t) { return typeof t === 'string' && t.trim(); }).map(function (t) { return t.trim().slice(0, 200); }) : []; };
      return { minhas: lista(s.minhas), feitas: lista(s.feitas), vistas: lista(s.vistas) };
    } catch (e) { return vazio; }
  }
  function salvar() { try { localStorage.setItem(CHAVE, JSON.stringify(estado)); } catch (e) { /* modo privado: segue só na memória */ } }
  function todas() { return BASE.concat(estado.minhas.filter(function (t) { return BASE.indexOf(t) < 0; })); }
  function norm(t) { return t.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim(); }
  function $(id) { return document.getElementById(id); }

  /* Navegação por âncoras (funciona com o botão Voltar do celular) */
  function rota() {
    var v = (location.hash || '#').slice(1) || 'home';
    if (!document.querySelector('[data-view="' + v + '"]')) v = 'home';
    document.querySelectorAll('.view').forEach(function (s) { s.hidden = s.dataset.view !== v; });
    if (v === 'listar') desenharLista();
    if (v === 'sortear') atualizarProgresso();
    if (v === 'incluir') { $('msgIncluir').textContent = ''; }
    var h = document.querySelector('[data-view="' + v + '"] h1, [data-view="' + v + '"] h2');
    if (h && v !== 'home') { h.setAttribute('tabindex', '-1'); h.focus({ preventScroll: true }); }
    window.scrollTo(0, 0);
  }
  window.addEventListener('hashchange', rota);

  /* Sortear: não repete até passar por todas */
  var atual = null;
  function sortear() {
    var lista = todas();
    if (!lista.length) { $('sorteada').textContent = 'Não há atividades disponíveis.'; return; }
    var restantes = lista.filter(function (t) { return estado.vistas.indexOf(t) < 0 && t !== atual; });
    if (!restantes.length) { estado.vistas = []; restantes = lista.filter(function (t) { return t !== atual; }); if (!restantes.length) restantes = lista; }
    atual = restantes[Math.floor(Math.random() * restantes.length)];
    estado.vistas.push(atual); salvar(); if (window.lcEvento) lcEvento('tan-sorteio', 'Tente Algo Novo: atividade sorteada');
    var p = $('sorteada'); p.textContent = atual; p.classList.remove('anim'); void p.offsetWidth; p.classList.add('anim');
    $('btSortear').textContent = 'Sortear outra';
    var bf = $('btFeito'); bf.hidden = false; marcarBotaoFeito();
    atualizarProgresso();
  }
  function marcarBotaoFeito() {
    var feito = atual && estado.feitas.indexOf(atual) >= 0;
    $('btFeito').textContent = feito ? 'Feito ✓ (desfazer)' : 'Fiz! ✓';
    $('btFeito').setAttribute('aria-pressed', feito ? 'true' : 'false');
  }
  function alternarFeito(t) {
    var i = estado.feitas.indexOf(t);
    if (i >= 0) estado.feitas.splice(i, 1); else { estado.feitas.push(t); if (window.lcEvento) lcEvento('tan-feita', 'Tente Algo Novo: atividade marcada como feita'); }
    salvar();
  }
  function atualizarProgresso() {
    var n = todas().length, f = estado.feitas.filter(function (t) { return todas().indexOf(t) >= 0; }).length;
    $('progresso').textContent = f ? 'Você já fez ' + f + ' de ' + n + ' atividades.' : n + ' atividades no sorteio.';
  }
  $('btSortear').addEventListener('click', sortear);
  $('btFeito').addEventListener('click', function () { if (atual) { alternarFeito(atual); marcarBotaoFeito(); atualizarProgresso(); } });

  /* Listar */
  function desenharLista() {
    var q = norm($('busca').value || '');
    var ul = $('lista'); ul.textContent = '';
    var itens = todas().filter(function (t) { return !q || norm(t).indexOf(q) >= 0; });
    itens.forEach(function (t) {
      var li = document.createElement('li');
      if (estado.feitas.indexOf(t) >= 0) li.className = 'feito';
      var b = document.createElement('button'); b.type = 'button'; b.className = 'item'; b.textContent = t;
      b.setAttribute('aria-pressed', estado.feitas.indexOf(t) >= 0 ? 'true' : 'false');
      b.addEventListener('click', function () { alternarFeito(t); desenharLista(); });
      li.appendChild(b);
      if (estado.minhas.indexOf(t) >= 0 && BASE.indexOf(t) < 0) {
        var tag = document.createElement('span'); tag.className = 'tag'; tag.textContent = 'sua'; li.appendChild(tag);
        var rm = document.createElement('button'); rm.type = 'button'; rm.className = 'rm'; rm.textContent = 'remover';
        rm.setAttribute('aria-label', 'Remover "' + t + '"');
        rm.addEventListener('click', function () {
          estado.minhas = estado.minhas.filter(function (x) { return x !== t; });
          estado.feitas = estado.feitas.filter(function (x) { return x !== t; });
          estado.vistas = estado.vistas.filter(function (x) { return x !== t; });
          salvar(); desenharLista();
        });
        li.appendChild(rm);
      }
      ul.appendChild(li);
    });
    $('contagem').textContent = q ? itens.length + ' de ' + todas().length + ' atividades' : todas().length + ' atividades';
  }
  $('busca').addEventListener('input', desenharLista);

  /* Incluir */
  $('formIncluir').addEventListener('submit', function (e) {
    e.preventDefault();
    var campo = $('nova'), msg = $('msgIncluir');
    var t = campo.value.replace(/\s+/g, ' ').trim();
    if (!t) { msg.textContent = 'Por favor, escreva uma atividade.'; msg.className = 'msg err'; campo.focus(); return; }
    if (todas().some(function (x) { return norm(x) === norm(t); })) { msg.textContent = 'Essa atividade já está na lista.'; msg.className = 'msg err'; return; }
    estado.minhas.push(t.slice(0, 200)); salvar();
    campo.value = ''; msg.textContent = 'Salvo! Agora ela também entra no sorteio.'; msg.className = 'msg ok';
  });

  /* Copiar referência (ABNT, com data de acesso) */
  $('btCopiar').addEventListener('click', function () {
    var M = ['jan.', 'fev.', 'mar.', 'abr.', 'maio', 'jun.', 'jul.', 'ago.', 'set.', 'out.', 'nov.', 'dez.'];
    var d = new Date();
    var txt = $('citacao').textContent.trim() + ' Acesso em: ' + d.getDate() + ' ' + M[d.getMonth()] + ' ' + d.getFullYear() + '.';
    var ok = function () { $('copiado').textContent = 'Copiado ✓'; setTimeout(function () { $('copiado').textContent = ''; }, 2200); };
    if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(txt).then(ok, fallback); else fallback();
    function fallback() { var ta = document.createElement('textarea'); ta.value = txt; document.body.appendChild(ta); ta.select(); try { document.execCommand('copy'); ok(); } catch (e) { } ta.remove(); }
  });

  if ('serviceWorker' in navigator && location.protocol === 'https:') {
    window.addEventListener('load', function () { navigator.serviceWorker.register('sw.js').catch(function () { }); });
  }
  rota();
})();
