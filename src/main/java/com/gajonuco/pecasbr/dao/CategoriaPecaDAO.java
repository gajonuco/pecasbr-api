package com.gajonuco.pecasbr.dao;

import com.gajonuco.pecasbr.model.CategoriaPeca;
import java.util.ArrayList;
import org.springframework.data.repository.CrudRepository;

public interface CategoriaPecaDAO
extends CrudRepository<CategoriaPeca, Integer> {
    public ArrayList<CategoriaPeca> findByNomeContaining(String var1);

    public ArrayList<CategoriaPeca> findAllByOrderById();
}

