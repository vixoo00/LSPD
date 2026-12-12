package cl.duoc.lspd.model;


public class CasoPolicial {

    public static final String ZONA_LOS_SANTOS = "Los Santos";
    public static final String ZONA_BLAINE_COUNTY = "Blaine County";
    public static final String ZONA_PALETO_BAY = "Paleto Bay";

    private String codigoCaso;
    private String nombreOperativo;
    private String zona;

    public CasoPolicial(String codigoCaso, String nombreOperativo, String zona) {
        setCodigoCaso(codigoCaso);
        setNombreOperativo(nombreOperativo);
        setZona(zona);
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

    public String getNombreOperativo() {
        return nombreOperativo;
    }

    public void setNombreOperativo(String nombreOperativo) {
        if (nombreOperativo == null || nombreOperativo.isBlank()) {
            throw new IllegalArgumentException("El nombre del operativo no puede estar vacío.");
        }
        this.nombreOperativo = nombreOperativo.trim();
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        if (ZONA_LOS_SANTOS.equals(zona)
                || ZONA_BLAINE_COUNTY.equals(zona)
                || ZONA_PALETO_BAY.equals(zona)) {
            this.zona = zona;
        } else {
            throw new IllegalArgumentException(
                    "La zona debe ser Los Santos, Blaine County o Paleto Bay.");
        }
    }

    @Override
    public String toString() {
        return codigoCaso + " — " + nombreOperativo + " (" + zona + ")";
    }
}