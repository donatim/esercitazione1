package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.exception.ProductNotFoundException;
import com.example.esercitazione1.repository.ProductRepository;
import com.example.esercitazione1.repository.model.ProductEntity;
import com.example.esercitazione1.service.ProductService;
import com.example.esercitazione1.service.dto.ProductDTO;
import com.example.esercitazione1.service.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMapper productMapper;


    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        ProductEntity productEntity = new ProductEntity();
        productEntity.setCodice(productDTO.getCodice());
        productEntity.setNome(productDTO.getNome());
        productEntity.setDescrizione(productDTO.getDescrizione());
        productEntity.setPrezzo(productDTO.getPrezzo());
        productEntity.setDisponibile(productDTO.getDisponibile());
        ProductEntity savedProduct = productRepository.save(productEntity);
        return productMapper.toDTO(savedProduct);
    }

    @Override
    public ProductDTO getProductById(Long id) {
        ProductEntity productEntity = productRepository.findById(id)
                .orElseThrow((ProductNotFoundException::new));
        return productMapper.toDTO(productEntity);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        ProductEntity productEntity = productRepository.findById(id)
                .orElseThrow((ProductNotFoundException::new));
        productEntity.setCodice(productDTO.getCodice());
        productEntity.setNome(productDTO.getNome());
        productEntity.setDescrizione(productDTO.getDescrizione());
        productEntity.setPrezzo(productDTO.getPrezzo());
        productEntity.setDisponibile(productDTO.getDisponibile());
        productRepository.save(productEntity);
        return productMapper.toDTO(productEntity);
    }

    @Override
    public void deleteProduct(Long id) {
        ProductEntity productEntity = productRepository.findById(id)
                .orElseThrow((ProductNotFoundException::new));
        productRepository.delete(productEntity);
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<ProductEntity> productEntities = productRepository.findAll();
        return productEntities.stream()
                .map(productMapper::toDTO)
                .toList();
    }

    @Override
    public boolean checkDisponibilita(Long prodottoId) {
        ProductEntity productEntity = productRepository.findById(prodottoId)
                .orElseThrow((ProductNotFoundException::new));
        return productEntity.getDisponibile();
    }
}
