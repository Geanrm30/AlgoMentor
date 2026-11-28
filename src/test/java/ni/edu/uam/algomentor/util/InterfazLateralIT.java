package ni.edu.uam.algomentor.util;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Necesita pantalla (o Xvfb): comprueba la barra lateral y la decoración de botones con JavaFX real. */
class InterfazLateralIT {

    @BeforeAll
    static void iniciarJavaFx() throws Exception {
        FutureTask<Void> inicio = new FutureTask<>(() -> { Platform.setImplicitExit(false); return null; });
        try { Platform.startup(inicio); }
        catch (IllegalStateException e) { Platform.runLater(inicio); }
        inicio.get(15, TimeUnit.SECONDS);
    }

    private static <T> T enHiloFx(java.util.concurrent.Callable<T> tarea) throws Exception {
        FutureTask<T> trabajo = new FutureTask<>(tarea);
        Platform.runLater(trabajo);
        return trabajo.get(20, TimeUnit.SECONDS);
    }

    private static BarraLateral crear(AtomicInteger acciones, boolean[] contraida) {
        Runnable accion = acciones::incrementAndGet;
        return new BarraLateral(List.of(
                new BarraLateral.Grupo("Uno", List.of(
                        new BarraLateral.Elemento("a", "Alfa", "play", "Ctrl+1", accion),
                        new BarraLateral.Elemento("b", "Beta", "lapiz", null, accion))),
                new BarraLateral.Grupo("Dos", List.of(
                        new BarraLateral.Elemento("c", "Gamma", "libro", null, accion)))),
                false, c -> contraida[0] = c);
    }

    @Test void seleccionarMarcaElBotonYColocaElIndicadorSobreEl() throws Exception {
        enHiloFx(() -> {
            AtomicInteger acciones = new AtomicInteger();
            BarraLateral barra = crear(acciones, new boolean[1]);
            Scene escena = new Scene(new StackPane(barra), 800, 600);
            barra.applyCss();
            barra.layout();
            assertNull(barra.seleccion());
            barra.seleccionar("b");
            assertEquals("b", barra.seleccion());
            assertTrue(barra.boton("b").getStyleClass().contains("item-nav-activo"));
            assertFalse(barra.boton("a").getStyleClass().contains("item-nav-activo"));
            barra.seleccionar("c");
            assertFalse(barra.boton("b").getStyleClass().contains("item-nav-activo"));
            assertTrue(barra.boton("c").getStyleClass().contains("item-nav-activo"));
            barra.seleccionar("no-existe");
            assertNull(barra.seleccion());
            assertTrue(barra.getStyleClass().contains("lateral"));
            assertNotNull(escena);
            return null;
        });
    }

    @Test void pulsarUnElementoLoSeleccionaYEjecutaSuAccion() throws Exception {
        enHiloFx(() -> {
            AtomicInteger acciones = new AtomicInteger();
            BarraLateral barra = crear(acciones, new boolean[1]);
            new Scene(new StackPane(barra), 800, 600);
            barra.boton("c").fire();
            assertEquals(1, acciones.get());
            assertEquals("c", barra.seleccion());
            assertTrue(barra.contiene("a") && !barra.contiene("z"));
            assertTrue(barra.boton("a").getTooltip().getText().contains("Ctrl+1"));
            return null;
        });
    }

    @Test void contraerOcultaLosTextosYAvisaAlCambio() throws Exception {
        enHiloFx(() -> {
            boolean[] avisado = new boolean[1];
            BarraLateral barra = crear(new AtomicInteger(), avisado);
            new Scene(new StackPane(barra), 800, 600);
            assertFalse(barra.contraida());
            assertEquals(ContentDisplay.LEFT, barra.boton("a").getContentDisplay());
            barra.alternarContraida();
            assertTrue(barra.contraida());
            assertTrue(avisado[0]);
            assertEquals(ContentDisplay.GRAPHIC_ONLY, barra.boton("a").getContentDisplay());
            barra.alternarContraida();
            assertFalse(avisado[0]);
            assertEquals(ContentDisplay.LEFT, barra.boton("a").getContentDisplay());
            return null;
        });
    }

