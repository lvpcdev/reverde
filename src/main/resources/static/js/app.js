const API_BASE = "";

/* ============================================================
   CONSTANTES DO DOMÍNIO
   ============================================================ */
// Ordem de exibição das categorias; o índice define a cor (data-cat).
const CATEGORIAS = [
    { valor: "COMPUTADORES_NOTEBOOKS", nome: "Computadores e notebooks" },
    { valor: "CELULARES_TABLETS", nome: "Celulares e tablets" },
    { valor: "CABOS_PERIFERICOS", nome: "Cabos e periféricos" },
    { valor: "BATERIAS_PILHAS", nome: "Baterias e pilhas" },
    { valor: "OUTROS", nome: "Outros eletrônicos" }
];

const STATUS = {
    coleta: {
        PENDENTE: "Pendente",
        AGENDADO: "Agendado",
        CONCLUIDO: "Concluído",
        CANCELADO: "Cancelado"
    },
    baixa: {
        PENDENTE: "Pendente",
        APROVADO: "Aprovado",
        CANCELADO: "Cancelado"
    }
};

// Espelha PedidoColeta.Status.podeIrPara e StatusBaixa.podeIrPara no backend.
const TRANSICOES = {
    coleta: {
        PENDENTE: ["AGENDADO", "CONCLUIDO", "CANCELADO"],
        AGENDADO: ["CONCLUIDO", "CANCELADO"],
        CONCLUIDO: ["CANCELADO"],
        CANCELADO: []
    },
    baixa: {
        PENDENTE: ["APROVADO"],
        APROVADO: ["CANCELADO"],
        CANCELADO: []
    }
};

const SITUACOES = { ATIVO: "Ativos", INATIVO: "Inativos" };
const NOMES_SITUACAO = { ATIVO: "Ativo", INATIVO: "Inativo", ANONIMIZADO: "Anonimizado" };
const PERFIS = { ADMINISTRADOR: "Administrador", FUNCIONARIO: "Funcionário" };
const TIPOS_CLIENTE = { FISICA: "Pessoa física", JURIDICA: "Pessoa jurídica" };

const PEDIDOS = {
    coleta: {
        rota: "/pedidos-coleta",
        nome: "coleta",
        colunas: 8,
        efeito: "O estoque dos resíduos aumenta quando o pedido é concluído. Cancelar, excluir ou alterar os itens reverte esse efeito."
    }
};

// Cada fonte é uma rota GET ou uma função que devolve a promessa da requisição.
const FONTES = {
    residuos: "/residuos",
    residuosInativos: "/residuos/inativos",
    fisicas: "/pessoas/fisica",
    fisicasInativas: "/pessoas/fisica/inativos",
    juridicas: "/pessoas/juridica",
    juridicasInativas: "/pessoas/juridica/inativos",
    pontos: "/pontos-coleta",
    pontosInativos: "/pontos-coleta/inativos",
    usuarios: "/usuarios",
    usuariosInativos: "/usuarios/inativos",
    baixas: () => api.obter(rotaBaixas()),
    coleta: "/pedidos-coleta",
    meus: "/pedidos-coleta/meus",
    conta: () => api.obter(rotaContaCliente())
};

// Cada papel só busca o que a API permite: /usuarios é exclusivo do administrador,
// e o cliente não vê resíduos, estoque nem pontos inativos (a API devolveria 403).
function fontesDoPerfil() {
    if (perfilAtual() === "cliente") return ["pontos", "meus", "conta"];
    const fontes = [
        "residuos", "residuosInativos", "fisicas", "fisicasInativas", "juridicas", "juridicasInativas",
        "pontos", "pontosInativos", "coleta", "baixas"
    ];
    if (ehAdmin()) fontes.push("usuarios", "usuariosInativos");
    return fontes;
}

const FONTES_OBJETO = new Set(["conta"]);

const TELAS = {
    inicio: { titulo: "Início", perfis: ["cliente"] },
    painel: { titulo: "Painel", perfis: ["funcionario"] },
    residuos: { titulo: "Resíduos", perfis: ["funcionario"] },
    pessoas: { titulo: "Pessoas", perfis: ["funcionario"] },
    pontos: { titulo: "Pontos de coleta", perfis: ["funcionario", "cliente"] },
    meus: { titulo: "Meus pedidos", perfis: ["cliente"] },
    conta: { titulo: "Minha conta", perfis: ["cliente"] },
    coletas: { titulo: "Pedidos de coleta", perfis: ["funcionario"] },
    usuarios: { titulo: "Usuários", perfis: ["funcionario"], admin: true },
    sobre: { titulo: "Sobre a Reverde", perfis: ["funcionario", "cliente"] }
};

const TELA_INICIAL = { funcionario: "painel", cliente: "inicio" };

const NOME_SISTEMA = "Resíduos Eletrônicos";
const CHAVE_TEMA = "residuos-tema";
const CHAVE_SESSAO = "residuos-sessao";
// Sessão das versões sem token: é descartada, porque não serve mais para chamar a API.
const CHAVE_USUARIO_ANTIGA = "residuos-usuario";
const SENHA_MINIMO = 6;
const SENHA_MAXIMO = 50;

const formatoNumero = new Intl.NumberFormat("pt-BR");

const consultaTemaEscuro = typeof window.matchMedia === "function" ? window.matchMedia("(prefers-color-scheme: dark)") : null;

function dadosVazios() {
    return {
        residuos: [],
        residuosInativos: [],
        fisicas: [],
        fisicasInativas: [],
        juridicas: [],
        juridicasInativas: [],
        pontos: [],
        pontosInativos: [],
        usuarios: [],
        usuariosInativos: [],
        baixas: [],
        coleta: [],
        meus: [],
        conta: null
    };
}

function filtrosPadrao() {
    return {
        categoria: "todas",
        residuo: "",
        situacaoResiduos: "ATIVO",
        tipoPessoa: "fisica",
        pessoa: "",
        situacaoPessoas: "ATIVO",
        ponto: "",
        situacaoPontos: "ATIVO",
        usuario: "",
        situacaoUsuarios: "ATIVO",
        coleta: { status: "", busca: "" },
        baixas: { status: "", residuoId: "" },
        meus: { status: "" }
    };
}

const estado = {
    // funcionário ou administrador logado (resposta de POST /usuarios/login)
    usuario: null,
    // cliente logado (resposta de POST /clientes/login)
    cliente: null,
    // JWT devolvido pelo login; vai no cabeçalho Authorization de toda rota protegida.
    // O conteúdo do token não é lido no front: id, perfil e tipo vêm da resposta do login.
    token: null,
    modoAcesso: "funcionario",
    carregando: false,
    dados: dadosVazios(),
    mapas: { pessoas: new Map(), residuos: new Map(), usuarios: new Map(), pontos: new Map() },
    filtros: filtrosPadrao(),
    edicao: { residuo: null, baixa: null, pessoa: null, pedido: null, ponto: null, conclusao: null },
    confirmacao: null,
    autorizacao: null,
    senhaProvisoria: null
};

const origensDialogo = new WeakMap();
let contadorItens = 0;

/* ============================================================
   UTILITÁRIOS DE DOM, ARMAZENAMENTO E TEMA
   ============================================================ */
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

/* ============================================================
   API — ponto único de acesso ao backend
   ============================================================ */
class ErroApi extends Error {
    constructor(status, mensagem) {
        super(mensagem || "");
        this.status = status;
    }
}

const MENSAGEM_SESSAO_EXPIRADA = "Sua sessão expirou. Entre novamente para continuar.";

// 401 em rota protegida que não significa sessão vencida: é erro do formulário.
const RESPOSTAS_401_DO_FORMULARIO = new Set(["Senha atual inválida."]);

// Rotas públicas (login e cadastro de cliente PF) vão sem token.
function cabecalhosPadrao(publico) {
    const cabecalhos = { Accept: "application/json" };
    if (!publico && estado.token) cabecalhos.Authorization = `Bearer ${estado.token}`;
    return cabecalhos;
}

// Token ausente, inválido, expirado ou conta inativada: limpa a sessão e volta ao login.
function encerrarSessaoExpirada() {
    if (!perfilAtual()) return;
    const modo = estado.cliente ? "cliente" : "funcionario";
    encerrarSessao();
    mostrarAcesso(modo);
    const form = $("form-login");
    mostrarErroForm(form, MENSAGEM_SESSAO_EXPIRADA);
    $("login-documento").focus();
}

async function requisitar(caminho, opcoes = {}) {
    const publico = Boolean(opcoes.publico);
    if (!publico && !estado.token) throw new ErroApi(401, MENSAGEM_SESSAO_EXPIRADA);
    const configuracao = { method: opcoes.metodo || "GET", headers: cabecalhosPadrao(publico) };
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
        // O backend devolve ErroResposta { status, mensagem, horario }; "message" fica como alternativa.
        const bruta = dados ? dados.mensagem ?? dados.message : "";
        const mensagem = typeof bruta === "string" ? bruta : "";
        // 401 no login é credencial errada; nas demais rotas, a sessão não vale mais.
        // 403 não desloga: o token é válido, só falta permissão (a mensagem é mostrada).
        if (resposta.status === 401 && !publico && !RESPOSTAS_401_DO_FORMULARIO.has(mensagem.trim())) {
            encerrarSessaoExpirada();
            throw new ErroApi(401, MENSAGEM_SESSAO_EXPIRADA);
        }
        throw new ErroApi(resposta.status, mensagem);
    }
    return dados;
}

// Todas as chamadas passam por aqui: o token e o tratamento do 401 ficam em um lugar só.
const api = {
    obter: (caminho) => requisitar(caminho),
    criar: (caminho, corpo) => requisitar(caminho, { metodo: "POST", corpo }),
    atualizar: (caminho, corpo) => requisitar(caminho, { metodo: "PUT", corpo }),
    alterar: (caminho, corpo) => requisitar(caminho, { metodo: "PATCH", corpo }),
    excluir: (caminho) => requisitar(caminho, { metodo: "DELETE" }),
    criarPublico: (caminho, corpo) => requisitar(caminho, { metodo: "POST", corpo, publico: true })
};

const MENSAGENS_PADRAO = {
    400: "Verifique os campos informados.",
    401: "Credenciais inválidas.",
    403: "Você não tem permissão para realizar esta ação.",
    404: "Registro não encontrado.",
    409: "A operação não pôde ser concluída por conflito com as regras do sistema."
};

function mensagemLegivel(texto) {
    if (typeof texto !== "string") return false;
    const limpo = texto.trim();
    if (!limpo || limpo.length > 240) return false;
    return !/(exception|java\.|org\.|object=|validation failed|no message available|jdbc|sql|could not)/i.test(limpo);
}

function mensagemErro(erro) {
    const status = erro instanceof ErroApi ? erro.status : -1;
    if (status === 0) return "Não foi possível conectar ao servidor. Verifique a conexão e tente novamente.";
    const mensagem = erro instanceof ErroApi ? erro.message : "";
    if (MENSAGENS_PADRAO[status]) return mensagemLegivel(mensagem) ? mensagem.trim() : MENSAGENS_PADRAO[status];
    return "Erro inesperado. Tente novamente.";
}

/* ============================================================
   FORMATAÇÃO E VALIDAÇÃO
   ============================================================ */
function somenteDigitos(valor) {
    return String(valor ?? "").replace(/\D/g, "");
}

// CNPJ pode ter letras (formato alfanumérico): mantém dígitos e letras.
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

// Documento do cliente: até 11 dígitos é CPF; com letras ou mais caracteres, CNPJ.
function formatarDocumento(valor) {
    const limpo = limparCnpj(valor);
    return /^\d{0,11}$/.test(limpo) ? formatarCpf(limpo) : formatarCnpj(limpo);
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

// Data e hora vêm do LocalDateTime da API (aaaa-mm-ddThh:mm:ss).
function formatarDataHora(valor) {
    if (!valor) return "—";
    const hora = String(valor).slice(11, 16);
    return hora ? `${formatarData(valor)} ${hora}` : formatarData(valor);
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

/* ============================================================
   FORMULÁRIOS
   ============================================================ */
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

function validarCnpjCampo(campo, erros) {
    if (!limparCnpj(campo.value)) erros.push([campo, "Informe o CNPJ."]);
    else if (!cnpjValido(campo.value)) erros.push([campo, "Informe um CNPJ válido."]);
}

function validarDocumentoCliente(campo, erros) {
    const limpo = limparCnpj(campo.value);
    if (!limpo) erros.push([campo, "Informe o CPF ou o CNPJ."]);
    else if (/^\d{11}$/.test(limpo)) {
        if (!cpfValido(limpo)) erros.push([campo, "Informe um CPF válido."]);
    } else if (limpo.length === 14) {
        if (!cnpjValido(limpo)) erros.push([campo, "Informe um CNPJ válido."]);
    } else {
        erros.push([campo, "Informe um CPF (11 dígitos) ou um CNPJ (14 caracteres)."]);
    }
}

function validarTelefoneCampo(campo, erros, opcional) {
    const digitos = somenteDigitos(campo.value);
    if (!digitos) {
        if (!opcional) erros.push([campo, "Informe o telefone."]);
    } else if (digitos.length < 10) {
        erros.push([campo, "Informe o telefone com DDD."]);
    }
}

function validarObrigatorio(campo, mensagem, erros) {
    if (!campo.value.trim()) erros.push([campo, mensagem]);
}

// A senha aceita acentos e qualquer caractere; só o tamanho é conferido.
function validarSenhaNova(campo, erros) {
    const tamanho = campo.value.length;
    if (!tamanho) erros.push([campo, "Informe a senha."]);
    else if (tamanho < SENHA_MINIMO || tamanho > SENHA_MAXIMO) {
        erros.push([campo, `A senha deve ter de ${SENHA_MINIMO} a ${SENHA_MAXIMO} caracteres.`]);
    }
}

function validarConfirmacao(senha, confirmacao, erros) {
    if (senha.value && confirmacao.value !== senha.value) erros.push([confirmacao, "As senhas não conferem."]);
}

function validarSenhaInformada(campo, erros, mensagem) {
    if (!campo.value) erros.push([campo, mensagem || "Informe a senha."]);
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

/* ============================================================
   AVISOS, DIÁLOGOS E ABAS
   ============================================================ */
function icone(nome) {
    const modelo = $("icones").content.querySelector(`[data-icone="${nome}"]`);
    return modelo ? modelo.cloneNode(true) : criar("span");
}

function avisar(mensagem, tipo = "sucesso") {
    // A sessão expirada já é explicada na tela de login; não repete o aviso.
    if (tipo === "erro" && String(mensagem).includes(MENSAGEM_SESSAO_EXPIRADA)) return;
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
    const titulo = perfilAtual() ? document.querySelector(".tela:not([hidden]) h1") : null;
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
            // A senha provisória só aparece uma vez: o diálogo fecha apenas pelo botão.
            if (dialogoOcupado(dialogo) || dialogo.id === "dialogo-senha-provisoria") evento.preventDefault();
        });
        dialogo.addEventListener("close", () => restaurarFoco(dialogo));
        dialogo.querySelectorAll("[data-fechar]").forEach((botao) => {
            botao.addEventListener("click", () => {
                if (!dialogoOcupado(dialogo)) fecharDialogo(dialogo);
            });
        });
    });
}

