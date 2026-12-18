package cl.duoc.silkybloom.dao;

import cl.duoc.silkybloom.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {

    Cliente registrar(Cliente cliente) throws SQLException;

    List<Cliente> listar() throws SQLException;

}