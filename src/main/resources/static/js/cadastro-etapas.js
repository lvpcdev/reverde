/* Cadastro de cliente em 3 etapas (nome e CPF -> telefone e nascimento -> senha).
   Carregado DEPOIS do app.js: reaproveita as validações dele e deixa o envio final
   (cadastrarCliente) intacto. */
(function () {
    "use strict";

    const form = document.getElementById("form-cadastro");
    if (!form) return;

    const TITULOS = ["Seus dados", "Contato", "Senha"];
    const TOTAL = TITULOS.length;
    const paineis = [...form.querySelectorAll(".etapa")];
    const barras = [...form.querySelectorAll(".etapas-barras i")];
    const texto = document.getElementById("cad-etapa-texto");
    const erroGeral = form.querySelector(".erro-form");
    let atual = 1;

    function mostrar(etapa, sentido, focar) {
        atual = etapa;
        form.dataset.sentido = sentido || "avancar";
        paineis.forEach((painel) => {
            painel.hidden = Number(painel.dataset.etapa) !== etapa;
        });
        barras.forEach((barra, indice) => {
            barra.classList.toggle("ativa", indice + 1 === etapa);
            barra.classList.toggle("feita", indice + 1 < etapa);
        });
        texto.textContent = `Etapa ${etapa} de ${TOTAL} · ${TITULOS[etapa - 1]}`;
        if (focar) {
            const campo = paineis[etapa - 1].querySelector("input");
            if (campo) campo.focus();
        }
    }

    // Valida só os campos da etapa informada, com as mesmas regras do cadastro.
    function validarEtapa(etapa) {
        limparErros(form);
        const erros = [];
        if (etapa === 1) {
            validarObrigatorio($("cad-nome"), "Informe o nome.", erros);
            validarCpfCampo($("cad-cpf"), erros);
        } else if (etapa === 2) {
            validarTelefoneCampo($("cad-telefone"), erros);
            const nascimento = $("cad-nascimento");
            if (nascimento.value && nascimento.value > hojeIso()) {
                erros.push([nascimento, "A data de nascimento não pode ser futura."]);
            }
        }
        return !reportarErros(erros);
    }

    function avancar() {
        if (atual >= TOTAL || !validarEtapa(atual)) return;
        mostrar(atual + 1, "avancar", true);
    }

    function voltar() {
        if (atual <= 1) return;
        limparErros(form);
        mostrar(atual - 1, "voltar", true);
    }

    form.addEventListener("click", (evento) => {
        if (evento.target.closest("[data-proxima]")) avancar();
        else if (evento.target.closest("[data-voltar]")) voltar();
    });

    // Enter nas etapas 1 e 2 avança em vez de enviar. Na última, confere as etapas
    // anteriores antes do envio e volta para a que tiver algum campo inválido.
    form.addEventListener("submit", (evento) => {
        if (atual < TOTAL) {
            evento.preventDefault();
            evento.stopImmediatePropagation();
            avancar();
            return;
        }
        for (let etapa = 1; etapa < TOTAL; etapa += 1) {
            if (validarEtapa(etapa)) continue;
            evento.preventDefault();
            evento.stopImmediatePropagation();
            mostrar(etapa, "voltar", false);
            const invalido = paineis[etapa - 1].querySelector("[aria-invalid]");
            if (invalido) invalido.focus();
            return;
        }
    }, true);

    // Se a API recusar o CPF (por exemplo, já cadastrado), volta para a etapa dele.
    if (erroGeral && typeof MutationObserver === "function") {
        new MutationObserver(() => {
            if (atual === TOTAL && !erroGeral.hidden && /cpf/i.test(erroGeral.textContent)) {
                mostrar(1, "voltar", true);
            }
        }).observe(erroGeral, { attributes: true, attributeFilter: ["hidden"] });
    }

    // Sempre começa na etapa 1: ao limpar o formulário (login, sair) e ao abrir "Criar conta".
    form.addEventListener("reset", () => mostrar(1, "voltar", false));
    ["ir-cadastro", "ir-login"].forEach((id) => {
        const botao = document.getElementById(id);
        if (botao) botao.addEventListener("click", () => mostrar(1, "voltar", false));
    });

    mostrar(1, "avancar", false);
})();