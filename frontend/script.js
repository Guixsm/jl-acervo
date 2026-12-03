const listaLivros = document.querySelector("#lista-livros");

const filtroGenero = document.querySelector("#filtro-genero");
const modalCadastro = document.querySelector("#modal-cadastro");
const cabecalhoLogin = document.querySelector(".cabecalho-login");

function popularGeneros(livros) {
    if (filtroGenero.value) return;
    filtroGenero.replaceChildren(new Option("Todos os gêneros", ""));
    [...new Set(livros.map((l) => l.genero))].sort()
        .forEach((g) => filtroGenero.add(new Option(g, g)));
}

async function carregarLivros(busca = "") {

    try {
        const url = busca
            ? "http://localhost:8080/api/livros?busca=" + encodeURIComponent(busca)
            : "http://localhost:8080/api/livros";
        const resposta = await fetch(url);

        if (!resposta.ok) {
            throw new Error("Resposta da API: " + resposta.status);
        }

        let livros = await resposta.json();
popularGeneros(livros);
if (filtroGenero.value) {
    livros = livros.filter((l) => l.genero === filtroGenero.value);
}

        listaLivros.innerHTML = "";

        if (livros.length === 0) {
            listaLivros.textContent = busca ? "Nenhum livro encontrado." : "Nenhum livro cadastrado.";
            return;
        }

        livros.forEach((livro) => {

            const card = document.createElement("div");
            card.classList.add("card-livro");

                        if (livro.capa) {
                card.classList.add("com-capa");
                const imagem = document.createElement("img");
                imagem.src = livro.capa;
                imagem.alt = "Capa de " + livro.titulo;
                imagem.classList.add("capa-img");
                card.appendChild(imagem);
            }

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

    
        const arquivo = dados.get("capa");
    if (arquivo && arquivo.size > 0) {
        try {
            livro.capa = await redimensionarImagem(arquivo);
        } catch (erro) {
            alert("Não foi possível ler a imagem escolhida. Tente outro arquivo.");
            return;
        }
    }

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
        modalCadastro.close();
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
    telaBiblioteca.style.display = "flex";

    carregarLivros();
});

formularioLogin.addEventListener("submit", () => {
    cabecalhoLogin.style.display = "none";
});

filtroGenero.addEventListener("change", () => carregarLivros(campoBusca.value.trim()));
document.querySelector("#fechar-modal").addEventListener("click", () => modalCadastro.close());

document.querySelector(".sidebar").addEventListener("click", (e) => {
    const botao = e.target.closest("[data-acao]");
    if (!botao) return;
    const acao = botao.dataset.acao;

    if (acao === "voltar") {
        telaBiblioteca.style.display = "none";
        telaLogin.style.display = "flex";
        cabecalhoLogin.style.display = "flex";
        return;
    }

    document.querySelectorAll(".menu-item").forEach((b) => b.classList.remove("ativo"));
    botao.classList.add("ativo");

    if (acao === "todos") { campoBusca.value = ""; filtroGenero.value = ""; carregarLivros(); }
    if (acao === "cadastrar") modalCadastro.showModal();
    if (acao === "genero") {
    filtroGenero.focus();
    try { filtroGenero.showPicker(); } catch (e) { /* sem showPicker: fica só o foco */ }
}
    if (acao === "busca") campoBusca.focus();
});
function redimensionarImagem(arquivo, larguraMax = 300, alturaMax = 450) {
    return new Promise((resolve, reject) => {
        const leitor = new FileReader();
        leitor.onerror = reject;
        leitor.onload = () => {
            const img = new Image();
            img.onerror = reject;
            img.onload = () => {
                const escala = Math.min(1, larguraMax / img.width, alturaMax / img.height);
                const canvas = document.createElement("canvas");
                canvas.width = Math.round(img.width * escala);
                canvas.height = Math.round(img.height * escala);
                const ctx = canvas.getContext("2d");
                ctx.fillStyle = "#fff";
                ctx.fillRect(0, 0, canvas.width, canvas.height);
                ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
                resolve(canvas.toDataURL("image/jpeg", 0.8));
            };
            img.src = leitor.result;
        };
        leitor.readAsDataURL(arquivo);
    });
}