package br.ueg.tico.repositorio;

import br.ueg.tico.dados.DadosExemplo;
import br.ueg.tico.modelo.Edital;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Guarda os editais e eventos na memória do servidor (uma lista Java).
 *
 * Os dados somem quando o servidor reinicia. Na tarefa do banco de dados,
 * esta classe vira uma interface que estende JpaRepository<Edital, Long>,
 * com os mesmos nomes de métodos usados aqui (findAll, findById, save).
 */
@Repository
public class EditalRepositorio {

    private final List<Edital> itens = new ArrayList<>();

    public EditalRepositorio(DadosExemplo dados) {
        itens.addAll(dados.getEditais());
    }

    public List<Edital> findAll() {
        return new ArrayList<>(itens);   // devolve uma cópia: quem chama não altera a lista original
    }

    public Optional<Edital> findById(Long id) {
        for (Edital item : itens) {
            if (item.getId().equals(id)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
