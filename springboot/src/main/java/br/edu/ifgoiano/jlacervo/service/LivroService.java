package br.edu.ifgoiano.jlacervo.service;

import org.springframework.stereotype.Service;

import br.edu.ifgoiano.jlacervo.model.Livro;
import br.edu.ifgoiano.jlacervo.repository.LivroRepository;

@Service
public class LivroService {
    //repositorio utilizado para salvar os livro
    private final LivroRepository livroRepository;
    //recebe o Repository por injeção de dependência
    public LivroService(LivroRepository livroRepository){
        this.livroRepository = livroRepository;
    }
    public Livro cadastrarLivro(Livro livro) {

        // Valida TODOS os campos antes de gravar: o construtor de Livro lança
        // IllegalArgumentException (com a mensagem do erro) se algum dado for inválido.
        // Também já devolve os textos sem espaços nas pontas.
        Livro livroValidado = new Livro(
                livro.getTitulo(),
                livro.getAutor(),
                livro.getAnoPublicacao(),
                livro.getGenero());
                livroValidado.setCapa(livro.getCapa());
        //salva o livro no banco de dados
        return livroRepository.save(livroValidado);
    }

    //edita os dados de livro cadastrado
    public Livro editarLivro(Long id, Livro novosDados) {

        // Procura o livro pelo ID.
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() ->
                    new java.util.NoSuchElementException("Livro não encontrado."));

        // Valida os novos dados ANTES de alterar o livro existente, para que um dado
        // inválido nunca deixe o livro só parcialmente atualizado.
        Livro dadosValidados = new Livro(
                novosDados.getTitulo(),
                novosDados.getAutor(),
                novosDados.getAnoPublicacao(),
                novosDados.getGenero());

        // Atualiza os dados do livro existente.
        livro.setTitulo(dadosValidados.getTitulo());
        livro.setAutor(dadosValidados.getAutor());
        livro.setAnoPublicacao(dadosValidados.getAnoPublicacao());
        livro.setGenero(dadosValidados.getGenero());
        if (novosDados.getCapa() != null) {
    livro.setCapa(novosDados.getCapa());
}
        // Salva as alterações no banco de dados.
        return livroRepository.save(livro);
    }

}
