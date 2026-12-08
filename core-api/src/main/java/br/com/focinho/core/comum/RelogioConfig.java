package br.com.focinho.core.comum;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * O "agora" vem de um Clock injetado, nunca de Instant.now() espalhado pelo código.
 * Assim as regras que dependem de horário podem ser testadas com um relógio fixo.
 */
@Configuration
public class RelogioConfig {

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }
}
