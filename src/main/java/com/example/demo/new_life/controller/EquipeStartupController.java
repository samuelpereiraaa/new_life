package com.example.demo.new_life.controller;

import com.example.demo.new_life.model.StartupForm;
import com.example.demo.new_life.service.CadastrosService;
import com.example.demo.new_life.service.EquipeStartupService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/startups")
@RequiredArgsConstructor
public class EquipeStartupController {
    private final EquipeStartupService equipes;
    private final CadastrosService cadastros;

    @GetMapping
    public String listar(@SessionAttribute("usuarioId") long usuario, Model model) {
        model.addAttribute("startups", cadastros.startupsDoUsuario(usuario));
        model.addAttribute("fundadas", equipes.fundadasPor(usuario));
        return "minhas-startups";
    }

    @PostMapping
    public String criar(@RequestParam String nome, @SessionAttribute("usuarioId") long usuario, RedirectAttributes flash) {
        if (nome.isBlank() || nome.strip().length() > 150)
            throw new IllegalArgumentException("Informe um nome de até 150 caracteres.");
        var form = new StartupForm();
        form.setNome(nome.strip());
        equipes.criar(form, usuario);
        flash.addFlashAttribute("aviso", "Startup criada. Você já pode cadastrar documentos e convidar sua equipe.");
        return "redirect:/startups";
    }

    public record Destinatario(@NotBlank @Email @Size(max = 254) String email) {}

    @PostMapping("/{id}/convites")
    public String convidar(@PathVariable long id, @Valid @ModelAttribute Destinatario destino, BindingResult erros,
            @SessionAttribute("usuarioId") long usuario, RedirectAttributes flash) {
        if (erros.hasErrors()) throw new IllegalArgumentException("Informe um e-mail válido.");
        var codigo = equipes.convidar(id, usuario, destino.email());
        flash.addFlashAttribute("codigo", codigo.toString());
        flash.addFlashAttribute("email", destino.email());
        return "redirect:/startups";
    }

    @PostMapping("/aceitar")
    public String aceitar(@RequestParam String codigo, @SessionAttribute("usuarioId") long usuario, RedirectAttributes flash) {
        UUID convite;
        try {
            convite = UUID.fromString(codigo.strip());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Confira o código recebido.");
        }
        equipes.aceitar(convite, usuario);
        flash.addFlashAttribute("aviso", "Convite aceito. A startup já aparece na sua conta.");
        return "redirect:/startups";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String exibirErro(IllegalArgumentException erro, RedirectAttributes flash) {
        flash.addFlashAttribute("aviso", erro.getMessage());
        return "redirect:/startups";
    }
}
