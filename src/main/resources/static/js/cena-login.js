/* Cena decorativa da tela de login: floresta em camadas com parallax,
   samambaias e folhas caindo (adaptado do styleguide.html).
   Independente do app.js: só desenha SVG dentro de .acesso-cena. */
(function () {
    "use strict";

    const acesso = document.getElementById("acesso");
    const cena = acesso ? acesso.querySelector(".acesso-cena") : null;
    if (!cena) return;

    /* gerador pseudoaleatório com semente: a cena sai sempre igual */
    function aleatorio(semente) {
        let s = semente >>> 0;
        return () => ((s = (s * 1664525 + 1013904223) >>> 0) / 4294967296);
    }

    function floresta(elemento, { n, cor, hmin, hmax, semente, opacidade = 1 }) {
        if (!elemento) return;
        const r = aleatorio(semente);
        let svg = `<svg viewBox="0 0 1600 760" preserveAspectRatio="xMidYMax slice" style="opacity:${opacidade}" focusable="false"><g fill="${cor}">`;
        for (let i = 0; i < n; i++) {
            const x = (i + 0.5) / n * 1700 - 50 + (r() - 0.5) * 70;
            const h = hmin + r() * (hmax - hmin);
            const w = h * (0.26 + r() * 0.14);
            const base = 760 + r() * 30;
            if (r() < 0.72) {
                /* pinheiro */
                const andares = 5;
                svg += `<rect x="${x - 4}" y="${base - h * 0.12}" width="8" height="${h * 0.12 + 20}"/>`;
                for (let k = 0; k < andares; k++) {
                    const topo = base - h + k * h * 0.17;
                    const fundo = topo + h * 0.34;
                    const meia = w / 2 * (0.4 + 0.6 * (k + 1) / andares);
                    svg += `<path d="M${x} ${topo}L${x + meia} ${fundo}Q${x} ${fundo - 8} ${x - meia} ${fundo}Z"/>`;
                }
            } else {
                /* árvore de copa redonda */
                svg += `<rect x="${x - 6}" y="${base - h * 0.45}" width="12" height="${h * 0.45 + 20}"/>`;
                for (let k = 0; k < 4; k++) {
                    svg += `<circle cx="${x + (r() - 0.5) * w * 1.1}" cy="${base - h * 0.62 - r() * h * 0.3}" r="${w * 0.34 + r() * w * 0.2}"/>`;
                }
            }
        }
        elemento.innerHTML = svg + "</g></svg>";
    }

    function samambaia(elemento, semente) {
        if (!elemento) return;
        const r = aleatorio(semente);
        const cores = ["#2b5a35", "#3a7040", "#4c8545", "#5F8A4B", "#7fae58"];
        const ramos = 11;
        const seg = 24;
        let svg = "";
        for (let f = 0; f < ramos; f++) {
            const angulo = -100 + f * (-85 / ramos) + (r() - 0.5) * 10;
            const comprimento = 210 + r() * 230;
            const curva = (r() - 0.2) * 0.5;
            const cor = cores[Math.floor(r() * cores.length)];
            const ox = 20 + r() * 60;
            const oy = 520;
            let px = ox;
            let py = oy;
            let a = angulo * Math.PI / 180;
            let caule = `M${ox} ${oy}`;
            const pontos = [];
            for (let i = 1; i <= seg; i++) {
                a += curva * 0.06;
                const passo = comprimento / seg;
                px += Math.cos(a) * passo;
                py += Math.sin(a) * passo;
                pontos.push([px, py, a, i / seg]);
                caule += ` L${px.toFixed(1)} ${py.toFixed(1)}`;
            }
            svg += `<path d="${caule}" stroke="${cor}" stroke-width="3" fill="none" stroke-linecap="round"/>`;
            pontos.forEach(([x, y, aa, t]) => {
                const ll = (1 - t) * 62 + 12;
                [-1, 1].forEach((lado) => {
                    const la = (aa * 180 / Math.PI) + lado * (58 + t * 10);
                    const cx = (x + Math.cos(la * Math.PI / 180) * ll * 0.5).toFixed(1);
                    const cy = (y + Math.sin(la * Math.PI / 180) * ll * 0.5).toFixed(1);
                    svg += `<ellipse cx="${cx}" cy="${cy}" rx="${(ll * 0.5).toFixed(1)}" ry="${(3 + (1 - t) * 3).toFixed(1)}" transform="rotate(${la.toFixed(1)} ${cx} ${cy})" fill="${cor}"/>`;
                });
            });
        }
        elemento.innerHTML = svg;
    }

    function folhas(elemento) {
        if (!elemento) return;
        const r = aleatorio(99);
        const cores = ["#8CBF5A", "#5F8A4B", "#7fae58", "#B6CBB6"];
        let html = "";
        for (let i = 0; i < 11; i++) {
            html += `<svg viewBox="0 0 40 20" focusable="false" style="left:${(r() * 100).toFixed(1)}%;--s:${(16 + r() * 20).toFixed(0)}px;--t:${(14 + r() * 12).toFixed(1)}s;--dl:-${(r() * 20).toFixed(1)}s;--dx:${(r() * 140 - 70).toFixed(0)}px"><use href="#simbolo-folha" style="color:${cores[i % 4]}"/></svg>`;
        }
        elemento.innerHTML = html;
    }

    floresta(cena.querySelector('[data-floresta="longe"]'), { n: 34, cor: "#183024", hmin: 360, hmax: 520, semente: 7, opacidade: 0.95 });
    floresta(cena.querySelector('[data-floresta="meio"]'), { n: 22, cor: "#1d3a2a", hmin: 420, hmax: 640, semente: 13 });
    floresta(cena.querySelector('[data-floresta="perto"]'), { n: 12, cor: "#14291d", hmin: 560, hmax: 760, semente: 29 });
    samambaia(cena.querySelector(".samambaia-esq"), 5);
    samambaia(cena.querySelector(".samambaia-dir"), 19);
    folhas(cena.querySelector(".folhas"));

    /* parallax: camadas seguem o mouse em profundidades diferentes */
    const reduzirMovimento = typeof window.matchMedia === "function" && window.matchMedia("(prefers-reduced-motion: reduce)");
    if (reduzirMovimento && reduzirMovimento.matches) return;

    let quadro = 0;
    acesso.addEventListener("mousemove", (evento) => {
        if (quadro) return;
        quadro = window.requestAnimationFrame(() => {
            quadro = 0;
            const caixa = acesso.getBoundingClientRect();
            if (!caixa.width || !caixa.height) return;
            cena.style.setProperty("--mx", ((evento.clientX - caixa.left) / caixa.width * 2 - 1).toFixed(3));
            cena.style.setProperty("--my", ((evento.clientY - caixa.top) / caixa.height * 2 - 1).toFixed(3));
        });
    });
    acesso.addEventListener("mouseleave", () => {
        cena.style.setProperty("--mx", "0");
        cena.style.setProperty("--my", "0");
    });
})();
