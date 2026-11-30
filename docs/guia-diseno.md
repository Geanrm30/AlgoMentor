# Guía de diseño de AlgoMentor

Lo aprendido de los videos de referencia que envió el usuario y de las decisiones tomadas al aplicarlos en JavaFX 21.
Sirve como memoria del proyecto: léela antes de tocar la interfaz.

## 1. Principios generales

- **Una sola paleta, un solo acento.** Fondo morado de malla; acento lila/violeta (`#c4b5fd`, `#8b5cf6`); botón principal
  de violeta a magenta (`#7c3aed` a `#c026d3`). Se retiraron el cian y el azul: las mezclas de varios acentos se ven
  desordenadas (el usuario lo señaló dos veces). Los colores de datos (aristas activas, discos, nodos) son la excepción.
- **Vidrio, no cajas negras.** Campos, combos y botones secundarios son blanco con 10 % de opacidad y borde blanco de
  20 a 22 %. Nada de negro sólido ni de marcos blancos gruesos (eso solo existe en alto contraste).
- **Menos es más.** Se quitaron títulos de página repetidos, explicaciones duplicadas, el menú de comandos y el audio.
  Cada pantalla tiene un título de tarjeta, no de página y de tarjeta a la vez.
- **El movimiento comunica.** Cada animación responde a una acción (guardar, eliminar, cambiar de sección); no hay
  movimiento decorativo constante en la aplicación (el fondo es estático y en caché).
- **Todo con una escala.** Las fuentes usan `em` para que el tamaño de letra de Accesibilidad escale todo.

## 2. Estructura de pantalla (video de la barra lateral)

- **Barra lateral** con grupos (Mi avance, Aprender, Herramientas), íconos vectoriales y atajos junto al nombre.
- **Indicador deslizante**: un píldora de degradado detrás del elemento activo. Se mueve entre elementos con un
  efecto líquido: el borde que va delante llega rápido (300 ms) y el de atrás lo sigue (430 ms), así que se estira
  durante el viaje y se recoge al llegar. Texto activo oscuro sobre el degradado claro.
- **Se contrae** a solo íconos con animación de ancho (260 ms) y se recuerda la preferencia.
- **Barra superior transparente** con menús (Archivo, Ver, Ayuda) y un chip de usuario a la derecha.
- **Avatar por rol:** escudo dorado (degradado ámbar a rosa) para administrador; persona violeta para el resto.

## 3. Vidrio esmerilado (video de las tarjetas de vidrio)

Intentos y conclusión:

1. **Capturar lo que hay detrás de la ventana** (escritorio, IDE) y difuminarlo: se descartó. Se veía oscuro, con
   duplicados, y el usuario dijo "se ve muy mal el fondo".
2. **WebView con `backdrop-filter`**: no se aplica en JavaFX WebView y pesa unos 43 MB. Se descartó; no se usa JS.
3. **Solución final:** el fondo morado de malla se dibuja una vez como imagen (1600 x 900, recortada). Cada panel
   (`.card`, `.lateral`, `.summary-card`) lleva un `ImageView` sin gestionar con una copia borrosa (480 x 270 con
   desenfoque 11 y un velo claro), del tamaño de la escena y alineada con `sceneToLocal`, recortada con el contorno del
   panel. Se puede apagar en Ver, Fondo.

Lecciones técnicas:
- `Node.lookupAll` solo admite **un** selector; hay que buscar `.card`, `.lateral`, etc. por separado.
- Las cintas del fondo se salen del área: hay que recortar el nodo antes del `snapshot` o la imagen sale corrida y oscura.
- El vidrio necesita un fondo quieto para alinearse; por eso el login ya no mueve las cintas.
- Las tarjetas son `rgba(255,255,255,0.055)` con borde `rgba(255,255,255,0.13)` y sombra suave (24 px, desplazada 8).

## 4. Login líquido (videos de los dos logins)

Se combinaron una **pastilla líquida** y una **tarjeta de vidrio**:

- Estado inicial: solo una pastilla blanca "Entrar". Al pulsarla, los campos **brotan** de ella con un resorte
  (`1 - e^(-5.5t) * cos(9.5t)`, 820 ms) y se separan con **cuellos** que se estiran y se afinan.
