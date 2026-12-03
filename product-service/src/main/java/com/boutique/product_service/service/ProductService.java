package com.boutique.product_service.service;

import com.boutique.product_service.dto.CreateProductRequest;
import com.boutique.product_service.dto.ProductResponse;
import com.boutique.product_service.dto.StockResponse;
import com.boutique.product_service.erreur.ErreurMetier;
import com.boutique.product_service.model.Product;
import com.boutique.product_service.repository.ProductRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listerProduits() {
        return productRepository.findAll().stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse obtenirProduit(Long id) {
        Product product = trouverProduitOuLever404(id);
        return ProductResponse.fromEntity(product);
    }

    @Transactional
    public ProductResponse creerProduit(CreateProductRequest request) {
        Product product = new Product(
                request.nom(),
                request.description(),
                request.prix(),
                request.stock(),
                request.imageUrl()
        );
        Product sauvegarde = productRepository.save(product);
        return ProductResponse.fromEntity(sauvegarde);
    }

    @Transactional
    public StockResponse reserverStock(Long id, int quantite) {
        trouverProduitOuLever404(id);
        int lignesModifiees = productRepository.decrementerStockSiDisponible(id, quantite);
        if (lignesModifiees == 0) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Stock insuffisant pour le produit " + id);
        }
        Product misAJour = trouverProduitOuLever404(id);
        return new StockResponse(misAJour.getStock());
    }

    @Transactional
    public StockResponse libererStock(Long id, int quantite) {
        trouverProduitOuLever404(id);
        productRepository.libererStock(id, quantite);
        Product misAJour = trouverProduitOuLever404(id);
        return new StockResponse(misAJour.getStock());
    }

    private Product trouverProduitOuLever404(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ErreurMetier(HttpStatus.NOT_FOUND, "Produit introuvable : " + id));
    }
}