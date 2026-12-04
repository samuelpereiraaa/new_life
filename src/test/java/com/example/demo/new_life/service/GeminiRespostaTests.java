package com.example.demo.new_life.service;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class GeminiRespostaTests {
    @Test
    void aceitaTextoSemIndicadorDePensamento() {
        var json = """
                {"candidates":[{"finishReason":"STOP","content":{"parts":[
                    {"thought":true,"text":"interno"},{"text":"resultado"}
                ]}}]}
                """;
        var resposta = JsonMapper.builder().build().readValue(json, GeminiService.Resposta.class);
        var partes = resposta.candidates().get(0).content().parts();
        assertEquals(Boolean.TRUE, partes.get(0).thought());
        assertNull(partes.get(1).thought());
        assertEquals("resultado", partes.get(1).text());
    }
}
