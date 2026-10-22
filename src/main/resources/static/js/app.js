const API_BASE = "";

const CATEGORIAS = [
    "Computadores e notebooks",
    "Celulares e tablets",
    "Cabos e periféricos",
    "Baterias e pilhas",
    "Outros eletrônicos"
];

const STATUS = {
    coleta: {
        PENDENTE: "Pendente",
        AGENDADO: "Agendado",
        CONCLUIDO: "Concluído",
        CANCELADO: "Cancelado"
    },
    venda: {
        PENDENTE: "Pendente",
        PAGO: "Pago",
        ENVIADO: "Enviado",
        ENTREGUE: "Entregue",
        CANCELADO: "Cancelado"
    }
};

const TRANSICOES = {
    coleta: {
        PENDENTE: ["AGENDADO", "CONCLUIDO", "CANCELADO"],
        AGENDADO: ["CONCLUIDO", "CANCELADO"],
        CONCLUIDO: ["CANCELADO"],
        CANCELADO: []
    },
    venda: {
        PENDENTE: ["PAGO", "CANCELADO"],
        PAGO: ["ENVIADO", "ENTREGUE", "CANCELADO"],
        ENVIADO: ["ENTREGUE", "CANCELADO"],
        ENTREGUE: ["CANCELADO"],
        CANCELADO: []
    }
};

const PEDIDOS = {
    coleta: {
        rota: "/pedidos-coleta",
        nome: "coleta",
        colunas: 7,
        efeito: "O estoque dos resíduos aumenta quando o pedido é concluído. Cancelar, excluir ou alterar os itens reverte esse efeito."
    },
    venda: {
        rota: "/pedidos-venda",
        nome: "venda",
        colunas: 8,
        efeito: "O estoque dos resíduos diminui quando o pedido é entregue. Cancelar, excluir ou alterar os itens reverte esse efeito."
    }
};

const FONTES = {
    residuos: "/residuos",
    fisicas: "/pessoas/fisica",
    juridicas: "/pessoas/juridica",
    usuarios: "/usuarios",
    coleta: "/pedidos-coleta",
    venda: "/pedidos-venda"
};

const TELAS = {
    painel: "Painel",
    residuos: "Resíduos",
    pessoas: "Pessoas",
    coletas: "Pedidos de coleta",
    vendas: "Pedidos de venda"
};

const NOME_SISTEMA = "Resíduos Eletrônicos";
const CHAVE_TEMA = "residuos-tema";
const CHAVE_USUARIO = "residuos-usuario";
const SENHA_VALIDA = /^[\x20-\x7E]{6,50}$/;
const SENHA_ASCII = /^[\x20-\x7E]+$/;

const formatoMoeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const formatoNumero = new Intl.NumberFormat("pt-BR");
const formatoDataHora = new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" });

const consultaTemaEscuro = typeof window.matchMedia === "function" ? window.matchMedia("(prefers-color-scheme: dark)") : null;

const estado = {
    usuario: null,
    carregando: false,
    dados: { residuos: [], fisicas: [], juridicas: [], usuarios: [], coleta: [], venda: [] },
    mapas: { pessoas: new Map(), residuos: new Map(), usuarios: new Map() },
    filtros: {
        categoria: "todas",
        residuo: "",
        tipoPessoa: "fisica",
        pessoa: "",
        coleta: { status: "", busca: "" },
        venda: { status: "", busca: "" }
    },
    edicao: { residuo: null, pessoa: null, pedido: null },
    confirmacao: null
};

const origensDialogo = new WeakMap();
let contadorItens = 0;

function $(id) {
    return document.getElementById(id);
}

function criar(tag, classe, texto) {
    const elemento = document.createElement(tag);
    if (classe) elemento.className = classe;
    if (texto !== undefined && texto !== null) elemento.textContent = String(texto);
    return elemento;
}

function armazenamento(tipo) {
    return tipo === "sessao" ? window.sessionStorage : window.localStorage;
}

function lerArmazenado(tipo, chave) {
    try {
        return armazenamento(tipo).getItem(chave);
    } catch (erro) {
        return null;
    }
}

function gravarArmazenado(tipo, chave, valor) {
    try {
        armazenamento(tipo).setItem(chave, valor);
    } catch (erro) {
        return;
    }
}

function removerArmazenado(tipo, chave) {
    try {
        armazenamento(tipo).removeItem(chave);
    } catch (erro) {
        return;
    }
}

function temaAtual() {
    const definido = document.documentElement.dataset.theme;
    if (definido === "dark" || definido === "light") return definido;
    return consultaTemaEscuro && consultaTemaEscuro.matches ? "dark" : "light";
}

function aplicarTemaSalvo() {
    const salvo = lerArmazenado("local", CHAVE_TEMA);
    if (salvo === "dark" || salvo === "light") document.documentElement.dataset.theme = salvo;
}

function atualizarBotaoTema() {
    const escuro = temaAtual() === "dark";
    const botao = $("botao-tema");
    botao.textContent = escuro ? "Tema claro" : "Tema escuro";
    botao.setAttribute("aria-label", escuro ? "Ativar tema claro" : "Ativar tema escuro");
}

function alternarTema() {
    const novo = temaAtual() === "dark" ? "light" : "dark";
    document.documentElement.dataset.theme = novo;
    gravarArmazenado("local", CHAVE_TEMA, novo);
    atualizarBotaoTema();
}

class ErroApi extends Error {
    constructor(status, mensagem) {
        super(mensagem || "");
        this.status = status;
    }
}

async function requisitar(caminho, opcoes = {}) {
    const configuracao = { method: opcoes.metodo || "GET", headers: { Accept: "application/json" } };
    if (opcoes.corpo !== undefined) {
        configuracao.headers["Content-Type"] = "application/json";
        configuracao.body = JSON.stringify(opcoes.corpo);
    }
    let resposta;
    try {
        resposta = await fetch(API_BASE + caminho, configuracao);
    } catch (erro) {
        throw new ErroApi(0, "");
    }
    const texto = resposta.status === 204 ? "" : await resposta.text().catch(() => "");
    let dados = null;
    if (texto) {
        try {
            dados = JSON.parse(texto);
        } catch (erro) {
            dados = null;
        }
    }
    if (!resposta.ok) {
        const mensagem = dados && typeof dados.message === "string" ? dados.message : "";
        throw new ErroApi(resposta.status, mensagem);
    }
    return dados;
}

const api = {
    obter: (caminho) => requisitar(caminho),
    criar: (caminho, corpo) => requisitar(caminho, { metodo: "POST", corpo }),
    atualizar: (caminho, corpo) => requisitar(caminho, { metodo: "PUT", corpo }),
    excluir: (caminho) => requisitar(caminho, { metodo: "DELETE" })
};

function mensagemLegivel(texto) {
    if (typeof texto !== "string") return false;
    const limpo = texto.trim();
    if (!limpo || limpo.length > 240) return false;
    return !/(exception|java\.|org\.|object=|validation failed|no message available|jdbc|sql|could not)/i.test(limpo);
}

function mensagemErro(erro) {
    const status = erro instanceof ErroApi ? erro.status : 0;
    const mensagem = erro instanceof ErroApi ? erro.message : "";
    if (status === 400) return mensagemLegivel(mensagem) ? mensagem.trim() : "Verifique os campos informados.";
    if (status === 401) return "CPF ou senha inválidos.";
    if (status === 404) return "Registro não encontrado.";
    if (status === 409) {
        return mensagemLegivel(mensagem) ? mensagem.trim() : "A operação não pôde ser concluída por conflito com as regras do sistema.";
    }
    return "Erro inesperado. Tente novamente.";
}

function somenteDigitos(valor) {
    return String(valor ?? "").replace(/\D/g, "");
}

function limparCnpj(valor) {
    return String(valor ?? "").toUpperCase().replace(/[^0-9A-Z]/g, "");
}

function aplicarMascara(valor, mascara) {
    let resultado = "";
    let posicao = 0;
    for (const simbolo of mascara) {
        if (posicao >= valor.length) break;
        if (simbolo === "#") {
            resultado += valor[posicao];
            posicao += 1;
        } else {
            resultado += simbolo;
        }
    }
    return resultado;
}

function formatarCpf(valor) {
    return aplicarMascara(somenteDigitos(valor).slice(0, 11), "###.###.###-##");
}

function formatarCnpj(valor) {
    return aplicarMascara(limparCnpj(valor).slice(0, 14), "##.###.###/####-##");
}

function formatarTelefone(valor) {
    const digitos = somenteDigitos(valor).slice(0, 11);
    return aplicarMascara(digitos, digitos.length > 10 ? "(##) #####-####" : "(##) ####-####");
}

