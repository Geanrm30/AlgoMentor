package ni.edu.uam.algomentor.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormularioLiquidoTest {

    @Test void lasFilasSeApilanConEspacioYLaPastillaVaAlFinal() {
        var d = FormularioLiquido.disponer(new double[]{54, 54, 62});
        assertArrayEquals(new double[]{0, 68, 136}, d.y(), 0.001);
        assertEquals(136 + 62 + FormularioLiquido.ESPACIO, d.yPastilla(), 0.001);
        assertEquals(d.yPastilla() + FormularioLiquido.ALTO_PASTILLA, d.total(), 0.001);
    }

    @Test void sinFilasSoloQuedaLaPastilla() {
        var d = FormularioLiquido.disponer(new double[0]);
        assertEquals(0, d.y().length);
        assertEquals(0, d.yPastilla(), 0.001);
        assertEquals(FormularioLiquido.ALTO_PASTILLA, d.total(), 0.001);
    }

    @Test void elResorteEmpiezaEnCeroTerminaEnUnoYSePasaUnPoco() {
        assertEquals(0, FormularioLiquido.resorte(0), 0.0001);
        assertEquals(0, FormularioLiquido.resorte(-1), 0.0001);
        assertEquals(1, FormularioLiquido.resorte(1), 0.0001);
        assertEquals(1, FormularioLiquido.resorte(2), 0.0001);
        double maximo = 0;
        for (double t = 0; t <= 1; t += 0.01) {
            maximo = Math.max(maximo, FormularioLiquido.resorte(t));
        }
        assertTrue(maximo > 1.0 && maximo < 1.2, "El rebote debe pasarse algo, pero no demasiado: " + maximo);
        assertEquals(1, FormularioLiquido.resorte(0.99), 0.05);
    }

    @Test void laTarjetaDeCristalCortaLasEsquinasOpuestas() {
        List<double[]> p = TarjetaCristal.puntos(400, 300, 34);
        assertEquals(8, p.size());
        assertArrayEquals(new double[]{34, 0}, p.get(0));           // esquina superior izquierda cortada
        assertArrayEquals(new double[]{0, 34}, p.get(p.size() - 1));
        assertArrayEquals(new double[]{400, 266}, p.get(3));        // esquina inferior derecha cortada
        assertArrayEquals(new double[]{366, 300}, p.get(4));
        for (double[] punto : p) {
            assertTrue(punto[0] >= 0 && punto[0] <= 400 && punto[1] >= 0 && punto[1] <= 300);
        }
    }

    /** Extremos (minX, maxX, minY, maxY) de los puntos por los que pasa el contorno. */
    private static double[] extremos(java.util.List<javafx.scene.shape.PathElement> trazo) {
        double[] r = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
        for (var e : trazo) {
            double x, y;
            if (e instanceof javafx.scene.shape.MoveTo m) { x = m.getX(); y = m.getY(); }
            else if (e instanceof javafx.scene.shape.LineTo l) { x = l.getX(); y = l.getY(); }
            else if (e instanceof javafx.scene.shape.CubicCurveTo c) { x = c.getX(); y = c.getY(); }
            else continue;
            r[0] = Math.min(r[0], x); r[1] = Math.max(r[1], x);
            r[2] = Math.min(r[2], y); r[3] = Math.max(r[3], y);
        }
        return r;
    }

    @Test void elCuelloSeAbreEnLosExtremosYSeAfinaEnElCentro() {
        var trazo = FormularioLiquido.contornoCuello(200, 60, 100, 40);
        double[] c = extremos(trazo);
        assertTrue(c[1] - c[0] > 60 + 10, "ancho de los extremos: " + (c[1] - c[0]));
        assertEquals(100, c[2], 0.01);
        assertEquals(140, c[3], 0.01);
        assertEquals(200, (c[0] + c[1]) / 2, 0.01);
        var path = new javafx.scene.shape.Path(trazo);
        path.setFill(javafx.scene.paint.Color.BLACK);
        assertTrue(path.contains(200, 120), "el centro del cuello está lleno");
        assertFalse(path.contains(200 - 34, 120), "a media altura el cuello es más fino que en los extremos");
        assertTrue(path.contains(200 - 34, 101), "en el extremo el cuello se ensancha");
    }

    @Test void unHuecoMuyCortoNoDesbordaElContorno() {
        double[] c = extremos(FormularioLiquido.contornoCuello(100, 40, 10, 3));
        assertEquals(10, c[2], 0.01);
        assertEquals(13, c[3], 0.01);
    }
}
