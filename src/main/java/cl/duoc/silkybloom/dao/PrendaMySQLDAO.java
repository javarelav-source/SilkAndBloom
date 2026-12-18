package cl.duoc.silkybloom.dao;

import cl.duoc.silkybloom.conexion.ConexionBD;
import cl.duoc.silkybloom.model.Prenda;
import cl.duoc.silkybloom.model.Cliente;
import cl.duoc.silkybloom.model.Blusa;
import cl.duoc.silkybloom.model.Falda;
import cl.duoc.silkybloom.model.Vestido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;

public class PrendaMySQLDAO implements PrendaDAO {

    private void asignarDatos(PreparedStatement ps, Prenda prenda)
            throws SQLException {

        ps.setInt(1, prenda.getCliente().getId());
        ps.setString(2, prenda.getTipo());
        ps.setString(3, prenda.getEstilo());
        ps.setString(4, prenda.getTipoTela());
        ps.setString(5, prenda.getColor());
        ps.setDouble(6, prenda.getCantidadTela());
        ps.setBoolean(7, prenda.isAccesorios());
        ps.setString(8, prenda.getEstado());

        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.BOOLEAN);
        ps.setNull(11, Types.VARCHAR);
        ps.setNull(12, Types.BOOLEAN);


        if (prenda instanceof Blusa) {

            Blusa blusa = (Blusa) prenda;

            ps.setString(9, blusa.getTipoManga());
            ps.setBoolean(10, blusa.isCuello());

        } else if (prenda instanceof Falda) {

            Falda falda = (Falda) prenda;

            ps.setString(11, falda.getCorte());
            ps.setBoolean(12, falda.isBajoRodilla());

        } else if (prenda instanceof Vestido) {

            Vestido vestido = (Vestido) prenda;

            ps.setString(9, vestido.getTipoManga());
            ps.setBoolean(10, vestido.isCuello());
            ps.setBoolean(12, vestido.isBajoRodilla());
        }
    }

    @Override
    public boolean registrar(Prenda prenda) throws SQLException {

        String sql = "INSERT INTO prenda "
                + "(id_cliente, tipo_prenda, estilo, tipo_tela, "
                + "color, cantidad_tela, accesorios, estado, "
                + "tipo_manga, cuello, corte, bajo_rodilla, codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            asignarDatos(ps, prenda);

            ps.setString(13, prenda.getCodigo());

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;
        }
    }

    @Override
    public List<Prenda> listar() throws SQLException {

        List<Prenda> prendas = new ArrayList<>();

        String sql = "SELECT p.*, c.rut, c.nombre_completo, "
                + "c.telefono, c.busto, c.cintura, c.cadera "
                + "FROM prenda p "
                + "INNER JOIN cliente c "
                + "ON p.id_cliente = c.id_cliente";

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

                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo_prenda");
                String estilo = rs.getString("estilo");
                String tela = rs.getString("tipo_tela");
                String color = rs.getString("color");

                double cantidad = rs.getDouble("cantidad_tela");
                boolean accesorios = rs.getBoolean("accesorios");

                Prenda prenda;

                switch (tipo) {

                    case "Blusa":

                        prenda = new Blusa(
                                codigo, cliente, estilo, tela,
                                color, cantidad, accesorios,
                                rs.getString("tipo_manga"),
                                rs.getBoolean("cuello")
                        );

                        break;

                    case "Falda":

                        prenda = new Falda(
                                codigo, cliente, estilo, tela,
                                color, cantidad, accesorios,
                                rs.getString("corte"),
                                rs.getBoolean("bajo_rodilla")
                        );

                        break;

                    case "Vestido":

                        prenda = new Vestido(
                                codigo, cliente, estilo, tela,
                                color, cantidad, accesorios,
                                rs.getString("tipo_manga"),
                                rs.getBoolean("cuello"),
                                rs.getBoolean("bajo_rodilla")
                        );

                        break;

                    default:

                        throw new SQLException(
                                "Tipo de prenda desconocido: " + tipo);
                }

                restaurarEstado(prenda, rs.getString("estado"));

                prendas.add(prenda);
            }
        }

        return prendas;
    }

    private void restaurarEstado(Prenda prenda, String estado)
            throws SQLException {

        int avances;

        switch (estado) {

            case "Solicitado":
                avances = 0;
                break;

            case "En confección":
                avances = 1;
                break;

            case "Terminado":
                avances = 2;
                break;

            case "Entregado":
                avances = 3;
                break;

            default:
                throw new SQLException("Estado no válido: " + estado);
        }

        for (int i = 0; i < avances; i++) {

            prenda.avanzarEstado();
        }
    }

    @Override
    public boolean editar(Prenda prenda) throws SQLException {

        String sql = "UPDATE prenda SET "
                + "id_cliente = ?, tipo_prenda = ?, "
                + "estilo = ?, tipo_tela = ?, color = ?, "
                + "cantidad_tela = ?, accesorios = ?, estado = ?, "
                + "tipo_manga = ?, cuello = ?, corte = ?, "
                + "bajo_rodilla = ? "
                + "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            asignarDatos(ps, prenda);

            ps.setString(13, prenda.getCodigo());

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM prenda WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean actualizarEstado(Prenda prenda)
            throws SQLException {

        String sql = "UPDATE prenda SET estado = ? "
                + "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prenda.getEstado());
            ps.setString(2, prenda.getCodigo());

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;
        }
    }

}