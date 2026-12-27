package br.ueg.tico;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal do TICO. Rode esta classe (Run no NetBeans) e abra
 * http://localhost:8080 no navegador.
 *
 * A anotação @SpringBootApplication faz o Spring procurar, neste pacote e
 * nos de baixo, as classes marcadas com @Controller, @Service, @Repository
 * e @Component, criar um objeto de cada uma e ligar umas às outras.
 */
@SpringBootApplication
public class TicoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicoApplication.class, args);
    }
}
