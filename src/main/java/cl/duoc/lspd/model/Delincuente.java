package cl.duoc.lspd.model;


public class Delincuente extends Involucrado implements Capturable {

    public static final String TIPO = "Delincuente";

    public static final int BUSQUEDA_MINIMA = 1;
    public static final int BUSQUEDA_MAXIMA = 5;

    public static final String PELIGRO_BAJO = "Bajo";
    public static final String PELIGRO_MEDIO = "Medio";
    public static final String PELIGRO_ALTO = "Alto";
    public static final String PELIGRO_EXTREMO = "Extremo";

    private static final double MONTO_POR_ESTRELLA = 1000;
    private static final double BONO_BAJO = 500;
    private static final double BONO_MEDIO = 1500;
    private static final double BONO_ALTO = 3000;
    private static final double BONO_EXTREMO = 6000;
    private static final double RECARGO_ARMA = 1000;

    private int nivelBusqueda;
    private String nivelPeligro;

    public Delincuente(String codigoFicha,
                       String nombre,
                       int edad,
                       boolean portaArma,
                       String estado,
                       String codigoCaso,
                       int nivelBusqueda,
                       String nivelPeligro) {
        super(codigoFicha, nombre, edad, portaArma, estado, codigoCaso);
        setNivelBusqueda(nivelBusqueda);
        setNivelPeligro(nivelPeligro);
    }

    public int getNivelBusqueda() {
        return nivelBusqueda;
    }

    public void setNivelBusqueda(int nivelBusqueda) {
        if (nivelBusqueda < BUSQUEDA_MINIMA || nivelBusqueda > BUSQUEDA_MAXIMA) {
            throw new IllegalArgumentException("El nivel de búsqueda debe estar entre 1 y 5 estrellas.");
        }
        this.nivelBusqueda = nivelBusqueda;
    }

    public String getNivelPeligro() {
        return nivelPeligro;
    }

    public void setNivelPeligro(String nivelPeligro) {
        if (nivelPeligro == null || (!nivelPeligro.equals(PELIGRO_BAJO)
                && !nivelPeligro.equals(PELIGRO_MEDIO)
                && !nivelPeligro.equals(PELIGRO_ALTO)
                && !nivelPeligro.equals(PELIGRO_EXTREMO))) {
            throw new IllegalArgumentException(
                    "El nivel de peligro debe ser Bajo, Medio, Alto o Extremo.");
        }
        this.nivelPeligro = nivelPeligro;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularMontoOperativo() {
        double monto = nivelBusqueda * MONTO_POR_ESTRELLA;

        if (PELIGRO_BAJO.equals(nivelPeligro)) {
            monto += BONO_BAJO;
        } else if (PELIGRO_MEDIO.equals(nivelPeligro)) {
            monto += BONO_MEDIO;
        } else if (PELIGRO_ALTO.equals(nivelPeligro)) {
            monto += BONO_ALTO;
        } else if (PELIGRO_EXTREMO.equals(nivelPeligro)) {
            monto += BONO_EXTREMO;
        }

        if (isPortaArma()) {
            monto += RECARGO_ARMA;
        }
        return monto;
    }

    @Override
    public String generarOrdenCaptura() {
        String protocolo;
        if (nivelBusqueda >= 4 && isPortaArma()) {
            protocolo = "Despliegue táctico SWAT y detención de alto riesgo";
        } else if (nivelBusqueda >= 4 || isPortaArma()) {
            protocolo = "Patrulla reforzada con precaución por alta prioridad o porte de arma";
        } else {
            protocolo = "Patrulla estándar de detención";
        }
        String arma = isPortaArma() ? "Sí" : "No";
        return "Orden de captura [" + getCodigoFicha() + "] " + getNombre()
                + " | Búsqueda: " + nivelBusqueda + " estrella(s) | Arma: " + arma
                + " | Protocolo: " + protocolo + ".";
    }
}