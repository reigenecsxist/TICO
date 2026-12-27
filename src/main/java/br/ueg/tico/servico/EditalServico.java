package br.ueg.tico.servico;

import br.ueg.tico.modelo.ContadoresEditais;
import br.ueg.tico.modelo.Edital;
import br.ueg.tico.repositorio.EditalRepositorio;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class EditalServico {

    private final EditalRepositorio repositorio;

    public EditalServico(EditalRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** Todos os editais e eventos, do prazo mais próximo para o mais distante. */
    public List<Edital> listar() {
        List<Edital> editais = repositorio.findAll();
        editais.sort(Comparator.comparing(Edital::getPrazo));
        return editais;
    }

    /** Os que ainda aceitam inscrição. */
    public List<Edital> listarAbertos() {
        List<Edital> abertos = new ArrayList<>();
        for (Edital e : listar()) {
            if (!e.isEncerrado()) abertos.add(e);
        }
        return abertos;
    }

    /** Número do selo do menu lateral. */
    public int contarAbertos() {
        return listarAbertos().size();
    }

    /** Edital mais urgente, para o aviso vermelho do topo da tela (ou null se não houver). */
    public Edital buscarMaisUrgente() {
        for (Edital e : listar()) {
            if (e.isUrgente()) return e;
        }
        return null;
    }

    public List<Edital> listarDestaques(int quantidade) {
        List<Edital> abertos = listarAbertos();
        return abertos.subList(0, Math.min(quantidade, abertos.size()));
    }

    public ContadoresEditais contarPorTipo() {
        int bolsas = 0, extensao = 0, hackathons = 0, eventos = 0;
        List<Edital> todos = listar();
        for (Edital e : todos) {
            switch (e.getTipo()) {
                case "bolsas" -> bolsas++;
                case "extensao" -> extensao++;
                case "hackathon" -> hackathons++;
                case "eventos" -> eventos++;
                default -> { }
            }
        }
        return new ContadoresEditais(todos.size(), bolsas, extensao, hackathons, eventos);
    }
}
