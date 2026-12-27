package br.ueg.tico.repositorio;

import br.ueg.tico.dados.DadosExemplo;
import br.ueg.tico.modelo.Post;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Guarda as publicações do Feed na memória do servidor (uma lista Java).
 *
 * Os dados somem quando o servidor reinicia. Na tarefa do banco de dados,
 * esta classe vira uma interface que estende JpaRepository<Post, Long>,
 * com os mesmos nomes de métodos usados aqui (findAll, findById, save).
 */
@Repository
public class PostRepositorio {

    private final List<Post> itens = new ArrayList<>();

    public PostRepositorio(DadosExemplo dados) {
        itens.addAll(dados.getPosts());
    }

    public List<Post> findAll() {
        return new ArrayList<>(itens);   // devolve uma cópia: quem chama não altera a lista original
    }

    public Optional<Post> findById(Long id) {
        for (Post item : itens) {
            if (item.getId().equals(id)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
