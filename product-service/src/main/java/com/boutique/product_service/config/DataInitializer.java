package com.boutique.product_service.config;

import com.boutique.product_service.model.Product;
import com.boutique.product_service.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initProduits(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) {
                return;
            }
            List<Product> produits = List.of(
                    new Product("Clavier mécanique", "Switches tactiles compacts USB-C", new BigDecimal("89.90"), 15, null),
                    new Product("Souris sans fil", "Capteur optique haute précision", new BigDecimal("49.99"), 20, null),
                    new Product("Casque audio", "Arceau léger et coussinets confort", new BigDecimal("129.00"), 10, null),
                    new Product("Écran 27 pouces", "Dalle IPS Full HD 75 Hz", new BigDecimal("199.00"), 8, null),
                    new Product("Webcam HD", "Micro intégré et fixation universelle", new BigDecimal("59.50"), 12, null),
                    new Product("Station d'accueil USB-C", "Ports HDMI, Ethernet et USB 3.0", new BigDecimal("74.00"), 6, null),
                    new Product("Tapis de souris XXL", "Surface tissée et base antidérapante", new BigDecimal("24.90"), 25, null),
                    new Product("Disque SSD externe 1 To", "Transferts rapides jusqu'à 1050 Mo/s", new BigDecimal("114.90"), 14, null),
                    new Product("Ordinateur portable pro", "Modèle haute performance (> 1000 € pour test refus)", new BigDecimal("1299.00"), 4, null)
            );
            productRepository.saveAll(produits);
        };
    }
}