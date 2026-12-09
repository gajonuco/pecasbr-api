package com.gajonuco.pecasbr.service;

import com.gajonuco.pecasbr.dto.ItemFinanceiroDTO;
import com.gajonuco.pecasbr.dto.RegistroFinanceiroDTO;
import com.gajonuco.pecasbr.model.RegistroFinanceiro;
import java.util.ArrayList;

public interface IFluxoFinanceiroService {
    public int gerarFluxoFinanceiro(RegistroFinanceiroDTO var1);

    public ArrayList<ItemFinanceiroDTO> recuperarRegistros();

    public RegistroFinanceiro alterarStatus(ItemFinanceiroDTO var1);
}

