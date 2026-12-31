package cl.nomirarcielo;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

public class PantallaConfig extends Screen {
    private final Screen anterior;
    private int fila;

    public PantallaConfig(Screen anterior) {
        super(Text.literal("No Mires el Cielo"));
        this.anterior = anterior;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        fila = 0;

        boton(() -> "Mod: " + (c.activado ? "activado" : "desactivado"), () -> c.activado = !c.activado);
        slider("Intensidad", 0, 45, 1, c.intensidad, v -> c.intensidad = v, v -> (int) v.floatValue() + "°");
        slider("Duración del giro", 0.2f, 5, 0.1f, c.duracion, v -> c.duracion = v, PantallaConfig::segundos);
        slider("Espera antes de girar", 0, 5, 0.1f, c.espera, v -> c.espera = v, PantallaConfig::segundos);
        slider("Vueltas", 1, 5, 1, c.vueltas, v -> c.vueltas = Math.round(v), v -> String.valueOf(Math.round(v)));
        slider("Termina mirando abajo", 5, 80, 1, c.destino, v -> c.destino = v, v -> (int) v.floatValue() + "°");
        slider("Se activa sobre", 1, 80, 1, c.umbral, v -> c.umbral = v, v -> (int) v.floatValue() + "°");
        boton(() -> "Con elytra: " + (c.activoConElytra ? "sí" : "no"), () -> c.activoConElytra = !c.activoConElytra);

        addDrawableChild(ButtonWidget.builder(Text.literal("Listo"), b -> close())
                .dimensions(width / 2 - 100, siguienteY() + 4, 200, 20).build());
    }

    private static String segundos(float v) {
        return String.format(Locale.ROOT, "%.1f s", v);
    }

    private int siguienteY() {
        return 28 + 22 * fila++;
    }

    private void boton(java.util.function.Supplier<String> etiqueta, Runnable accion) {
        addDrawableChild(ButtonWidget.builder(Text.literal(etiqueta.get()), b -> {
            accion.run();
            b.setMessage(Text.literal(etiqueta.get()));
        }).dimensions(width / 2 - 100, siguienteY(), 200, 20).build());
    }

    private void slider(String nombre, float min, float max, float paso, float inicial,
                        Consumer<Float> guardar, Function<Float, String> formato) {
        addDrawableChild(new SliderWidget(width / 2 - 100, siguienteY(), 200, 20,
                Text.literal(nombre + ": " + formato.apply(inicial)), (inicial - min) / (max - min)) {
            private float actual() {
                float v = (float) (min + value * (max - min));
                return Math.round(v / paso) * paso;
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(nombre + ": " + formato.apply(actual())));
            }

            @Override
            protected void applyValue() {
                guardar.accept(actual());
            }
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
    }

    @Override
    public void close() {
        Config.guardar();
        client.setScreen(anterior);
    }
}
