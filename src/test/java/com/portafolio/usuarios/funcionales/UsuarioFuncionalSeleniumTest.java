package com.portafolio.usuarios.funcionales;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class UsuarioFuncionalSeleniumTest {

    private static final String URL_APLICACION = "https://mern-crud-mpfr.onrender.com/";

    private WebDriver navegador;
    private WebDriverWait espera;

    @BeforeEach
    void iniciarNavegador() {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments("--headless=new");
        opciones.addArguments("--window-size=1440,900");
        navegador = new ChromeDriver(opciones);
        espera = new WebDriverWait(navegador, Duration.ofSeconds(45));
    }

    @AfterEach
    void cerrarNavegador() {
        if (navegador != null) {
            navegador.quit();
        }
    }

    private String generarMarcaTiempo() {
        return String.valueOf(System.currentTimeMillis());
    }

    private void abrirModalAgregar() {
        WebElement botonAgregar = espera.until(
            ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Add New')]"))
        );
        botonAgregar.click();
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form.ui.form")));
    }

    private void completarFormularioUsuario(String nombre, String correo, String edad, String textoBotonGuardar) {
        WebElement campoNombre = espera.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        campoNombre.clear();
        campoNombre.sendKeys(nombre);

        WebElement campoCorreo = navegador.findElement(By.name("email"));
        campoCorreo.clear();
        campoCorreo.sendKeys(correo);

        WebElement campoEdad = navegador.findElement(By.name("age"));
        campoEdad.clear();
        campoEdad.sendKeys(edad);

        WebElement selectorGenero = navegador.findElement(By.cssSelector("form div.ui.selection.dropdown"));
        selectorGenero.click();
        WebElement opcionGenero = espera.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector("form div.ui.selection.dropdown div.menu div.item"))
        );
        opcionGenero.click();

        WebElement botonGuardar = espera.until(
            ExpectedConditions.elementToBeClickable(By.xpath("//form//button[normalize-space()='" + textoBotonGuardar + "']"))
        );
        botonGuardar.click();
    }

    private void cerrarVentanaModal() {
        List<WebElement> iconosCerrar = navegador.findElements(By.cssSelector("div.ui.modal i.close.icon"));
        if (!iconosCerrar.isEmpty() && iconosCerrar.get(0).isDisplayed()) {
            iconosCerrar.get(0).click();
            espera.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible")));
        }
    }

    @Test
    void crearUsuarioCaminoFeliz() {
        String idUnico = generarMarcaTiempo();
        String nombre = "Usuario Prueba " + idUnico;
        String correo = "alta_" + idUnico + "@prueba.com";

        navegador.get(URL_APLICACION);
        abrirModalAgregar();
        completarFormularioUsuario(nombre, correo, "24", "Add");

        WebElement alertaExito = espera.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form .ui.message"))
        );
        assertFalse(alertaExito.getText().trim().isEmpty());

        cerrarVentanaModal();

        boolean registradoEnTabla = espera.until(driver -> {
            List<WebElement> renglones = driver.findElements(By.cssSelector("table tbody tr"));
            return renglones.stream().anyMatch(tr ->
                tr.getText().toLowerCase().contains(nombre.toLowerCase()) && tr.getText().contains(correo)
            );
        });

        assertTrue(registradoEnTabla);
    }

    @Test
    void crearUsuarioNoFelizCorreoRepetido() {
        String idUnico = generarMarcaTiempo();
        String correoDuplicado = "repetido_" + idUnico + "@prueba.com";

        navegador.get(URL_APLICACION);
        abrirModalAgregar();
        completarFormularioUsuario("Primer Registro " + idUnico, correoDuplicado, "26", "Add");
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form .ui.message")));
        cerrarVentanaModal();

        abrirModalAgregar();
        completarFormularioUsuario("Segundo Registro " + idUnico, correoDuplicado, "29", "Add");

        WebElement alertaAdvertencia = espera.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.yellow.warning.message"))
        );
        assertTrue(alertaAdvertencia.isDisplayed());
        assertTrue(alertaAdvertencia.getText().contains("That email is already taken."));
    }

    @Test
    void actualizarUsuarioCaminoFeliz() {
        String idUnico = generarMarcaTiempo();
        String correoInicial = "editar_" + idUnico + "@prueba.com";
        String nombreActualizado = "Editado " + idUnico;
        String correoActualizado = "actualizado_" + idUnico + "@prueba.com";

        navegador.get(URL_APLICACION);
        abrirModalAgregar();
        completarFormularioUsuario("Inicial " + idUnico, correoInicial, "22", "Add");
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form .ui.message")));
        cerrarVentanaModal();

        WebElement botonEditar = espera.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//table//tbody//tr[contains(., '" + correoInicial + "')]//button[normalize-space()='Edit']")
        ));
        botonEditar.click();

        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.modal.visible form.ui.form")));
        espera.until(ExpectedConditions.attributeToBe(By.name("email"), "value", correoInicial));

        completarFormularioUsuario(nombreActualizado, correoActualizado, "31", "Save");

        WebElement mensajeVerde = espera.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message"))
        );
        assertTrue(mensajeVerde.isDisplayed());

        cerrarVentanaModal();

        boolean cambiosVisibles = espera.until(driver -> {
            List<WebElement> renglones = driver.findElements(By.cssSelector("table tbody tr"));
            return renglones.stream().anyMatch(tr ->
                tr.getText().toLowerCase().contains(nombreActualizado.toLowerCase())
                    && tr.getText().contains(correoActualizado)
            );
        });

        assertTrue(cambiosVisibles);
    }

    @Test
    void actualizarUsuarioNoFelizCorreoInvalido() {
        String idUnico = generarMarcaTiempo();
        String correoValido = "formato_" + idUnico + "@prueba.com";
        String correoSinArroba = "correo_sin_formato_valido";

        navegador.get(URL_APLICACION);
        abrirModalAgregar();
        completarFormularioUsuario("Validacion " + idUnico, correoValido, "25", "Add");
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form .ui.message")));
        cerrarVentanaModal();

        WebElement botonEditar = espera.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//table//tbody//tr[contains(., '" + correoValido + "')]//button[normalize-space()='Edit']")
        ));
        botonEditar.click();

        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.modal.visible form.ui.form")));
        espera.until(ExpectedConditions.attributeToBe(By.name("email"), "value", correoValido));

        WebElement campoCorreo = navegador.findElement(By.name("email"));
        campoCorreo.clear();
        campoCorreo.sendKeys(correoSinArroba);

        WebElement botonGuardar = espera.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//form//button[normalize-space()='Save']")
        ));
        botonGuardar.click();

        JavascriptExecutor js = (JavascriptExecutor) navegador;
        Boolean esValidoHtml5 = (Boolean) js.executeScript("return arguments[0].checkValidity();", campoCorreo);
        String avisoNavegador = campoCorreo.getAttribute("validationMessage");

        assertFalse(Boolean.TRUE.equals(esValidoHtml5));
        assertNotNull(avisoNavegador);
        assertFalse(avisoNavegador.trim().isEmpty());

        cerrarVentanaModal();

        String contenidoTabla = espera.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table"))
        ).getText();
        assertTrue(contenidoTabla.contains(correoValido));
        assertFalse(contenidoTabla.contains(correoSinArroba));
    }

    @Test
    void borrarUsuario() {
        String idUnico = generarMarcaTiempo();
        String correoBorrar = "borrar_" + idUnico + "@prueba.com";

        navegador.get(URL_APLICACION);
        abrirModalAgregar();
        completarFormularioUsuario("Para Borrar " + idUnico, correoBorrar, "28", "Add");
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form .ui.message")));
        cerrarVentanaModal();

        WebElement botonBorrar = espera.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//table//tbody//tr[contains(., '" + correoBorrar + "')]//button[normalize-space()='Delete']")
        ));
        botonBorrar.click();

        WebElement modalConfirmacion = espera.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.modal.visible"))
        );
        assertTrue(modalConfirmacion.getText().contains("Delete User"));

        WebElement botonConfirmarSi = espera.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("div.ui.modal.visible div.actions button.ui.red.button")
        ));
        botonConfirmarSi.click();

        espera.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible")));

        boolean desaparecioDeTabla = espera.until(driver -> {
            List<WebElement> renglones = driver.findElements(By.cssSelector("table tbody tr"));
            return renglones.stream().noneMatch(tr -> tr.getText().contains(correoBorrar));
        });

        assertTrue(desaparecioDeTabla);
    }

    @Test
    void buscarUsuarioEnTabla() {
        String idUnico = generarMarcaTiempo();
        String nombreBuscar = "Localizar " + idUnico;
        String correoBuscar = "buscar_" + idUnico + "@prueba.com";

        navegador.get(URL_APLICACION);
        abrirModalAgregar();
        completarFormularioUsuario(nombreBuscar, correoBuscar, "30", "Add");
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form .ui.message")));
        cerrarVentanaModal();

        WebElement renglonUsuario = espera.until(driver ->
            driver.findElements(By.cssSelector("table tbody tr")).stream()
                .filter(tr -> tr.getText().contains(correoBuscar))
                .findFirst()
                .orElse(null)
        );

        assertNotNull(renglonUsuario);
        assertTrue(renglonUsuario.isDisplayed());
        assertTrue(renglonUsuario.getText().toLowerCase().contains(nombreBuscar.toLowerCase()));
        assertTrue(renglonUsuario.getText().contains(correoBuscar));
    }
}
