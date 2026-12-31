package cl.nomirarcielo;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.concurrent.ThreadLocalRandom;

public final class ControladorCamara {
    private ControladorCamara() {}

    private static boolean animando;
    private static int ticksMirando;
    private static double progreso;
    private static long ultimoNano;
    private static float yawInicial;
    private static float pitchInicial;
    private static int sentido = 1;
    private static ClientPlayerEntity jugador;

    /** 20 veces por segundo: decide si hay que empezar el giro. */
    public static void tick(MinecraftClient client) {
        if (animando) return;

        if (!estaMirandoElCielo(client)) {
            ticksMirando = 0;
            return;
        }
        ticksMirando++;
        if (ticksMirando >= Math.round(Config.get().espera * 20)) {
            empezar(client.player);
        }
    }

    private static boolean estaMirandoElCielo(MinecraftClient client) {
        Config cfg = Config.get();
        ClientPlayerEntity p = client.player;
        if (!cfg.activado || p == null || client.world == null || client.currentScreen != null) return false;
        if (!p.isAlive() || p.isSleeping()) return false;
        // El Nether tiene techo, así que no hay cielo.
        if (client.world.getDimension().hasCeiling()) return false;
        if (p.isFallFlying() && !cfg.activoConElytra) return false;
        // En Minecraft, pitch negativo significa mirar hacia arriba.
        if (p.getPitch() > -cfg.umbral) return false;

        double alcance = Math.min(client.options.getViewDistance().getValue() * 16, 256);
        Vec3d ojos = p.getCameraPosVec(1.0f);
        Vec3d fin = ojos.add(p.getRotationVec(1.0f).multiply(alcance));
        HitResult golpe = client.world.raycast(new RaycastContext(
                ojos, fin, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.ANY, p));
        return golpe.getType() == HitResult.Type.MISS;
    }

    private static void empezar(ClientPlayerEntity p) {
        animando = true;
        jugador = p;
        ticksMirando = 0;
        progreso = 0;
        ultimoNano = System.nanoTime();
        yawInicial = p.getYaw();
        pitchInicial = p.getPitch();
        sentido = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
    }

    /** En cada frame: mueve la cámara y pisa lo que haya hecho el mouse. */
    public static void frame(MinecraftClient client) {
        if (!animando) return;

        ClientPlayerEntity p = client.player;
        // Si el jugador cambió (salió del mundo, murió, cambió de dimensión), se cancela.
        if (p == null || p != jugador || !p.isAlive() || !Config.get().activado) {
            animando = false;
            jugador = null;
            return;
        }

        long ahora = System.nanoTime();
        double delta = Math.min((ahora - ultimoNano) / 1_000_000_000.0, 0.1);
        ultimoNano = ahora;
        if (client.isPaused() || client.currentScreen != null) return;

        Config cfg = Config.get();
        progreso = Math.min(1, progreso + delta / cfg.duracion);
        float[] rot = Trayectoria.calcular(progreso, yawInicial, pitchInicial, cfg.destino,
                cfg.intensidad, cfg.vueltas, sentido);

        p.setYaw(rot[0]);
        p.setPitch(rot[1]);
        p.prevYaw = rot[0];
        p.prevPitch = rot[1];

        if (progreso >= 1) {
            animando = false;
            jugador = null;
        }
    }
}
