package org.example.util.validation;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.example.exception.server.ApiException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import static org.example.util.constant.Constant.DOC_TYPE_CC;
import static org.example.util.constant.Constant.DOC_TYPE_CD;
import static org.example.util.constant.Constant.DOC_TYPE_CE;
import static org.example.util.constant.Constant.DOC_TYPE_PASSPORT;
import static org.example.util.constant.Constant.DOC_TYPE_PE;
import static org.example.util.constant.Constant.DOC_TYPE_PT;
import static org.example.util.constant.Constant.DOC_TYPE_RC;
import static org.example.util.constant.Constant.DOC_TYPE_SC;
import static org.example.util.constant.Constant.DOC_TYPE_TI;
import static org.example.util.constant.Constant.HEADER_X_CHANNEL;
import static org.example.util.constant.Constant.HEADER_X_COMPANY_ID;
import static org.example.util.constant.Constant.HEADER_X_GOV_ISSUE_IDENT_TYPE;
import static org.example.util.constant.Constant.HEADER_X_IDENT_SERIAL_NUM;
import static org.example.util.constant.Constant.HEADER_X_IP_ADDRESS;
import static org.example.util.constant.Constant.HEADER_X_RQUID;
import static org.example.util.constant.Constant.REGEX_ALPHANUMERIC;
import static org.example.util.constant.Constant.REGEX_NUMERIC;

@Slf4j
@Component
public class HeaderValidation {

    private static final List<String> REQUIRED_HEADERS = Arrays.asList(
            HEADER_X_RQUID,
            HEADER_X_CHANNEL,
            HEADER_X_COMPANY_ID,
            HEADER_X_IP_ADDRESS
    );

    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            DOC_TYPE_CC, DOC_TYPE_CE, DOC_TYPE_PASSPORT,
            DOC_TYPE_PE, DOC_TYPE_PT, DOC_TYPE_TI,
            DOC_TYPE_RC, DOC_TYPE_SC, DOC_TYPE_CD
    );

    private static final List<String> NUMERIC_HEADERS = Arrays.asList(
            HEADER_X_RQUID,
            HEADER_X_IDENT_SERIAL_NUM
    );

    private static final List<String> ALPHANUMERIC_HEADERS = Arrays.asList(
            HEADER_X_CHANNEL,
            HEADER_X_COMPANY_ID
    );

    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,<>?/`~\\s€¥±÷×√©®™¶\\u00A0\\u2000-\\u200B]");

    /* =========================
       MÉTODO PRINCIPAL
       ========================= */

    public void validateHeaders(HttpHeaders headers) {

        validateRequiredHeaders(headers);
        validateNumericHeaders(headers);
        validateAlphaNumericHeaders(headers);

    }

    /* =========================
       VALIDACIONES
       ========================= */

    private void validateRequiredHeaders(HttpHeaders headers) {

        for (String header : REQUIRED_HEADERS) {

            String value = headers.getFirst(header);

            if (StringUtils.isBlank(value)) {

                log.info("Header requerido nulo o vacío");

                throw badRequest();

            }

            if (SPECIAL_CHAR_PATTERN.matcher(value).find()) {

                log.info("Header contiene caracteres especiales no permitidos");

                throw badRequest();

            }

        }

        String documentType = headers.getFirst(HEADER_X_GOV_ISSUE_IDENT_TYPE);

        if (Objects.nonNull(documentType) && !ALLOWED_DOCUMENT_TYPES.contains(documentType.toUpperCase())) {

            log.info("Tipo de documento no permitido");

            throw badRequest();

        }

    }

    private void validateNumericHeaders(HttpHeaders headers) {

        for (String header : NUMERIC_HEADERS) {

            String value = headers.getFirst(header);

            if (value != null && !value.matches(REGEX_NUMERIC)) {

                log.info("Header debe ser numérico: {}", header);

                throw badRequest();

            }

        }

    }

    private void validateAlphaNumericHeaders(HttpHeaders headers) {

        for (String header : ALPHANUMERIC_HEADERS) {

            String value = headers.getFirst(header);

            if (value == null || !value.matches(REGEX_ALPHANUMERIC)) {

                log.info("Header debe ser alfanumérico: {}", header);
                throw badRequest();

            }

        }

    }

    /* =========================
       UTIL
       ========================= */

    public static String getHeaderValue(HttpHeaders headers, String targetHeader) {

        List<String> values = headers.get(targetHeader);

        return (values != null && !values.isEmpty()) ? values.get(0) : "";

    }

    private ApiException badRequest() {

        return new ApiException(
                String.valueOf(HttpStatus.BAD_REQUEST.value()),
                HttpStatus.BAD_REQUEST,
                HttpStatus.BAD_REQUEST.getReasonPhrase()
        );

    }

}
