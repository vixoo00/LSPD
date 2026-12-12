package cl.duoc.lspd.model;


public abstract class Involucrado {

    public static final int EDAD_MINIMA = 18;
    public static final int EDAD_MAXIMA = 80;

    public static final String ESTADO_REGISTRADO = "Registrado";
    public static final String ESTADO_INVESTIGACION = "En investigación";
    public static final String ESTADO_AUDIENCIA = "En audiencia";
    public static final String ESTADO_ARCHIVADO = "Archivado";

    private int id;
    private String codigoFicha;
    private String nombre;
    private int edad;
    private boolean portaArma;
    private String estado;
    private String codigoCaso;

    protected Involucrado(String codigoFicha, String nombre, int edad, boolean portaArma,
                          String estado, String codigoCaso) {
        setCodigoFicha(codigoFicha);
        setNombre(nombre);
        setEdad(edad);
        this.portaArma = portaArma;
        setEstado(estado);
        setCodigoCaso(codigoCaso);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public void setCodigoFicha(String codigoFicha) {
        if (codigoFicha == null || !codigoFicha.trim().matches("LSPD-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código de ficha debe tener el formato LSPD- seguido de 4 dígitos (ej: LSPD-1042).");
        }
        this.codigoFicha = codigoFicha.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El alias o nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < EDAD_MINIMA || edad > EDAD_MAXIMA) {
            throw new IllegalArgumentException("La edad debe estar entre 18 y 80 años.");
        }
        this.edad = edad;
    }

    public boolean isPortaArma() {
        return portaArma;
    }

    public void setPortaArma(boolean portaArma) {
        this.portaArma = portaArma;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!estado.equals(ESTADO_REGISTRADO)
                && !estado.equals(ESTADO_INVESTIGACION)
                && !estado.equals(ESTADO_AUDIENCIA)
                && !estado.equals(ESTADO_ARCHIVADO))) {
            throw new IllegalArgumentException("El estado del involucrado no es válido.");
        }
        this.estado = estado;
    }

    public void avanzarEstado() {
        if (ESTADO_REGISTRADO.equals(estado)) {
            estado = ESTADO_INVESTIGACION;
        } else if (ESTADO_INVESTIGACION.equals(estado)) {
            estado = ESTADO_AUDIENCIA;
        } else if (ESTADO_AUDIENCIA.equals(estado)) {
            estado = ESTADO_ARCHIVADO;
        } else {
            throw new IllegalArgumentException("El involucrado ya se encuentra Archivado.");
        }
    }

    public String getCodigoCaso() {
        return codigoCaso;
    }

    public void setCodigoCaso(String codigoCaso) {
        if (codigoCaso == null || !codigoCaso.trim().matches("CASO-\\d{3}")) {
            throw new IllegalArgumentException(
                    "El código de caso debe tener el formato CASO- seguido de 3 dígitos (ej: CASO-001).");
        }
        this.codigoCaso = codigoCaso.trim();
    }

    public abstract String getTipo();

    public abstract double calcularMontoOperativo();
}