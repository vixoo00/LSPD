package cl.duoc.lspd.dao;

import cl.duoc.lspd.model.CasoPolicial;

import java.util.List;


public interface CasoPolicialDAO {


    List<CasoPolicial> obtenerTodos() throws PersistenciaException;


    void insertar(CasoPolicial caso) throws PersistenciaException;
}