function formatarData(valor) {
    if (!valor) return "—";
    const [ano, mes, dia] = String(valor).slice(0, 10).split("-");
    if (!ano || !mes || !dia) return String(valor);
    return `${dia}/${mes}/${ano}`;
}

function formatarDataHora(valor) {
    if (!valor) return "—";
    const data = new Date(valor);
    if (Number.isNaN(data.getTime())) return formatarData(valor);
    return formatoDataHora.format(data);
}

function formatarMoeda(valor) {
    return formatoMoeda.format(Number(valor) || 0);
}

function formatarQuantidade(valor) {
    return formatoNumero.format(Number(valor) || 0);
}

function plural(quantidade, singular, pluralTexto) {
    return `${formatoNumero.format(quantidade)} ${quantidade === 1 ? singular : pluralTexto}`;
}

function normalizar(texto) {
    return String(texto ?? "")
        .normalize("NFD")
        .replace(/[̀-ͯ]/g, "")
        .toLowerCase()
        .trim();
}

function porNome(a, b) {
    return String(a.nome ?? "").localeCompare(String(b.nome ?? ""), "pt-BR", { sensitivity: "base" });
}

function hojeIso() {
    const hoje = new Date();
    const mes = String(hoje.getMonth() + 1).padStart(2, "0");
    const dia = String(hoje.getDate()).padStart(2, "0");
    return `${hoje.getFullYear()}-${mes}-${dia}`;
}

function cpfValido(valor) {
    const digitos = somenteDigitos(valor);
    if (digitos.length !== 11 || /^(\d)\1{10}$/.test(digitos)) return false;
    const verificador = (tamanho) => {
        let soma = 0;
        for (let i = 0; i < tamanho; i += 1) soma += Number(digitos[i]) * (tamanho + 1 - i);
        const resto = (soma * 10) % 11;
        return resto === 10 ? 0 : resto;
    };
    return verificador(9) === Number(digitos[9]) && verificador(10) === Number(digitos[10]);
}

