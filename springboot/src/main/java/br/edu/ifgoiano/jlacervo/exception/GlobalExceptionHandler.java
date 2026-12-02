package br.edu.ifgoiano.jlacervo.exception;

import java.util.Map;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Centraliza o tratamento de erros da API. Todas as respostas de erro seguem o
// formato do contrato (seção 6 do CONTRATO_API.md): { "mensagem": "..." }.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 400: dado inválido (ex.: título vazio, ano fora do intervalo).
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarDadoInvalido(IllegalArgumentException erro) {
        return resposta(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    // 400: JSON malformado, campo com tipo errado (ex.: "anoPublicacao": "abc") ou corpo ausente.
    // Quando o JSON é lido, o Jackson chama os setters de Livro; se um setter recusa o valor,
    // a IllegalArgumentException chega aqui "embrulhada". Procuramos a mensagem original dela.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> tratarCorpoIlegivel(HttpMessageNotReadableException erro) {
        Throwable causa = erro;
        while (causa != null) {
            // getClass() == ... de propósito: NumberFormatException também é um
            // IllegalArgumentException, mas sua mensagem não serve para o usuário.
            if (causa.getClass() == IllegalArgumentException.class && causa.getMessage() != null) {
                return resposta(HttpStatus.BAD_REQUEST, causa.getMessage());
            }
            causa = causa.getCause() == causa ? null : causa.getCause();
        }
        return resposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Verifique se o JSON está correto e se o ano de publicação é um número inteiro.");
    }

    // 400: ID da URL que não é número (ex.: PUT /api/livros/abc).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> tratarParametroInvalido(MethodArgumentTypeMismatchException erro) {
        return resposta(HttpStatus.BAD_REQUEST, "O valor informado para '" + erro.getName() + "' é inválido.");
    }

    // 404: livro não encontrado.
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(NoSuchElementException erro) {
        return resposta(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    // Qualquer outro erro. Erros HTTP padrão do Spring (rota inexistente, método não
    // permitido, tipo de conteúdo não suportado...) mantêm o status original, só que
    // no formato { "mensagem": "..." }; o resto é erro inesperado (500).
    // O detalhe do erro inesperado fica só no log do servidor.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> tratarErroInesperado(Exception erro) {
        if (erro instanceof ErrorResponse erroHttp && erroHttp.getStatusCode().is4xxClientError()) {
            HttpStatus status = HttpStatus.resolve(erroHttp.getStatusCode().value());
            String mensagem = status != null ? status.getReasonPhrase() : "Requisição inválida.";
            return resposta(status != null ? status : HttpStatus.BAD_REQUEST, mensagem);
        }
        log.error("Erro inesperado ao processar a requisição", erro);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor. Tente novamente mais tarde.");
    }

    private ResponseEntity<Map<String, String>> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("mensagem", mensagem));
    }
}
