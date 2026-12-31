package cl.nomirarcielo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public boolean activado = true;
    /** Radio del círculo, en grados. */
    public float intensidad = 30f;
    /** Cuánto tarda el movimiento, en segundos. */
    public float duracion = 1.2f;
    /** Segundos mirando el cielo antes de que la cámara reaccione. */
    public float espera = 0f;
    public int vueltas = 1;
    /** Grados por debajo del horizonte donde termina la vista. */
    public float destino = 20f;
    /** Grados por encima del horizonte a partir de los que cuenta como mirar el cielo. */
    public float umbral = 5f;
    public boolean activoConElytra = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config actual;

    private static Path ruta() {
        return FabricLoader.getInstance().getConfigDir().resolve("nomirarcielo.json");
    }

    public static Config get() {
        if (actual == null) cargar();
        return actual;
    }

    private static void cargar() {
        actual = new Config();
        if (!Files.exists(ruta())) {
            guardar();
            return;
        }
        try {
            Config leida = GSON.fromJson(Files.readString(ruta()), Config.class);
            if (leida != null) actual = leida;
        } catch (IOException | RuntimeException e) {
            System.err.println("[nomirarcielo] No se pudo leer la configuración: " + e.getMessage());
        }
        actual.limitar();
    }

    private void limitar() {
        intensidad = entre(intensidad, 0, 45);
        duracion = entre(duracion, 0.2f, 5);
        espera = entre(espera, 0, 5);
        vueltas = (int) entre(vueltas, 1, 5);
        destino = entre(destino, 5, 80);
        umbral = entre(umbral, 1, 80);
    }

    private static float entre(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public static void guardar() {
        try {
            Files.writeString(ruta(), GSON.toJson(get()));
        } catch (IOException e) {
            System.err.println("[nomirarcielo] No se pudo guardar la configuración: " + e.getMessage());
        }
    }
}
