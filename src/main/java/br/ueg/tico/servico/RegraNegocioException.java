package br.ueg.tico.servico;

/**
 * Erro de regra do sistema que o usuário precisa ver
 * ("Você já se candidatou a esta vaga", "E-mail já cadastrado"...).
 * Os controllers pegam esta exceção e mostram a mensagem na tela.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
