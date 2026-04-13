package org.example.util.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Clase de constantes globales del sistema.
 * <p>
 * Contiene:
 * - Headers HTTP
 * - Tipos de documento
 * - Mensajes estándar de respuesta
 * - Códigos de estado HTTP
 * - Expresiones regulares
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constant {

    /// HEADERS HTTP

    /**
     * Identificador único de la petición
     */
    public static final String HEADER_X_RQUID = "X-RqUID";

    /**
     * Canal de origen de la petición
     */
    public static final String HEADER_X_CHANNEL = "X-Channel";

    /**
     * Identificador de la compañía
     */
    public static final String HEADER_X_COMPANY_ID = "X-CompanyId";

    /**
     * Dirección IP del cliente
     */
    public static final String HEADER_X_IP_ADDRESS = "X-IPAddr";

    /**
     * Tipo de documento emitido por el gobierno
     */
    public static final String HEADER_X_GOV_ISSUE_IDENT_TYPE = "X-GovIssueIdentType";

    /**
     * Número de documento
     */
    public static final String HEADER_X_IDENT_SERIAL_NUM = "X-IdentSerialNum";


    /// TIPOS DE DOCUMENTO

    public static final String DOC_TYPE_CC = "CC"; // Cédula de ciudadanía
    public static final String DOC_TYPE_CE = "CE"; // Cédula de extranjería
    public static final String DOC_TYPE_PASSPORT = "PAS";
    public static final String DOC_TYPE_PE = "PE";
    public static final String DOC_TYPE_PT = "PT";
    public static final String DOC_TYPE_TI = "TI";
    public static final String DOC_TYPE_RC = "RC";
    public static final String DOC_TYPE_SC = "SC";
    public static final String DOC_TYPE_CD = "CD";

    /// MENSAJES DE ERROR

    /**
     * Mensaje genérico para errores en consumo de servicios externos.
     * Uso: String.format(ERROR_GETTING_INFORMATION, servicio, motivo)
     */
    public static final String ERROR_GETTING_INFORMATION = "Error consumiendo el servicio [%s], razón: [%s]";


    /// EXPRESIONES REGULARES

    /**
     * Solo números
     */
    public static final String REGEX_NUMERIC = "\\d+";

    /**
     * Solo caracteres alfanuméricos
     */
    public static final String REGEX_ALPHANUMERIC = "[a-zA-Z0-9]+";

}
