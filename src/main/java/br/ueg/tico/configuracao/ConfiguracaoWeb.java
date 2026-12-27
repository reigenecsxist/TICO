package br.ueg.tico.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configurações do Spring MVC feitas em Java.
 */
@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {

    private final AcessoInterceptor acessoInterceptor;

    public ConfiguracaoWeb(AcessoInterceptor acessoInterceptor) {
        this.acessoInterceptor = acessoInterceptor;
    }

    /** Todas as rotas passam pelo porteiro, menos as públicas e os arquivos de CSS e JavaScript. */
    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(acessoInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/", "/login", "/logout", "/cadastro", "/error", "/error/**",
                        "/style.css", "/script.js", "/favicon.ico", "/*.html", "/h2-console/**");
    }

    /**
     * Quem gera e confere os hashes das senhas. @Bean: o objeto fica disponível
     * para ser recebido no construtor de qualquer classe (CargaInicial, UsuarioServico).
     */
    @Bean
    public PasswordEncoder codificadorDeSenhas() {
        return new BCryptPasswordEncoder();
    }
}
