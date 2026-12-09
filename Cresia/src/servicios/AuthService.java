package servicios;

/** CAPA DE NEGOCIO: validación de credenciales. */
public class AuthService {

    private static final String USUARIO = "Admin1";
    private static final String CLAVE = "Empresa1";

    public boolean validar(String usuario, String clave) {
        return USUARIO.equals(usuario) && CLAVE.equals(clave);
    }
}
