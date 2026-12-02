package br.edu.ifgoiano.jlacervo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Year;

import org.junit.jupiter.api.Test;

// Testes unitários das validações de Livro (não precisam de banco nem do Spring).
class LivroTest {

    private static final int ANO_ATUAL = Year.now().getValue();

    @Test
    void aceitaLivroValidoEremoveEspacosDasPontas() {
        Livro livro = new Livro("  Dom Casmurro ", " Machado de Assis", 1899, "Romance  ");

        assertEquals("Dom Casmurro", livro.getTitulo());
        assertEquals("Machado de Assis", livro.getAutor());
        assertEquals(1899, livro.getAnoPublicacao());
        assertEquals("Romance", livro.getGenero());
    }

    @Test
    void recusaTituloNuloVazioOuSoEspacos() {
        assertEquals("O campo título não pode ficar vazio.",
                assertThrows(IllegalArgumentException.class, () -> new Livro(null, "A", 2000, "G")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Livro("", "A", 2000, "G"));
        assertThrows(IllegalArgumentException.class, () -> new Livro("   ", "A", 2000, "G"));
    }

    @Test
    void recusaAutorNuloVazioOuSoEspacos() {
        assertEquals("O campo autor não pode ficar vazio.",
                assertThrows(IllegalArgumentException.class, () -> new Livro("T", null, 2000, "G")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "", 2000, "G"));
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "   ", 2000, "G"));
    }

    @Test
    void recusaGeneroNuloVazioOuSoEspacos() {
        assertEquals("O campo gênero não pode ficar vazio.",
                assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", 2000, null)).getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", 2000, ""));
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", 2000, "   "));
    }

    @Test
    void recusaTextoMaiorQueOLimiteDoBanco() {
        String longo = "a".repeat(Livro.TAMANHO_MAXIMO_TEXTO + 1);
        String noLimite = "a".repeat(Livro.TAMANHO_MAXIMO_TEXTO);

        assertThrows(IllegalArgumentException.class, () -> new Livro(longo, "A", 2000, "G"));
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", longo, 2000, "G"));
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", 2000, longo));
        assertEquals(noLimite, new Livro(noLimite, "A", 2000, "G").getTitulo());
    }

    @Test
    void recusaAnoZeroNegativoOuNoFuturo() {
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", 0, "G"));
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", -1999, "G"));
        assertThrows(IllegalArgumentException.class, () -> new Livro("T", "A", ANO_ATUAL + 1, "G"));
    }

    @Test
    void aceitaAnosNosLimites() {
        assertEquals(Livro.ANO_MINIMO, new Livro("T", "A", Livro.ANO_MINIMO, "G").getAnoPublicacao());
        assertEquals(ANO_ATUAL, new Livro("T", "A", ANO_ATUAL, "G").getAnoPublicacao());
    }
}
