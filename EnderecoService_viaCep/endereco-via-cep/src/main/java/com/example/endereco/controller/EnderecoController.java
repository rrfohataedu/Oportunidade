package com.example.endereco.controller;

import com.example.endereco.model.Endereco;
import com.example.endereco.service.EnderecoService;
import com.example.endereco.service.ViaCepService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/enderecos")
public class EnderecoController {

    private final EnderecoService enderecoService;
    private final ViaCepService viaCepService;

    public EnderecoController(EnderecoService enderecoService, ViaCepService viaCepService) {
        this.enderecoService = enderecoService;
        this.viaCepService = viaCepService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("lista", enderecoService.listar());
        return "enderecos/list";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("endereco", new Endereco());
        return "enderecos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("endereco") Endereco endereco, BindingResult bindingResult, Model model) {
        // Basic bean validation first
        if (bindingResult.hasErrors()) {
            return "enderecos/form";
        }

        // Validate CEP via ViaCEP API
        boolean cepValido = viaCepService.isCepValido(endereco.getCep());
        if (!cepValido) {
            bindingResult.rejectValue("cep", "invalid.cep", "CEP inválido ou não encontrado via ViaCEP");
            return "enderecos/form";
        }

        // If found, fetch data from ViaCEP and populate fields (if empty)
        Map<String, Object> resp = viaCepService.buscarCep(endereco.getCep());
        if (resp != null && !resp.containsKey("erro")) {
            if (endereco.getLogradouro() == null || endereco.getLogradouro().isBlank()) {
                endereco.setLogradouro((String) resp.getOrDefault("logradouro", ""));
            }
            if (endereco.getBairro() == null || endereco.getBairro().isBlank()) {
                endereco.setBairro((String) resp.getOrDefault("bairro", ""));
            }
            if (endereco.getLocalidade() == null || endereco.getLocalidade().isBlank()) {
                endereco.setLocalidade((String) resp.getOrDefault("localidade", ""));
            }
            if (endereco.getUf() == null || endereco.getUf().isBlank()) {
                endereco.setUf((String) resp.getOrDefault("uf", ""));
            }
            if (endereco.getComplemento() == null || endereco.getComplemento().isBlank()) {
                endereco.setComplemento((String) resp.getOrDefault("complemento", ""));
            }
            // ensure cep stored in normalized format 00000-000
            String digits = endereco.getCep().replaceAll("[^0-9]", "");
            endereco.setCep(digits.substring(0,5) + "-" + digits.substring(5));
        }

        enderecoService.salvar(endereco);
        return "redirect:/enderecos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        var opt = enderecoService.porId(id);
        if (opt.isEmpty()) {
            return "redirect:/enderecos";
        }
        model.addAttribute("endereco", opt.get());
        return "enderecos/form";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        enderecoService.deletar(id);
        return "redirect:/enderecos";
    }

    // Endpoint to lookup CEP via AJAX (returns JSON)
    @GetMapping("/buscar-cep")
    @ResponseBody
    public Map<String, Object> buscarCep(@RequestParam String cep) {
        return viaCepService.buscarCep(cep);
    }
}
