package br.ueg.tico.servico;

import br.ueg.tico.modelo.Post;
import br.ueg.tico.repositorio.PostRepositorio;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PostServico {

    private final PostRepositorio repositorio;

    public PostServico(PostRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Post> listar() {
        return repositorio.findAll();
    }

    /**
     * Publicações na ordem escolhida nas pílulas do Feed:
     * "relevancia" (padrão, mais apoios primeiro), "recentes" (como foram
     * publicadas) ou "vagas" (só as que têm uma oportunidade).
     */
    public List<Post> listar(String ordem) {
        List<Post> posts = repositorio.findAll();
        if ("vagas".equals(ordem)) {
            List<Post> comVaga = new ArrayList<>();
            for (Post p : posts) {
                if (p.getOportunidade() != null) comVaga.add(p);
            }
            return comVaga;
        }
        if (!"recentes".equals(ordem)) {
            posts.sort(Comparator.comparingInt(Post::getApoios).reversed());
        }
        return posts;
    }
}
