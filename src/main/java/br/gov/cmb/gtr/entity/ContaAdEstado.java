package br.gov.cmb.gtr.entity;

import br.gov.cmb.gtr.enums.StatusContaAd;
import jakarta.persistence.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(
    name = "conta_ad_estado",
    indexes = {
        @Index(name = "ux_conta_ad_estado_matricula", columnList = "matricula", unique = true)
    }
)
public class ContaAdEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Matrícula do empregado no AD (physicalDeliveryOfficeName). */
    @Column(nullable = false, length = 30, unique = true)
    private String matricula;

    /** Username no AD (sAMAccountName) — guardamos para referência. */
    @Column(name = "ad_username", length = 100)
    private String username;

    /** Status inferido via userAccountControl (bit ACCOUNTDISABLE 0x0002) ou confirmado por LDAP. */
    @Enumerated(EnumType.STRING)
    @Column(name = "ad_status", length = 20)
    private StatusContaAd status; // BLOQUEADA | DESBLOQUEADA

    /** Momento (UTC) da última atualização de status. */
    @Column(name = "ad_status_at")
    private java.time.OffsetDateTime statusAtualizadoEm;

    /** Último userAccountControl observado (decimal ou hex) — útil para suporte/diagnóstico. */
    @Column(name = "ad_uac_ultimo", length = 32)
    private String ultimoUserAccountControl;
}