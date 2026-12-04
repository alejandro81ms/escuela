-- Equivalentes de prueba de las funciones externas de Oracle.
CREATE ALIAS GENERAR_EMAIL AS 'String email(String nombre, String paterno, String materno) {
    return String.join(".", nombre, paterno, materno).toLowerCase(java.util.Locale.ROOT) + "@alumnos.com";
}';
CREATE ALIAS GENERAR_MATRICULA AS 'String matricula(String nombre, String paterno, String materno) {
    String datos = String.join(".", nombre, paterno, materno);
    return "A" + java.util.UUID.nameUUIDFromBytes(datos.getBytes(java.nio.charset.StandardCharsets.UTF_8))
            .toString().replace("-", "").substring(0, 9);
}';
