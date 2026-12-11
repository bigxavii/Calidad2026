package com.portafolio.usuarios.integracion;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.IDatabaseTester;
import org.dbunit.JdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.Column;
import org.dbunit.dataset.DefaultTable;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.datatype.DataType;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.h2.H2DataTypeFactory;
import org.dbunit.operation.DatabaseOperation;

import com.portafolio.usuarios.dao.UsuarioDao;
import com.portafolio.usuarios.dao.UsuarioDaoDBC;
import com.portafolio.usuarios.modelo.Usuario;
import com.portafolio.usuarios.servicio.UsuarioServicio;

public class UsuarioIntegracionDbUnitTest extends DBTestCase {

    private static final String URL_BD = "jdbc:h2:mem:portafolio_dbunit;MODE=MySQL;DATABASE_TO_LOWER=FALSE;DB_CLOSE_DELAY=-1";
    private static final String USUARIO_BD = "sa";
    private static final String CLAVE_BD = "";
    private static final String DRIVER_BD = "org.h2.Driver";
    private static final String NOMBRE_TABLA = "Usuario";

    private UsuarioServicio usuarioServicio;

    public UsuarioIntegracionDbUnitTest(String name) {
        super(name);
    }

    @Override
    protected void setUp() throws Exception {
        ejecutarScriptEsquema();
        super.setUp();
        ajustarAutoincremento(3);

        UsuarioDao dao = new UsuarioDaoDBC(URL_BD, USUARIO_BD, CLAVE_BD);
        usuarioServicio = new UsuarioServicio(dao);
    }

    private void ejecutarScriptEsquema() throws Exception {
        try (InputStream flujo = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            assertNotNull("Archivo schema.sql no encontrado en resources", flujo);
            String sentenciaSql = new String(flujo.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection conexion = DriverManager.getConnection(URL_BD, USUARIO_BD, CLAVE_BD);
                    Statement stmt = conexion.createStatement()) {
                stmt.execute(sentenciaSql);
            }
        }
    }

    private void ajustarAutoincremento(int valorInicial) throws Exception {
        try (Connection conexion = DriverManager.getConnection(URL_BD, USUARIO_BD, CLAVE_BD);
                Statement stmt = conexion.createStatement()) {
            stmt.execute("ALTER TABLE Usuario ALTER COLUMN id RESTART WITH " + valorInicial);
        }
    }

    @Override
    protected IDatabaseTester newDatabaseTester() throws Exception {
        return new JdbcDatabaseTester(DRIVER_BD, URL_BD, USUARIO_BD, CLAVE_BD);
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new H2DataTypeFactory());
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        InputStream flujo = getClass().getClassLoader().getResourceAsStream("dataset_inicial.xml");
        assertNotNull("Archivo dataset_inicial.xml no encontrado", flujo);
        return new FlatXmlDataSetBuilder().build(flujo);
    }

    @Override
    protected DatabaseOperation getSetUpOperation() {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() {
        return DatabaseOperation.DELETE_ALL;
    }

    private ITable leerTablaActualBd() throws Exception {
        IDatabaseConnection conexionDbUnit = getConnection();
        try {
            return conexionDbUnit.createDataSet().getTable(NOMBRE_TABLA);
        } finally {
            conexionDbUnit.close();
        }
    }

    private ITable leerTablaDesdeXml(String nombreArchivoXml) throws Exception {
        try (InputStream flujo = getClass().getClassLoader().getResourceAsStream(nombreArchivoXml)) {
            assertNotNull("No se encontro el archivo XML: " + nombreArchivoXml, flujo);
            IDataSet dataSet = new FlatXmlDataSetBuilder().build(flujo);
            return dataSet.getTable(NOMBRE_TABLA);
        }
    }

    private ITable mapearListaATablaDbUnit(List<Usuario> lista) throws Exception {
        Column[] columnas = new Column[] {
                new Column("id", DataType.VARCHAR),
                new Column("nombre", DataType.VARCHAR),
                new Column("email", DataType.VARCHAR),
                new Column("password", DataType.VARCHAR)
        };
        DefaultTable tablaVirtual = new DefaultTable(NOMBRE_TABLA, columnas);
        for (Usuario item : lista) {
            tablaVirtual.addRow(new Object[] {
                    String.valueOf(item.getId()),
                    item.getNombre(),
                    item.getEmail(),
                    item.getPassword()
            });
        }
        return tablaVirtual;
    }

    public void testCrearUsuarioComparandoXml() throws Exception {
        usuarioServicio.registrarUsuario("Andres Solis", "andres.solis@dominio.com", "ClaveAndres1");

        ITable tablaEsperada = leerTablaDesdeXml("crear.xml");
        ITable tablaActual = leerTablaActualBd();
        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testBorrarUsuarioComparandoXml() throws Exception {
        boolean borrado = usuarioServicio.eliminarUsuario(2);
        assertTrue("El usuario con id 2 debio eliminarse", borrado);

        ITable tablaEsperada = leerTablaDesdeXml("borrar.xml");
        ITable tablaActual = leerTablaActualBd();
        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testActualizarPasswordComparandoXml() throws Exception {
        usuarioServicio.actualizarPassword(1, "PasswordActualizada9");

        ITable tablaEsperada = leerTablaDesdeXml("actualizar_password.xml");
        ITable tablaActual = leerTablaActualBd();
        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testBuscarPorEmailComparandoXml() throws Exception {
        Usuario encontrado = usuarioServicio.consultarPorEmail("camila.vega@dominio.com");
        assertNotNull("Debe retornar el usuario de Camila Vega", encontrado);

        ITable tablaEsperada = leerTablaDesdeXml("buscar_email.xml");
        ITable tablaActual = mapearListaATablaDbUnit(List.of(encontrado));
        Assertion.assertEquals(tablaEsperada, tablaActual);
    }

    public void testBuscarTodosComparandoXml() throws Exception {
        List<Usuario> todos = usuarioServicio.consultarTodos();

        ITable tablaEsperada = leerTablaDesdeXml("buscar_todos.xml");
        ITable tablaActual = mapearListaATablaDbUnit(todos);
        Assertion.assertEquals(tablaEsperada, tablaActual);
    }
}
