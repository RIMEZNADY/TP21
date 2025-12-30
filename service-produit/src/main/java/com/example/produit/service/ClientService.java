package com.example.produit.service;

import com.example.produit.model.Client;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ClientService {
    
    private final WebClient.Builder webClientBuilder;
    
    @Autowired
    public ClientService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }
    
    public Mono<Client> getClientById(Long clientId) {
        // Utilisation du nom du service Eureka au lieu de l'URL directe
        return webClientBuilder.build()
                .get()
                .uri("http://service-client/api/clients/{id}", clientId)
                .retrieve()
                .bodyToMono(Client.class);
    }
    
    public Mono<Client[]> getAllClients() {
        return webClientBuilder.build()
                .get()
                .uri("http://service-client/api/clients")
                .retrieve()
                .bodyToMono(Client[].class);
    }
}

