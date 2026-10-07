
const API_URL = "http://localhost:8080/residuos";


const form = document.getElementById("form-residuo");
const msgForm = document.getElementById("msg-form");
const lista = document.getElementById("lista");
const msgLista = document.getElementById("msg-lista");
const abas = document.getElementById("abas");

let categoriaAtual = 0;

function mostrarMensagem(elemento, texto, tipo = "") {
    elemento.textContent = texto;
    elemento.className = "mensagem " + tipo;
}

async function listarPorCategoria(categoriaId) {
    categoriaAtual = categoriaId;
    lista.innerHTML = "";
    mostrarMensagem(msgLista, "Carregando...");

    try {
        const resposta = await fetch(`${API_URL}?categoriaId=${categoriaId}`);
        if (!resposta.ok) throw new Error(`Erro ${resposta.status}`);

        const itens = await resposta.json();

        if (itens.length === 0) {
            mostrarMensagem(msgLista, "Nenhum item cadastrado nesta categoria.");
            return;
        }

        mostrarMensagem(msgLista, "");
        itens.forEach((item) => lista.appendChild(criarItem(item)));
    } catch (erro) {
        mostrarMensagem(
            msgLista,
            "Não foi possível carregar os itens. Verifique se o backend está rodando.",
            "erro"
        );
        console.error(erro);
    }
}

function criarItem(item) {
    const li = document.createElement("li");

    const titulo = document.createElement("div");
    titulo.className = "nome";
    titulo.textContent = item.nome;
    li.appendChild(titulo);

    const detalhes = document.createElement("p");
    detalhes.className = "detalhes";
    detalhes.textContent = `Código: ${item.codigo}  |  Quantidade: ${item.quantidade}`;
    li.appendChild(detalhes);

    return li;
}


form.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const dados = new FormData(form);
    const categoriaId = dados.get("categoriaId");
    const nome = dados.get("nome").trim();

    if (categoriaId === null || !nome) {
        mostrarMensagem(msgForm, "Escolha uma categoria e informe o nome.", "erro");
        return;
    }


    const corpo = {
        nome,
        quantidade: Number(dados.get("quantidade")),
    };

    const botao = form.querySelector("button");
    botao.disabled = true;
    mostrarMensagem(msgForm, "Salvando...");

    try {
        const resposta = await fetch(`${API_URL}?categoriaId=${categoriaId}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(corpo),
        });

        if (!resposta.ok) {
            const texto = await resposta.text();
            throw new Error(texto || `Erro ${resposta.status}`);
        }

        mostrarMensagem(msgForm, "Item salvo com sucesso.", "ok");
        form.reset();
        document.getElementById("quantidade").value = 1;


        selecionarAba(Number(categoriaId));
    } catch (erro) {
        mostrarMensagem(msgForm, "Não foi possível salvar o item. Confira os campos e tente de novo.", "erro");
        console.error(erro);
    } finally {
        botao.disabled = false;
    }
});


function selecionarAba(categoriaId) {
    abas.querySelectorAll("button").forEach((b) => {
        b.classList.toggle("ativa", Number(b.dataset.id) === categoriaId);
    });
    listarPorCategoria(categoriaId);
}

abas.addEventListener("click", (evento) => {
    const botao = evento.target.closest("button");
    if (botao) selecionarAba(Number(botao.dataset.id));
});


listarPorCategoria(categoriaAtual);