package cl.nomirarcielo;

/** Matemática del giro. No usa nada de Minecraft. */
public final class Trayectoria {
    private Trayectoria() {}

    /** Suaviza el inicio y el final (easeInOutCubic). */
    public static double suavizar(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    /**
     * Devuelve {yaw, pitch} para un avance t entre 0 y 1.
     * La vista dibuja círculos mientras el centro del círculo baja hasta pitchFinal.
     * El círculo queda siempre por debajo de la línea de bajada, así que nunca sube más que al empezar.
     *
     * @param radio   intensidad, en grados
     * @param vueltas cantidad de círculos
     * @param sentido 1 o -1
     */
    public static float[] calcular(double t, float yawInicial, float pitchInicial, float pitchFinal,
                                   float radio, int vueltas, int sentido) {
        double e = suavizar(Math.max(0, Math.min(1, t)));
        double angulo = 2 * Math.PI * vueltas * e;

        double yaw = yawInicial + sentido * radio * Math.sin(angulo);
        double pitch = pitchInicial + (pitchFinal - pitchInicial) * e
                + radio * (1 - Math.cos(angulo));

        return new float[] {(float) yaw, (float) Math.max(-90, Math.min(90, pitch))};
    }
}
