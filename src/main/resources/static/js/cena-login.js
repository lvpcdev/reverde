/* Cena decorativa da tela de login (adaptada do styleguide.html):
   floresta em camadas com parallax, samambaias, folhas caindo e o ponto de coleta
   com 4 cenas que trocam a cada 10 segundos (família, atendimento, triagem, equipe).
   O tema claro/escuro segue o tema do app (atributo data-theme do <html> ou a preferência do sistema).
   Independente do app.js: só desenha SVG dentro de .acesso-cena. */
(function () {
    "use strict";

    const acesso = document.getElementById("acesso");
    const cena = acesso ? acesso.querySelector(".acesso-cena") : null;
    if (!cena) return;

    const INTERVALO_CENA = 10000;
    const ORDEM_CENAS = ["familia", "atendimento", "triagem", "equipe"];

    const consultaEscuro = typeof window.matchMedia === "function" ? window.matchMedia("(prefers-color-scheme: dark)") : null;
    const reduzirMovimento = typeof window.matchMedia === "function" && window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    /* gerador pseudoaleatório com semente: a cena sai sempre igual */
    function aleatorio(semente) {
        let s = semente >>> 0;
        return () => ((s = (s * 1664525 + 1013904223) >>> 0) / 4294967296);
    }

    /* ---------- floresta, samambaias e folhas ---------- */
    function floresta(elemento, { n, cor, hmin, hmax, semente, opacidade = 1, topo = "-4%" }) {
        if (!elemento) return;
        /* a camada começa um pouco acima da tela: o recorte reto das copas fica fora da vista
           e o parallax vertical nunca deixa uma faixa vazia no alto */
        elemento.style.top = topo;
        const r = aleatorio(semente);
        /* a cor vem de uma variável CSS, que muda com o tema */
        let svg = `<svg viewBox="0 0 1600 760" preserveAspectRatio="xMidYMax slice" style="opacity:${opacidade};overflow:visible" focusable="false"><g style="fill:${cor}">`;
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

    /* ---------- peças das cenas do ponto de coleta ---------- */
    const VERDES = ["#2f5a2e", "#3f6f35", "#4f8040", "#5F8A4B", "#6f9a52", "#7fae58", "#8CBF5A"];
    const PELES = ["#C98F6B", "#D9A47F", "#E5B393", "#9a6a48", "#a9744f"];

    function folha(x, y, comprimento, angulo, cor, largura = 0.34) {
        const c = comprimento;
        const w = largura;
        return `<path transform="translate(${x} ${y}) rotate(${angulo})" d="M0 0C${c * 0.3} ${-c * w} ${c * 0.8} ${-c * w * 0.9} ${c} 0 ${c * 0.8} ${c * w * 0.9} ${c * 0.3} ${c * w} 0 0Z" fill="${cor}"/>`;
    }

    function broto(x, y, escala, giro, semente) {
        const r = aleatorio(semente);
        let svg = `<g transform="translate(${x} ${y}) rotate(${giro}) scale(${escala})"><path d="M0 0C-2 -20 3 -40 0 -62" stroke="#3f6f35" stroke-width="3" fill="none" stroke-linecap="round"/>`;
        [[-26, -40], [-34, -140], [-48, -35], [-56, -145], [-62, -90]].forEach(([dy, angulo], i) => {
            svg += folha(0, dy, 24 + r() * 8, angulo, VERDES[3 + (i % 4)]);
        });
        return svg + "</g>";
    }

    /* pessoa apoiada no chão (base). opcoes: atraso, colete, luva, inclinacao, acena */
    function pessoa(tipo, x, altura, [camisa, calca, pele, cabelo], opcoes = {}) {
        const base = opcoes.base || 404;
        const largura = altura * 60 / 160;
        const y = base - altura;
        const atraso = opcoes.atraso || 0;
        const simbolo = tipo === "m" ? "pc-pessoa-m" : "pc-pessoa-f";
        const estilo = `--camisa:${camisa};--calca:${calca};--pele:${pele};--cabelo:${cabelo};${opcoes.colete ? "--colete:inline;" : ""}${opcoes.acena ? "--sem-braco-dir:none" : ""}`;
        const corpo = `<use href="#${simbolo}" x="${x}" y="${y}" width="${largura}" height="${altura}" style="${estilo}"/>`;
        const luvas = opcoes.luva
            ? [28, 32].map((k) => `<circle cx="${(x + largura * k / 60).toFixed(1)}" cy="${(y + altura * 78 / 160).toFixed(1)}" r="${(altura * 0.034).toFixed(1)}" fill="${opcoes.luva}"/>`).join("")
            : "";
        const ombro = tipo === "m" ? 45 : 43;
        const aceno = opcoes.acena
            ? `<g transform="translate(${x} ${y}) scale(${altura / 160})"><g class="aceno" style="transform-origin:${ombro}px 40px;animation-delay:${atraso}s"><path d="M${ombro} 40 L${ombro + 11} 22" stroke-width="8.5" stroke-linecap="round" fill="none" style="stroke:${camisa}"/><path d="M${ombro + 11} 22 L${ombro + 15} 9" stroke-width="6" stroke-linecap="round" fill="none" style="stroke:${pele}"/><circle cx="${ombro + 16}" cy="5" r="5.5" fill="${pele}"/></g></g>`
            : "";
        const interno = `<g class="pessoa" style="animation-delay:${atraso}s">${corpo}${luvas}${aceno}</g>`;
        return opcoes.inclinacao ? `<g transform="rotate(${opcoes.inclinacao} ${x + largura / 2} ${base})">${interno}</g>` : interno;
    }

    function lixeiraVermelha(x, y, w, h) {
        return `<g><rect x="${x}" y="${y}" width="${w}" height="${h}" rx="8" fill="#c62d2a"/><rect x="${x - 4}" y="${y - 8}" width="${w + 8}" height="14" rx="6" fill="#a52320"/><rect x="${x + w * 0.28}" y="${y + h * 0.3}" width="${w * 0.44}" height="${h * 0.34}" rx="5" fill="#f6ece7"/><use href="#simbolo-logo" x="${x + w / 2 - 13}" y="${y + h * 0.3 + (h * 0.34 - 26) / 2}" width="26" height="26" style="color:#c62d2a;--logo-veio:#f6ece7"/></g>`;
    }

    function cone(x, y, escala = 1) {
        return `<g transform="translate(${x} ${y}) scale(${escala})"><path d="M0 0 10 -50 20 0Z" fill="#ee7a2e"/><rect x="-4" y="-2" width="28" height="7" rx="2" fill="#c85a1a"/><path d="M3 -22h14M5.5 -34h9" stroke="#fff" stroke-width="4"/></g>`;
    }

    function caixa(x, y, w, h) {
        return `<g><rect x="${x}" y="${y}" width="${w}" height="${h}" rx="3" fill="#c89a62"/><rect x="${x}" y="${y}" width="${w}" height="9" fill="#b0824d"/><rect x="${x + w / 2 - 9}" y="${y}" width="18" height="${h}" fill="rgba(255,255,255,.18)"/></g>`;
    }

    const SOMBRA = `<ellipse class="sombra" cx="450" cy="408" rx="470" ry="20"/>`;
    const LINHA_CHAO = `<rect class="linha-chao" x="-30" y="404" width="960" height="6" rx="3"/>`;

    const CENAS = {
        /* duas atendentes levam uma caixa até a lixeira */
        atendimento() {
            return `${SOMBRA}
                <rect x="16" y="290" width="58" height="114" rx="9" fill="#2a3340"/><rect x="26" y="262" width="52" height="50" rx="8" fill="#3f78a8"/><rect x="26" y="262" width="52" height="10" rx="5" fill="#2f5f88"/>
                ${lixeiraVermelha(44, 262, 100, 142)}${lixeiraVermelha(316, 232, 112, 172)}
                ${caixa(566, 336, 120, 68)}${caixa(586, 288, 96, 50)}
                <g class="ida-b"><g class="pessoa" style="animation-delay:-1.4s"><use href="#pc-pessoa-f" x="420" y="128" width="103.5" height="276" style="--camisa:#F4F1EA;--calca:#2f3f4f;--pele:#C98F6B;--cabelo:#1c1410;--colete:inline"/></g></g>
                <g class="ida-a"><g class="pessoa"><use href="#pc-pessoa-f" x="150" y="128" width="103.5" height="276" style="--camisa:#E0A93B;--calca:#5b7fa8;--pele:#D9A47F;--cabelo:#7a4a2a"/></g></g>
                ${lixeiraVermelha(726, 296, 160, 108)}
                ${cone(10, 404, 0.9)}${cone(46, 404, 0.78)}${cone(350, 404, 0.7)}
                <g class="confirma-a"><circle cx="446" cy="116" r="13" fill="#6CF29A"/><path d="M439 116l5 5 10-11" stroke="#14221A" stroke-width="3.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>
                <g class="caixa-a"><rect x="179" y="246" width="46" height="24" rx="3" fill="#e0472f"/><rect x="179" y="246" width="46" height="8" rx="3" fill="#f6ece7"/></g>
                ${LINHA_CHAO}`;
        },
        /* equipe separando peças sobre a lona */
        triagem() {
            const salto = (x, destino, atraso, forma) => `<g class="salto" style="--tx:${destino}px;--dl:${atraso}s">${forma(x)}</g>`;
            const teclado = (x) => `<rect x="${x}" y="286" width="38" height="12" rx="2" fill="#1f2421"/><path d="M${x + 4} 292h30" stroke="#6b7a70" stroke-width="2" stroke-dasharray="3 3"/>`;
            const celular = (x) => `<rect x="${x}" y="276" width="14" height="24" rx="3" fill="#2b2f2d"/><rect x="${x + 2}" y="279" width="10" height="17" rx="1.5" fill="#6CF29A" opacity=".8"/>`;
            const placa = (x) => `<rect x="${x}" y="282" width="28" height="22" rx="2" fill="#2a7a4d"/><rect x="${x + 9}" y="288" width="10" height="10" fill="#15201a"/>`;
            return `${SOMBRA}
                <g transform="translate(804 176)"><rect width="12" height="170" rx="5" fill="#26302a"/><rect x="-4" y="-8" width="40" height="12" rx="6" fill="#26302a"/><path d="M0 170h80v16H0Z" fill="#ee7a2e"/></g>
                <path d="M600 250 650 196 700 250Z" fill="#ee7a2e"/><path d="M690 262 750 200 806 262Z" fill="#f08a3e"/>
                ${pessoa("m", 130, 276, ["#6f7a6a", "#2f3f4f", PELES[3], "#1c1410"], { colete: true, inclinacao: 13, luva: "#c9b36a" })}
                ${pessoa("f", 320, 252, ["#26282a", "#2f3f4f", PELES[2], "#7a4a2a"], { colete: true, inclinacao: 6, atraso: -1.2, luva: "#c9b36a" })}
                ${pessoa("m", 480, 278, ["#3a3f3c", "#2f3f4f", PELES[2], "#2a1d16"], { colete: true, inclinacao: -13, atraso: -2.4, luva: "#f1cf2e" })}
                <path d="M120 404C112 350 190 304 300 296 350 278 450 278 520 298 610 292 710 330 724 404Z" fill="#f4f4ef"/>
                <path d="M150 380C190 340 260 322 330 326M420 316C500 306 600 320 660 360M300 396C360 360 430 350 520 362" fill="none" stroke="rgba(30,40,34,.10)" stroke-width="5" stroke-linecap="round"/>
                <path d="M60 404C58 356 100 332 170 340 214 346 240 376 240 404Z" fill="#9ad8cb" opacity=".92"/><path d="M82 376C110 356 160 354 196 370" stroke="rgba(255,255,255,.7)" stroke-width="5" fill="none" stroke-linecap="round"/>
                <rect x="372" y="366" width="74" height="38" rx="4" fill="#1d201f"/><rect x="384" y="376" width="22" height="18" rx="2" fill="#2d3330"/><rect x="412" y="376" width="22" height="18" rx="2" fill="#2d3330"/>
                ${salto(330, 390, 0, teclado)}${salto(400, 330, 1, celular)}${salto(470, 260, 2, placa)}${salto(540, 200, 3, teclado)}
                ${caixa(730, 330, 150, 74)}${caixa(768, 284, 112, 48)}
                ${LINHA_CHAO}`;
        },
        /* foto da equipe: duas fileiras, algumas pessoas acenando */
        equipe() {
            const camisas = ["#6E8F63", "#E9E2D4", "#2C5C8F", "#C8664B", "#8b6d9c", "#4d5f7a", "#F0B8B0", "#3a3f3c", "#d9a441"];
            const calcas = ["#2f3f4f", "#3b3b3b", "#4d5f7a", "#2C4330", "#5b4a3a"];
            const cabelos = ["#2a1d16", "#7a4a2a", "#1c1410", "#3b2518", "#b98a4e", "#4a2c1d"];
            const r = aleatorio(41);
            const sortear = (lista) => lista[Math.floor(r() * lista.length)];
            let svg = `${SOMBRA}
                <rect x="30" y="56" width="840" height="348" rx="22" fill="rgba(214,226,213,.34)" stroke="rgba(214,226,213,.45)"/>
                <rect x="300" y="56" width="300" height="20" rx="10" fill="rgba(255,255,255,.75)"/>
                ${[100, 390, 680].map((x) => `<rect x="${x}" y="96" width="76" height="190" rx="5" fill="#a8774a" stroke="#7d5632" stroke-width="3"/><rect x="${x + 9}" y="108" width="58" height="70" rx="3" fill="rgba(255,255,255,.18)"/>`).join("")}
                <rect x="58" y="368" width="34" height="36" rx="5" fill="#8a5a3a"/>${broto(75, 372, 2.4, -4, 71)}<rect x="808" y="366" width="34" height="38" rx="5" fill="#8a5a3a"/>${broto(825, 370, 2.6, 6, 72)}`;
            for (let i = 0; i < 8; i++) {
                svg += pessoa(i % 2 ? "f" : "m", 48 + i * 104, 150, [sortear(camisas), sortear(calcas), sortear(PELES), sortear(cabelos)], { base: 374, colete: i % 3 === 1, atraso: -(r() * 4).toFixed(1) });
            }
            for (let i = 0; i < 7; i++) {
                svg += pessoa(i % 2 ? "m" : "f", 20 + i * 128, 214, [sortear(camisas), sortear(calcas), sortear(PELES), sortear(cabelos)], { colete: i % 3 === 0, atraso: -(r() * 4).toFixed(1), acena: i === 2 || i === 5 });
            }
            return svg + LINHA_CHAO;
        }
    };

    /* keyframes da cena da família: cada cliente anda até o balcão e entrega o aparelho (ciclo de 16 s) */
    function criarAnimacoesFamilia() {
        const percursos = [
            { anda: 157, x: 174, y: -2 },
            { anda: 233, x: 177, y: -6 },
            { anda: 310, x: 176, y: 38 },
            { anda: 395, x: 226, y: 31 }
        ];
        let css = "";
        percursos.forEach((c, i) => {
            const p = i * 25;
            css += `@keyframes pc-anda-${i}{0%,${p}%{transform:none}${p + 6}%,${p + 16}%{transform:translateX(${c.anda}px)}${p + 22}%,100%{transform:none}}`;
            css += `@keyframes pc-entrega-${i}{0%,${p + 10}%{transform:none;opacity:1}${p + 14}%{transform:translate(${c.x * 0.5}px,${c.y - 44}px) scale(.7);opacity:1}${p + 17}%{transform:translate(${c.x}px,${c.y}px) scale(.35);opacity:1}${p + 19}%{transform:translate(${c.x + 6}px,${c.y + 34}px) scale(.15);opacity:0}${p + 20}%,97%{transform:none;opacity:0}100%{transform:none;opacity:1}}`;
        });
        const estilo = document.createElement("style");
        estilo.textContent = css;
        document.head.appendChild(estilo);
    }

    function desenharCenas() {
        const svg = cena.querySelector(".ponto-coleta svg");
        if (!svg) return;
        Object.keys(CENAS).forEach((nome) => {
            svg.insertAdjacentHTML("beforeend", `<g class="cena-quadro" data-cena="${nome}">${CENAS[nome]()}</g>`);
        });
    }

    /* ---------- troca de cenas a cada 10 s ---------- */
    let cenaAtual = 0;

    function mostrarCena(indice) {
        cenaAtual = indice;
        const nome = ORDEM_CENAS[indice];
        cena.querySelectorAll(".cena-quadro").forEach((g) => g.classList.toggle("ativa", g.dataset.cena === nome));
        cena.querySelectorAll(".cena-indicador i").forEach((ponto, i) => ponto.classList.toggle("ativa", i === indice));
    }

    function iniciarCiclo() {
        window.setInterval(() => {
            /* não troca enquanto o login está oculto (usuário logado) ou a aba está em segundo plano */
            if (acesso.hidden || document.hidden) return;
            mostrarCena((cenaAtual + 1) % ORDEM_CENAS.length);
        }, INTERVALO_CENA);
    }

    /* ---------- tema: acompanha o tema do app ---------- */
    function sincronizarTema() {
        const definido = document.documentElement.dataset.theme;
        const tema = definido === "dark" || definido === "light"
            ? definido
            : (consultaEscuro && consultaEscuro.matches ? "dark" : "light");
        acesso.classList.toggle("acesso-claro", tema === "light");
    }

    floresta(cena.querySelector('[data-floresta="longe"]'), { n: 38, cor: "var(--arvore-longe)", hmin: 380, hmax: 560, semente: 7, opacidade: 0.95 });
    floresta(cena.querySelector('[data-floresta="meio"]'), { n: 24, cor: "var(--arvore-meio)", hmin: 470, hmax: 720, semente: 13 });
    floresta(cena.querySelector('[data-floresta="perto"]'), { n: 12, cor: "var(--arvore-perto)", hmin: 600, hmax: 780, semente: 29 });
    samambaia(cena.querySelector(".samambaia-esq"), 5);
    samambaia(cena.querySelector(".samambaia-dir"), 19);
    folhas(cena.querySelector(".folhas"));
    criarAnimacoesFamilia();
    desenharCenas();
    mostrarCena(0);

    sincronizarTema();
    new MutationObserver(sincronizarTema).observe(document.documentElement, { attributes: true, attributeFilter: ["data-theme"] });
    if (consultaEscuro && typeof consultaEscuro.addEventListener === "function") {
        consultaEscuro.addEventListener("change", sincronizarTema);
    }

    if (reduzirMovimento) return;

    iniciarCiclo();

    /* parallax: camadas seguem o mouse em profundidades diferentes */
    let quadro = 0;
    acesso.addEventListener("mousemove", (evento) => {
        if (quadro) return;
        quadro = window.requestAnimationFrame(() => {
            quadro = 0;
            const caixaAcesso = acesso.getBoundingClientRect();
            if (!caixaAcesso.width || !caixaAcesso.height) return;
            cena.style.setProperty("--mx", ((evento.clientX - caixaAcesso.left) / caixaAcesso.width * 2 - 1).toFixed(3));
            cena.style.setProperty("--my", ((evento.clientY - caixaAcesso.top) / caixaAcesso.height * 2 - 1).toFixed(3));
        });
    });
    acesso.addEventListener("mouseleave", () => {
        cena.style.setProperty("--mx", "0");
        cena.style.setProperty("--my", "0");
    });
})();