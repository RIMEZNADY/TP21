package com.example.produit.controller;

import com.example.produit.model.Client;
import com.example.produit.model.Produit;
import com.example.produit.repository.ProduitRepository;
import com.example.produit.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {
    
    @Autowired
    private ProduitRepository produitRepository;
    
    @Autowired
    private ClientService clientService;
    
    @GetMapping
    public ResponseEntity<List<Produit>> getAllProduits() {
        List<Produit> produits = produitRepository.findAll();
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Produit> getProduitById(@PathVariable Long id) {
        Optional<Produit> produit = produitRepository.findById(id);
        return produit.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Produit>> getProduitsByClientId(@PathVariable Long clientId) {
        List<Produit> produits = produitRepository.findByClientId(clientId);
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/{id}/with-client")
    public Mono<ResponseEntity<ProduitWithClient>> getProduitWithClient(@PathVariable Long id) {
        Optional<Produit> produitOpt = produitRepository.findById(id);
        if (produitOpt.isEmpty()) {
            return Mono.just(ResponseEntity.notFound().build());
        }
        
        Produit produit = produitOpt.get();
        if (produit.getClientId() == null) {
            return Mono.just(ResponseEntity.ok(new ProduitWithClient(produit, null)));
        }
        
        return clientService.getClientById(produit.getClientId())
                .map(client -> ResponseEntity.ok(new ProduitWithClient(produit, client)))
                .defaultIfEmpty(ResponseEntity.ok(new ProduitWithClient(produit, null)));
    }
    
    @PostMapping
    public ResponseEntity<Produit> createProduit(@RequestBody Produit produit) {
        Produit savedProduit = produitRepository.save(produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduit);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Produit> updateProduit(@PathVariable Long id, @RequestBody Produit produitDetails) {
        Optional<Produit> optionalProduit = produitRepository.findById(id);
        if (optionalProduit.isPresent()) {
            Produit produit = optionalProduit.get();
            produit.setNom(produitDetails.getNom());
            produit.setDescription(produitDetails.getDescription());
            produit.setPrix(produitDetails.getPrix());
            produit.setStock(produitDetails.getStock());
            produit.setClientId(produitDetails.getClientId());
            Produit updatedProduit = produitRepository.save(produit);
            return ResponseEntity.ok(updatedProduit);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduit(@PathVariable Long id) {
        if (produitRepository.existsById(id)) {
            produitRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // Classe interne pour la réponse combinée
    public static class ProduitWithClient {
        private Produit produit;
        private Client client;
        
        public ProduitWithClient(Produit produit, Client client) {
            this.produit = produit;
            this.client = client;
        }
        
        public Produit getProduit() {
            return produit;
        }
        
        public void setProduit(Produit produit) {
            this.produit = produit;
        }
        
        public Client getClient() {
            return client;
        }
        
        public void setClient(Client client) {
            this.client = client;
        }
    }
}

