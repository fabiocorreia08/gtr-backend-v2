package br.gov.cmb.gtr.mapper;

import br.gov.cmb.gtr.enums.StatusContaAd;
import java.util.Locale;
import java.util.Optional;

public final class UserAccountControlMapper {

    private static final int UF_ACCOUNTDISABLE = 0x0002;

    private UserAccountControlMapper() {}

    /**
     * Mapeia o valor userAccountControl (string decimal ou hexadecimal) para StatusContaAd.
     * Regras:
     *  - Se o bit 0x0002 (ACCOUNTDISABLE) estiver setado => BLOQUEADA
     *  - Caso contrário => DESBLOQUEADA
     */
    public static Optional<StatusContaAd> toStatus(String userAccountControl) {
        Integer uac = parseUac(userAccountControl);
        if (uac == null) return Optional.empty();
        boolean disabled = (uac & UF_ACCOUNTDISABLE) == UF_ACCOUNTDISABLE;
        return Optional.of(disabled ? StatusContaAd.BLOQUEADA : StatusContaAd.DESBLOQUEADA);
    }

    private static Integer parseUac(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;

        try {
            String u = s.toLowerCase(Locale.ROOT);
            if (u.startsWith("0x")) {
                return Integer.parseUnsignedInt(u.substring(2), 16);
            }
            if (u.endsWith("h")) {
                return Integer.parseUnsignedInt(u.substring(0, u.length() - 1), 16);
            }
            // Tenta detectar hex “puro”
            if (u.matches("[0-9a-f]+") && !u.matches("\\d+")) {
                return Integer.parseUnsignedInt(u, 16);
            }
            // Default: decimal
            return Integer.parseInt(u);
        } catch (Exception e) {
            return null;
        }
    }
}