package cl.ironcore.util;

import cl.ironcore.modelo.Plan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Reglas de validación del formulario de socios. */
public final class Validador {

    private static final Pattern SOLO_LETRAS = Pattern.compile("^[\\p{L}]+([ '\\-][\\p{L}]+)*$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+?\\d{8,11}$");

    private Validador() { }

    /**
     * Devuelve la lista de errores encontrados. Si está vacía, los datos son válidos.
     */
    public static List<String> validarSocio(String rut, String nombre, String apellido, String correo,
                                            String telefono, LocalDate fecha, Plan plan) {
        List<String> errores = new ArrayList<>();

        if (!esRutValido(rut)) {
            errores.add("• RUT inválido. Formato esperado: 12345678-5 (con dígito verificador correcto).");
        }
        if (nombre == null || !SOLO_LETRAS.matcher(nombre.trim()).matches()) {
            errores.add("• El nombre es obligatorio y solo puede contener letras.");
        }
        if (apellido == null || !SOLO_LETRAS.matcher(apellido.trim()).matches()) {
            errores.add("• El apellido es obligatorio y solo puede contener letras.");
        }
        if (correo == null || !CORREO.matcher(correo.trim()).matches()) {
            errores.add("• El correo no tiene un formato válido.");
        }
        if (telefono == null || !TELEFONO.matcher(telefono.replace(" ", "")).matches()) {
            errores.add("• El teléfono debe tener entre 8 y 11 dígitos.");
        }
        if (fecha == null) {
            errores.add("• Debes indicar la fecha de inscripción.");
        } else if (fecha.isAfter(LocalDate.now())) {
            errores.add("• La fecha de inscripción no puede ser futura.");
        }
        if (plan == null) {
            errores.add("• Debes seleccionar un plan.");
        }
        return errores;
    }

    /** Quita puntos y espacios y deja el RUT como 12345678-5 (K en mayúscula). */
    public static String normalizarRut(String rut) {
        return rut == null ? "" : rut.replace(".", "").replace(" ", "").toUpperCase();
    }

    /** Valida formato y dígito verificador (módulo 11). */
    public static boolean esRutValido(String rutIngresado) {
        String rut = normalizarRut(rutIngresado);
        if (!rut.matches("^\\d{7,8}-[\\dK]$")) {
            return false;
        }
        String cuerpo = rut.substring(0, rut.length() - 2);
        char dvIngresado = rut.charAt(rut.length() - 1);
        return calcularDv(cuerpo) == dvIngresado;
    }

    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) return '0';
        if (resto == 10) return 'K';
        return (char) ('0' + resto);
    }
}
