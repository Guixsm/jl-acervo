const listaLivros = document.querySelector("#lista-livros");

async function carregarLivros(busca = "") {

    try {
        const url = busca
            ? "http://localhost:8080/api/livros?busca=" + encodeURIComponent(busca)
            : "http://localhost:8080/api/livros";
        const resposta = await fetch(url);

        if (!resposta.ok) {
            throw new Error("Resposta da API: " + resposta.status);
        }

        const livros = await resposta.json();

        listaLivros.innerHTML = "";

        if (livros.length === 0) {
            listaLivros.textContent = busca ? "Nenhum livro encontrado." : "Nenhum livro cadastrado.";
            return;
        }

        livros.forEach((livro) => {

            const card = document.createElement("div");
            card.classList.add("card-livro");

            [
                ["h3", livro.titulo],
                ["p", "Autor: " + livro.autor],
                ["p", "Ano: " + livro.anoPublicacao],
                ["p", "Gênero: " + livro.genero]
            ].forEach(([tag, texto]) => {
                const elemento = document.createElement(tag);
                elemento.textContent = texto;
                card.appendChild(elemento);
            });

            listaLivros.appendChild(card);
        });

    } catch (erro) {
        console.error("Erro ao carregar livros:", erro);
        listaLivros.textContent = "Não foi possível carregar os livros. Verifique se o servidor está em execução.";
    }
}

// Campo de busca: a cada letra digitada, recarrega a lista filtrada pelo texto.
const campoBusca = document.querySelector("#campo-busca");
campoBusca.addEventListener("input", () => carregarLivros(campoBusca.value.trim()));


const formulario = document.querySelector("#formulario-livro");

// Mesmas regras do backend (classe Livro). O backend continua sendo a validação
// oficial; aqui só evitamos uma requisição à toa e damos a mensagem na hora.
const TAMANHO_MAXIMO_TEXTO = 255;
const ANO_MINIMO = 1;
const ANO_MAXIMO = new Date().getFullYear();

// O navegador só sabe o ano atual em tempo de execução, então o "max" é definido aqui.
formulario.elements["ano"].max = ANO_MAXIMO;

// Devolve o texto do erro encontrado nos dados, ou null se estiver tudo certo.
function validarLivro(livro, anoDigitado) {
    const campos = [
        ["título", livro.titulo],
        ["autor", livro.autor],
        ["gênero", livro.genero]
    ];

    for (const [nome, valor] of campos) {
        if (valor === "") {
            return "O campo " + nome + " não pode ficar vazio.";
        }
        if (valor.length > TAMANHO_MAXIMO_TEXTO) {
            return "O campo " + nome + " deve ter no máximo " + TAMANHO_MAXIMO_TEXTO + " caracteres.";
        }
    }

    if (anoDigitado === "" || !Number.isInteger(livro.anoPublicacao)
        || livro.anoPublicacao < ANO_MINIMO || livro.anoPublicacao > ANO_MAXIMO) {
        return "Ano de publicação inválido. Informe um ano entre " + ANO_MINIMO + " e " + ANO_MAXIMO + ".";
    }

    return null;
}

// A API devolve erros no formato { "mensagem": "..." } (contrato, seção 6).
async function lerMensagemDeErro(resposta) {
    try {
        const corpo = await resposta.json();
        if (corpo && corpo.mensagem) {
            return corpo.mensagem;
        }
    } catch (erro) {
        // corpo vazio ou que não é JSON: usa a mensagem padrão abaixo
    }
    return "Não foi possível cadastrar o livro. Verifique os dados e tente novamente.";
}

formulario.addEventListener("submit", async (event) => {
    event.preventDefault();


    const dados = new FormData(formulario);

    const livro = {
        titulo: dados.get("titulo").trim(),
        autor: dados.get("autor").trim(),
        anoPublicacao: Number(dados.get("ano")),
        genero: dados.get("genero").trim()
    };

    const erroDeValidacao = validarLivro(livro, String(dados.get("ano")).trim());
    if (erroDeValidacao) {
        alert(erroDeValidacao);
        return;
    }

    try {
        const resposta = await fetch("http://localhost:8080/api/livros", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(livro)

    });

    if (resposta.ok) {
        alert("Livro cadastrado com sucesso!");
        formulario.reset();
        carregarLivros(campoBusca.value.trim());
    } else {
        alert(await lerMensagemDeErro(resposta));
    }

    } catch (erro) {
        console.error("Erro ao cadastrar livro:", erro);
        alert("Não foi possível conectar com o servidor. Tente novamente mais tarde.");
    }
});

const formularioLogin = document.querySelector("#formulario-login");
const telaLogin = document.querySelector("#tela-login");
const telaBiblioteca = document.querySelector("#tela-biblioteca");

formularioLogin.addEventListener("submit", (event) => {
    event.preventDefault();

    telaLogin.style.display = "none";
    telaBiblioteca.style.display = "block";

    carregarLivros();
});