- Un único **progreso 0..1** controla filas, cuellos, pastilla y alto del contenedor: todo es coherente y fácil de probar.
- Los **cuellos** tienen contorno de gota: lados curvos que se abren en los extremos (acuerdo de hasta 16 px) y se afinan
  en el centro; nunca cruzan un campo.
- Al enviar, los campos se **funden** de nuevo en la pastilla, que **se encoge a un círculo con un giro** (el texto es
  "comido" por un ícono). Mínimo 800 ms de espera visible para que no parpadee.
- Éxito: la pastilla se ensancha con un check verde. Error: se pone **roja** un instante y aparece un aviso rojo con
  ícono sobre los campos (`campo-error`), que se quita al volver a escribir.
- Tarjeta con **esquinas opuestas cortadas** (chaflán de 34 px) y bordes con degradado; el vidrio usa ese mismo contorno.
- Transición login a aplicación: el login se disuelve y la barra lateral entra deslizándose; la tarjeta no debe saltar al
  abrirse (se ancla la parte superior y crece hacia abajo).
- Trampas encontradas: un estado en carrera dejaba la pastilla en blanco tras un error (hay que detener el giro y el
  retraso del texto); los cuellos no deben cruzar los campos; `Interpolator.SPLINE` no admite valores mayores que 1,
  por eso el rebote es un interpolador propio.

## 5. Efectos de botón (video del botón Eliminar)

- El efecto del botón **Eliminar** (la papelera "se come" el texto y abre la tapa) se generalizó: `EfectosBoton` asigna un
  ícono según el texto del botón y una animación por acción: Actualizar (gira), Guardar, Exportar, Limpiar, Verificar,
  Simular, Generar entrada, etc.
- Guardar, eliminar y verificar usan además un estado final explícito (`exito` / `fallo` / `resultado`) con color
  (verde o rojo) y regreso al estado normal.
- Papelera: dos piezas de 24 px (cuerpo y tapa) con escala y posición de la forma desactivadas, dentro de un grupo
  escalado a 16 px; si no, el ícono sale cuadrado.
- Los botones primarios llevan degradado violeta a magenta y sombra; los secundarios son vidrio y se iluminan al pasar
  el ratón (blanco 18 %, borde 38 %).

## 6. Fondo de malla

- Manchas de color difuminadas (radiales) en violeta, magenta, índigo y lila, más partículas tenues y tres cintas
  luminosas con borde. En la aplicación es estático y en caché; en el login puede animarse.
- Tema claro: manchas lila, rosa y azul claro sobre `#eef0f8`; las tarjetas pasan a blanco translúcido.

## 7. Tablas, campos y plano técnico

- Tabla: fondo blanco 4 %, cabecera blanco 8 %, filas alternadas 3 %, fila elegida lila al 28 %, sin borde grueso.
- Campos: relleno blanco 10 %, borde 20 %, al enfocar borde lila; el marcador de posición en blanco 45 %.
- **Plano técnico del simulador:** franja violeta oscura translúcida con **cuadrícula blanca tenue** (`cuadricula.png`),
  borde blanco 22 %; celdas activas en degradado violeta con un resplandor lila.
- Las celdas del arreglo tienen mínimo 52 px **pero nunca menos que su texto** (un `-34` no debe verse como `...`).

## 8. Reglas para trabajar la interfaz

1. Probar con Xvfb y `-Dprism.order=sw`; capturar con `scene.snapshot` y revisar la imagen antes de dar algo por hecho.
2. La lógica de movimiento va en funciones puras con pruebas (disposición, resorte, contorno del cuello); lo visual se
   comprueba con pruebas de interfaz.
3. Verificar en tema oscuro, tema claro y alto contraste (el alto contraste conserva sus colores propios).
4. En FXML, `styleClass` va separado por comas.
5. Las capturas son estáticas: el movimiento real hay que revisarlo en la pantalla del usuario (Windows, Segoe UI).
6. Los colores se definen como variables (`-ac-*`) en `.root` y se reutilizan; no escribir colores sueltos.
