package cl.duoc.silkybloom.dao;

import cl.duoc.silkybloom.conexion.ConexionBD;
import cl.duoc.silkybloom.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class ClienteMySQLDAO implements ClienteDAO {

    @Override
    public Cliente registrar(Cliente cliente) throws SQLException {

        String sql = "INSERT INTO cliente "
                + "(rut, nombre_completo, telefono, "
                + "busto, cintura, cadera) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            ps.setDouble(4, cliente.getBusto());
            ps.setDouble(5, cliente.getCintura());
            ps.setDouble(6, cliente.getCadera());

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas == 0) {
                throw new SQLException(
                        "No se pudo registrar el cliente.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    return new Cliente(
                            rs.getInt(1),
                            cliente.getRut(),
                            cliente.getNombreCompleto(),
                            cliente.getTelefono(),
                            cliente.getBusto(),
                            cliente.getCintura(),
                            cliente.getCadera()
                    );
                }

                throw new SQLException(
                        "No se pudo obtener el ID del cliente.");
            }
        }
    }

    @Override
    public List<Cliente> listar() throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM cliente";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getDouble("busto"),
                        rs.getDouble("cintura"),
                        rs.getDouble("cadera")
                );

                clientes.add(cliente);
            }
        }

        return clientes;
    }

}