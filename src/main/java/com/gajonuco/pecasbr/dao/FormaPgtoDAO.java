package com.gajonuco.pecasbr.dao;

import com.gajonuco.pecasbr.model.FormaPagamento;
import java.util.ArrayList;
import org.springframework.data.repository.CrudRepository;

public interface FormaPgtoDAO
extends CrudRepository<FormaPagamento, Integer> {
    public ArrayList<FormaPagamento> findAllByVisivel(int var1);
}