function selecionarAba(lista, valor) {
    [...lista.querySelectorAll('[role="tab"]')].forEach((aba) => {
        const ativa = aba.dataset.valor === valor;
        aba.setAttribute("aria-selected", String(ativa));
        aba.tabIndex = ativa ? 0 : -1;
    });
}

function configurarAbas(lista, aoMudar) {
    const abas = () => [...lista.querySelectorAll('[role="tab"]')];
    const selecionar = (aba, focar) => {
        selecionarAba(lista, aba.dataset.valor);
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

/* ============================================================
   TABELAS E ETIQUETAS
   ============================================================ */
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

function marcadorSituacao(situacao) {
    const marcador = criar("span", "status", NOMES_SITUACAO[situacao] || situacao || "—");
    marcador.dataset.status = situacao || "";
    return marcador;
}

function indiceCategoria(valor) {
    return CATEGORIAS.findIndex((categoria) => categoria.valor === valor);
}

function nomeCategoria(valor) {
    const indice = indiceCategoria(valor);
    return indice >= 0 ? CATEGORIAS[indice].nome : "—";
}

function chipCategoria(valor, simples) {
    const chip = criar("span", simples ? "categoria categoria-simples" : "categoria", nomeCategoria(valor));
    const indice = indiceCategoria(valor);
    if (indice >= 0) chip.dataset.cat = String(indice);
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

function montarFiltroSituacao(id, chave, aoMudar) {
    const grupo = $(id);
    grupo.replaceChildren(
        ...Object.entries(SITUACOES).map(([valor, rotulo]) => {
            const chip = criar("button", "chip");
            chip.type = "button";
            chip.dataset.valor = valor;
            chip.dataset.status = valor;
            chip.setAttribute("aria-pressed", String(estado.filtros[chave] === valor));
            chip.append(criar("span", "chip-rotulo", rotulo), criar("span", "chip-contagem"));
            return chip;
        })
    );
    grupo.addEventListener("click", (evento) => {
        const chip = evento.target.closest(".chip");
        if (!chip) return;
        estado.filtros[chave] = chip.dataset.valor;
        aoMudar();
    });
}

function atualizarFiltroSituacao(id, chave, contagens) {
    $(id).querySelectorAll(".chip").forEach((chip) => {
        const valor = chip.dataset.valor;
        chip.setAttribute("aria-pressed", String(estado.filtros[chave] === valor));
        chip.querySelector(".chip-contagem").textContent = estado.carregando ? "" : formatarQuantidade(contagens[valor] || 0);
    });
}

/* ============================================================
   SESSÃO E PERFIL
   ============================================================ */
function perfilAtual() {
    if (estado.usuario) return "funcionario";
    if (estado.cliente) return "cliente";
    return null;
}

function ehAdmin() {
    return Boolean(estado.usuario && estado.usuario.perfil === "ADMINISTRADOR");
}

function tipoRotaCliente() {
    return estado.cliente && estado.cliente.tipo === "JURIDICA" ? "juridica" : "fisica";
}

function rotaContaCliente() {
    return `/pessoas/${tipoRotaCliente()}/${estado.cliente.id}`;
}

// Os ids de funcionário e de cliente vêm de tabelas diferentes e podem coincidir:
// a sessão sempre guarda o tipo de quem está logado junto com o token.
function salvarSessao() {
    if (estado.token && estado.usuario) {
        gravarArmazenado("sessao", CHAVE_SESSAO, JSON.stringify({ tipo: "funcionario", usuario: estado.usuario, token: estado.token }));
    } else if (estado.token && estado.cliente) {
        gravarArmazenado("sessao", CHAVE_SESSAO, JSON.stringify({ tipo: "cliente", cliente: estado.cliente, token: estado.token }));
    } else {
        removerArmazenado("sessao", CHAVE_SESSAO);
    }
}

function lerSessaoSalva() {
    removerArmazenado("sessao", CHAVE_USUARIO_ANTIGA);
    const texto = lerArmazenado("sessao", CHAVE_SESSAO);
    if (!texto) return null;
    try {
        const sessao = JSON.parse(texto);
        if (!sessao || typeof sessao.token !== "string" || !sessao.token) return null;
        if (sessao.tipo !== "funcionario" && sessao.tipo !== "cliente") return null;
        const pessoa = sessao.tipo === "funcionario" ? sessao.usuario : sessao.cliente;
        return pessoa && pessoa.id !== undefined && pessoa.id !== null ? sessao : null;
    } catch (erro) {
        return null;
    }
}

// O token não fica no objeto da pessoa: é guardado à parte, em estado.token.
function semToken(dados) {
    const { token, ...resto } = dados || {};
    return resto;
}

/* ============================================================
   DADOS
   ============================================================ */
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

function nomePonto(id) {
    if (id === null || id === undefined) return "—";
    const ponto = estado.mapas.pontos.get(id);
    return ponto ? ponto.nome : `Ponto nº ${id}`;
}

function textoAtendimento(tipo, pedido) {
    if (pedido.usuarioId === null || pedido.usuarioId === undefined) {
        return tipo === "coleta" ? "Aguardando atendimento" : "—";
    }
    return nomeUsuario(pedido.usuarioId);
}

function atualizarMapas() {
    const { dados } = estado;
    const pessoas = new Map();
    [...dados.fisicas, ...dados.fisicasInativas].forEach((pessoa) => {
        pessoas.set(pessoa.id, { nome: pessoa.nome, tipo: "fisica", documento: formatarCpf(pessoa.cpf) });
    });
    [...dados.juridicas, ...dados.juridicasInativas].forEach((pessoa) => {
        pessoas.set(pessoa.id, { nome: pessoa.nome, tipo: "juridica", documento: formatarCnpj(pessoa.cnpj) });
    });
    estado.mapas.pessoas = pessoas;
    estado.mapas.residuos = new Map([...dados.residuos, ...dados.residuosInativos].map((residuo) => [residuo.id, residuo]));
    estado.mapas.usuarios = new Map([...dados.usuarios, ...dados.usuariosInativos].map((usuario) => [usuario.id, usuario]));
    estado.mapas.pontos = new Map([...dados.pontos, ...dados.pontosInativos].map((ponto) => [ponto.id, ponto]));
}

function substituirNoCache(chave, item) {
    if (!item || item.id === undefined || item.id === null) return false;
    const lista = estado.dados[chave];
    const indice = lista.findIndex((atual) => atual.id === item.id);
    if (indice >= 0) lista[indice] = item;
    else lista.push(item);
    return true;
}

function obterFonte(chave) {
    const fonte = FONTES[chave];
    return typeof fonte === "function" ? fonte() : api.obter(fonte);
}

async function buscarDados(chaves) {
    const perfil = perfilAtual();
    if (!perfil) return;
    const resultados = await Promise.all(
        chaves.map((chave) =>
            obterFonte(chave).then(
                (valor) => ({ chave, valor }),
                (erro) => ({ chave, erro })
            )
        )
    );
    if (perfilAtual() !== perfil) return;
    let falha = null;
    resultados.forEach((resultado) => {
        if (resultado.erro) {
            if (!falha) falha = resultado.erro;
            return;
        }
        if (FONTES_OBJETO.has(resultado.chave)) estado.dados[resultado.chave] = resultado.valor || null;
        else estado.dados[resultado.chave] = Array.isArray(resultado.valor) ? resultado.valor : [];
    });
    if (falha) avisar(`Não foi possível carregar todos os dados. ${mensagemErro(falha)}`, "erro");
}

async function carregar(chaves) {
    await buscarDados(chaves);
    renderizarTudo();
}

async function carregarTudo() {
    const perfil = perfilAtual();
    if (!perfil) return;
    estado.carregando = true;
    renderizarTudo();
    await buscarDados(fontesDoPerfil());
    estado.carregando = false;
    renderizarTudo();
}

function renderizarTudo() {
    atualizarMapas();
    const perfil = perfilAtual();
    if (perfil === "funcionario") {
        renderizarPainel();
        renderizarResiduos();
        renderizarBaixas();
        renderizarPessoas();
        renderizarPontos();
        renderizarPedidos("coleta");
        renderizarUsuarios();
    } else if (perfil === "cliente") {
        renderizarInicio();
        renderizarPontos();
        renderizarMeus();
        renderizarConta();
    }
}

/* ============================================================
   CONFIRMAÇÕES E AUTORIZAÇÃO DO ADMINISTRADOR
   ============================================================ */
function confirmar(configuracao) {
    const form = $("form-confirmar");
    limparErros(form);
    const perigo = configuracao.perigo !== false;
    $("dialogo-confirmar").classList.toggle("dialogo-perigo", perigo);
    $("confirmar-acao").className = `botao ${perigo ? "botao-perigo" : "botao-primario"}`;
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

function confirmarSituacao({ entidade, nome, rota, id, ativar, mensagem, aviso, chaves, origem }) {
    confirmar({
        titulo: `${ativar ? "Reativar" : "Inativar"} ${entidade}`,
        mensagem,
        rotulo: ativar ? "Reativar" : "Inativar",
        carregando: ativar ? "Reativando…" : "Inativando…",
        perigo: !ativar,
        origem,
        acao: () => api.alterar(`${rota}/${id}/${ativar ? "reativar" : "inativar"}`),
        depois: async () => {
            avisar(aviso || `${nome}: cadastro ${ativar ? "reativado" : "inativado"}.`);
            await carregar(chaves);
        }
    });
}

// Alterar perfil: só o administrador chega aqui, e quem autoriza é o token (sem CPF e senha no corpo).
function escolherPerfil(configuracao) {
    const form = $("form-admin");
    form.reset();
    limparErros(form);
    $("titulo-dialogo-admin").textContent = configuracao.titulo;
    $("mensagem-admin").textContent = configuracao.mensagem;
    $("admin-confirmar").textContent = configuracao.rotulo;
    preencherOpcoes($("admin-perfil"), Object.entries(PERFIS), configuracao.sugerido);
    estado.autorizacao = configuracao;
    abrirDialogo($("dialogo-admin"), configuracao.origem);
}

async function executarAutorizacao(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const configuracao = estado.autorizacao;
    if (!configuracao) return;
    const perfil = $("admin-perfil");
    const erros = [];
    if (perfil.value === configuracao.atual) erros.push([perfil, "Escolha um perfil diferente do atual."]);
    if (reportarErros(erros)) return;
    const sucesso = await enviar(form, configuracao.carregando, () => configuracao.acao(perfil.value));
    if (!sucesso) return;
    estado.autorizacao = null;
    fecharDialogo($("dialogo-admin"));
    await configuracao.depois();
}

/* ============================================================
   PAINEL (funcionário)
   ============================================================ */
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

function renderizarIndicadores(id, indicadores) {
    $(id).replaceChildren(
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

// Resíduos inativos mantêm o estoque, então entram nas somas do painel.
function todosResiduos() {
    return [...estado.dados.residuos, ...estado.dados.residuosInativos];
}

function renderizarIndicadoresPainel() {
    const { residuos, residuosInativos, fisicas, juridicas, coleta } = estado.dados;
    const todos = todosResiduos();
    const comEstoque = todos.filter((residuo) => Number(residuo.quantidade) > 0).length;
    renderizarIndicadores("painel-indicadores", [
        { rotulo: "Itens em estoque", valor: somaEstoque(todos), cat: "4", detalhe: [formatarQuantidade(comEstoque), comEstoque === 1 ? "resíduo com saldo" : "resíduos com saldo"] },
        { rotulo: "Resíduos ativos", valor: residuos.length, cat: "0", detalhe: [formatarQuantidade(residuosInativos.length), residuosInativos.length === 1 ? "inativo" : "inativos"] },
        { rotulo: "Pessoas ativas", valor: fisicas.length + juridicas.length, cat: "1", detalhe: [null, `${plural(fisicas.length, "física", "físicas")} · ${plural(juridicas.length, "jurídica", "jurídicas")}`] },
        { rotulo: "Pedidos de coleta", valor: coleta.length, status: "PENDENTE", detalhe: [formatarQuantidade(contarStatus(coleta, "PENDENTE", "AGENDADO")), "em aberto"] }
    ]);
}

function primeiroNome(nome, padrao) {
    return String(nome || "").trim().split(/\s+/)[0] || padrao;
}

function renderizarSaudacao() {
    if (!estado.usuario) return;
    const hoje = new Intl.DateTimeFormat("pt-BR", { weekday: "long", day: "numeric", month: "long" }).format(new Date());
    $("painel-saudacao").textContent = `Olá, ${primeiroNome(estado.usuario.nome, "operador")}. Este é o resumo de ${hoje}.`;
}

function linhaMaiorEstoque(residuo) {
    const linha = criar("tr");
    const nome = criar("td");
    const textos = criar("div", "pessoa-textos");
    textos.append(criar("span", "linha-principal", residuo.nome));
    const categoria = chipCategoria(residuo.categoria, true);
    categoria.classList.add("linha-secundaria");
    textos.append(categoria);
    nome.append(textos);
    linha.append(nome, celula(formatarQuantidade(residuo.quantidade), "num forte"));
    return linha;
}

function renderizarMaiores() {
    const maiores = todosResiduos()
        .filter((residuo) => Number(residuo.quantidade) > 0)
        .sort((a, b) => Number(b.quantidade) - Number(a.quantidade))
        .slice(0, 5);
    preencherTabela($("painel-maiores"), 2, maiores, linhaMaiorEstoque, "Nenhum resíduo com saldo em estoque.");
}

function renderizarPainel() {
    renderizarSaudacao();
    renderizarIndicadoresPainel();
    renderizarMaiores();
    const residuos = todosResiduos();
    const totalItens = somaEstoque(residuos);
    renderizarResumo(
        "painel-estoque",
        CATEGORIAS.map((categoria, indice) => {
            const daCategoria = residuos.filter((residuo) => residuo.categoria === categoria.valor);
            const itens = somaEstoque(daCategoria);
            return [
                chipCategoria(categoria.valor, true),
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

}

/* ============================================================
   RESÍDUOS (funcionário)
   ============================================================ */
function montarAbasResiduos() {
    const lista = $("abas-residuos");
    const opcoes = [["todas", "Todas", -1], ...CATEGORIAS.map((categoria, indice) => [categoria.valor, categoria.nome, indice])];
    lista.replaceChildren(
        ...opcoes.map(([valor, rotulo, indiceCor], indice) => {
            const aba = criar("button", "aba");
            if (indiceCor >= 0) {
                const ponto = criar("span", "aba-ponto");
                ponto.dataset.cat = String(indiceCor);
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

function residuosDaSituacao() {
    return estado.filtros.situacaoResiduos === "INATIVO" ? estado.dados.residuosInativos : estado.dados.residuos;
}

function confirmarSituacaoResiduo(residuo, ativar, origem) {
    confirmarSituacao({
        entidade: "resíduo",
        nome: residuo.nome,
        rota: "/residuos",
        id: residuo.id,
        ativar,
        origem,
        chaves: ["residuos", "residuosInativos"],
        mensagem: ativar
            ? `${residuo.nome} volta a aceitar pedidos novos.`
            : `${residuo.nome} deixa de aceitar pedidos novos. O estoque atual é mantido e o resíduo pode ser reativado depois.`,
        aviso: ativar ? "Resíduo reativado." : "Resíduo inativado."
    });
}

function linhaResiduo(residuo) {
    const ativo = estado.filtros.situacaoResiduos === "ATIVO";
    const linha = criar("tr");
    const acoes = ativo
        ? [
            botaoAcao("Editar", `Editar resíduo ${residuo.nome}`, (evento) => abrirResiduo(residuo, evento.currentTarget)),
            botaoAcao("Inativar", `Inativar resíduo ${residuo.nome}`, (evento) => confirmarSituacaoResiduo(residuo, false, evento.currentTarget))
        ]
        : [botaoAcao("Reativar", `Reativar resíduo ${residuo.nome}`, (evento) => confirmarSituacaoResiduo(residuo, true, evento.currentTarget))];
    // Funcionário e administrador solicitam baixa, só em resíduo ativo (a API recusa os inativos).
    if (ativo) {
        const semSaldo = Number(residuo.quantidade) <= 0;
        const baixar = botaoAcao("Solicitar baixa", semSaldo ? `Resíduo ${residuo.nome} sem estoque para baixa` : `Solicitar baixa no estoque de ${residuo.nome}`, (evento) => abrirBaixa(residuo, evento.currentTarget));
        baixar.disabled = semSaldo;
        acoes.unshift(baixar);
    }
    linha.append(
        celula(`#${residuo.id}`, "num codigo"),
        celula(residuo.nome, "forte"),
        celula(chipCategoria(residuo.categoria)),
        celula(formatarQuantidade(residuo.quantidade), Number(residuo.quantidade) > 0 ? "num forte" : "num zerado"),
        celulaAcoes(acoes)
    );
    return linha;
}

function renderizarResiduos() {
    const { categoria, residuo, situacaoResiduos } = estado.filtros;
    const termo = normalizar(residuo);
    const base = residuosDaSituacao();
    const itens = base
        .filter((item) => categoria === "todas" || item.categoria === categoria)
        .filter((item) => !termo || normalizar(item.nome).includes(termo))
        .sort(porNome);
    let vazio = "Nenhum resíduo encontrado.";
    if (!base.length) vazio = situacaoResiduos === "INATIVO" ? "Nenhum resíduo inativo." : "Nenhum resíduo cadastrado.";
    preencherTabela($("lista-residuos"), 5, itens, linhaResiduo, vazio);
    atualizarContagem("contagem-residuos", itens.length, "resíduo", "resíduos");
    $("abas-residuos").querySelectorAll("[data-contagem]").forEach((elemento) => {
        const valor = elemento.dataset.contagem;
        const quantidade = valor === "todas" ? base.length : base.filter((item) => item.categoria === valor).length;
        elemento.textContent = estado.carregando ? "" : formatarQuantidade(quantidade);
    });
    atualizarFiltroSituacao("filtro-situacao-residuos", "situacaoResiduos", {
        ATIVO: estado.dados.residuos.length,
        INATIVO: estado.dados.residuosInativos.length
    });
}

function abrirResiduo(residuo, origem) {
    const form = $("form-residuo");
    form.reset();
    limparErros(form);
    estado.edicao.residuo = residuo || null;
    $("titulo-dialogo-residuo").textContent = residuo ? "Editar resíduo" : "Novo resíduo";
    $("residuo-nome").value = residuo ? residuo.nome || "" : "";
    const filtro = estado.filtros.categoria;
    $("residuo-categoria").value = residuo ? residuo.categoria || "" : filtro === "todas" ? "" : filtro;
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
    if (!categoria.value) erros.push([categoria, "Selecione a categoria."]);
    if (reportarErros(erros)) return;
    const corpo = { nome: nome.value.trim(), categoria: categoria.value };
    const sucesso = await enviar(form, "Salvando…", async () => {
        const salvo = editando ? await api.atualizar(`/residuos/${editando.id}`, corpo) : await api.criar("/residuos", corpo);
        if (!substituirNoCache("residuos", salvo)) await buscarDados(["residuos"]);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-residuo"));
    avisar(editando ? "Resíduo atualizado." : "Resíduo cadastrado.");
    renderizarTudo();
}

function configurarResiduos() {
    montarAbasResiduos();
    montarFiltroSituacao("filtro-situacao-residuos", "situacaoResiduos", renderizarResiduos);
    preencherOpcoes($("residuo-categoria"), [["", "Selecione a categoria"], ...CATEGORIAS.map((categoria) => [categoria.valor, categoria.nome])], "");
    $("busca-residuos").addEventListener("input", (evento) => {
        estado.filtros.residuo = evento.target.value;
        renderizarResiduos();
    });
    $("novo-residuo").addEventListener("click", (evento) => abrirResiduo(null, evento.currentTarget));
    $("form-residuo").addEventListener("submit", salvarResiduo);
    $("baixa-observacao").addEventListener("input", atualizarContadorObservacao);
    $("form-baixa").addEventListener("submit", salvarBaixa);
    montarFiltroStatus("baixas", "baixa", renderizarBaixas);
    $("filtro-residuo-baixas").addEventListener("change", (evento) => {
        estado.filtros.baixas.residuoId = evento.target.value;
        carregar(["baixas"]);
    });
}

/* ============================================================
   BAIXA DE ESTOQUE: funcionário e administrador solicitam;
   só o administrador aprova, remove ou cancela
   ============================================================ */
const OBSERVACAO_BAIXA_MAXIMO = 255;
const CHAVES_BAIXA = ["residuos", "residuosInativos", "baixas"];

function atualizarContadorObservacao() {
    const tamanho = $("baixa-observacao").value.length;
    $("baixa-observacao-contador").textContent = `${formatarQuantidade(tamanho)} de ${OBSERVACAO_BAIXA_MAXIMO} caracteres`;
}

// Sem "baixa": solicitação nova; com "baixa": edição de uma pendente.
function abrirBaixa(residuo, origem, baixa) {
    const form = $("form-baixa");
    form.reset();
    limparErros(form);
    estado.edicao.baixa = { residuo, baixa: baixa || null };
    $("titulo-dialogo-baixa").textContent = baixa ? `Editar baixa nº ${baixa.id}` : "Solicitar baixa de estoque";
    $("baixa-salvar").textContent = baixa ? "Salvar" : "Solicitar baixa";
    $("baixa-residuo").value = residuo.nome;
    $("baixa-estoque-atual").value = formatarQuantidade(residuo.quantidade);
    $("baixa-quantidade").value = baixa ? String(baixa.quantidade) : "";
    $("baixa-observacao").value = baixa ? baixa.observacao || "" : "";
    atualizarContadorObservacao();
    abrirDialogo($("dialogo-baixa"), origem);
}

function abrirEdicaoBaixa(baixa, origem) {
    const residuo = estado.mapas.residuos.get(baixa.residuoId) || { id: baixa.residuoId, nome: nomeResiduo(baixa.residuoId), quantidade: 0 };
    abrirBaixa(residuo, origem, baixa);
}

async function salvarBaixa(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const edicao = estado.edicao.baixa;
    if (!edicao) return;
    const { residuo, baixa: editando } = edicao;
    const campoQuantidade = $("baixa-quantidade");
    const campoObservacao = $("baixa-observacao");
    const erros = [];
    const quantidade = Number(campoQuantidade.value);
    if (!campoQuantidade.value || !Number.isInteger(quantidade) || quantidade <= 0) {
        erros.push([campoQuantidade, "Informe um número inteiro maior que zero."]);
    } else if (quantidade > Number(residuo.quantidade)) {
        erros.push([campoQuantidade, `A quantidade não pode passar do estoque atual (${formatarQuantidade(residuo.quantidade)}).`]);
    }
    const observacao = campoObservacao.value.trim();
    if (!observacao) erros.push([campoObservacao, "Informe a observação."]);
    else if (observacao.length > OBSERVACAO_BAIXA_MAXIMO) erros.push([campoObservacao, `Use no máximo ${OBSERVACAO_BAIXA_MAXIMO} caracteres.`]);
    if (reportarErros(erros)) return;
    const corpo = { quantidade, observacao };
    let baixa = null;
    const sucesso = await enviar(form, editando ? "Salvando…" : "Solicitando…", async () => {
        baixa = editando
            ? await api.atualizar(`/baixas-estoque/${editando.id}`, corpo)
            : await api.criar(`/residuos/${residuo.id}/baixas-estoque`, corpo);
        await buscarDados(CHAVES_BAIXA);
    });
    if (!sucesso) return;
    estado.edicao.baixa = null;
    fecharDialogo($("dialogo-baixa"));
    if (editando) avisar(`Baixa nº ${baixa.id} atualizada.`);
    else avisar(`Baixa de ${formatarQuantidade(baixa.quantidade)} em ${nomeResiduo(baixa.residuoId)} solicitada. O estoque só diminui depois da aprovação do administrador.`);
    renderizarTudo();
}

// Só a pendente é editável: o funcionário edita as que solicitou, o administrador edita todas.
function podeEditarBaixa(baixa) {
    if (baixa.status !== "PENDENTE") return false;
    return ehAdmin() || Boolean(estado.usuario && baixa.criadaPorId === estado.usuario.id);
}

function confirmarAprovacaoBaixa(baixa, origem) {
    confirmar({
        titulo: "Aprovar baixa",
        mensagem: `${formatarQuantidade(baixa.quantidade)} de ${nomeResiduo(baixa.residuoId)} sairão do estoque agora. Se o saldo atual não for suficiente, a aprovação é recusada.`,
        rotulo: "Aprovar",
        carregando: "Aprovando…",
        perigo: false,
        origem,
        acao: () => api.criar(`/baixas-estoque/${baixa.id}/aprovar`),
        depois: async () => {
            avisar(`Baixa nº ${baixa.id} aprovada. O estoque de ${nomeResiduo(baixa.residuoId)} foi atualizado.`);
            await carregar(CHAVES_BAIXA);
        }
    });
}

function confirmarRemocaoBaixa(baixa, origem) {
    confirmar({
        titulo: "Remover baixa",
        mensagem: `A solicitação nº ${baixa.id} (${formatarQuantidade(baixa.quantidade)} de ${nomeResiduo(baixa.residuoId)}) será apagada definitivamente e não aparecerá mais no histórico. O estoque não muda.`,
        rotulo: "Remover",
        carregando: "Removendo…",
        origem,
        acao: () => api.excluir(`/baixas-estoque/${baixa.id}`),
        depois: async () => {
            avisar(`Baixa nº ${baixa.id} removida.`);
            await carregar(CHAVES_BAIXA);
        }
    });
}

function confirmarCancelamentoBaixa(baixa, origem) {
    confirmar({
        titulo: "Cancelar baixa",
        mensagem: `${formatarQuantidade(baixa.quantidade)} de ${nomeResiduo(baixa.residuoId)} voltarão ao estoque. A baixa continua no histórico como cancelada e não pode ser reaprovada.`,
        rotulo: "Cancelar baixa",
        carregando: "Cancelando…",
        origem,
        acao: () => api.criar(`/baixas-estoque/${baixa.id}/cancelar`),
        depois: async () => {
            avisar(`Baixa nº ${baixa.id} cancelada. A quantidade voltou ao estoque.`);
            await carregar(CHAVES_BAIXA);
        }
    });
}

function acoesBaixa(baixa) {
    const acoes = [];
    if (podeEditarBaixa(baixa)) {
        acoes.push(botaoAcao("Editar", `Editar baixa nº ${baixa.id}`, (evento) => abrirEdicaoBaixa(baixa, evento.currentTarget)));
    }
    if (!ehAdmin()) return acoes;
    const proximos = TRANSICOES.baixa[baixa.status] || [];
    if (proximos.includes("APROVADO")) {
        acoes.push(botaoAcao("Aprovar", `Aprovar baixa nº ${baixa.id}`, (evento) => confirmarAprovacaoBaixa(baixa, evento.currentTarget)));
    }
    // Remover é exclusão física e só vale para a pendente; não é uma transição de status.
    if (baixa.status === "PENDENTE") {
        acoes.push(botaoAcao("Remover", `Remover baixa nº ${baixa.id}`, (evento) => confirmarRemocaoBaixa(baixa, evento.currentTarget)));
    }
    if (proximos.includes("CANCELADO")) {
        acoes.push(botaoAcao("Cancelar", `Cancelar baixa nº ${baixa.id}`, (evento) => confirmarCancelamentoBaixa(baixa, evento.currentTarget)));
    }
    return acoes;
}

function linhaBaixa(baixa) {
    const linha = criar("tr");
    linha.append(
        celula(formatarDataHora(baixa.dataCriacao), "nowrap"),
        celula(nomeResiduo(baixa.residuoId), "forte"),
        celula(formatarQuantidade(baixa.quantidade), "num forte"),
        celula(baixa.observacao),
        celula(marcadorStatus("baixa", baixa.status)),
        celula(nomeUsuario(baixa.criadaPorId), "secundario"),
        celulaAcoes(acoesBaixa(baixa))
    );
    return linha;
}

// O filtro de resíduo vai para a API (residuoId); o de status é feito aqui para os chips manterem as contagens.
function rotaBaixas() {
    const residuoId = estado.filtros.baixas.residuoId;
    return residuoId ? `/baixas-estoque?residuoId=${encodeURIComponent(residuoId)}` : "/baixas-estoque";
}

function preencherFiltroResiduoBaixas() {
    const select = $("filtro-residuo-baixas");
    select.replaceChildren(new Option("Todos os resíduos", ""));
    [...estado.dados.residuos].sort(porNome).forEach((residuo) => select.append(new Option(residuo.nome, String(residuo.id))));
    [...estado.dados.residuosInativos].sort(porNome).forEach((residuo) => select.append(new Option(`${residuo.nome} (inativo)`, String(residuo.id))));
    garantirOpcao(select, estado.filtros.baixas.residuoId, `Resíduo nº ${estado.filtros.baixas.residuoId}`);
}

function renderizarBaixas() {
    const filtro = estado.filtros.baixas;
    const todas = estado.dados.baixas;
    const itens = todas.filter((baixa) => !filtro.status || baixa.status === filtro.status);
    const vazio = filtro.status || filtro.residuoId ? "Nenhuma baixa com esse filtro." : "Nenhuma baixa registrada.";
    preencherFiltroResiduoBaixas();
    preencherTabela($("lista-baixas"), 7, itens, linhaBaixa, vazio);
    atualizarContagem("contagem-baixas", itens.length, "baixa", "baixas");
    atualizarFiltroStatus("baixas", todas);
}

/* ============================================================
   PESSOAS (funcionário): listar, inativar, reativar, anonimizar,
   e cadastrar pessoa jurídica com senha provisória
   ============================================================ */
const CHAVES_PESSOAS = {
    fisica: { ATIVO: "fisicas", INATIVO: "fisicasInativas" },
    juridica: { ATIVO: "juridicas", INATIVO: "juridicasInativas" }
};

function chavePessoas(tipo, situacao) {
    return CHAVES_PESSOAS[tipo][situacao === "INATIVO" ? "INATIVO" : "ATIVO"];
}

function textoBuscaPessoa(pessoa, tipo) {
    const documento = tipo === "fisica" ? pessoa.cpf : pessoa.cnpj;
    const formatado = tipo === "fisica" ? formatarCpf(documento) : formatarCnpj(documento);
    return [pessoa.nome, pessoa.razaoSocial, documento, formatado, pessoa.telefone].filter(Boolean).join(" ");
}

function confirmarSituacaoPessoa(tipo, pessoa, ativar, origem) {
    const fisica = tipo === "fisica";
    confirmarSituacao({
        entidade: fisica ? "pessoa física" : "pessoa jurídica",
        nome: pessoa.nome,
        rota: `/pessoas/${tipo}`,
        id: pessoa.id,
        ativar,
        origem,
        chaves: fisica ? ["fisicas", "fisicasInativas"] : ["juridicas", "juridicasInativas"],
        mensagem: ativar
            ? `${pessoa.nome} volta a poder entrar na área do cliente e ser usada em pedidos novos.`
            : `${pessoa.nome} não poderá entrar na área do cliente nem ser usada em pedidos novos. Os pedidos existentes continuam valendo, e o cadastro pode ser reativado depois.`,
        aviso: ativar ? "Cadastro reativado." : "Cadastro inativado."
    });
}

// Somente administrador; a rota não tem corpo.
function confirmarAnonimizarPessoa(pessoa, origem) {
    confirmar({
        titulo: "Anonimizar pessoa física",
        mensagem: `Os dados pessoais de ${pessoa.nome} serão apagados e o cadastro não poderá mais ser usado nem reativado. Esta ação não pode ser desfeita.`,
        rotulo: "Anonimizar",
        carregando: "Anonimizando…",
        origem,
        acao: () => api.criar(`/pessoas/fisica/${pessoa.id}/anonimizar`),
        depois: async () => {
            avisar("Cadastro anonimizado.");
            await carregar(["fisicas", "fisicasInativas", "coleta"]);
        }
    });
}

// Somente administrador: gera uma senha provisória nova para a empresa; a antiga deixa de valer.
function confirmarRedefinirSenhaEmpresa(pessoa, origem) {
    let resposta = null;
    confirmar({
        titulo: "Redefinir senha da empresa",
        mensagem: `Será gerada uma nova senha provisória para ${pessoa.nome}. A senha atual deixa de valer imediatamente, e a nova aparece uma única vez.`,
        rotulo: "Redefinir senha",
        carregando: "Redefinindo…",
        perigo: false,
        origem,
        acao: async () => {
            resposta = await api.criar(`/pessoas/juridica/${pessoa.id}/redefinir-senha`);
            if (!resposta || !resposta.senhaProvisoria) throw new ErroApi(500, "");
        },
        depois: async () => {
            mostrarSenhaProvisoria(pessoa, resposta.senhaProvisoria, origem, "redefinida");
        }
    });
}

function acoesPessoa(tipo, pessoa) {
    const ativo = estado.filtros.situacaoPessoas === "ATIVO";
    const acoes = [
        ativo
            ? botaoAcao("Inativar", `Inativar ${pessoa.nome}`, (evento) => confirmarSituacaoPessoa(tipo, pessoa, false, evento.currentTarget))
            : botaoAcao("Reativar", `Reativar ${pessoa.nome}`, (evento) => confirmarSituacaoPessoa(tipo, pessoa, true, evento.currentTarget))
    ];
    // A API recusa (409) redefinir a senha de um cadastro inativo.
    if (tipo === "juridica" && ativo && ehAdmin()) {
        acoes.unshift(botaoAcao("Redefinir senha", `Redefinir a senha de ${pessoa.nome}`, (evento) => confirmarRedefinirSenhaEmpresa(pessoa, evento.currentTarget)));
    }
    if (tipo === "fisica" && ehAdmin()) {
        acoes.push(botaoAcao("Anonimizar", `Anonimizar ${pessoa.nome}`, (evento) => confirmarAnonimizarPessoa(pessoa, evento.currentTarget)));
    }
    return celulaAcoes(acoes);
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
        acoesPessoa("fisica", pessoa)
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
        acoesPessoa("juridica", pessoa)
    );
    return linha;
}

function renderizarPessoas() {
    const { tipoPessoa: tipo, situacaoPessoas: situacao } = estado.filtros;
    const fisica = tipo === "fisica";
    const inativas = situacao === "INATIVO";
    const termo = normalizar(estado.filtros.pessoa);
    const todas = estado.dados[chavePessoas(tipo, situacao)];
    const itens = todas.filter((pessoa) => !termo || normalizar(textoBuscaPessoa(pessoa, tipo)).includes(termo)).sort(porNome);
    let vazio = "Nenhuma pessoa encontrada.";
    if (!todas.length) {
        if (inativas) vazio = fisica ? "Nenhuma pessoa física inativa." : "Nenhuma pessoa jurídica inativa.";
        else vazio = fisica ? "Nenhuma pessoa física cadastrada." : "Nenhuma pessoa jurídica cadastrada.";
    }
    $("tabela-fisica").hidden = !fisica;
    $("tabela-juridica").hidden = fisica;
    preencherTabela($(fisica ? "lista-fisica" : "lista-juridica"), 7, itens, fisica ? linhaFisica : linhaJuridica, vazio);
    atualizarContagem("contagem-pessoas", itens.length, "pessoa", "pessoas");
    $("nova-pessoa").hidden = fisica;
    $("pessoas-descricao").textContent = fisica
        ? "Pessoas físicas se cadastram sozinhas pela área do cliente. Aqui você consulta, inativa e reativa os cadastros."
        : "Empresas são cadastradas pela equipe e recebem uma senha provisória para acessar a área do cliente.";
    $("contagem-aba-fisica").textContent = estado.carregando ? "" : formatarQuantidade(estado.dados[chavePessoas("fisica", situacao)].length);
    $("contagem-aba-juridica").textContent = estado.carregando ? "" : formatarQuantidade(estado.dados[chavePessoas("juridica", situacao)].length);
    atualizarFiltroSituacao("filtro-situacao-pessoas", "situacaoPessoas", {
        ATIVO: estado.dados[chavePessoas(tipo, "ATIVO")].length,
        INATIVO: estado.dados[chavePessoas(tipo, "INATIVO")].length
    });
}

// O diálogo de pessoa serve a dois fluxos: "empresa" (funcionário cadastra PJ)
// e "cliente" (o próprio cliente edita os dados, PF ou PJ).
function prepararDialogoPessoa(modo, tipo, pessoa) {
    const form = $("form-pessoa");
    form.reset();
    limparErros(form);
    estado.edicao.pessoa = { modo, tipo, pessoa: pessoa || null };
    const fisica = tipo === "fisica";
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
    const nota = $("pessoa-nota");
    if (modo === "empresa") {
        $("titulo-dialogo-pessoa").textContent = "Nova pessoa jurídica";
        nota.textContent = "Ao salvar, a empresa recebe uma senha provisória de acesso à área do cliente, exibida uma única vez.";
    } else {
        $("titulo-dialogo-pessoa").textContent = "Editar meus dados";
        nota.textContent = "Para trocar a senha, use o botão Trocar senha em Minha conta.";
    }
    nota.hidden = false;
}

function abrirNovaEmpresa(origem) {
    prepararDialogoPessoa("empresa", "juridica", null);
    abrirDialogo($("dialogo-pessoa"), origem);
}

function validarPessoa(tipo) {
    const erros = [];
    validarObrigatorio($("pessoa-nome"), "Informe o nome.", erros);
    validarTelefoneCampo($("pessoa-telefone"), erros);
    if (tipo === "fisica") validarCpfCampo($("pessoa-cpf"), erros);
    else validarCnpjCampo($("pessoa-cnpj"), erros);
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
    const { modo, tipo } = estado.edicao.pessoa;
    if (reportarErros(validarPessoa(tipo))) return;
    // Corpo direto: quem autoriza é o token (funcionário no cadastro de PJ; o próprio cliente na edição).
    const dados = corpoPessoa(tipo);
    if (modo === "empresa") {
        let criada = null;
        const sucesso = await enviar(form, "Cadastrando…", async () => {
            criada = await api.criar("/pessoas/juridica", dados);
            if (!criada || !criada.pessoa) throw new ErroApi(500, "");
            substituirNoCache("juridicas", criada.pessoa);
        });
        if (!sucesso) return;
        const origem = origensDialogo.get($("dialogo-pessoa"));
        fecharDialogo($("dialogo-pessoa"));
        renderizarTudo();
        mostrarSenhaProvisoria(criada.pessoa, criada.senhaProvisoria, origem, "cadastrada");
        return;
    }
    let salva = null;
    const sucesso = await enviar(form, "Salvando…", async () => {
        salva = await api.atualizar(`/pessoas/${tipo}/${estado.cliente.id}`, dados);
    });
    if (!sucesso) return;
    const atualizada = salva || { ...estado.dados.conta, ...dados };
    estado.dados.conta = atualizada;
    estado.cliente.nome = atualizada.nome;
    estado.cliente.documento = limparCnpj(tipo === "fisica" ? atualizada.cpf : atualizada.cnpj) || estado.cliente.documento;
    salvarSessao();
    atualizarCabecalho();
    fecharDialogo($("dialogo-pessoa"));
    avisar("Seus dados foram atualizados.");
    renderizarTudo();
}

// motivo: "cadastrada" (nova PJ) ou "redefinida" (administrador gerou outra senha).
// A senha aparece uma única vez: não fica em cache nem no armazenamento.
function mostrarSenhaProvisoria(pessoa, senha, origem, motivo) {
    const redefinida = motivo === "redefinida";
    estado.senhaProvisoria = { valor: senha || "", motivo };
    $("titulo-senha-provisoria").textContent = redefinida ? "Senha redefinida" : "Empresa cadastrada";
    $("texto-senha-provisoria").textContent = redefinida
        ? "Esta é a nova senha provisória da empresa. A senha anterior não vale mais. Ela aparece somente agora e não poderá ser consultada depois."
        : "Esta é a senha provisória de acesso da empresa. Ela aparece somente agora e não poderá ser consultada depois.";
    $("empresa-cadastrada").textContent = `${pessoa.nome} · CNPJ ${formatarCnpj(pessoa.cnpj)}`;
    $("senha-provisoria-valor").textContent = senha || "—";
    abrirDialogo($("dialogo-senha-provisoria"), origem);
}

async function copiarSenhaProvisoria() {
    const valor = estado.senhaProvisoria ? estado.senhaProvisoria.valor : "";
    if (!valor) return;
    try {
        await navigator.clipboard.writeText(valor);
        avisar("Senha provisória copiada.");
    } catch (erro) {
        const selecao = window.getSelection();
        if (selecao) selecao.selectAllChildren($("senha-provisoria-valor"));
        avisar("Não foi possível copiar automaticamente. A senha foi selecionada: copie com Ctrl+C.", "erro");
    }
}

function fecharSenhaProvisoria(evento) {
    evento.preventDefault();
    const redefinida = Boolean(estado.senhaProvisoria && estado.senhaProvisoria.motivo === "redefinida");
    estado.senhaProvisoria = null;
    $("senha-provisoria-valor").textContent = "";
    fecharDialogo($("dialogo-senha-provisoria"));
    avisar(redefinida ? "Senha da empresa redefinida." : "Pessoa jurídica cadastrada.");
}

function configurarPessoas() {
    configurarAbas($("abas-pessoas"), (valor, aba) => {
        estado.filtros.tipoPessoa = valor;
        $("painel-pessoas").setAttribute("aria-labelledby", aba.id);
        renderizarPessoas();
    });
    montarFiltroSituacao("filtro-situacao-pessoas", "situacaoPessoas", renderizarPessoas);
    $("busca-pessoas").addEventListener("input", (evento) => {
        estado.filtros.pessoa = evento.target.value;
        renderizarPessoas();
    });
    $("nova-pessoa").addEventListener("click", (evento) => abrirNovaEmpresa(evento.currentTarget));
    aplicarMascaraAoDigitar($("pessoa-cpf"), formatarCpf);
    aplicarMascaraAoDigitar($("pessoa-cnpj"), formatarCnpj);
    aplicarMascaraAoDigitar($("pessoa-telefone"), formatarTelefone);
    $("form-pessoa").addEventListener("submit", salvarPessoa);
    $("form-senha-provisoria").addEventListener("submit", fecharSenhaProvisoria);
    $("copiar-senha").addEventListener("click", copiarSenhaProvisoria);
}

/* ============================================================
   PONTOS DE COLETA (funcionário administra; cliente consulta)
   ============================================================ */
function pontosDaSituacao() {
    if (perfilAtual() === "cliente") return estado.dados.pontos;
    return estado.filtros.situacaoPontos === "INATIVO" ? estado.dados.pontosInativos : estado.dados.pontos;
}

function confirmarSituacaoPonto(ponto, ativar, origem) {
    confirmarSituacao({
        entidade: "ponto de coleta",
        nome: ponto.nome,
        rota: "/pontos-coleta",
        id: ponto.id,
        ativar,
        origem,
        chaves: ["pontos", "pontosInativos"],
        mensagem: ativar
            ? `${ponto.nome} volta a aparecer para os clientes e a aceitar pedidos novos.`
            : `${ponto.nome} deixa de aparecer para os clientes e de aceitar pedidos novos. Os pedidos existentes continuam valendo.`,
        aviso: ativar ? "Ponto de coleta reativado." : "Ponto de coleta inativado."
    });
}

function linhaPonto(ponto) {
    const linha = criar("tr");
    if (perfilAtual() === "cliente") {
        linha.append(
            celula(ponto.nome, "forte"),
            celula(ponto.endereco, "endereco"),
            celulaAcoes([
                botaoAcao("Solicitar descarte", `Solicitar descarte em ${ponto.nome}`, (evento) => abrirSolicitacao(evento.currentTarget, ponto.id))
            ])
        );
        return linha;
    }
    const ativo = ponto.situacao !== "INATIVO";
    const acoes = ativo
        ? [
            botaoAcao("Editar", `Editar ponto ${ponto.nome}`, (evento) => abrirPonto(ponto, evento.currentTarget)),
            botaoAcao("Inativar", `Inativar ponto ${ponto.nome}`, (evento) => confirmarSituacaoPonto(ponto, false, evento.currentTarget))
        ]
        : [botaoAcao("Reativar", `Reativar ponto ${ponto.nome}`, (evento) => confirmarSituacaoPonto(ponto, true, evento.currentTarget))];
    linha.append(
        celula(`#${ponto.id}`, "num codigo"),
        celula(ponto.nome, "forte"),
        celula(ponto.endereco, "endereco"),
        celula(marcadorSituacao(ponto.situacao || "ATIVO")),
        celulaAcoes(acoes)
    );
    return linha;
}

function renderizarPontos() {
    const cliente = perfilAtual() === "cliente";
    const termo = normalizar(estado.filtros.ponto);
    const base = pontosDaSituacao();
    // A API já devolve em ordem alfabética (árvore AVL); a ordenação local mantém isso após edições.
    const itens = base.filter((ponto) => !termo || normalizar(`${ponto.nome} ${ponto.endereco}`).includes(termo)).sort(porNome);
    let vazio = "Nenhum ponto de coleta encontrado.";
    if (!base.length) {
        if (cliente) vazio = "Nenhum ponto de coleta disponível no momento.";
        else vazio = estado.filtros.situacaoPontos === "INATIVO" ? "Nenhum ponto de coleta inativo." : "Nenhum ponto de coleta cadastrado.";
    }
    preencherTabela($("lista-pontos"), cliente ? 3 : 5, itens, linhaPonto, vazio);
    atualizarContagem("contagem-pontos", itens.length, "ponto", "pontos");
    $("pontos-descricao").textContent = cliente
        ? "Escolha onde descartar seus eletrônicos. Os pontos aparecem em ordem alfabética."
        : "Locais onde os resíduos eletrônicos são recebidos, em ordem alfabética.";
    if (!cliente) {
        atualizarFiltroSituacao("filtro-situacao-pontos", "situacaoPontos", {
            ATIVO: estado.dados.pontos.length,
            INATIVO: estado.dados.pontosInativos.length
        });
    }
}

// Busca pelo nome exato na árvore AVL do backend; encontra pontos ativos e inativos.
async function buscarPontoExato(evento) {
    evento.preventDefault();
    const campo = $("busca-pontos");
    const nome = campo.value.trim();
    const resultado = $("resultado-busca-ponto");
    if (!nome) {
        resultado.textContent = "Digite o nome do ponto de coleta para buscar.";
        resultado.hidden = false;
        campo.focus();
        return;
    }
    await comCarregamento($("buscar-ponto"), "Buscando…", async () => {
        try {
            const ponto = await api.obter(`/pontos-coleta/buscar?nome=${encodeURIComponent(nome)}`);
            const ativo = ponto.situacao !== "INATIVO";
            const partes = [document.createTextNode("Ponto encontrado: "), criar("strong", null, ponto.nome), document.createTextNode(` — ${ponto.endereco || "endereço não informado"}.`)];
            if (perfilAtual() === "cliente") {
                if (!ativo) partes.push(document.createTextNode(" Este ponto não está recebendo descartes no momento."));
            } else {
                partes.push(document.createTextNode(` Situação: ${NOMES_SITUACAO[ponto.situacao] || "Ativo"}.`));
            }
            resultado.replaceChildren(...partes);
            if (perfilAtual() === "cliente" && ativo) {
                const botao = criar("button", "link", "Solicitar descarte aqui");
                botao.type = "button";
                botao.addEventListener("click", (clique) => abrirSolicitacao(clique.currentTarget, ponto.id));
                resultado.append(document.createTextNode(" "), botao);
            }
        } catch (erro) {
            resultado.textContent = erro instanceof ErroApi && erro.status === 404
                ? `Nenhum ponto de coleta com o nome “${nome}”.`
                : mensagemErro(erro);
        }
        resultado.hidden = false;
    });
}

function abrirPonto(ponto, origem) {
    const form = $("form-ponto");
    form.reset();
    limparErros(form);
    estado.edicao.ponto = ponto || null;
    $("titulo-dialogo-ponto").textContent = ponto ? "Editar ponto de coleta" : "Novo ponto de coleta";
    $("ponto-nome").value = ponto ? ponto.nome || "" : "";
    $("ponto-endereco").value = ponto ? ponto.endereco || "" : "";
    abrirDialogo($("dialogo-ponto"), origem);
}

async function salvarPonto(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const editando = estado.edicao.ponto;
    const nome = $("ponto-nome");
    const endereco = $("ponto-endereco");
    const erros = [];
    validarObrigatorio(nome, "Informe o nome do ponto de coleta.", erros);
    validarObrigatorio(endereco, "Informe o endereço.", erros);
    if (reportarErros(erros)) return;
    const corpo = { nome: nome.value.trim(), endereco: endereco.value.trim() };
    const sucesso = await enviar(form, "Salvando…", async () => {
        if (editando) await api.atualizar(`/pontos-coleta/${editando.id}`, corpo);
        else await api.criar("/pontos-coleta", corpo);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-ponto"));
    avisar(editando ? "Ponto de coleta atualizado." : "Ponto de coleta cadastrado.");
    await carregar(["pontos", "pontosInativos"]);
}

function configurarPontos() {
    montarFiltroSituacao("filtro-situacao-pontos", "situacaoPontos", renderizarPontos);
    $("busca-pontos").addEventListener("input", (evento) => {
        estado.filtros.ponto = evento.target.value;
        $("resultado-busca-ponto").hidden = true;
        renderizarPontos();
    });
    $("form-busca-pontos").addEventListener("submit", buscarPontoExato);
    $("novo-ponto").addEventListener("click", (evento) => abrirPonto(null, evento.currentTarget));
    $("form-ponto").addEventListener("submit", salvarPonto);
}

/* ============================================================
   PEDIDOS (funcionário: coleta; cliente: solicitar e ver)
   ============================================================ */
// Item de coleta: texto livre do cliente (descricao); o resíduo só é vinculado na conclusão.
function textoItem(item) {
    const nome = item.descricao ? item.descricao : nomeResiduo(item.residuoId);
    return `${nome} × ${formatarQuantidade(item.quantidade)}`;
}

function resumoItens(itens) {
    const lista = Array.isArray(itens) ? itens : [];
    if (!lista.length) return "Sem itens";
    const descricoes = lista.map(textoItem);
    const visiveis = descricoes.slice(0, 2);
    if (descricoes.length > 2) visiveis.push(`mais ${descricoes.length - 2}`);
    return visiveis.join(", ");
}

function celulaItens(itens) {
    const td = celula(resumoItens(itens), "itens-resumo");
    if (Array.isArray(itens) && itens.length > 2) td.title = itens.map(textoItem).join("\n");
    return td;
}

function pedidoFinalizado(pedido) {
    return pedido.status === "CONCLUIDO" || pedido.status === "CANCELADO";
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
    celulas.push(celula(formatarData(pedido.dataDesejada), "nowrap"), celula(nomePonto(pedido.pontoColetaId)));
    celulas.push(celulaItens(pedido.itens));
    celulas.push(celula(marcadorStatus(tipo, pedido.status)), celula(textoAtendimento(tipo, pedido), "secundario"));
    const textoAbrir = cancelado ? "Ver" : "Editar";
    const acoes = [
        botaoAcao(textoAbrir, `${textoAbrir} pedido nº ${pedido.id}`, (evento) => abrirEdicaoPedido(tipo, pedido.id, evento.currentTarget)),
        botaoAcao("Excluir", `Excluir pedido nº ${pedido.id}`, (evento) => confirmarExclusaoPedido(tipo, pedido, evento.currentTarget))
    ];
    // Concluir a coleta tem rota própria: vincula cada item a um resíduo e soma o estoque.
    if (tipo === "coleta" && !pedidoFinalizado(pedido)) {
        acoes.unshift(botaoAcao("Concluir", `Concluir pedido nº ${pedido.id}`, (evento) => abrirConclusao(pedido.id, evento.currentTarget)));
    }
    celulas.push(celulaAcoes(acoes));
    linha.append(...celulas);
    return linha;
}

function renderizarPedidos(tipo) {
    const filtro = estado.filtros[tipo];
    const termo = normalizar(filtro.busca);
    const todos = estado.dados[tipo];
    const corresponde = (pedido) =>
        String(pedido.id) === termo ||
        normalizar(nomePessoa(pedido.pessoaId)).includes(termo) ||
        (tipo === "coleta" && normalizar(nomePonto(pedido.pontoColetaId)).includes(termo));
    const itens = todos
        .filter((pedido) => !filtro.status || pedido.status === filtro.status)
        .filter((pedido) => !termo || corresponde(pedido))
        .sort((a, b) => Number(b.id) - Number(a.id));
    const vazio = todos.length ? "Nenhum pedido encontrado com esses filtros." : "Nenhum pedido cadastrado.";
    preencherTabela($(`lista-${tipo}`), PEDIDOS[tipo].colunas, itens, (pedido) => linhaPedido(tipo, pedido), vazio);
    atualizarContagem(`contagem-${tipo}`, itens.length, "pedido", "pedidos");
    atualizarFiltroStatus(tipo, todos);
}

// chave: "coleta" ou "meus" (estado.filtros[chave]); tipoStatus: conjunto de STATUS.
function montarFiltroStatus(chave, tipoStatus, aoMudar) {
    const grupo = $(`filtro-status-${chave}`);
    const opcoes = [["", "Todos"], ...Object.entries(STATUS[tipoStatus])];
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
        estado.filtros[chave].status = chip.dataset.valor;
        aoMudar();
    });
}

function atualizarFiltroStatus(chave, todos) {
    $(`filtro-status-${chave}`).querySelectorAll(".chip").forEach((chip) => {
        const valor = chip.dataset.valor;
        chip.setAttribute("aria-pressed", String(estado.filtros[chave].status === valor));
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

// Os selects mostram só registros ativos; um registro inativo já usado no pedido continua visível.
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
    const pessoa = estado.mapas.pessoas.get(selecionado);
    garantirOpcao(select, selecionado, pessoa ? `${pessoa.nome} (inativa)` : `Pessoa nº ${selecionado}`);
}

function preencherSelectResiduos(select, selecionado, comEstoque) {
    select.replaceChildren(new Option("Selecione um resíduo", ""));
    const grupos = CATEGORIAS.map((categoria) => {
        const grupo = criar("optgroup");
        grupo.label = categoria.nome;
        return grupo;
    });
    [...estado.dados.residuos].sort(porNome).forEach((residuo) => {
        const rotulo = comEstoque ? `${residuo.nome} — estoque: ${formatarQuantidade(residuo.quantidade)}` : residuo.nome;
        const indice = indiceCategoria(residuo.categoria);
        grupos[indice >= 0 ? indice : grupos.length - 1].append(new Option(rotulo, String(residuo.id)));
    });
    grupos.filter((grupo) => grupo.children.length).forEach((grupo) => select.append(grupo));
    const residuo = estado.mapas.residuos.get(selecionado);
    garantirOpcao(select, selecionado, residuo ? `${residuo.nome} (inativo)` : `Resíduo nº ${selecionado}`);
}

function preencherSelectPontos(select, selecionado) {
    select.replaceChildren(new Option("Selecione o ponto de coleta", ""));
    [...estado.dados.pontos].sort(porNome).forEach((ponto) => {
        select.append(new Option(ponto.endereco ? `${ponto.nome} — ${ponto.endereco}` : ponto.nome, String(ponto.id)));
    });
    const ponto = estado.mapas.pontos.get(selecionado);
    garantirOpcao(select, selecionado, ponto ? `${ponto.nome} (inativo)` : `Ponto nº ${selecionado}`);
}

// Na coleta, "Concluído" não entra no PUT (a API devolve 409): concluir tem botão e rota próprios.
function preencherSelectStatus(select, tipo, atual) {
    const proximos = (TRANSICOES[tipo][atual] || []).filter((status) => !(tipo === "coleta" && status === "CONCLUIDO"));
    const opcoes = [atual, ...proximos];
    preencherOpcoes(select, opcoes.map((status) => [status, STATUS[tipo][status] || status]), atual);
}

function camposDaLinha(linha) {
    return {
        descricao: linha.querySelector(".item-descricao input"),
        quantidade: linha.querySelector(".item-quantidade input")
    };
}

// Primeiro campo editável da linha: a descrição do item.
function primeiroCampoDaLinha(linha) {
    return camposDaLinha(linha).descricao;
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
    campos.descricao.value = item && item.descricao ? item.descricao : "";
    campos.quantidade.value = item && item.quantidade ? String(item.quantidade) : "";
    $("pedido-itens").append(linha);
    return linha;
}

function removerLinhaItem(linha) {
    const linhas = linhasItens();
    if (linhas.length === 1) {
        const campos = camposDaLinha(linha);
        campos.descricao.value = "";
        campos.quantidade.value = "";
        atualizarItens();
        primeiroCampoDaLinha(linha).focus();
        return;
    }
    const indice = linhas.indexOf(linha);
    linha.remove();
    atualizarItens();
    const proxima = linhasItens()[Math.min(indice, linhasItens().length - 1)];
    if (proxima) primeiroCampoDaLinha(proxima).focus();
}

const MAXIMO_ITENS_COLETA = 30;

function atualizarItens() {
    const linhas = linhasItens();
    linhas.forEach((linha, indice) => {
        linha.querySelector(".item-remover").setAttribute("aria-label", `Remover item ${indice + 1}`);
    });
    $("adicionar-item").disabled = linhas.length >= MAXIMO_ITENS_COLETA;
}

// Itens de um pedido de coleta já criado: só leitura (a equipe não altera o que o cliente pediu).
function renderizarItensFixos(pedido, cliente) {
    const itens = Array.isArray(pedido.itens) ? pedido.itens : [];
    const vinculado = (item) => {
        if (item.residuoId === null || item.residuoId === undefined) {
            return cliente ? "Aguardando classificação" : "Vinculado na conclusão";
        }
        return cliente ? "Classificado pela equipe" : nomeResiduo(item.residuoId);
    };
    const corpo = $("pedido-itens-fixos-lista");
    if (!itens.length) {
        linhaMensagem(corpo, 4, "Sem itens.");
        return;
    }
    corpo.replaceChildren(
        ...itens.map((item, indice) => {
            const linha = criar("tr");
            linha.append(
                celula(String(indice + 1).padStart(2, "0"), "num codigo"),
                celula(item.descricao, "forte"),
                celula(formatarQuantidade(item.quantidade), "num"),
                celula(vinculado(item), "secundario")
            );
            return linha;
        })
    );
}

function textoInfoPedido(pedido) {
    const partes = [];
    partes.push(pedido.usuarioId === null || pedido.usuarioId === undefined
        ? "Solicitado pelo cliente, aguardando atendimento"
        : `Atendido por ${nomeUsuario(pedido.usuarioId)}`);
    if (pedido.status === "CANCELADO") partes.push("pedido cancelado, somente leitura");
    return `${partes.join(" · ")}.`;
}

function textoInfoPedidoCliente(pedido) {
    if (!pedido) return "O pedido fica registrado em seu nome e começa como pendente.";
    const situacao = pedido.usuarioId === null || pedido.usuarioId === undefined ? "Aguardando atendimento da equipe" : "Atendido pela equipe";
    return `${situacao} · status ${(STATUS.coleta[pedido.status] || pedido.status).toLowerCase()}.`;
}

function prepararDialogoPedido(tipo, pedido, opcoes = {}) {
    const cliente = Boolean(opcoes.cliente);
    const form = $("form-pedido");
    form.reset();
    limparErros(form);
    form.dataset.tipo = tipo;
    const leitura = Boolean(pedido && (cliente || pedido.status === "CANCELADO"));
    estado.edicao.pedido = { tipo, pedido, leitura, cliente };
    const nome = PEDIDOS[tipo].nome;
    let titulo;
    if (cliente) titulo = pedido ? `Pedido de descarte nº ${pedido.id}` : "Solicitar descarte";
    else if (!pedido) titulo = `Novo pedido de ${nome}`;
    else titulo = `${leitura ? "Pedido" : "Editar pedido"} de ${nome} nº ${pedido.id}`;
    $("titulo-dialogo-pedido").textContent = titulo;
    const info = $("pedido-info");
    info.textContent = cliente ? textoInfoPedidoCliente(pedido) : pedido ? textoInfoPedido(pedido) : "";
    info.hidden = !info.textContent;
    const coleta = tipo === "coleta";
    // Coleta já criada: o PUT só aceita data, status e ponto; pessoa e itens ficam fixos.
    const itensFixos = coleta && Boolean(pedido);
    $("campo-pedido-pessoa").hidden = cliente;
    if (!cliente) preencherSelectPessoas($("pedido-pessoa"), pedido ? pedido.pessoaId : null);
    $("pedido-pessoa").disabled = itensFixos;
    $("campo-pedido-ponto").hidden = !coleta;
    if (coleta) preencherSelectPontos($("pedido-ponto"), pedido ? pedido.pontoColetaId : opcoes.pontoId ?? null);
    $("campo-pedido-data").hidden = !coleta;
    $("pedido-data").value = pedido && pedido.dataDesejada ? String(pedido.dataDesejada).slice(0, 10) : "";
    $("pedido-data").min = cliente && !pedido ? hojeIso() : "";
    $("campo-pedido-status").hidden = !pedido;
    if (pedido) preencherSelectStatus($("pedido-status"), tipo, pedido.status);
    else $("pedido-status").replaceChildren();
    $("pedido-status-dica").textContent = coleta
        ? "Só aparecem os status permitidos a partir do atual. Para concluir, use o botão Concluir na lista de pedidos."
        : "Só aparecem os status permitidos a partir do atual.";
    $("pedido-itens").replaceChildren();
    $("pedido-itens").hidden = itensFixos;
    $("adicionar-item").hidden = itensFixos;
    $("pedido-itens-fixos").hidden = !itensFixos;
    if (itensFixos) {
        renderizarItensFixos(pedido, cliente);
    } else {
        const itens = pedido && Array.isArray(pedido.itens) && pedido.itens.length ? pedido.itens : [null];
        itens.forEach((item) => adicionarLinhaItem(item));
    }
    let dica = PEDIDOS[tipo].efeito;
    if (cliente) dica = "Descreva cada item com suas palavras. Depois de enviado, acompanhe a situação do pedido em Meus pedidos.";
    else if (coleta && pedido) dica = "Os itens foram definidos na criação do pedido e não podem ser alterados. O estoque só aumenta na conclusão, quando cada item é vinculado a um resíduo.";
    else if (coleta) dica = "Descreva os itens como o cliente informou. O vínculo com os resíduos do estoque é feito na conclusão do pedido.";
    $("pedido-estoque-dica").textContent = dica;
    $("pedido-campos").disabled = leitura;
    $("pedido-salvar").hidden = leitura;
    $("pedido-salvar").textContent = cliente ? "Enviar pedido" : "Salvar";
    $("pedido-cancelar").textContent = leitura ? "Fechar" : "Cancelar";
    atualizarItens();
}

function abrirNovoPedido(tipo, origem) {
    if (estado.carregando) {
        avisar("Aguarde o carregamento dos dados.", "erro");
        return;
    }
    if (!estado.dados.fisicas.length && !estado.dados.juridicas.length) {
        avisar("Não há pessoas ativas para criar pedidos.", "erro");
        return;
    }
    if (tipo === "coleta" && !estado.dados.pontos.length) {
        avisar("Cadastre ou reative ao menos um ponto de coleta antes de criar pedidos de coleta.", "erro");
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

function abrirSolicitacao(origem, pontoId) {
    if (estado.carregando) {
        avisar("Aguarde o carregamento dos dados.", "erro");
        return;
    }
    if (!estado.dados.pontos.length) {
        avisar("Nenhum ponto de coleta está disponível no momento.", "erro");
        return;
    }
    prepararDialogoPedido("coleta", null, { cliente: true, pontoId });
    abrirDialogo($("dialogo-pedido"), origem);
}

function abrirPedidoCliente(pedido, origem) {
    prepararDialogoPedido("coleta", pedido, { cliente: true });
    abrirDialogo($("dialogo-pedido"), origem);
}

const DESCRICAO_ITEM_MAXIMO = 120;

// Item de coleta: { descricao, quantidade }.
function coletarItens(erros) {
    return linhasItens().map((linha) => {
        const campos = camposDaLinha(linha);
        const descricao = campos.descricao.value.trim();
        if (!descricao) erros.push([campos.descricao, "Descreva o item."]);
        else if (descricao.length > DESCRICAO_ITEM_MAXIMO) erros.push([campos.descricao, `Use no máximo ${DESCRICAO_ITEM_MAXIMO} caracteres.`]);
        const quantidade = Number(campos.quantidade.value);
        if (!campos.quantidade.value || !Number.isInteger(quantidade) || quantidade <= 0) {
            erros.push([campos.quantidade, "Informe um número inteiro maior que zero."]);
        }
        return { descricao, quantidade };
    });
}

async function salvarPedido(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const { tipo, pedido, leitura, cliente } = estado.edicao.pedido;
    if (leitura) return;
    const erros = [];
    const coleta = tipo === "coleta";
    const itensFixos = coleta && Boolean(pedido);
    const pessoa = $("pedido-pessoa");
    if (!cliente && !itensFixos && !pessoa.value) erros.push([pessoa, "Selecione a pessoa."]);
    const ponto = $("pedido-ponto");
    if (coleta && !ponto.value) erros.push([ponto, "Selecione o ponto de coleta."]);
    const data = $("pedido-data");
    if (coleta && !data.value) erros.push([data, "Informe a data desejada."]);
    else if (cliente && data.value < hojeIso()) erros.push([data, "A data desejada não pode estar no passado."]);
    const itens = itensFixos ? [] : coletarItens(erros);
    if (reportarErros(erros)) return;
    if (!itensFixos && !itens.length) {
        mostrarErroForm(form, "Adicione ao menos um item.");
        return;
    }

    // Nenhum corpo leva usuarioId nem credenciais: o servidor identifica quem age pelo token.
    if (cliente) {
        let criado = null;
        const sucesso = await enviar(form, "Enviando…", async () => {
            criado = await api.criar("/pedidos-coleta/cliente", {
                dataDesejada: data.value,
                itens,
                pontoColetaId: Number(ponto.value)
            });
        });
        if (!sucesso) return;
        fecharDialogo($("dialogo-pedido"));
        avisar(criado && criado.id ? `Pedido nº ${criado.id} enviado. Acompanhe a situação em Meus pedidos.` : "Pedido enviado.");
        await carregar(["meus"]);
        return;
    }

    let corpo;
    if (itensFixos) {
        corpo = { dataDesejada: data.value, status: $("pedido-status").value, pontoColetaId: Number(ponto.value) };
    } else {
        corpo = { pessoaId: Number(pessoa.value), status: pedido ? $("pedido-status").value : "PENDENTE", itens };
        if (coleta) {
            corpo.dataDesejada = data.value;
            corpo.pontoColetaId = Number(ponto.value);
        }
    }
    const rota = PEDIDOS[tipo].rota;
    const sucesso = await enviar(form, "Salvando…", async () => {
        if (pedido) await api.atualizar(`${rota}/${pedido.id}`, corpo);
        else await api.criar(rota, corpo);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-pedido"));
    avisar(pedido ? `Pedido nº ${pedido.id} atualizado.` : "Pedido criado.");
    await carregar(["residuos", "residuosInativos", tipo]);
}

/* ------------------------------------------------------------
   Conclusão do pedido de coleta: cada item (texto do cliente) é
   vinculado a um único resíduo ativo; o estoque soma as quantidades.
   ------------------------------------------------------------ */
function linhasVinculo() {
    return [...$("concluir-itens").children];
}

function atualizarProgressoConclusao() {
    const linhas = linhasVinculo();
    const vinculados = linhas.filter((linha) => linha.querySelector("select").value).length;
    const completo = linhas.length > 0 && vinculados === linhas.length;
    $("concluir-confirmar").disabled = !completo;
    let texto = `${formatarQuantidade(vinculados)} de ${plural(linhas.length, "item vinculado", "itens vinculados")}. Escolha um resíduo para cada item para concluir.`;
    if (completo) {
        texto = linhas.length === 1
            ? "O item está vinculado. Confira e conclua o pedido."
            : `Todos os ${formatarQuantidade(linhas.length)} itens estão vinculados. Confira e conclua o pedido.`;
    }
    $("concluir-progresso").textContent = texto;
}

function prepararConclusao(pedido) {
    const form = $("form-concluir");
    form.reset();
    limparErros(form);
    estado.edicao.conclusao = pedido;
    $("titulo-dialogo-concluir").textContent = `Concluir pedido de coleta nº ${pedido.id}`;
    $("concluir-info").textContent = `${nomePessoa(pedido.pessoaId)} · ${nomePonto(pedido.pontoColetaId)} · data desejada ${formatarData(pedido.dataDesejada)}.`;
    const lista = $("concluir-itens");
    lista.replaceChildren(
        ...(pedido.itens || []).map((item, indice) => {
            const linha = $("modelo-vinculo").content.firstElementChild.cloneNode(true);
            const select = linha.querySelector("select");
            select.id = `vinculo-${item.id}`;
            select.dataset.itemId = String(item.id);
            linha.querySelector("label").htmlFor = select.id;
            linha.querySelector(".vinculo-descricao").textContent = item.descricao || "—";
            linha.querySelector(".vinculo-quantidade").textContent = `Quantidade: ${formatarQuantidade(item.quantidade)}`;
            linha.querySelector(".vinculo-item").id = `vinculo-${item.id}-item`;
            select.setAttribute("aria-describedby", `vinculo-${item.id}-item`);
            select.dataset.descricao = select.getAttribute("aria-describedby");
            linha.setAttribute("aria-label", `Item ${indice + 1}`);
            // Só resíduos ativos aceitam vínculo novo; a lista mostra o estoque atual de cada um.
            preencherSelectResiduos(select, null, true);
            return linha;
        })
    );
    atualizarProgressoConclusao();
}

async function abrirConclusao(id, origem) {
    if (estado.carregando) {
        avisar("Aguarde o carregamento dos dados.", "erro");
        return;
    }
    if (!estado.dados.residuos.length) {
        avisar("Cadastre ou reative ao menos um resíduo para vincular os itens na conclusão.", "erro");
        return;
    }
    await comCarregamento(origem, "Abrindo…", async () => {
        try {
            const pedido = await api.obter(`/pedidos-coleta/${id}`);
            if (pedidoFinalizado(pedido)) {
                avisar("O pedido já foi finalizado.", "erro");
                await carregar(["coleta"]);
                return;
            }
            prepararConclusao(pedido);
            abrirDialogo($("dialogo-concluir"), origem);
            const primeiro = linhasVinculo()[0];
            if (primeiro) primeiro.querySelector("select").focus();
        } catch (erro) {
            avisar(mensagemErro(erro), "erro");
            if (erro instanceof ErroApi && erro.status === 404) await carregar(["coleta"]);
        }
    });
}

async function salvarConclusao(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const pedido = estado.edicao.conclusao;
    if (!pedido) return;
    const erros = [];
    const vinculos = linhasVinculo().map((linha) => {
        const select = linha.querySelector("select");
        if (!select.value) erros.push([select, "Escolha o resíduo deste item."]);
        return { itemId: Number(select.dataset.itemId), residuoId: Number(select.value) };
    });
    if (reportarErros(erros)) return;
    const sucesso = await enviar(form, "Concluindo…", () => api.criar(`/pedidos-coleta/${pedido.id}/concluir`, { vinculos }));
    if (!sucesso) return;
    estado.edicao.conclusao = null;
    fecharDialogo($("dialogo-concluir"));
    avisar(`Pedido nº ${pedido.id} concluído. O estoque dos resíduos foi atualizado.`);
    await carregar(["residuos", "residuosInativos", "coleta"]);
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
            await carregar(["residuos", "residuosInativos", tipo]);
        }
    });
}

function configurarPedidos(tipo) {
    montarFiltroStatus(tipo, tipo, () => renderizarPedidos(tipo));
    $(`busca-${tipo}`).addEventListener("input", (evento) => {
        estado.filtros[tipo].busca = evento.target.value;
        renderizarPedidos(tipo);
    });
    $(`novo-${tipo}`).addEventListener("click", (evento) => abrirNovoPedido(tipo, evento.currentTarget));
}

function configurarDialogoPedido() {
    const itens = $("pedido-itens");
    itens.addEventListener("click", (evento) => {
        const botao = evento.target.closest(".item-remover");
        if (botao) removerLinhaItem(botao.closest(".item-linha"));
    });
    $("adicionar-item").addEventListener("click", () => {
        const linha = adicionarLinhaItem(null);
        atualizarItens();
        primeiroCampoDaLinha(linha).focus();
    });
    $("form-pedido").addEventListener("submit", salvarPedido);
    $("concluir-itens").addEventListener("change", (evento) => {
        if (!evento.target.matches("select")) return;
        // Ao escolher o resíduo, some o erro daquela linha.
        const container = evento.target.closest(".campo");
        const erro = container && container.querySelector(".erro-campo");
        if (erro && evento.target.value) {
            erro.remove();
            evento.target.removeAttribute("aria-invalid");
            evento.target.setAttribute("aria-describedby", evento.target.dataset.descricao || "");
        }
        atualizarProgressoConclusao();
    });
    $("form-concluir").addEventListener("submit", salvarConclusao);
    $("form-confirmar").addEventListener("submit", executarConfirmacao);
    $("form-admin").addEventListener("submit", executarAutorizacao);
}

/* ============================================================
   USUÁRIOS (administrador)
   ============================================================ */
function usuariosDaSituacao() {
    return estado.filtros.situacaoUsuarios === "INATIVO" ? estado.dados.usuariosInativos : estado.dados.usuarios;
}

function chipPerfil(perfil) {
    const chip = criar("span", "categoria", PERFIS[perfil] || perfil || "—");
    chip.dataset.cat = perfil === "ADMINISTRADOR" ? "0" : "1";
    return chip;
}

function confirmarSituacaoUsuario(usuario, ativar, origem) {
    confirmarSituacao({
        entidade: "usuário",
        nome: usuario.nome,
        rota: "/usuarios",
        id: usuario.id,
        ativar,
        origem,
        chaves: ["usuarios", "usuariosInativos"],
        mensagem: ativar
            ? `${usuario.nome} volta a poder entrar no sistema.`
            : `${usuario.nome} não poderá mais entrar no sistema nem ser usado em pedidos novos. A conta pode ser reativada depois.`,
        aviso: ativar ? "Usuário reativado." : "Usuário inativado."
    });
}

function alterarPerfilUsuario(usuario, origem) {
    const atual = usuario.perfil;
    escolherPerfil({
        titulo: "Alterar perfil",
        mensagem: `Escolha o novo perfil de ${usuario.nome} (perfil atual: ${PERFIS[atual] || atual}).`,
        rotulo: "Alterar perfil",
        carregando: "Alterando…",
        atual,
        sugerido: atual === "ADMINISTRADOR" ? "FUNCIONARIO" : "ADMINISTRADOR",
        origem,
        acao: (perfil) => api.alterar(`/usuarios/${usuario.id}/perfil`, { perfil }),
        depois: async () => {
            avisar("Perfil alterado.");
            await carregar(["usuarios"]);
        }
    });
}

// Sem corpo: quem solicita é o administrador do token.
function anonimizarUsuario(usuario, origem) {
    confirmar({
        titulo: "Anonimizar usuário",
        mensagem: `Os dados pessoais de ${usuario.nome} serão apagados e a conta não poderá mais ser usada nem reativada. Esta ação não pode ser desfeita.`,
        rotulo: "Anonimizar",
        carregando: "Anonimizando…",
        origem,
        acao: () => api.criar(`/usuarios/${usuario.id}/anonimizar`),
        depois: async () => {
            avisar("Usuário anonimizado.");
            await carregar(["usuarios", "usuariosInativos", "coleta"]);
        }
    });
}

function linhaUsuario(usuario) {
    const proprio = Boolean(estado.usuario && usuario.id === estado.usuario.id);
    const ativo = estado.filtros.situacaoUsuarios === "ATIVO";
    let acoes = [];
    // A própria conta não aparece com ações: a API recusa anonimizar ou mudar o perfil de quem está logado.
    if (!proprio) {
        acoes = ativo
            ? [
                botaoAcao("Perfil", `Alterar perfil de ${usuario.nome}`, (evento) => alterarPerfilUsuario(usuario, evento.currentTarget)),
                botaoAcao("Inativar", `Inativar ${usuario.nome}`, (evento) => confirmarSituacaoUsuario(usuario, false, evento.currentTarget)),
                botaoAcao("Anonimizar", `Anonimizar ${usuario.nome}`, (evento) => anonimizarUsuario(usuario, evento.currentTarget))
            ]
            : [
                botaoAcao("Reativar", `Reativar ${usuario.nome}`, (evento) => confirmarSituacaoUsuario(usuario, true, evento.currentTarget)),
                botaoAcao("Anonimizar", `Anonimizar ${usuario.nome}`, (evento) => anonimizarUsuario(usuario, evento.currentTarget))
            ];
    }
    const linha = criar("tr");
    linha.append(
        celula(`#${usuario.id}`, "num codigo"),
        celula(blocoPessoa(usuario.nome, usuario.id, false, proprio ? "Você" : "")),
        celula(formatarCpf(usuario.cpf), "nowrap"),
        celula(formatarTelefone(usuario.telefone), "nowrap"),
        celula(chipPerfil(usuario.perfil)),
        celulaAcoes(acoes)
    );
    return linha;
}

function renderizarUsuarios() {
    const termo = normalizar(estado.filtros.usuario);
    const base = usuariosDaSituacao();
    const itens = base
        .filter((usuario) => !termo || normalizar(`${usuario.nome} ${usuario.cpf} ${formatarCpf(usuario.cpf)}`).includes(termo))
        .sort(porNome);
    let vazio = "Nenhum usuário encontrado.";
    if (!base.length) vazio = estado.filtros.situacaoUsuarios === "INATIVO" ? "Nenhum usuário inativo." : "Nenhum usuário cadastrado.";
    preencherTabela($("lista-usuarios"), 6, itens, linhaUsuario, vazio);
    atualizarContagem("contagem-usuarios", itens.length, "usuário", "usuários");
    atualizarFiltroSituacao("filtro-situacao-usuarios", "situacaoUsuarios", {
        ATIVO: estado.dados.usuarios.length,
        INATIVO: estado.dados.usuariosInativos.length
    });
}

function abrirNovoUsuario(origem) {
    const form = $("form-usuario");
    form.reset();
    limparErros(form);
    abrirDialogo($("dialogo-usuario"), origem);
}

async function salvarUsuario(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const nome = $("usuario-nome-campo");
    const cpf = $("usuario-cpf");
    const telefone = $("usuario-telefone");
    const senha = $("usuario-senha");
    const confirmacao = $("usuario-confirmar");
    const erros = [];
    validarObrigatorio(nome, "Informe o nome.", erros);
    validarCpfCampo(cpf, erros);
    validarTelefoneCampo(telefone, erros, true);
    validarSenhaNova(senha, erros);
    validarConfirmacao(senha, confirmacao, erros);
    if (reportarErros(erros)) return;
    // Corpo direto: quem autoriza o cadastro é o token do administrador.
    const corpo = {
        cpf: somenteDigitos(cpf.value),
        nome: nome.value.trim(),
        telefone: somenteDigitos(telefone.value) || null,
        senha: senha.value
    };
    const sucesso = await enviar(form, "Cadastrando…", async () => {
        const salvo = await api.criar("/usuarios", corpo);
        if (!substituirNoCache("usuarios", salvo)) await buscarDados(["usuarios"]);
    });
    if (!sucesso) return;
    fecharDialogo($("dialogo-usuario"));
    avisar("Usuário cadastrado com o perfil de funcionário.");
    renderizarTudo();
}

function configurarUsuarios() {
    montarFiltroSituacao("filtro-situacao-usuarios", "situacaoUsuarios", renderizarUsuarios);
    $("busca-usuarios").addEventListener("input", (evento) => {
        estado.filtros.usuario = evento.target.value;
        renderizarUsuarios();
    });
    $("novo-usuario").addEventListener("click", (evento) => abrirNovoUsuario(evento.currentTarget));
    $("form-usuario").addEventListener("submit", salvarUsuario);
    aplicarMascaraAoDigitar($("usuario-cpf"), formatarCpf);
    aplicarMascaraAoDigitar($("usuario-telefone"), formatarTelefone);
}

/* ============================================================
   ÁREA DO CLIENTE: início, meus pedidos e minha conta
   ============================================================ */
function itensDescartados(pedidos) {
    return pedidos
        .filter((pedido) => pedido.status === "CONCLUIDO")
        .reduce((soma, pedido) => soma + (pedido.itens || []).reduce((total, item) => total + (Number(item.quantidade) || 0), 0), 0);
}

function linhaRecente(pedido) {
    const linha = criar("tr");
    linha.append(
        celula(`#${pedido.id}`, "num codigo"),
        celula(formatarData(pedido.dataDesejada), "nowrap"),
        celula(nomePonto(pedido.pontoColetaId)),
        celula(marcadorStatus("coleta", pedido.status))
    );
    return linha;
}

function linhaPontoResumo(ponto) {
    const linha = criar("tr");
    linha.append(celula(ponto.nome, "forte"), celula(ponto.endereco, "endereco"));
    return linha;
}

function renderizarInicio() {
    if (!estado.cliente) return;
    const meus = estado.dados.meus;
    $("inicio-saudacao").textContent = `Olá, ${primeiroNome(estado.cliente.nome, "cliente")}. Acompanhe seus descartes e encontre um ponto de coleta.`;
    $("inicio-nota-pj").hidden = estado.cliente.tipo !== "JURIDICA";
    const descartados = itensDescartados(meus);
    renderizarIndicadores("inicio-indicadores", [
        { rotulo: "Meus pedidos", valor: meus.length, detalhe: [formatarQuantidade(contarStatus(meus, "PENDENTE", "AGENDADO")), "em aberto"] },
        { rotulo: "Pendentes", valor: contarStatus(meus, "PENDENTE"), status: "PENDENTE", detalhe: [null, "aguardando atendimento"] },
        { rotulo: "Agendados", valor: contarStatus(meus, "AGENDADO"), status: "AGENDADO", detalhe: [null, "com atendimento marcado"] },
        { rotulo: "Concluídos", valor: contarStatus(meus, "CONCLUIDO"), status: "CONCLUIDO", detalhe: [formatarQuantidade(descartados), descartados === 1 ? "item descartado" : "itens descartados"] }
    ]);
    const recentes = [...meus].sort((a, b) => Number(b.id) - Number(a.id)).slice(0, 5);
    preencherTabela($("inicio-recentes"), 4, recentes, linhaRecente, "Você ainda não fez nenhum pedido de descarte.");
    const pontos = [...estado.dados.pontos].sort(porNome).slice(0, 6);
    preencherTabela($("inicio-pontos"), 2, pontos, linhaPontoResumo, "Nenhum ponto de coleta disponível no momento.");
}

function linhaMeuPedido(pedido) {
    const linha = criar("tr");
    const atendimento = pedido.usuarioId === null || pedido.usuarioId === undefined ? "Aguardando atendimento" : "Atendido pela equipe";
    linha.append(
        celula(`#${pedido.id}`, "num codigo"),
        celula(formatarData(pedido.dataDesejada), "nowrap"),
        celula(nomePonto(pedido.pontoColetaId)),
        celulaItens(pedido.itens),
        celula(marcadorStatus("coleta", pedido.status)),
        celula(atendimento, "secundario"),
        celulaAcoes([botaoAcao("Ver", `Ver pedido nº ${pedido.id}`, (evento) => abrirPedidoCliente(pedido, evento.currentTarget))])
    );
    return linha;
}

function renderizarMeus() {
    const todos = estado.dados.meus;
    const status = estado.filtros.meus.status;
    const itens = todos.filter((pedido) => !status || pedido.status === status).sort((a, b) => Number(b.id) - Number(a.id));
    const vazio = todos.length ? "Nenhum pedido com esse status." : "Você ainda não fez nenhum pedido de descarte.";
    preencherTabela($("lista-meus"), 7, itens, linhaMeuPedido, vazio);
    atualizarContagem("contagem-meus", itens.length, "pedido", "pedidos");
    atualizarFiltroStatus("meus", todos);
}

function renderizarConta() {
    const corpo = $("conta-dados");
    if (!estado.cliente) return;
    if (estado.carregando) {
        linhaMensagem(corpo, 2, "Carregando…");
        return;
    }
    const conta = estado.dados.conta;
    if (!conta) {
        linhaMensagem(corpo, 2, "Não foi possível carregar seus dados.");
        return;
    }
    const fisica = estado.cliente.tipo !== "JURIDICA";
    const linhas = [
        ["Nome", conta.nome],
        [fisica ? "CPF" : "CNPJ", fisica ? formatarCpf(conta.cpf) : formatarCnpj(conta.cnpj)],
        ...(fisica ? [] : [["Razão social", conta.razaoSocial]]),
        ["Telefone", formatarTelefone(conta.telefone)],
        ["Endereço", conta.endereco],
        ...(fisica ? [["Data de nascimento", formatarData(conta.dataNascimento)]] : []),
        ["Tipo de cadastro", TIPOS_CLIENTE[estado.cliente.tipo] || "—"]
    ];
    corpo.replaceChildren(
        ...linhas.map(([rotulo, valor]) => {
            const linha = criar("tr");
            const cabecalho = criar("th", null, rotulo);
            cabecalho.scope = "row";
            linha.append(cabecalho, celula(valor));
            return linha;
        })
    );
}

async function abrirEdicaoDados(origem) {
    await comCarregamento(origem, "Abrindo…", async () => {
        try {
            const conta = await api.obter(rotaContaCliente());
            estado.dados.conta = conta;
            renderizarConta();
            prepararDialogoPessoa("cliente", tipoRotaCliente(), conta);
            abrirDialogo($("dialogo-pessoa"), origem);
        } catch (erro) {
            avisar(mensagemErro(erro), "erro");
        }
    });
}

function abrirTrocaSenha(origem) {
    const form = $("form-senha");
    form.reset();
    limparErros(form);
    abrirDialogo($("dialogo-senha"), origem);
}

async function salvarSenha(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const atual = $("senha-atual");
    const nova = $("senha-nova");
    const confirmacao = $("senha-confirmar");
    const erros = [];
    validarSenhaInformada(atual, erros, "Informe a senha atual.");
    validarSenhaNova(nova, erros);
    if (atual.value && nova.value && atual.value === nova.value) erros.push([nova, "A nova senha deve ser diferente da atual."]);
    validarConfirmacao(nova, confirmacao, erros);
    if (reportarErros(erros)) return;
    // O cliente é o do token: a rota não leva o id.
    const sucesso = await enviar(form, "Trocando…", () =>
        api.alterar("/clientes/senha", { senhaAtual: atual.value, novaSenha: nova.value })
    );
    if (!sucesso) return;
    fecharDialogo($("dialogo-senha"));
    avisar("Senha alterada com sucesso.");
}

function configurarCliente() {
    montarFiltroStatus("meus", "coleta", renderizarMeus);
    $("solicitar-inicio").addEventListener("click", (evento) => abrirSolicitacao(evento.currentTarget));
    $("solicitar-descarte").addEventListener("click", (evento) => abrirSolicitacao(evento.currentTarget));
    $("editar-dados").addEventListener("click", (evento) => abrirEdicaoDados(evento.currentTarget));
    $("trocar-senha").addEventListener("click", (evento) => abrirTrocaSenha(evento.currentTarget));
    $("form-senha").addEventListener("submit", salvarSenha);
}

/* ============================================================
   NAVEGAÇÃO
   ============================================================ */
function telaPermitida(nome) {
    const tela = TELAS[nome];
    const perfil = perfilAtual();
    return Boolean(tela && perfil && tela.perfis.includes(perfil) && (!tela.admin || ehAdmin()));
}

function telaDoEndereco() {
    const nome = window.location.hash.slice(1);
    return telaPermitida(nome) ? nome : TELA_INICIAL[perfilAtual()];
}

// Mostra só o menu do perfil logado e numera as telas na ordem em que aparecem.
function aplicarPerfil() {
    const perfil = perfilAtual();
    let ordem = 0;
    document.querySelectorAll(".navegacao a[data-tela]").forEach((link) => {
        const nome = link.dataset.tela;
        const visivel = telaPermitida(nome);
        link.closest("li").hidden = !visivel;
        const eyebrow = document.querySelector(`#tela-${nome} .eyebrow[data-rotulo]`);
        if (visivel && eyebrow) {
            ordem += 1;
            eyebrow.textContent = `${String(ordem).padStart(2, "0")} · ${eyebrow.dataset.rotulo}`;
        }
    });
    document.querySelectorAll("[data-somente]").forEach((elemento) => {
        elemento.hidden = elemento.dataset.somente !== perfil;
    });
    $("novo-ponto").hidden = perfil !== "funcionario";
    $("campo-situacao-pontos").hidden = perfil !== "funcionario";
}

function mostrarTela(nome, focar) {
    document.querySelectorAll(".tela").forEach((tela) => {
        tela.hidden = tela.dataset.tela !== nome;
    });
    document.querySelectorAll(".navegacao a").forEach((link) => {
        if (link.dataset.tela === nome) link.setAttribute("aria-current", "page");
        else link.removeAttribute("aria-current");
    });
    document.title = `${TELAS[nome].titulo} · ${NOME_SISTEMA}`;
    if (focar) {
        window.scrollTo(0, 0);
        focarTitulo();
        // O status dos pedidos muda pela equipe: o cliente vê a situação atualizada ao abrir a tela.
        if (perfilAtual() === "cliente" && (nome === "meus" || nome === "inicio") && !estado.carregando) carregar(["meus"]);
    }
}

function atualizarCabecalho() {
    const pessoa = estado.usuario || estado.cliente;
    const nome = pessoa ? pessoa.nome : "";
    $("usuario-nome").textContent = nome || "Usuário";
    $("usuario-avatar").textContent = iniciais(nome);
    if (estado.usuario) $("usuario-perfil").textContent = PERFIS[estado.usuario.perfil] || "Funcionário";
    else if (estado.cliente) $("usuario-perfil").textContent = `Cliente · ${TIPOS_CLIENTE[estado.cliente.tipo] || ""}`.replace(/ · $/, "");
    else $("usuario-perfil").textContent = "";
}

/* ============================================================
   ACESSO: login de funcionário ou cliente e cadastro de cliente PF
   ============================================================ */
function definirModoAcesso(modo) {
    const cliente = modo === "cliente";
    estado.modoAcesso = cliente ? "cliente" : "funcionario";
    selecionarAba($("abas-acesso"), estado.modoAcesso);
    $("bloco-login").setAttribute("aria-labelledby", `aba-acesso-${estado.modoAcesso}`);
    $("login-eyebrow").textContent = cliente ? "Área do cliente" : "Acesso da equipe";
    $("login-texto").textContent = cliente
        ? "Informe seu CPF ou CNPJ e sua senha para solicitar descartes e acompanhar seus pedidos."
        : "Informe seu CPF e senha para acessar o sistema.";
    $("login-documento-rotulo").textContent = cliente ? "CPF ou CNPJ" : "CPF";
    const campo = $("login-documento");
    campo.inputMode = cliente ? "text" : "numeric";
    campo.maxLength = cliente ? 18 : 14;
    campo.placeholder = cliente ? "CPF ou CNPJ" : "000.000.000-00";
    campo.autocapitalize = cliente ? "characters" : "off";
    campo.value = cliente ? formatarDocumento(campo.value) : formatarCpf(campo.value);
    $("login-documento-dica").hidden = !cliente;
    $("alternar-funcionario").hidden = cliente;
    $("alternar-cliente").hidden = !cliente;
    limparErros($("form-login"));
}

function alternarAcesso(modo, focar) {
    const cadastro = modo === "cadastro";
    $("bloco-login").hidden = cadastro;
    $("bloco-cadastro").hidden = !cadastro;
    $("abas-acesso").hidden = cadastro;
    document.title = `${cadastro ? "Criar conta" : "Entrar"} · ${NOME_SISTEMA}`;
    if (focar) $(cadastro ? "cad-nome" : "login-documento").focus();
}

function mostrarAcesso(modo) {
    $("aplicacao").hidden = true;
    $("acesso").hidden = false;
    $("usuario-area").hidden = true;
    $("botao-sair").hidden = true;
    definirModoAcesso(modo || estado.modoAcesso);
    alternarAcesso("login", false);
}

function mostrarAplicacao(focar) {
    $("acesso").hidden = true;
    $("aplicacao").hidden = false;
    atualizarCabecalho();
    $("usuario-area").hidden = false;
    $("botao-sair").hidden = false;
    aplicarPerfil();
    mostrarTela(telaDoEndereco(), focar);
}

function limparFormulariosAcesso() {
    ["form-login", "form-cadastro"].forEach((id) => {
        $(id).reset();
        limparErros($(id));
    });
}

function iniciarSessao() {
    salvarSessao();
    limparFormulariosAcesso();
    estado.dados = dadosVazios();
    // Marca o carregamento antes de mostrar a tela para não buscar os mesmos dados duas vezes.
    estado.carregando = true;
    mostrarAplicacao(true);
    carregarTudo();
}

function exigirToken(dados) {
    if (!dados || dados.id === undefined || dados.id === null || typeof dados.token !== "string" || !dados.token) {
        throw new ErroApi(500, "");
    }
}

function iniciarSessaoFuncionario(resposta) {
    exigirToken(resposta);
    estado.token = resposta.token;
    estado.usuario = semToken(resposta);
    estado.cliente = null;
    iniciarSessao();
}

function iniciarSessaoCliente(resposta, documentoInformado) {
    exigirToken(resposta);
    estado.token = resposta.token;
    const cliente = semToken(resposta);
    estado.cliente = { ...cliente, documento: cliente.documento || documentoInformado };
    estado.usuario = null;
    iniciarSessao();
}

// Filtros, abas e buscas não passam de uma sessão para a outra.
function restaurarFiltros() {
    estado.filtros = filtrosPadrao();
    selecionarAba($("abas-residuos"), "todas");
    $("painel-residuos").setAttribute("aria-labelledby", "aba-residuos-todas");
    selecionarAba($("abas-pessoas"), "fisica");
    $("painel-pessoas").setAttribute("aria-labelledby", "aba-pessoas-fisica");
    ["busca-residuos", "busca-pessoas", "busca-pontos", "busca-coleta", "busca-usuarios"].forEach((id) => {
        $(id).value = "";
    });
    $("resultado-busca-ponto").hidden = true;
}

// Limpa token, pessoa logada, dados e filtros (usado ao sair e quando a sessão expira).
function encerrarSessao() {
    document.querySelectorAll("dialog[open]").forEach((dialogo) => dialogo.close());
    estado.usuario = null;
    estado.cliente = null;
    estado.token = null;
    estado.carregando = false;
    estado.senhaProvisoria = null;
    salvarSessao();
    estado.dados = dadosVazios();
    restaurarFiltros();
    atualizarMapas();
    window.history.replaceState(null, "", window.location.pathname + window.location.search);
    limparFormulariosAcesso();
}

function sair() {
    encerrarSessao();
    mostrarAcesso();
    $("login-documento").focus();
    avisar("Sessão encerrada.");
}

async function entrar(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const cliente = estado.modoAcesso === "cliente";
    const documento = $("login-documento");
    const senha = $("login-senha");
    const erros = [];
    if (cliente) validarDocumentoCliente(documento, erros);
    else validarCpfCampo(documento, erros);
    validarSenhaInformada(senha, erros);
    if (reportarErros(erros)) return;
    // 401 no login é credencial errada ou cadastro inativo: a mensagem da API aparece no formulário.
    await enviar(form, "Entrando…", async () => {
        if (cliente) {
            const informado = limparCnpj(documento.value);
            const dados = await api.criarPublico("/clientes/login", { documento: informado, senha: senha.value });
            iniciarSessaoCliente(dados, informado);
        } else {
            const usuario = await api.criarPublico("/usuarios/login", { cpf: somenteDigitos(documento.value), senha: senha.value });
            iniciarSessaoFuncionario(usuario);
        }
    });
}

async function cadastrarCliente(evento) {
    evento.preventDefault();
    const form = evento.currentTarget;
    limparErros(form);
    const nome = $("cad-nome");
    const cpf = $("cad-cpf");
    const telefone = $("cad-telefone");
    const endereco = $("cad-endereco");
    const nascimento = $("cad-nascimento");
    const senha = $("cad-senha");
    const confirmacao = $("cad-confirmar");
    const erros = [];
    validarObrigatorio(nome, "Informe o nome.", erros);
    validarCpfCampo(cpf, erros);
    validarTelefoneCampo(telefone, erros);
    validarObrigatorio(endereco, "Informe o endereço.", erros);
    if (nascimento.value && nascimento.value > hojeIso()) erros.push([nascimento, "A data de nascimento não pode ser futura."]);
    validarSenhaNova(senha, erros);
    validarConfirmacao(senha, confirmacao, erros);
    if (reportarErros(erros)) return;
    const documento = somenteDigitos(cpf.value);
    const corpo = {
        nome: nome.value.trim(),
        telefone: somenteDigitos(telefone.value),
        endereco: endereco.value.trim(),
        cpf: documento,
        dataNascimento: nascimento.value || null,
        senha: senha.value
    };
    const senhaInformada = senha.value;
    let criada = false;
    const sucesso = await enviar(form, "Criando conta…", async () => {
        await api.criarPublico("/pessoas/fisica", corpo);
        criada = true;
        const cliente = await api.criarPublico("/clientes/login", { documento, senha: senhaInformada });
        iniciarSessaoCliente(cliente, documento);
    });
    if (sucesso) {
        avisar("Conta criada. Boas-vindas à Reverde!");
    } else if (criada) {
        // O cadastro foi feito, só o login automático falhou: leva para a tela de entrada.
        alternarAcesso("login", false);
        definirModoAcesso("cliente");
        $("login-documento").value = formatarCpf(documento);
        $("login-senha").focus();
        avisar("Conta criada. Entre com seu CPF e senha.");
    }
}

function configurarAcesso() {
    aplicarMascaraAoDigitar($("login-documento"), (valor) => (estado.modoAcesso === "cliente" ? formatarDocumento(valor) : formatarCpf(valor)));
    aplicarMascaraAoDigitar($("cad-cpf"), formatarCpf);
    aplicarMascaraAoDigitar($("cad-telefone"), formatarTelefone);
    $("cad-nascimento").max = hojeIso();
    configurarAbas($("abas-acesso"), (valor) => definirModoAcesso(valor));
    $("form-login").addEventListener("submit", entrar);
    $("form-cadastro").addEventListener("submit", cadastrarCliente);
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
        if (perfilAtual()) focarTitulo();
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
    configurarPontos();
    configurarPedidos("coleta");
    configurarDialogoPedido();
    configurarUsuarios();
    configurarCliente();
    window.addEventListener("hashchange", () => {
        if (perfilAtual()) mostrarTela(telaDoEndereco(), true);
    });
    // Recarregar a página mantém a sessão enquanto o token valer (8 horas);
    // se ele tiver expirado, o primeiro 401 limpa a sessão e volta ao login.
    const sessao = lerSessaoSalva();
    if (sessao) {
        estado.token = sessao.token;
        estado.usuario = sessao.tipo === "funcionario" ? sessao.usuario : null;
        estado.cliente = sessao.tipo === "cliente" ? sessao.cliente : null;
        estado.carregando = true;
        mostrarAplicacao(false);
        carregarTudo();
        return;
    }
    removerArmazenado("sessao", CHAVE_SESSAO);
    mostrarAcesso("funcionario");
}

aplicarTemaSalvo();
document.addEventListener("DOMContentLoaded", iniciar);