    @Test void decorarPoneIconoSoloALosBotonesQueLoNecesitan() throws Exception {
        enHiloFx(() -> {
            Button eliminar = new Button("Eliminar");
            Button actualizar = new Button("Actualizar");
            Button siguiente = new Button("Siguiente");
            Button conIcono = new Button("Guardar", Iconos.crear("check"));
            Button navegacion = new Button("Guardar");
            navegacion.getStyleClass().add("item-nav");
            HBox raiz = new HBox(eliminar, actualizar, siguiente, conIcono, navegacion);
            new Scene(raiz, 800, 200);
            EfectosBoton.decorar(raiz);
            assertNotNull(eliminar.getGraphic());
            assertNotNull(eliminar.getGraphic().getProperties().get(Iconos.CLAVE_TAPA));
            assertNotNull(actualizar.getGraphic());
            assertNull(siguiente.getGraphic());
            assertTrue(conIcono.getGraphic().getStyleClass().contains("ico-check"));
            assertNull(navegacion.getGraphic());
            var graficoActualizar = actualizar.getGraphic();
            EfectosBoton.decorar(raiz);
            assertSame(graficoActualizar, actualizar.getGraphic(), "Decorar dos veces no debe duplicar el ícono");
            return null;
        });
    }

    @Test void guardarYVerificarSeRestauranTrasLaAnimacion() throws Exception {
        Button guardar = enHiloFx(() -> {
            Button b = new Button("Guardar");
            HBox raiz = new HBox(b);
            new Scene(raiz, 400, 100);
            EfectosBoton.decorar(raiz);
            EfectosBoton.exito(b);
            assertEquals("Guardado", b.getText());
            assertTrue(b.getStyleClass().contains("boton-exito"));
            return b;
        });
        Thread.sleep(2500);
        enHiloFx(() -> {
            assertEquals("Guardar", guardar.getText());
            assertFalse(guardar.getStyleClass().contains("boton-exito"));
            return null;
        });
    }

    @Test void elAvatarCambiaConElRol() throws Exception {
        enHiloFx(() -> {
            var perfil = new ni.edu.uam.algomentor.model.Perfil();
            perfil.setId(1L);
            perfil.setNombre("demo");
            var app = new ni.edu.uam.algomentor.MainApp();
            java.lang.reflect.Field escenario = ni.edu.uam.algomentor.MainApp.class.getDeclaredField("stage");
            escenario.setAccessible(true);
            escenario.set(app, new javafx.stage.Stage());
            java.lang.reflect.Method crear = ni.edu.uam.algomentor.MainApp.class.getDeclaredMethod(
                    "crearBarraSuperior", ni.edu.uam.algomentor.model.Perfil.class, javafx.scene.layout.BorderPane.class, boolean.class);
            crear.setAccessible(true);
            HBox usuario = (HBox) crear.invoke(app, perfil, new javafx.scene.layout.BorderPane(), false);
            HBox admin = (HBox) crear.invoke(app, perfil, new javafx.scene.layout.BorderPane(), true);
            javafx.scene.Node avatarUsuario = usuario.lookup(".avatar");
            javafx.scene.Node avatarAdmin = admin.lookup(".avatar");
            assertTrue(avatarUsuario.getStyleClass().contains("avatar-estudiante"));
            assertNotNull(avatarUsuario.lookup(".ico-usuario"));
            assertTrue(avatarAdmin.getStyleClass().contains("avatar-admin"));
            assertNotNull(avatarAdmin.lookup(".ico-escudo"));
            assertTrue(admin.getStyleClass().contains("chip-admin") || admin.lookup(".chip-admin") != null);
            assertNull(usuario.lookup(".chip-admin"));
            return null;
        });
    }

    @Test void elIndicadorSeEstiraAlMoversePeroTerminaConSuAltoNormal() throws Exception {
        BarraLateral[] barra = new BarraLateral[1];
        javafx.scene.Node[] indicador = new javafx.scene.Node[1];
        double[] alto = new double[1];
        enHiloFx(() -> {
            barra[0] = crear(new AtomicInteger(), new boolean[1]);
            Scene escena = new Scene(new StackPane(barra[0]), 800, 600);
            barra[0].applyCss();
            barra[0].layout();
            barra[0].seleccionar("a");
            indicador[0] = barra[0].lookup(".indicador-nav");
            alto[0] = ((javafx.scene.layout.Region) indicador[0]).getPrefHeight();
            barra[0].seleccionar("c");
            return null;
        });
        Thread.sleep(1200);
        double[] fin = new double[2];
        enHiloFx(() -> {
            fin[0] = ((javafx.scene.layout.Region) indicador[0]).getPrefHeight();
            fin[1] = indicador[0].getLayoutY() - barra[0].boton("c").getLayoutY();
            return null;
        });
        assertEquals(alto[0], fin[0], 0.5, "tras el viaje el indicador recupera su alto");
        assertEquals(0, fin[1], 0.5, "y queda justo sobre el botón elegido");
    }
}
