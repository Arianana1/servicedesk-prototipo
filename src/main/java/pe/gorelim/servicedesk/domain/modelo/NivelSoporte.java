package pe.gorelim.servicedesk.domain.modelo;

/**
 * Niveles de soporte. Cada nivel sabe nombrar su bandeja para una categoría
 * (cuerpos específicos por constante, sin condicionales).
 */
public enum NivelSoporte {
    N1 {
        @Override
        public String bandejaPara(Categoria categoria) {
            return "N1-" + categoria.name();
        }
    },
    N2 {
        @Override
        public String bandejaPara(Categoria categoria) {
            return "N2-" + categoria.name();
        }
    },
    SUPERVISOR_OTI {
        @Override
        public String bandejaPara(Categoria categoria) {
            return BANDEJA_SUPERVISOR;
        }
    };

    public static final String BANDEJA_SUPERVISOR = "SUPERVISOR-OTI";

    public abstract String bandejaPara(Categoria categoria);
}
