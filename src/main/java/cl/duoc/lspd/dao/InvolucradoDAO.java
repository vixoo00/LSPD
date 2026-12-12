package cl.duoc.lspd.dao;

import cl.duoc.lspd.model.Involucrado;

import java.util.List;


public interface InvolucradoDAO {


    List<Involucrado> obtenerTodos() throws PersistenciaException;


    void insertar(Involucrado involucrado) throws PersistenciaException;


    void actualizar(Involucrado involucrado) throws PersistenciaException;


    void eliminar(int id) throws PersistenciaException;
}