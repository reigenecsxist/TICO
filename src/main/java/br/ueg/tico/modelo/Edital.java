package br.ueg.tico.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Edital (bolsa, extensão) ou evento (hackathon, mostra) da tela Editais & Eventos.
 *
 * O prazo é uma data de verdade (LocalDate). A partir dela o próprio objeto
 * calcula quantos dias faltam e se o edital é urgente, então os textos
 * "Faltam 5 dias" nunca ficam desatualizados.
 */
public class Edital {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final int DIAS_PARA_URGENTE = 7;

    private Long id;
    private String tipo;            // bolsas, extensao, hackathon, eventos (usado no filtro)
    private String ancora;          // id HTML, para links como /editais#edital-pibic
    private String orgao;           // "CNPq / UEG"
    private String orgaoIcone;
    private String titulo;
    private String nomeCurto;       // usado no widget do Feed
    private String resumoCurto;     // linha pequena do widget: "Bolsas CNPq / UEG"
    private String descricao;
    private LocalDate prazo;
    private String situacaoAberta = "Inscrições Abertas";   // texto quando não é urgente
    private String situacaoIcone = "fa-solid fa-circle-check";
    private List<ItemMeta> detalhes = new ArrayList<>();
    private List<Habilidade> etiquetas = new ArrayList<>();
    private String documentoTexto = "Edital PDF";
    private String acaoTexto = "Submeter Equipe";
    private String acaoIcone = "fa-solid fa-paper-plane";
    private String acaoAviso = "A submissão de equipes é feita pelo GAIO.";

    public Edital(Long id, String tipo, String titulo, String descricao, LocalDate prazo) {
        this.id = id;
        this.tipo = tipo;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prazo = prazo;
    }

    // ---------------- valores calculados a partir do prazo ----------------

    public long getDiasRestantes() {
        return ChronoUnit.DAYS.between(LocalDate.now(), prazo);
    }

    public boolean isEncerrado() {
        return getDiasRestantes() < 0;
    }

    public boolean isUrgente() {
        long dias = getDiasRestantes();
        return dias >= 0 && dias <= DIAS_PARA_URGENTE;
    }

    /** Texto do selo do card: "Faltam 5 dias", "Inscrições Abertas" ou "Encerrado". */
    public String getSituacao() {
        if (isEncerrado()) return "Encerrado";
        if (isUrgente()) {
            long dias = getDiasRestantes();
            if (dias == 0) return "Termina hoje";
            return dias == 1 ? "Falta 1 dia" : "Faltam " + dias + " dias";
        }
        return situacaoAberta;
    }

    public String getSituacaoIconeAtual() {
        if (isEncerrado()) return "fa-solid fa-lock";
        return isUrgente() ? "fa-solid fa-fire" : situacaoIcone;
    }

    /** "30 de outubro de 2026" */
    public String getPrazoFormatado() {
        return prazo.format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", PT_BR));
    }

    /** Texto curto do widget do Feed: "Faltam 5 dias" ou "Até 15 jan". */
    public String getPrazoCurto() {
        if (isUrgente() || isEncerrado()) return getSituacao();
        return "Até " + prazo.format(DateTimeFormatter.ofPattern("d MMM", PT_BR)).replace(".", "");
    }

    /** Eventos (hackathon e mostras) não contam como edital de bolsa ou fomento. */
    public boolean isEvento() {
        return "hackathon".equals(tipo) || "eventos".equals(tipo);
    }

    // ---------------- montagem (usada nos dados de exemplo) ----------------

    public Edital detalhe(String rotulo, String valor, boolean destaque) {
        detalhes.add(new ItemMeta(rotulo, valor, destaque));
        return this;
    }

    public Edital etiqueta(String nome, String icone) {
        etiquetas.add(new Habilidade(nome, icone));
        return this;
    }

    public void setResumoWidget(String nomeCurto, String resumoCurto) {
        this.nomeCurto = nomeCurto;
        this.resumoCurto = resumoCurto;
    }

    public void setOrgao(String orgao, String icone) {
        this.orgao = orgao;
        this.orgaoIcone = icone;
    }

    public void setSituacaoAberta(String texto, String icone) {
        this.situacaoAberta = texto;
        this.situacaoIcone = icone;
    }

    public void setAcao(String documento, String texto, String icone, String aviso) {
        this.documentoTexto = documento;
        this.acaoTexto = texto;
        this.acaoIcone = icone;
        this.acaoAviso = aviso;
    }

    // ---------------- getters e setters ----------------

    public Long getId() { return id; }
    public String getTipo() { return tipo; }
    public String getAncora() { return ancora; }
    public void setAncora(String ancora) { this.ancora = ancora; }
    public String getOrgao() { return orgao; }
    public String getOrgaoIcone() { return orgaoIcone; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getNomeCurto() { return nomeCurto != null ? nomeCurto : titulo; }
    public String getResumoCurto() { return resumoCurto != null ? resumoCurto : orgao; }
    public LocalDate getPrazo() { return prazo; }
    public List<ItemMeta> getDetalhes() { return detalhes; }
    public List<Habilidade> getEtiquetas() { return etiquetas; }
    public String getDocumentoTexto() { return documentoTexto; }
    public String getAcaoTexto() { return acaoTexto; }
    public String getAcaoIcone() { return acaoIcone; }
    public String getAcaoAviso() { return acaoAviso; }
}
