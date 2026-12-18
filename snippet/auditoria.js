(function () {
  'use strict';

  try {
    var script = document.currentScript;
    if (!script) {
      var todos = document.getElementsByTagName('script');
      script = todos[todos.length - 1];
    }
    if (!script) return;

    var chave = script.getAttribute('data-chave');
    if (!chave) return;

    var destino = script.getAttribute('data-destino');
    if (!destino) {
      destino = script.src.replace(/\/[^\/]*$/, '') + '/coleta';
    }

    var enviado = {};

    function coletar() {
      try {
        var caminho = location.pathname || '/';
        if (enviado[caminho]) return;
        enviado[caminho] = true;

        var dados = {
          chave: chave,
          caminho: caminho.slice(0, 1000),
          referencia: (document.referrer || '').slice(0, 1000),
          idioma: (navigator.language || '').slice(0, 35)
        };

        enviar(destino, JSON.stringify(dados));
      } catch (e) {}
    }

    function enviar(url, corpo) {
      if (navigator.sendBeacon) {
        try {
          var blob = new Blob([corpo], { type: 'text/plain;charset=UTF-8' });
          if (navigator.sendBeacon(url, blob)) return;
        } catch (e) {}
      }
      if (window.fetch) {
        try {
          fetch(url, {
            method: 'POST',
            body: corpo,
            keepalive: true,
            mode: 'no-cors',
            headers: { 'Content-Type': 'text/plain;charset=UTF-8' }
          })['catch'](function () {});
          return;
        } catch (e) {}
      }
      try {
        var img = new Image(1, 1);
        img.src = url + '?d=' + encodeURIComponent(corpo) + '&_=' + Date.now();
      } catch (e) { }
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', coletar, { once: true });
    } else {
      coletar();
    }

    var push = history.pushState;
    if (typeof push === 'function') {
      history.pushState = function () {
        var r = push.apply(this, arguments);
        try { coletar(); } catch (e) {}
        return r;
      };
      window.addEventListener('popstate', function () {
        try { coletar(); } catch (e) {}
      });
    }
  } catch (e) {
  }
})();