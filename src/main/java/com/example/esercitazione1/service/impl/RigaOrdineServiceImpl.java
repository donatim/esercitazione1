package com.example.esercitazione1.service.impl;

import com.example.esercitazione1.exception.RigaOrdineNotFoundException;
import com.example.esercitazione1.repository.ProductRepository;
import com.example.esercitazione1.repository.RigaOrdineRepository;
import com.example.esercitazione1.repository.model.RigaOrdineEntity;
import com.example.esercitazione1.service.RigaOrdineService;
import com.example.esercitazione1.service.dto.RigaOrdineDTO;
import com.example.esercitazione1.service.mapper.OrderMapper;
import com.example.esercitazione1.service.mapper.ProductMapper;
import com.example.esercitazione1.service.mapper.RigaOrdineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RigaOrdineServiceImpl implements RigaOrdineService {

    @Autowired
    private RigaOrdineRepository rigaOrdineRepository;

    @Autowired
    private RigaOrdineMapper rigaOrdineMapper;

    @Autowired
    private ProductServiceImpl productService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public RigaOrdineDTO createRigaOrdine(RigaOrdineDTO rigaOrdineDTO) {
        RigaOrdineEntity rigaOrdineEntity = new RigaOrdineEntity();
        rigaOrdineEntity.setPrezzoUnitario(rigaOrdineDTO.getPrezzoUnitario());
        rigaOrdineEntity.setQuantita(rigaOrdineDTO.getQuantita());
        rigaOrdineEntity.setTotaleRiga(rigaOrdineDTO.getTotaleRiga());
        rigaOrdineEntity.setProduct(productMapper.toEntity(rigaOrdineDTO.getProdotto()));
        rigaOrdineEntity.setOrdine(orderMapper.toEntity(rigaOrdineDTO.getOrdine()));
        return rigaOrdineMapper.toDTO(rigaOrdineRepository.save(rigaOrdineEntity));
    }

    @Override
    public RigaOrdineDTO getRigaOrdine(Long id) {
        RigaOrdineEntity rigaOrdineEntity = rigaOrdineRepository.findById(id)
                .orElseThrow(RigaOrdineNotFoundException::new);
        return rigaOrdineMapper.toDTO(rigaOrdineEntity);
    }

    @Override
    public RigaOrdineDTO updateRigaOrdine(Long id, RigaOrdineDTO rigaOrdineDTO) {
        RigaOrdineEntity rigaOrdineEntity = rigaOrdineRepository.findById(id)
                .orElseThrow(RigaOrdineNotFoundException::new);
        rigaOrdineEntity.setPrezzoUnitario(rigaOrdineDTO.getPrezzoUnitario());
        rigaOrdineEntity.setQuantita(rigaOrdineDTO.getQuantita());
        rigaOrdineEntity.setTotaleRiga(rigaOrdineDTO.getTotaleRiga());
        rigaOrdineEntity.setProduct(productMapper.toEntity(rigaOrdineDTO.getProdotto()));
        rigaOrdineEntity.setOrdine(orderMapper.toEntity(rigaOrdineDTO.getOrdine()));
        return rigaOrdineMapper.toDTO(rigaOrdineRepository.save(rigaOrdineEntity));
    }

    @Override
    public void deleteRigaOrdine(Long id) {
        RigaOrdineEntity rigaOrdineEntity = rigaOrdineRepository.findById(id)
                .orElseThrow(RigaOrdineNotFoundException::new);
        rigaOrdineRepository.delete(rigaOrdineEntity);
    }

    @Override
    public boolean checkDisponibilita(Map<Long, Integer> prodottiQuantita) {
        for (Map.Entry<Long, Integer> entry : prodottiQuantita.entrySet()) {
            Long prodottoId = entry.getKey();
            if (productService.checkDisponibilita(prodottoId)) {
                return false;
            }
        }
        return true;
    }
}
