package com.br.plataforma_eventos_ingressos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlataformaEventosIngressosApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlataformaEventosIngressosApplication.class, args);
    }

}
