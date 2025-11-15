package com.example.endereco.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class ViaCepService {
    private final RestTemplate rest = new RestTemplate();

    public Map<String, Object> buscarCep(String cep) {
        // normalize
        String onlyDigits = cep.replaceAll("[^0-9]", "");
        String url = String.format("https://viacep.com.br/ws/%s/json/", onlyDigits);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = rest.getForObject(url, Map.class);
            return resp;
        } catch (RestClientException ex) {
            return Map.of("erro", true);
        }
    }

    public boolean isCepValido(String cep) {
        Map<String, Object> resp = buscarCep(cep);
        if (resp == null) return false;
        if (resp.containsKey("erro")) return false;
        return resp.get("cep") != null;
    }
}
