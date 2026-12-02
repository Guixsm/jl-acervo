package br.edu.ifgoiano.jlacervo.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

// Garante o formato { "mensagem": "..." } e os códigos HTTP do contrato da API.
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void dadoInvalidoRetorna400ComMensagem() {
        var resposta = handler.tratarDadoInvalido(new IllegalArgumentException("O campo título não pode ficar vazio."));

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals("O campo título não pode ficar vazio.", resposta.getBody().get("mensagem"));
    }

    @Test
    void livroInexistenteRetorna404ComMensagem() {
        var resposta = handler.tratarNaoEncontrado(new NoSuchElementException("Livro não encontrado."));

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
        assertEquals("Livro não encontrado.", resposta.getBody().get("mensagem"));
    }

    @Test
    void erroInesperadoRetorna500SemVazarDetalhes() {
        var resposta = handler.tratarErroInesperado(new RuntimeException("senha do banco: 1234"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resposta.getStatusCode());
        assertEquals("Erro interno no servidor. Tente novamente mais tarde.", resposta.getBody().get("mensagem"));
    }
}
