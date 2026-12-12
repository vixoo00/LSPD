package cl.duoc.lspd.model;

public class Oficial extends Involucrado {

    public static final String TIPO = "Oficial";

    public static final int RESPETO_MINIMO = 0;
    public static final int RESPETO_MAXIMO = 100;

    public static final String RANGO_CADETE = "Cadete";
    public static final String RANGO_SARGENTO = "Sargento";
    public static final String RANGO_TENIENTE = "Teniente";
    public static final String RANGO_CAPITAN = "Capitán";

    private static final double MONTO_POR_RESPETO = 50;
    private static final double BONO_CADETE = 1000;
    private static final double BONO_SARGENTO = 2000;
    private static final double BONO_TENIENTE = 3500;
    private static final double BONO_CAPITAN = 5000;

    private String rango;
    private int nivelRespeto;

    public Oficial(String codigoFicha,
                   String nombre,
                   int edad,
                   boolean portaArma,
                   String estado,
                   String codigoCaso,
                   String rango,
                   int nivelRespeto) {
        super(codigoFicha, nombre, edad, portaArma, estado, codigoCaso);
        setRango(rango);
        setNivelRespeto(nivelRespeto);
    }

    public String getRango() {
        return rango;
    }

    public void setRango(String rango) {
        if (rango == null || (!rango.equals(RANGO_CADETE)
                && !rango.equals(RANGO_SARGENTO)
                && !rango.equals(RANGO_TENIENTE)
                && !rango.equals(RANGO_CAPITAN)))
        {
            throw new IllegalArgumentException(
                    "El rango debe ser Cadete, Sargento, Teniente o Capitán.");
        }
        this.rango = rango;
    }

    public int getNivelRespeto() {
        return nivelRespeto;
    }

    public void setNivelRespeto(int nivelRespeto) {
        if (nivelRespeto < RESPETO_MINIMO || nivelRespeto > RESPETO_MAXIMO) {
            throw new IllegalArgumentException("El nivel de respeto debe estar entre 0 y 100.");
        }
        this.nivelRespeto = nivelRespeto;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularMontoOperativo() {
        double monto = nivelRespeto * MONTO_POR_RESPETO;

        if (RANGO_CADETE.equals(rango)) {
            monto += BONO_CADETE;
        } else if (RANGO_SARGENTO.equals(rango)) {
            monto += BONO_SARGENTO;
        } else if (RANGO_TENIENTE.equals(rango)) {
            monto += BONO_TENIENTE;
        } else if (RANGO_CAPITAN.equals(rango)) {
            monto += BONO_CAPITAN;
        }

        return monto;
    }
}