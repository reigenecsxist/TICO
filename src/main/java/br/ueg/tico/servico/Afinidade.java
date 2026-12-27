package br.ueg.tico.servico;

import br.ueg.tico.dados.Catalogos;

import java.util.List;

/**
 * Compara as competências pedidas por uma vaga com as do estudante.
 * É a mesma regra do JavaScript da janela de candidatura, agora no servidor,
 * para o número gravado na candidatura não depender do navegador.
 */
public final class Afinidade {

    private Afinidade() {
    }

    /** % das competências exigidas que o estudante tem (0 a 100). */
    public static int calcular(List<String> exigidas, List<String> doEstudante) {
        if (exigidas.isEmpty()) return 100;
        int atendidas = 0;
        for (String exigida : exigidas) {
            if (possui(exigida, doEstudante)) atendidas++;
        }
        return Math.round(atendidas * 100f / exigidas.size());
    }

    /**
     * "Java" combina com "Java / Spring Boot"; "Spring Boot" também.
     * A exigência é quebrada nas barras, vírgulas e "&", e basta uma parte
     * aparecer dentro de uma habilidade do estudante (ou o contrário).
     */
    public static boolean possui(String exigida, List<String> doEstudante) {
        String[] partes = Catalogos.normalizar(exigida).split("[/&,]| e ");
        for (String habilidade : doEstudante) {
            String h = Catalogos.normalizar(habilidade);
            if (h.isEmpty()) continue;
            for (String parte : partes) {
                String p = parte.trim();
                if (!p.isEmpty() && (h.contains(p) || p.contains(h))) return true;
            }
        }
        return false;
    }
}