function cnpjValido(valor) {
    const limpo = limparCnpj(valor);
    if (!/^[0-9A-Z]{12}[0-9]{2}$/.test(limpo) || /^(.)\1{13}$/.test(limpo)) return false;
    const valores = [...limpo].map((caractere) => caractere.charCodeAt(0) - 48);
    const verificador = (tamanho) => {
        const pesos = tamanho === 12 ? [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2] : [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
        const soma = pesos.reduce((total, peso, indice) => total + valores[indice] * peso, 0);
        const resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    };
    return verificador(12) === valores[12] && verificador(13) === valores[13];
}

function aplicarMascaraAoDigitar(campo, formatar) {
    const atualizar = (forcar) => {
        const noFim = campo.selectionStart === null || campo.selectionStart === campo.value.length;
        if (!forcar && !noFim) return;
        const formatado = formatar(campo.value);
        if (formatado !== campo.value) campo.value = formatado;
    };
    campo.addEventListener("input", () => atualizar(false));
    campo.addEventListener("blur", () => atualizar(true));
}

function definirErro(campo, mensagem) {
    const container = campo.closest(".campo");
    let erro = container.querySelector(".erro-campo");
    if (!erro) {
        erro = criar("p", "erro-campo");
        erro.id = `${campo.id}-erro`;
        container.append(erro);
    }
    erro.textContent = mensagem;
    if (campo.dataset.descricao === undefined) campo.dataset.descricao = campo.getAttribute("aria-describedby") || "";
    campo.setAttribute("aria-invalid", "true");
    campo.setAttribute("aria-describedby", `${campo.dataset.descricao} ${erro.id}`.trim());
}

function limparErros(form) {
    form.querySelectorAll(".erro-campo").forEach((erro) => erro.remove());
    form.querySelectorAll("[aria-invalid]").forEach((campo) => {
        campo.removeAttribute("aria-invalid");
        if (campo.dataset.descricao) campo.setAttribute("aria-describedby", campo.dataset.descricao);
        else campo.removeAttribute("aria-describedby");
    });
    const geral = form.querySelector(".erro-form");
    if (geral) {
        geral.textContent = "";
        geral.hidden = true;
    }
}

function mostrarErroForm(form, mensagem) {
    const geral = form.querySelector(".erro-form");
    geral.textContent = mensagem;
    geral.hidden = false;
    geral.scrollIntoView({ block: "nearest" });
}

function reportarErros(erros) {
    erros.forEach(([campo, mensagem]) => definirErro(campo, mensagem));
    if (erros.length) erros[0][0].focus();
    return erros.length > 0;
}

function validarCpfCampo(campo, erros) {
    if (!somenteDigitos(campo.value)) erros.push([campo, "Informe o CPF."]);
    else if (!cpfValido(campo.value)) erros.push([campo, "Informe um CPF válido."]);
}

function validarTelefoneCampo(campo, erros) {
    const digitos = somenteDigitos(campo.value);
    if (!digitos) erros.push([campo, "Informe o telefone."]);
    else if (digitos.length < 10) erros.push([campo, "Informe o telefone com DDD."]);
}

function validarObrigatorio(campo, mensagem, erros) {
    if (!campo.value.trim()) erros.push([campo, mensagem]);
}

function alvoTexto(botao) {
    return botao.querySelector(".botao-texto") || botao;
}

async function enviar(form, textoCarregando, acao) {
    if (form.dataset.enviando === "true") return false;
    const botao = form.querySelector('[type="submit"]');
    const alvo = alvoTexto(botao);
    const textoOriginal = alvo.textContent;
    form.dataset.enviando = "true";
    form.setAttribute("aria-busy", "true");
    botao.disabled = true;
    alvo.textContent = textoCarregando;
    try {
        await acao();
        return true;
    } catch (erro) {
        mostrarErroForm(form, mensagemErro(erro));
        return false;
    } finally {
        delete form.dataset.enviando;
        form.removeAttribute("aria-busy");
        botao.disabled = false;
        alvo.textContent = textoOriginal;
    }
}

async function comCarregamento(botao, textoCarregando, acao) {
    if (botao.disabled) return;
    const alvo = alvoTexto(botao);
    const textoOriginal = alvo.textContent;
    botao.disabled = true;
    botao.setAttribute("aria-busy", "true");
    alvo.textContent = textoCarregando;
    try {
        await acao();
    } finally {
        botao.disabled = false;
        botao.removeAttribute("aria-busy");
        alvo.textContent = textoOriginal;
    }
}

function icone(nome) {
    const modelo = $("icones").content.querySelector(`[data-icone="${nome}"]`);
    return modelo ? modelo.cloneNode(true) : criar("span");
}

function avisar(mensagem, tipo = "sucesso") {
    const aviso = criar("div", `aviso aviso-${tipo}`);
    if (tipo === "erro") aviso.setAttribute("role", "alert");
    aviso.append(icone(tipo === "erro" ? "erro" : "sucesso"));
    const texto = criar("p", null, mensagem);
    const fechar = criar("button", "aviso-fechar", "×");
    fechar.type = "button";
    fechar.setAttribute("aria-label", "Fechar aviso");
    const remover = () => aviso.remove();
    fechar.addEventListener("click", remover);
    aviso.append(texto, fechar);
    const regiao = $("avisos");
    regiao.append(aviso);
    while (regiao.children.length > 3) regiao.firstElementChild.remove();
    window.setTimeout(remover, tipo === "erro" ? 7000 : 4000);
}

function abrirDialogo(dialogo, origem) {
    origensDialogo.set(dialogo, origem || document.activeElement);
    dialogo.showModal();
}

function fecharDialogo(dialogo) {
    if (dialogo.open) dialogo.close();
}

function dialogoOcupado(dialogo) {
    return Boolean(dialogo.querySelector('form[data-enviando="true"]'));
}

function focarTitulo() {
    const titulo = estado.usuario ? document.querySelector(".tela:not([hidden]) h1") : null;
    if (titulo) titulo.focus();
}

function restaurarFoco(dialogo) {
    const origem = origensDialogo.get(dialogo);
    origensDialogo.delete(dialogo);
    if (origem && origem.isConnected && !origem.disabled && origem.getClientRects().length) {
        origem.focus();
        return;
    }
    focarTitulo();
}

function configurarDialogos() {
    document.querySelectorAll("dialog").forEach((dialogo) => {
        dialogo.addEventListener("cancel", (evento) => {
            if (dialogoOcupado(dialogo)) evento.preventDefault();
        });
        dialogo.addEventListener("close", () => restaurarFoco(dialogo));
        dialogo.querySelectorAll("[data-fechar]").forEach((botao) => {
            botao.addEventListener("click", () => {
                if (!dialogoOcupado(dialogo)) fecharDialogo(dialogo);
            });
        });
    });
}

function configurarAbas(lista, aoMudar) {
    const abas = () => [...lista.querySelectorAll('[role="tab"]')];
    const selecionar = (aba, focar) => {
        abas().forEach((item) => {
            const ativa = item === aba;
            item.setAttribute("aria-selected", String(ativa));
            item.tabIndex = ativa ? 0 : -1;
        });
        if (focar) aba.focus();
        aoMudar(aba.dataset.valor, aba);
    };
    lista.addEventListener("click", (evento) => {
        const aba = evento.target.closest('[role="tab"]');
        if (aba && lista.contains(aba)) selecionar(aba, false);
    });
    lista.addEventListener("keydown", (evento) => {
        const atuais = abas();
        const indice = atuais.indexOf(document.activeElement);
        if (indice < 0) return;
        const destinos = { ArrowRight: indice + 1, ArrowLeft: indice - 1, Home: 0, End: atuais.length - 1 };
        if (!Object.prototype.hasOwnProperty.call(destinos, evento.key)) return;
        evento.preventDefault();
        const destino = atuais[(destinos[evento.key] + atuais.length) % atuais.length];
        selecionar(destino, true);
    });
}

function celula(conteudo, classe) {
    const td = criar("td", classe);
    if (conteudo instanceof Node) td.append(conteudo);
    else td.textContent = conteudo === null || conteudo === undefined || conteudo === "" ? "—" : String(conteudo);
    return td;
}

function celulaAcoes(botoes) {
    const td = criar("td", "col-acoes");
    const grupo = criar("div", "acoes");
    grupo.append(...botoes);
    td.append(grupo);
    return td;
}

function botaoAcao(texto, rotulo, aoClicar) {
    const botao = criar("button", "botao botao-pequeno", texto);
    botao.type = "button";
    botao.setAttribute("aria-label", rotulo);
    botao.addEventListener("click", aoClicar);
    return botao;
}

function linhaMensagem(tbody, colunas, texto) {
    const linha = criar("tr");
    const td = celula(texto, "vazio");
    td.colSpan = colunas;
    linha.append(td);
    tbody.replaceChildren(linha);
}

function preencherTabela(tbody, colunas, itens, criarLinha, textoVazio) {
    if (estado.carregando) {
        linhaMensagem(tbody, colunas, "Carregando…");
        return;
    }
    if (!itens.length) {
        linhaMensagem(tbody, colunas, textoVazio);
        return;
    }
    tbody.replaceChildren(...itens.map(criarLinha));
}

function atualizarContagem(id, quantidade, singular, pluralTexto) {
    $(id).textContent = estado.carregando ? "" : plural(quantidade, singular, pluralTexto);
}

function marcadorStatus(tipo, status) {
    const marcador = criar("span", "status", STATUS[tipo][status] || status || "—");
    marcador.dataset.status = status || "";
    return marcador;
}

function chipCategoria(indice, simples) {
    const chip = criar("span", simples ? "categoria categoria-simples" : "categoria", nomeCategoria(indice));
    chip.dataset.cat = String(indice);
    return chip;
}

function iniciais(nome) {
    const partes = String(nome ?? "").trim().split(/\s+/).filter(Boolean);
    if (!partes.length) return "?";
    const primeira = partes[0][0];
    const ultima = partes.length > 1 ? partes[partes.length - 1][0] : "";
    return (primeira + ultima).toUpperCase();
}

function avatar(nome, semente, empresa) {
    const elemento = criar("span", empresa ? "avatar avatar-empresa" : "avatar", iniciais(nome));
    elemento.setAttribute("aria-hidden", "true");
    elemento.dataset.cat = String(((Number(semente) || 0) % 5 + 5) % 5);
    return elemento;
}

function blocoPessoa(nome, semente, empresa, secundaria) {
    const bloco = criar("div", "pessoa-celula");
    const textos = criar("div", "pessoa-textos");
    textos.append(criar("span", "linha-principal", nome || "—"));
    if (secundaria) textos.append(criar("span", "linha-secundaria", secundaria));
    bloco.append(avatar(nome, semente, empresa), textos);
    return bloco;
}

function barra(valor, total, atributos) {
    const proporcao = total > 0 ? valor / total : 0;
    const bloco = criar("div", "barra");
    const trilho = criar("span", "barra-trilho");
    const preenchimento = criar("span", "barra-preenchimento");
    preenchimento.style.width = `${Math.round(proporcao * 1000) / 10}%`;
    Object.entries(atributos || {}).forEach(([chave, conteudo]) => {
        preenchimento.dataset[chave] = conteudo;
    });
    trilho.append(preenchimento);
    bloco.append(trilho, criar("span", "barra-rotulo", `${Math.round(proporcao * 100)}%`));
    return bloco;
}

function preencherOpcoes(select, opcoes, valor) {
    select.replaceChildren(...opcoes.map(([valorOpcao, rotulo]) => new Option(rotulo, valorOpcao)));
    if (valor !== undefined) select.value = valor;
}

function categoriaDe(residuo) {
    return ((Number(residuo.id) % 5) + 5) % 5;
}

function nomeCategoria(indice) {
    return CATEGORIAS[indice] || "—";
}

function nomeResiduo(id) {
    const residuo = estado.mapas.residuos.get(id);
    return residuo ? residuo.nome : `Resíduo nº ${id}`;
}

function nomePessoa(id) {
    const pessoa = estado.mapas.pessoas.get(id);
    return pessoa ? pessoa.nome : `Pessoa nº ${id}`;
}

function nomeUsuario(id) {
    const usuario = estado.mapas.usuarios.get(id);
    if (usuario) return usuario.nome;
    if (estado.usuario && estado.usuario.id === id) return estado.usuario.nome;
    return `Usuário nº ${id}`;
}

function atualizarMapas() {
    const pessoas = new Map();
    estado.dados.fisicas.forEach((pessoa) => {
        pessoas.set(pessoa.id, { nome: pessoa.nome, tipo: "fisica", documento: formatarCpf(pessoa.cpf) });
    });
    estado.dados.juridicas.forEach((pessoa) => {
        pessoas.set(pessoa.id, { nome: pessoa.nome, tipo: "juridica", documento: formatarCnpj(pessoa.cnpj) });
    });
    estado.mapas.pessoas = pessoas;
    estado.mapas.residuos = new Map(estado.dados.residuos.map((residuo) => [residuo.id, residuo]));
    estado.mapas.usuarios = new Map(estado.dados.usuarios.map((usuario) => [usuario.id, usuario]));
}

function substituirNoCache(chave, item) {
    if (!item || item.id === undefined || item.id === null) return false;
    const lista = estado.dados[chave];
    const indice = lista.findIndex((atual) => atual.id === item.id);
    if (indice >= 0) lista[indice] = item;
    else lista.push(item);
    return true;
}

async function buscarDados(chaves) {
    const resultados = await Promise.all(
        chaves.map((chave) =>
            api.obter(FONTES[chave]).then(
                (valor) => ({ chave, valor }),
                (erro) => ({ chave, erro })
            )
        )
    );
    if (!estado.usuario) return;
    let falha = null;
    resultados.forEach((resultado) => {
        if (resultado.erro) {
            if (!falha) falha = resultado.erro;
            return;
        }
        estado.dados[resultado.chave] = Array.isArray(resultado.valor) ? resultado.valor : [];
    });
    if (falha) avisar(`Não foi possível carregar todos os dados. ${mensagemErro(falha)}`, "erro");
}

async function carregar(chaves) {
    await buscarDados(chaves);
    renderizarTudo();
}

async function carregarTudo() {
    estado.carregando = true;
    renderizarTudo();
    await buscarDados(Object.keys(FONTES));
    estado.carregando = false;
    renderizarTudo();
}

function renderizarTudo() {
    atualizarMapas();
    renderizarPainel();
    renderizarResiduos();
    renderizarPessoas();
    renderizarPedidos("coleta");
    renderizarPedidos("venda");
}

function linhaResumo(rotulo, valores) {
    const linha = criar("tr");
    const cabecalho = criar("th");
    cabecalho.scope = "row";
    if (rotulo instanceof Node) cabecalho.append(rotulo);
    else cabecalho.textContent = rotulo;
    linha.append(cabecalho, ...valores.map((valor) => (valor instanceof Node ? celula(valor, "col-barra") : celula(valor, "num"))));
    return linha;
}

function renderizarResumo(prefixo, linhas, total) {
    const corpo = $(prefixo);
    const rodape = $(`${prefixo}-total`);
    if (estado.carregando) {
        linhaMensagem(corpo, total.length + 1, "Carregando…");
        rodape.replaceChildren();
        return;
    }
    corpo.replaceChildren(...linhas.map(([rotulo, valores]) => linhaResumo(rotulo, valores)));
    rodape.replaceChildren(linhaResumo("Total", total));
}

function somaEstoque(residuos) {
    return residuos.reduce((soma, residuo) => soma + (Number(residuo.quantidade) || 0), 0);
}

function contarStatus(pedidos, ...status) {
    return pedidos.filter((pedido) => status.includes(pedido.status)).length;
}

function detalheIndicador(destaque, texto) {
    const detalhe = criar("span", "indicador-detalhe");
    if (destaque !== null && destaque !== undefined) {
        detalhe.append(criar("strong", null, destaque), document.createTextNode(` ${texto}`));
    } else {
        detalhe.textContent = texto;
    }
    return detalhe;
}

function renderizarIndicadores() {
    const { residuos, fisicas, juridicas, coleta, venda } = estado.dados;
    const comEstoque = residuos.filter((residuo) => Number(residuo.quantidade) > 0).length;
    const valorVendas = venda
        .filter((pedido) => pedido.status !== "CANCELADO")
        .reduce((soma, pedido) => soma + (Number(pedido.valorTotal) || 0), 0);
    const indicadores = [
        { rotulo: "Itens em estoque", valor: somaEstoque(residuos), cat: "4", detalhe: [formatarQuantidade(comEstoque), comEstoque === 1 ? "resíduo com saldo" : "resíduos com saldo"] },
        { rotulo: "Resíduos cadastrados", valor: residuos.length, cat: "0", detalhe: [null, `em ${CATEGORIAS.length} categorias`] },
        { rotulo: "Pessoas cadastradas", valor: fisicas.length + juridicas.length, cat: "1", detalhe: [null, `${plural(fisicas.length, "física", "físicas")} · ${plural(juridicas.length, "jurídica", "jurídicas")}`] },
        { rotulo: "Pedidos de coleta", valor: coleta.length, status: "PENDENTE", detalhe: [formatarQuantidade(contarStatus(coleta, "PENDENTE", "AGENDADO")), "em aberto"] },
        { rotulo: "Pedidos de venda", valor: venda.length, status: "AGENDADO", detalhe: [formatarMoeda(valorVendas), "em vendas ativas"] }
    ];
    $("painel-indicadores").replaceChildren(
        ...indicadores.map((indicador) => {
            const bloco = criar("div", "indicador");
            if (indicador.cat) bloco.dataset.cat = indicador.cat;
            if (indicador.status) bloco.dataset.status = indicador.status;
            const valor = criar("dd");
            valor.append(criar("span", "indicador-valor", estado.carregando ? "—" : formatarQuantidade(indicador.valor)));
            if (!estado.carregando) valor.append(detalheIndicador(indicador.detalhe[0], indicador.detalhe[1]));
            bloco.append(criar("dt", null, indicador.rotulo), valor);
            return bloco;
        })
    );
}

function renderizarSaudacao() {
    if (!estado.usuario) return;
    const primeiroNome = String(estado.usuario.nome || "").trim().split(/\s+/)[0] || "operador";
    const hoje = new Intl.DateTimeFormat("pt-BR", { weekday: "long", day: "numeric", month: "long" }).format(new Date());
    $("painel-saudacao").textContent = `Olá, ${primeiroNome}. Este é o resumo de ${hoje}.`;
}

function linhaMaiorEstoque(residuo) {
    const linha = criar("tr");
    const nome = criar("td");
    const textos = criar("div", "pessoa-textos");
    textos.append(criar("span", "linha-principal", residuo.nome));
    const categoria = chipCategoria(categoriaDe(residuo), true);
    categoria.classList.add("linha-secundaria");
    textos.append(categoria);
    nome.append(textos);
    linha.append(nome, celula(formatarQuantidade(residuo.quantidade), "num forte"));
    return linha;
}

function renderizarMaiores() {
    const maiores = estado.dados.residuos
        .filter((residuo) => Number(residuo.quantidade) > 0)
        .sort((a, b) => Number(b.quantidade) - Number(a.quantidade))
        .slice(0, 5);
    preencherTabela($("painel-maiores"), 2, maiores, linhaMaiorEstoque, "Nenhum resíduo com saldo em estoque.");
}

function renderizarPainel() {
    renderizarSaudacao();
    renderizarIndicadores();
    renderizarMaiores();
    const residuos = estado.dados.residuos;
    const totalItens = somaEstoque(residuos);
    renderizarResumo(
        "painel-estoque",
        CATEGORIAS.map((nome, indice) => {
            const daCategoria = residuos.filter((residuo) => categoriaDe(residuo) === indice);
            const itens = somaEstoque(daCategoria);
            return [
                chipCategoria(indice, true),
                [formatarQuantidade(daCategoria.length), formatarQuantidade(itens), barra(itens, totalItens, { cat: String(indice) })]
            ];
        }),
        [formatarQuantidade(residuos.length), formatarQuantidade(totalItens), criar("span")]
    );

    const coletas = estado.dados.coleta;
    renderizarResumo(
        "painel-coleta",
        Object.keys(STATUS.coleta).map((status) => {
            const quantidade = contarStatus(coletas, status);
            return [marcadorStatus("coleta", status), [formatarQuantidade(quantidade), barra(quantidade, coletas.length, { status })]];
        }),
        [formatarQuantidade(coletas.length), criar("span")]
    );

    const vendas = estado.dados.venda;
    const somaValores = (lista) => lista.reduce((soma, pedido) => soma + (Number(pedido.valorTotal) || 0), 0);
    renderizarResumo(
        "painel-venda",
        Object.keys(STATUS.venda).map((status) => {
            const doStatus = vendas.filter((pedido) => pedido.status === status);
            return [marcadorStatus("venda", status), [formatarQuantidade(doStatus.length), formatarMoeda(somaValores(doStatus))]];
        }),
        [formatarQuantidade(vendas.length), formatarMoeda(somaValores(vendas))]
    );
}

function montarAbasResiduos() {
    const lista = $("abas-residuos");
    const opcoes = [["todas", "Todas"], ...CATEGORIAS.map((nome, indice) => [String(indice), nome])];
    lista.replaceChildren(
        ...opcoes.map(([valor, rotulo], indice) => {
            const aba = criar("button", "aba");
            if (valor !== "todas") {
                const ponto = criar("span", "aba-ponto");
                ponto.dataset.cat = valor;
                ponto.setAttribute("aria-hidden", "true");
                aba.append(ponto);
            }
            const contagem = criar("span", "aba-contagem");
            contagem.dataset.contagem = valor;
            aba.append(criar("span", "aba-rotulo", rotulo), contagem);
            aba.type = "button";
            aba.id = `aba-residuos-${valor}`;
            aba.dataset.valor = valor;
            aba.setAttribute("role", "tab");
            aba.setAttribute("aria-controls", "painel-residuos");
            aba.setAttribute("aria-selected", String(indice === 0));
            aba.tabIndex = indice === 0 ? 0 : -1;
            return aba;
        })
    );
    configurarAbas(lista, (valor, aba) => {
        estado.filtros.categoria = valor;
        $("painel-residuos").setAttribute("aria-labelledby", aba.id);
        renderizarResiduos();
    });
}

function linhaResiduo(residuo) {
    const linha = criar("tr");
    linha.append(
        celula(`#${residuo.id}`, "num codigo"),
        celula(residuo.nome, "forte"),
        celula(chipCategoria(categoriaDe(residuo))),
        celula(formatarQuantidade(residuo.quantidade), Number(residuo.quantidade) > 0 ? "num forte" : "num zerado"),
        celulaAcoes([botaoAcao("Editar", `Editar resíduo ${residuo.nome}`, (evento) => abrirResiduo(residuo, evento.currentTarget))])
    );
    return linha;
}

function renderizarResiduos() {
    const { categoria, residuo } = estado.filtros;
    const termo = normalizar(residuo);
    const todos = estado.dados.residuos;
    const itens = todos
        .filter((item) => categoria === "todas" || categoriaDe(item) === Number(categoria))
        .filter((item) => !termo || normalizar(item.nome).includes(termo))
        .sort(porNome);
    const vazio = todos.length ? "Nenhum resíduo encontrado." : "Nenhum resíduo cadastrado.";
    preencherTabela($("lista-residuos"), 5, itens, linhaResiduo, vazio);
    atualizarContagem("contagem-residuos", itens.length, "resíduo", "resíduos");
    $("abas-residuos").querySelectorAll("[data-contagem]").forEach((elemento) => {
        const valor = elemento.dataset.contagem;
        const quantidade = valor === "todas" ? todos.length : todos.filter((item) => categoriaDe(item) === Number(valor)).length;
        elemento.textContent = estado.carregando ? "" : formatarQuantidade(quantidade);
    });
}

function abrirResiduo(residuo, origem) {
    const form = $("form-residuo");
    form.reset();
    limparErros(form);
    estado.edicao.residuo = residuo || null;
    $("titulo-dialogo-residuo").textContent = residuo ? "Editar resíduo" : "Novo resíduo";
    $("residuo-nome").value = residuo ? residuo.nome || "" : "";
    const categoria = $("residuo-categoria");
    if (residuo) categoria.value = String(categoriaDe(residuo));
    else categoria.value = estado.filtros.categoria === "todas" ? "" : estado.filtros.categoria;
    categoria.disabled = Boolean(residuo);
    abrirDialogo($("dialogo-residuo"), origem);
}

async function salvarResiduo(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const editando = estado.edicao.residuo;
    const nome = $("residuo-nome");
    const categoria = $("residuo-categoria");
    const erros = [];
    validarObrigatorio(nome, "Informe o nome do resíduo.", erros);
    if (!editando && categoria.value === "") erros.push([categoria, "Selecione a categoria."]);
    if (reportarErros(erros)) return;
    const corpo = { nome: nome.value.trim() };
    const sucesso = await enviar(form, "Salvando…", async () => {
        const salvo = editando
            ? await api.atualizar(`/residuos/${editando.id}`, corpo)
            : await api.criar(`/residuos?categoriaId=${encodeURIComponent(categoria.value)}`, corpo);
        if (!substituirNoCache("residuos", salvo)) await buscarDados(["residuos"]);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-residuo"));
    avisar(editando ? "Resíduo atualizado." : "Resíduo cadastrado.");
    renderizarTudo();
}

function configurarResiduos() {
    montarAbasResiduos();
    preencherOpcoes($("residuo-categoria"), [["", "Selecione a categoria"], ...CATEGORIAS.map((nome, indice) => [String(indice), nome])], "");
    $("busca-residuos").addEventListener("input", (evento) => {
        estado.filtros.residuo = evento.target.value;
        renderizarResiduos();
    });
    $("novo-residuo").addEventListener("click", (evento) => abrirResiduo(null, evento.currentTarget));
    $("form-residuo").addEventListener("submit", salvarResiduo);
}

function textoBuscaPessoa(pessoa, tipo) {
    const documento = tipo === "fisica" ? pessoa.cpf : pessoa.cnpj;
    const formatado = tipo === "fisica" ? formatarCpf(documento) : formatarCnpj(documento);
    return [pessoa.nome, pessoa.razaoSocial, documento, formatado, pessoa.telefone].filter(Boolean).join(" ");
}

function linhaFisica(pessoa) {
    const linha = criar("tr");
    linha.append(
        celula(`#${pessoa.id}`, "num codigo"),
        celula(blocoPessoa(pessoa.nome, pessoa.id, false)),
        celula(formatarCpf(pessoa.cpf), "nowrap"),
        celula(formatarTelefone(pessoa.telefone), "nowrap"),
        celula(pessoa.endereco, "endereco"),
        celula(formatarData(pessoa.dataNascimento), "nowrap"),
        celulaAcoes([botaoAcao("Editar", `Editar ${pessoa.nome}`, (evento) => abrirPessoa("fisica", pessoa, evento.currentTarget))])
    );
    return linha;
}

function linhaJuridica(pessoa) {
    const linha = criar("tr");
    linha.append(
        celula(`#${pessoa.id}`, "num codigo"),
        celula(blocoPessoa(pessoa.nome, pessoa.id, true)),
        celula(pessoa.razaoSocial),
        celula(formatarCnpj(pessoa.cnpj), "nowrap"),
        celula(formatarTelefone(pessoa.telefone), "nowrap"),
        celula(pessoa.endereco, "endereco"),
        celulaAcoes([botaoAcao("Editar", `Editar ${pessoa.nome}`, (evento) => abrirPessoa("juridica", pessoa, evento.currentTarget))])
    );
    return linha;
}

function renderizarPessoas() {
    const tipo = estado.filtros.tipoPessoa;
    const fisica = tipo === "fisica";
    const termo = normalizar(estado.filtros.pessoa);
    const todas = estado.dados[fisica ? "fisicas" : "juridicas"];
    const itens = todas.filter((pessoa) => !termo || normalizar(textoBuscaPessoa(pessoa, tipo)).includes(termo)).sort(porNome);
    let vazio = "Nenhuma pessoa encontrada.";
    if (!todas.length) vazio = fisica ? "Nenhuma pessoa física cadastrada." : "Nenhuma pessoa jurídica cadastrada.";
    $("tabela-fisica").hidden = !fisica;
    $("tabela-juridica").hidden = fisica;
    preencherTabela($(fisica ? "lista-fisica" : "lista-juridica"), 7, itens, fisica ? linhaFisica : linhaJuridica, vazio);
    atualizarContagem("contagem-pessoas", itens.length, "pessoa", "pessoas");
    alvoTexto($("nova-pessoa")).textContent = fisica ? "Nova pessoa física" : "Nova pessoa jurídica";
    $("contagem-aba-fisica").textContent = estado.carregando ? "" : formatarQuantidade(estado.dados.fisicas.length);
    $("contagem-aba-juridica").textContent = estado.carregando ? "" : formatarQuantidade(estado.dados.juridicas.length);
}

function abrirPessoa(tipo, pessoa, origem) {
    const form = $("form-pessoa");
    form.reset();
    limparErros(form);
    estado.edicao.pessoa = { tipo, pessoa: pessoa || null };
    const fisica = tipo === "fisica";
    const descricao = fisica ? "pessoa física" : "pessoa jurídica";
    $("titulo-dialogo-pessoa").textContent = pessoa ? `Editar ${descricao}` : `Nova ${descricao}`;
    form.querySelectorAll(".grupo-fisica").forEach((grupo) => {
        grupo.hidden = !fisica;
    });
    form.querySelectorAll(".grupo-juridica").forEach((grupo) => {
        grupo.hidden = fisica;
    });
    $("pessoa-nascimento").max = hojeIso();
    if (pessoa) {
        $("pessoa-nome").value = pessoa.nome || "";
        $("pessoa-telefone").value = formatarTelefone(pessoa.telefone);
        $("pessoa-endereco").value = pessoa.endereco || "";
        $("pessoa-cpf").value = fisica ? formatarCpf(pessoa.cpf) : "";
        $("pessoa-nascimento").value = fisica && pessoa.dataNascimento ? String(pessoa.dataNascimento).slice(0, 10) : "";
        $("pessoa-cnpj").value = fisica ? "" : formatarCnpj(pessoa.cnpj);
        $("pessoa-razao").value = fisica ? "" : pessoa.razaoSocial || "";
    }
    abrirDialogo($("dialogo-pessoa"), origem);
}

function validarPessoa(tipo) {
    const erros = [];
    validarObrigatorio($("pessoa-nome"), "Informe o nome.", erros);
    validarTelefoneCampo($("pessoa-telefone"), erros);
    if (tipo === "fisica") {
        validarCpfCampo($("pessoa-cpf"), erros);
    } else {
        const cnpj = $("pessoa-cnpj");
        if (!limparCnpj(cnpj.value)) erros.push([cnpj, "Informe o CNPJ."]);
        else if (!cnpjValido(cnpj.value)) erros.push([cnpj, "Informe um CNPJ válido."]);
    }
    validarObrigatorio($("pessoa-endereco"), "Informe o endereço.", erros);
    if (tipo === "fisica") {
        const nascimento = $("pessoa-nascimento");
        if (nascimento.value && nascimento.value > hojeIso()) erros.push([nascimento, "A data de nascimento não pode ser futura."]);
    } else {
        validarObrigatorio($("pessoa-razao"), "Informe a razão social.", erros);
    }
    return erros;
}

function corpoPessoa(tipo) {
    const base = {
        nome: $("pessoa-nome").value.trim(),
        telefone: somenteDigitos($("pessoa-telefone").value),
        endereco: $("pessoa-endereco").value.trim()
    };
    if (tipo === "fisica") {
        return { ...base, cpf: somenteDigitos($("pessoa-cpf").value), dataNascimento: $("pessoa-nascimento").value || null };
    }
    return { ...base, cnpj: limparCnpj($("pessoa-cnpj").value), razaoSocial: $("pessoa-razao").value.trim() };
}

async function salvarPessoa(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const { tipo, pessoa } = estado.edicao.pessoa;
    if (reportarErros(validarPessoa(tipo))) return;
    const corpo = corpoPessoa(tipo);
    const rota = `/pessoas/${tipo}`;
    const chave = tipo === "fisica" ? "fisicas" : "juridicas";
    const sucesso = await enviar(form, "Salvando…", async () => {
        const salva = pessoa ? await api.atualizar(`${rota}/${pessoa.id}`, corpo) : await api.criar(rota, corpo);
        if (!substituirNoCache(chave, salva)) await buscarDados([chave]);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-pessoa"));
    avisar(pessoa ? "Pessoa atualizada." : "Pessoa cadastrada.");
    renderizarTudo();
}

function configurarPessoas() {
    configurarAbas($("abas-pessoas"), (valor, aba) => {
        estado.filtros.tipoPessoa = valor;
        $("painel-pessoas").setAttribute("aria-labelledby", aba.id);
        renderizarPessoas();
    });
    $("busca-pessoas").addEventListener("input", (evento) => {
        estado.filtros.pessoa = evento.target.value;
        renderizarPessoas();
    });
    $("nova-pessoa").addEventListener("click", (evento) => abrirPessoa(estado.filtros.tipoPessoa, null, evento.currentTarget));
    aplicarMascaraAoDigitar($("pessoa-cpf"), formatarCpf);
    aplicarMascaraAoDigitar($("pessoa-cnpj"), formatarCnpj);
    aplicarMascaraAoDigitar($("pessoa-telefone"), formatarTelefone);
    $("form-pessoa").addEventListener("submit", salvarPessoa);
}

function resumoItens(itens) {
    const lista = Array.isArray(itens) ? itens : [];
    if (!lista.length) return "Sem itens";
    const descricoes = lista.map((item) => `${nomeResiduo(item.residuoId)} × ${formatarQuantidade(item.quantidade)}`);
    const visiveis = descricoes.slice(0, 2);
    if (descricoes.length > 2) visiveis.push(`mais ${descricoes.length - 2}`);
    return visiveis.join(", ");
}

function celulaPessoa(id) {
    const pessoa = estado.mapas.pessoas.get(id);
    const nome = pessoa ? pessoa.nome : `Pessoa nº ${id}`;
    const documento = pessoa ? `${pessoa.tipo === "fisica" ? "CPF" : "CNPJ"} ${pessoa.documento}` : "";
    return celula(blocoPessoa(nome, id, Boolean(pessoa && pessoa.tipo === "juridica"), documento));
}

function linhaPedido(tipo, pedido) {
    const linha = criar("tr");
    const cancelado = pedido.status === "CANCELADO";
    const celulas = [celula(`#${pedido.id}`, "num codigo"), celulaPessoa(pedido.pessoaId)];
    if (tipo === "coleta") celulas.push(celula(formatarData(pedido.dataDesejada), "nowrap"));
    else celulas.push(celula(formatarDataHora(pedido.dataCriacao), "nowrap"));
    const itens = celula(resumoItens(pedido.itens), "itens-resumo");
    if (Array.isArray(pedido.itens) && pedido.itens.length > 2) {
        itens.title = pedido.itens.map((item) => `${nomeResiduo(item.residuoId)} × ${formatarQuantidade(item.quantidade)}`).join("\n");
    }
    celulas.push(itens);
    if (tipo === "venda") celulas.push(celula(formatarMoeda(pedido.valorTotal), "num nowrap forte"));
    celulas.push(celula(marcadorStatus(tipo, pedido.status)), celula(nomeUsuario(pedido.usuarioId), "secundario"));
    const textoAbrir = cancelado ? "Ver" : "Editar";
    celulas.push(
        celulaAcoes([
            botaoAcao(textoAbrir, `${textoAbrir} pedido nº ${pedido.id}`, (evento) => abrirEdicaoPedido(tipo, pedido.id, evento.currentTarget)),
            botaoAcao("Excluir", `Excluir pedido nº ${pedido.id}`, (evento) => confirmarExclusaoPedido(tipo, pedido, evento.currentTarget))
        ])
    );
    linha.append(...celulas);
    return linha;
}

function renderizarPedidos(tipo) {
    const filtro = estado.filtros[tipo];
    const termo = normalizar(filtro.busca);
    const todos = estado.dados[tipo];
    const itens = todos
        .filter((pedido) => !filtro.status || pedido.status === filtro.status)
        .filter((pedido) => !termo || String(pedido.id) === termo || normalizar(nomePessoa(pedido.pessoaId)).includes(termo))
        .sort((a, b) => Number(b.id) - Number(a.id));
    const vazio = todos.length ? "Nenhum pedido encontrado com esses filtros." : "Nenhum pedido cadastrado.";
    preencherTabela($(`lista-${tipo}`), PEDIDOS[tipo].colunas, itens, (pedido) => linhaPedido(tipo, pedido), vazio);
    atualizarContagem(`contagem-${tipo}`, itens.length, "pedido", "pedidos");
    atualizarFiltroStatus(tipo);
}

function montarFiltroStatus(tipo) {
    const grupo = $(`filtro-status-${tipo}`);
    const opcoes = [["", "Todos"], ...Object.entries(STATUS[tipo])];
    grupo.replaceChildren(
        ...opcoes.map(([valor, rotulo]) => {
            const chip = criar("button", "chip");
            chip.type = "button";
            chip.dataset.valor = valor;
            if (valor) chip.dataset.status = valor;
            chip.setAttribute("aria-pressed", String(valor === ""));
            chip.append(criar("span", "chip-rotulo", rotulo), criar("span", "chip-contagem"));
            return chip;
        })
    );
    grupo.addEventListener("click", (evento) => {
        const chip = evento.target.closest(".chip");
        if (!chip) return;
        estado.filtros[tipo].status = chip.dataset.valor;
        renderizarPedidos(tipo);
    });
}

function atualizarFiltroStatus(tipo) {
    const todos = estado.dados[tipo];
    $(`filtro-status-${tipo}`).querySelectorAll(".chip").forEach((chip) => {
        const valor = chip.dataset.valor;
        chip.setAttribute("aria-pressed", String(estado.filtros[tipo].status === valor));
        const quantidade = valor ? contarStatus(todos, valor) : todos.length;
        chip.querySelector(".chip-contagem").textContent = estado.carregando ? "" : formatarQuantidade(quantidade);
    });
}

function garantirOpcao(select, valor, rotulo) {
    if (valor === null || valor === undefined || valor === "") {
        select.value = "";
        return;
    }
    const texto = String(valor);
    if (![...select.options].some((opcao) => opcao.value === texto)) select.append(new Option(rotulo, texto));
    select.value = texto;
}

function preencherSelectPessoas(select, selecionado) {
    select.replaceChildren(new Option("Selecione uma pessoa", ""));
    const grupos = [
        ["fisicas", "Pessoas físicas", (pessoa) => formatarCpf(pessoa.cpf)],
        ["juridicas", "Pessoas jurídicas", (pessoa) => formatarCnpj(pessoa.cnpj)]
    ];
    grupos.forEach(([chave, rotulo, documento]) => {
        const lista = [...estado.dados[chave]].sort(porNome);
        if (!lista.length) return;
        const grupo = criar("optgroup");
        grupo.label = rotulo;
        lista.forEach((pessoa) => grupo.append(new Option(`${pessoa.nome} — ${documento(pessoa)}`, String(pessoa.id))));
        select.append(grupo);
    });
    garantirOpcao(select, selecionado, `Pessoa nº ${selecionado}`);
}

function preencherSelectResiduos(select, selecionado) {
    select.replaceChildren(new Option("Selecione um resíduo", ""));
    const grupos = CATEGORIAS.map((nome) => {
        const grupo = criar("optgroup");
        grupo.label = nome;
        return grupo;
    });
    [...estado.dados.residuos].sort(porNome).forEach((residuo) => {
        const rotulo = `${residuo.nome} — estoque: ${formatarQuantidade(residuo.quantidade)}`;
        grupos[categoriaDe(residuo)].append(new Option(rotulo, String(residuo.id)));
    });
    grupos.filter((grupo) => grupo.children.length).forEach((grupo) => select.append(grupo));
    garantirOpcao(select, selecionado, `Resíduo nº ${selecionado}`);
}

function preencherSelectStatus(select, tipo, atual) {
    const opcoes = [atual, ...(TRANSICOES[tipo][atual] || [])];
    preencherOpcoes(select, opcoes.map((status) => [status, STATUS[tipo][status] || status]), atual);
}

function camposDaLinha(linha) {
    return {
        residuo: linha.querySelector(".item-residuo select"),
        quantidade: linha.querySelector(".item-quantidade input"),
        preco: linha.querySelector(".item-preco input")
    };
}

function linhasItens() {
    return [...$("pedido-itens").children];
}

function adicionarLinhaItem(item) {
    const linha = $("modelo-item").content.firstElementChild.cloneNode(true);
    contadorItens += 1;
    const campos = camposDaLinha(linha);
    Object.entries(campos).forEach(([nome, campo]) => {
        campo.id = `item-${contadorItens}-${nome}`;
        campo.closest(".campo").querySelector("label").htmlFor = campo.id;
    });
    preencherSelectResiduos(campos.residuo, item ? item.residuoId : null);
    campos.quantidade.value = item && item.quantidade ? String(item.quantidade) : "";
    campos.preco.value = item && item.precoUnitario !== undefined && item.precoUnitario !== null ? Number(item.precoUnitario).toFixed(2) : "";
    $("pedido-itens").append(linha);
    return linha;
}

function removerLinhaItem(linha) {
    const linhas = linhasItens();
    if (linhas.length === 1) {
        const campos = camposDaLinha(linha);
        campos.residuo.value = "";
        campos.quantidade.value = "";
        campos.preco.value = "";
        atualizarItens();
        campos.residuo.focus();
        return;
    }
    const indice = linhas.indexOf(linha);
    linha.remove();
    atualizarItens();
    const proxima = linhasItens()[Math.min(indice, linhasItens().length - 1)];
    if (proxima) camposDaLinha(proxima).residuo.focus();
}

function atualizarTotalPedido() {
    const venda = $("form-pedido").dataset.tipo === "venda";
    $("pedido-resumo").hidden = !venda;
    if (!venda) return;
    const total = linhasItens().reduce((soma, linha) => {
        const campos = camposDaLinha(linha);
        const quantidade = Number(campos.quantidade.value);
        const preco = Number(campos.preco.value);
        return quantidade > 0 && preco > 0 ? soma + quantidade * preco : soma;
    }, 0);
    $("pedido-total").textContent = formatarMoeda(total);
}

function atualizarItens() {
    const linhas = linhasItens();
    const escolhidos = linhas.map((linha) => camposDaLinha(linha).residuo.value);
    linhas.forEach((linha, indice) => {
        const select = camposDaLinha(linha).residuo;
        [...select.options].forEach((opcao) => {
            opcao.disabled = opcao.value !== "" && opcao.value !== select.value && escolhidos.includes(opcao.value);
        });
        linha.querySelector(".item-remover").setAttribute("aria-label", `Remover item ${indice + 1}`);
    });
    $("adicionar-item").disabled = linhas.length >= estado.dados.residuos.length;
    atualizarTotalPedido();
}

function textoInfoPedido(tipo, pedido) {
    const partes = [`Registrado por ${nomeUsuario(pedido.usuarioId)}`];
    if (tipo === "venda" && pedido.dataCriacao) partes.push(`criado em ${formatarDataHora(pedido.dataCriacao)}`);
    if (pedido.status === "CANCELADO") partes.push("pedido cancelado, somente leitura");
    return `${partes.join(" · ")}.`;
}

function prepararDialogoPedido(tipo, pedido) {
    const form = $("form-pedido");
    form.reset();
    limparErros(form);
    form.dataset.tipo = tipo;
    const leitura = Boolean(pedido && pedido.status === "CANCELADO");
    estado.edicao.pedido = { tipo, pedido, leitura };
    const nome = PEDIDOS[tipo].nome;
    if (!pedido) $("titulo-dialogo-pedido").textContent = `Novo pedido de ${nome}`;
    else $("titulo-dialogo-pedido").textContent = `${leitura ? "Pedido" : "Editar pedido"} de ${nome} nº ${pedido.id}`;
    const info = $("pedido-info");
    info.textContent = pedido ? textoInfoPedido(tipo, pedido) : "";
    info.hidden = !pedido;
    preencherSelectPessoas($("pedido-pessoa"), pedido ? pedido.pessoaId : null);
    $("campo-pedido-data").hidden = tipo !== "coleta";
    $("pedido-data").value = pedido && pedido.dataDesejada ? String(pedido.dataDesejada).slice(0, 10) : "";
    $("campo-pedido-status").hidden = !pedido;
    if (pedido) preencherSelectStatus($("pedido-status"), tipo, pedido.status);
    else $("pedido-status").replaceChildren();
    $("pedido-itens").replaceChildren();
    const itens = pedido && Array.isArray(pedido.itens) && pedido.itens.length ? pedido.itens : [null];
    itens.forEach((item) => adicionarLinhaItem(item));
    $("pedido-estoque-dica").textContent = PEDIDOS[tipo].efeito;
    $("pedido-campos").disabled = leitura;
    $("pedido-salvar").hidden = leitura;
    $("pedido-cancelar").textContent = leitura ? "Fechar" : "Cancelar";
    atualizarItens();
}

function abrirNovoPedido(tipo, origem) {
    if (estado.carregando) {
        avisar("Aguarde o carregamento dos dados.", "erro");
        return;
    }
    if (!estado.mapas.pessoas.size) {
        avisar("Cadastre ao menos uma pessoa antes de criar pedidos.", "erro");
        return;
    }
    if (!estado.dados.residuos.length) {
        avisar("Cadastre ao menos um resíduo antes de criar pedidos.", "erro");
        return;
    }
    prepararDialogoPedido(tipo, null);
    abrirDialogo($("dialogo-pedido"), origem);
}

async function abrirEdicaoPedido(tipo, id, origem) {
    await comCarregamento(origem, "Abrindo…", async () => {
        try {
            const pedido = await api.obter(`${PEDIDOS[tipo].rota}/${id}`);
            prepararDialogoPedido(tipo, pedido);
            abrirDialogo($("dialogo-pedido"), origem);
        } catch (erro) {
            avisar(mensagemErro(erro), "erro");
            if (erro instanceof ErroApi && erro.status === 404) await carregar([tipo]);
        }
    });
}

function coletarItens(tipo, erros) {
    return linhasItens().map((linha) => {
        const campos = camposDaLinha(linha);
        if (!campos.residuo.value) erros.push([campos.residuo, "Selecione o resíduo."]);
        const quantidade = Number(campos.quantidade.value);
        if (!campos.quantidade.value || !Number.isInteger(quantidade) || quantidade <= 0) {
            erros.push([campos.quantidade, "Informe um número inteiro maior que zero."]);
        }
        const item = { residuoId: Number(campos.residuo.value), quantidade };
        if (tipo === "venda") {
            const preco = Number(campos.preco.value);
            if (!campos.preco.value || !Number.isFinite(preco) || preco <= 0) erros.push([campos.preco, "Informe um preço maior que zero."]);
            item.precoUnitario = Math.round(preco * 100) / 100;
        }
        return item;
    });
}

async function salvarPedido(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const { tipo, pedido, leitura } = estado.edicao.pedido;
    if (leitura) return;
    const erros = [];
    const pessoa = $("pedido-pessoa");
    if (!pessoa.value) erros.push([pessoa, "Selecione a pessoa."]);
    const data = $("pedido-data");
    if (tipo === "coleta" && !data.value) erros.push([data, "Informe a data desejada."]);
    const itens = coletarItens(tipo, erros);
    if (reportarErros(erros)) return;
    if (!itens.length) {
        mostrarErroForm(form, "Adicione ao menos um item.");
        return;
    }
    if (new Set(itens.map((item) => item.residuoId)).size !== itens.length) {
        mostrarErroForm(form, "Não repita o mesmo resíduo em mais de um item.");
        return;
    }
    const corpo = {
        pessoaId: Number(pessoa.value),
        usuarioId: pedido ? pedido.usuarioId : estado.usuario.id,
        status: pedido ? $("pedido-status").value : "PENDENTE",
        itens
    };
    if (tipo === "coleta") corpo.dataDesejada = data.value;
    const rota = PEDIDOS[tipo].rota;
    const sucesso = await enviar(form, "Salvando…", async () => {
        if (pedido) await api.atualizar(`${rota}/${pedido.id}`, corpo);
        else await api.criar(rota, corpo);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-pedido"));
    avisar(pedido ? `Pedido nº ${pedido.id} atualizado.` : "Pedido criado.");
    await carregar(["residuos", tipo]);
}

function confirmar(configuracao) {
    const form = $("form-confirmar");
    limparErros(form);
    $("titulo-confirmar").textContent = configuracao.titulo;
    $("mensagem-confirmar").textContent = configuracao.mensagem;
    $("confirmar-acao").textContent = configuracao.rotulo;
    estado.confirmacao = configuracao;
    abrirDialogo($("dialogo-confirmar"), configuracao.origem);
}

async function executarConfirmacao(evento) {
    evento.preventDefault();
    const configuracao = estado.confirmacao;
    if (!configuracao) return;
    const sucesso = await enviar(evento.currentTarget, configuracao.carregando, configuracao.acao);
    if (!sucesso) return;
    estado.confirmacao = null;
    fecharDialogo($("dialogo-confirmar"));
    await configuracao.depois();
}

function confirmarExclusaoPedido(tipo, pedido, origem) {
    confirmar({
        titulo: "Excluir pedido",
        mensagem: `O pedido de ${PEDIDOS[tipo].nome} nº ${pedido.id} (${nomePessoa(pedido.pessoaId)}) será excluído definitivamente. Efeitos já aplicados ao estoque serão revertidos.`,
        rotulo: "Excluir",
        carregando: "Excluindo…",
        origem,
        acao: () => api.excluir(`${PEDIDOS[tipo].rota}/${pedido.id}`),
        depois: async () => {
            avisar(`Pedido nº ${pedido.id} excluído.`);
            await carregar(["residuos", tipo]);
        }
    });
}

function configurarPedidos(tipo) {
    montarFiltroStatus(tipo);
    $(`busca-${tipo}`).addEventListener("input", (evento) => {
        estado.filtros[tipo].busca = evento.target.value;
        renderizarPedidos(tipo);
    });
    $(`novo-${tipo}`).addEventListener("click", (evento) => abrirNovoPedido(tipo, evento.currentTarget));
}

function configurarDialogoPedido() {
    const itens = $("pedido-itens");
    itens.addEventListener("change", (evento) => {
        if (evento.target.matches(".item-residuo select")) atualizarItens();
    });
    itens.addEventListener("input", (evento) => {
        if (evento.target.matches("input")) atualizarTotalPedido();
    });
    itens.addEventListener("click", (evento) => {
        const botao = evento.target.closest(".item-remover");
        if (botao) removerLinhaItem(botao.closest(".item-linha"));
    });
    $("adicionar-item").addEventListener("click", () => {
        const linha = adicionarLinhaItem(null);
        atualizarItens();
        camposDaLinha(linha).residuo.focus();
    });
    $("form-pedido").addEventListener("submit", salvarPedido);
    $("form-confirmar").addEventListener("submit", executarConfirmacao);
}

function telaDoEndereco() {
    const nome = window.location.hash.slice(1);
    return Object.prototype.hasOwnProperty.call(TELAS, nome) ? nome : "painel";
}

function mostrarTela(nome, focar) {
    document.querySelectorAll(".tela").forEach((tela) => {
        tela.hidden = tela.dataset.tela !== nome;
    });
    document.querySelectorAll(".navegacao a").forEach((link) => {
        if (link.dataset.tela === nome) link.setAttribute("aria-current", "page");
        else link.removeAttribute("aria-current");
    });
    document.title = `${TELAS[nome]} · ${NOME_SISTEMA}`;
    if (focar) {
        window.scrollTo(0, 0);
        focarTitulo();
    }
}

function lerUsuarioSalvo() {
    const texto = lerArmazenado("sessao", CHAVE_USUARIO);
    if (!texto) return null;
    try {
        const usuario = JSON.parse(texto);
        return usuario && usuario.id !== undefined && usuario.id !== null ? usuario : null;
    } catch (erro) {
        return null;
    }
}

function alternarAcesso(modo, focar) {
    const cadastro = modo === "cadastro";
    $("bloco-login").hidden = cadastro;
    $("bloco-cadastro").hidden = !cadastro;
    document.title = `${cadastro ? "Criar conta" : "Entrar"} · ${NOME_SISTEMA}`;
    if (focar) $(cadastro ? "cad-cpf" : "login-cpf").focus();
}

function mostrarAcesso() {
    $("aplicacao").hidden = true;
    $("acesso").hidden = false;
    $("usuario-area").hidden = true;
    $("botao-sair").hidden = true;
    alternarAcesso("login", false);
}

function mostrarAplicacao(focar) {
    $("acesso").hidden = true;
    $("aplicacao").hidden = false;
    $("usuario-nome").textContent = estado.usuario.nome || "Usuário";
    $("usuario-avatar").textContent = iniciais(estado.usuario.nome);
    $("usuario-area").hidden = false;
    $("botao-sair").hidden = false;
    mostrarTela(telaDoEndereco(), focar);
}

function limparFormulariosAcesso() {
    ["form-login", "form-cadastro"].forEach((id) => {
        $(id).reset();
        limparErros($(id));
    });
}

function iniciarSessao(usuario) {
    estado.usuario = usuario;
    gravarArmazenado("sessao", CHAVE_USUARIO, JSON.stringify(usuario));
    limparFormulariosAcesso();
    mostrarAplicacao(true);
    carregarTudo();
}

function sair() {
    document.querySelectorAll("dialog[open]").forEach((dialogo) => dialogo.close());
    estado.usuario = null;
    estado.carregando = false;
    removerArmazenado("sessao", CHAVE_USUARIO);
    Object.keys(estado.dados).forEach((chave) => {
        estado.dados[chave] = [];
    });
    atualizarMapas();
    window.history.replaceState(null, "", window.location.pathname + window.location.search);
    limparFormulariosAcesso();
    mostrarAcesso();
    $("login-cpf").focus();
    avisar("Sessão encerrada.");
}

async function entrar(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const cpf = $("login-cpf");
    const senha = $("login-senha");
    const erros = [];
    validarCpfCampo(cpf, erros);
    if (!senha.value) erros.push([senha, "Informe a senha."]);
    else if (!SENHA_ASCII.test(senha.value)) erros.push([senha, "A senha não pode conter acentos."]);
    if (reportarErros(erros)) return;
    await enviar(form, "Entrando…", async () => {
        const usuario = await api.criar("/usuarios/login", { cpf: somenteDigitos(cpf.value), senha: senha.value });
        if (!usuario || usuario.id === undefined || usuario.id === null) throw new ErroApi(0, "");
        iniciarSessao(usuario);
    });
}

async function cadastrarUsuario(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const cpf = $("cad-cpf");
    const nome = $("cad-nome");
    const telefone = $("cad-telefone");
    const senha = $("cad-senha");
    const confirmacao = $("cad-confirmar");
    const erros = [];
    validarCpfCampo(cpf, erros);
    validarObrigatorio(nome, "Informe o nome.", erros);
    validarTelefoneCampo(telefone, erros);
    if (!senha.value) erros.push([senha, "Informe a senha."]);
    else if (!SENHA_VALIDA.test(senha.value)) erros.push([senha, "A senha deve ter de 6 a 50 caracteres, sem acentos."]);
    if (senha.value && confirmacao.value !== senha.value) erros.push([confirmacao, "As senhas não conferem."]);
    if (reportarErros(erros)) return;
    const corpo = {
        cpf: somenteDigitos(cpf.value),
        nome: nome.value.trim(),
        telefone: somenteDigitos(telefone.value),
        senha: senha.value
    };
    await enviar(form, "Criando conta…", async () => {
        const usuario = await api.criar("/usuarios", corpo);
        if (!usuario || usuario.id === undefined || usuario.id === null) throw new ErroApi(0, "");
        iniciarSessao(usuario);
        avisar("Conta criada com sucesso.");
    });
}

function configurarAcesso() {
    aplicarMascaraAoDigitar($("login-cpf"), formatarCpf);
    aplicarMascaraAoDigitar($("cad-cpf"), formatarCpf);
    aplicarMascaraAoDigitar($("cad-telefone"), formatarTelefone);
    $("form-login").addEventListener("submit", entrar);
    $("form-cadastro").addEventListener("submit", cadastrarUsuario);
    $("ir-cadastro").addEventListener("click", () => alternarAcesso("cadastro", true));
    $("ir-login").addEventListener("click", () => alternarAcesso("login", true));
}

function configurarCabecalho() {
    atualizarBotaoTema();
    $("botao-tema").addEventListener("click", alternarTema);
    if (consultaTemaEscuro && typeof consultaTemaEscuro.addEventListener === "function") {
        consultaTemaEscuro.addEventListener("change", atualizarBotaoTema);
    }
    $("botao-sair").addEventListener("click", sair);
    $("pular").addEventListener("click", (evento) => {
        evento.preventDefault();
        if (estado.usuario) focarTitulo();
        else $("acesso").focus();
    });
    $("atualizar-dados").addEventListener("click", (evento) => comCarregamento(evento.currentTarget, "Atualizando…", carregarTudo));
}

function iniciar() {
    configurarCabecalho();
    configurarDialogos();
    configurarAcesso();
    configurarResiduos();
    configurarPessoas();
    configurarPedidos("coleta");
    configurarPedidos("venda");
    configurarDialogoPedido();
    window.addEventListener("hashchange", () => {
        if (estado.usuario) mostrarTela(telaDoEndereco(), true);
    });
    const usuario = lerUsuarioSalvo();
    if (!usuario) {
        mostrarAcesso();
        return;
    }
    estado.usuario = usuario;
    mostrarAplicacao(false);
    carregarTudo();
}

aplicarTemaSalvo();
document.addEventListener("DOMContentLoaded", iniciar);