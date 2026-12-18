package cl.duoc.silkybloom.dao;

import cl.duoc.silkybloom.model.Prenda;
import java.sql.SQLException;
import java.util.List;

public interface PrendaDAO {

    boolean registrar(Prenda prenda) throws SQLException;

    List<Prenda> listar() throws SQLException;

    boolean editar(Prenda prenda) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;

    boolean actualizarEstado(Prenda prenda) throws SQLException;
}