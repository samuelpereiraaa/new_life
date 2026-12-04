package com.example.demo.new_life.service;

import com.example.demo.new_life.model.StartupForm;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EquipeStartupService {
    private final CadastrosService cadastros;
    private final JdbcTemplate banco;

    public List<Long> fundadasPor(long usuario) {
        return banco.queryForList("select id from startup where fundador_id = ?", Long.class, usuario);
    }

    @Transactional
    public void criar(StartupForm formulario, long usuario) {
        long startup = cadastros.cadastrarStartup(formulario).getId();
        banco.update("update startup set fundador_id = ? where id = ?", usuario, startup);
        banco.update("insert into startup_usuario (startup_id, usuario_id) values (?, ?)", startup, usuario);
    }

    @Transactional
    public UUID convidar(long startup, long fundador, String email) {
        UUID codigo = UUID.randomUUID();
        int inseridos = banco.update("""
                insert into convite_startup (codigo, startup_id, email, expira_em)
                select ?, id, ?, ? from startup where id = ? and fundador_id = ?
                """, codigo, email.strip().toLowerCase(Locale.ROOT), OffsetDateTime.now().plusDays(7), startup, fundador);
        if (inseridos == 0) throw new IllegalArgumentException("Somente o fundador pode convidar colaboradores.");
        return codigo;
    }

    @Transactional
    public void aceitar(UUID codigo, long usuario) {
        var startups = banco.queryForList("""
                select c.startup_id from convite_startup c join usuario u on lower(u.email) = c.email
                where c.codigo = ? and u.id = ? and c.expira_em > current_timestamp for update
                """, Long.class, codigo, usuario);
        if (startups.isEmpty()) throw new IllegalArgumentException("Convite inválido ou expirado para esta conta.");
        long startup = startups.get(0);
        banco.update("""
                insert into startup_usuario (startup_id, usuario_id)
                select ?, ? where not exists (select 1 from startup_usuario where startup_id = ? and usuario_id = ?)
                """, startup, usuario, startup, usuario);
        banco.update("delete from convite_startup where codigo = ?", codigo);
    }
}
