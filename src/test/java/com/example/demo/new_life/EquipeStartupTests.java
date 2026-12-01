package com.example.demo.new_life;

import com.example.demo.new_life.model.StartupForm;
import com.example.demo.new_life.model.UsuarioForm;
import com.example.demo.new_life.service.CadastrosService;
import com.example.demo.new_life.service.EquipeStartupService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EquipeStartupTests {
    @Autowired EquipeStartupService equipes;
    @Autowired CadastrosService cadastros;

    private long conta(String email) {
        var form = new UsuarioForm();
        form.setNome("Pessoa de teste");
        form.setEmail(email);
        form.setSenha("senha-de-teste");
        return cadastros.cadastrarUsuario(form).getId();
    }

    @Test
    void fundadorConvidaEContaDestinatariaAceitaUmaVez() {
        long fundador = conta("fundador@teste.local");
        long membro = conta("membro@teste.local");
        var form = new StartupForm();
        form.setNome("Equipe de teste");
        equipes.criar(form, fundador);
        long startup = equipes.fundadasPor(fundador).get(0);
        assertEquals(startup, cadastros.startupsDoUsuario(fundador).get(0).getId());
        var codigo = equipes.convidar(startup, fundador, "MEMBRO@teste.local");
        assertThrows(IllegalArgumentException.class, () -> equipes.aceitar(codigo, fundador));
        assertTrue(cadastros.startupsDoUsuario(membro).isEmpty());
        equipes.aceitar(codigo, membro);
        assertEquals(startup, cadastros.startupsDoUsuario(membro).get(0).getId());
        assertThrows(IllegalArgumentException.class, () -> equipes.aceitar(codigo, membro));
        assertThrows(IllegalArgumentException.class, () -> equipes.convidar(startup, membro, "outra@teste.local"));
    }
}
