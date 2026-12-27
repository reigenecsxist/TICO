package br.ueg.tico.repositorio;

import br.ueg.tico.dados.DadosExemplo;
import br.ueg.tico.modelo.AvisoComunidade;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Guarda na memória os avisos do quadro "Avisos da Comunidade GAIO".
 */
@Repository
public class AvisoRepositorio {

    private final List<AvisoComunidade> itens = new ArrayList<>();

    public AvisoRepositorio(DadosExemplo dados) {
        itens.addAll(dados.getAvisos());
    }

    public List<AvisoComunidade> findAll() {
        return new ArrayList<>(itens);
    }
}
