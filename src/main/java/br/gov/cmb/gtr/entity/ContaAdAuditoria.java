package br.gov.cmb.gtr.entity;

import br.gov.cmb.gtr.enums.Acao;
import br.gov.cmb.gtr.enums.StatusContaAd;
import jakarta.persistence.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(
    name = "conta_ad_auditoria",
    indexes = {
        @Index(name = "ix_auditoria_matricula_data", columnList = "matricula, data_hora")
    }
)
public class ContaAdAuditoria {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Matrícula no AD (no seu ambiente: physicalDeliveryOfficeName). */
    @Column(nullable = false, length = 30)
    private String matricula;

    /** Username do AD (sAMAccountName). */
    @Column(name = "sam_account_name", length = 100)
    private String samAccountName;

    /** Ação executada nesta auditoria. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Acao acao;

    /** Status local (shadow) antes da operação, se conhecido. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_antes", length = 20)
    private StatusContaAd statusAntes; // BLOQUEADA | DESBLOQUEADA | null

    /** Status observado depois da operação (via UAC do DTO ou confirmação LDAP). */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_depois", length = 20)
    private StatusContaAd statusDepois;

    /** Último userAccountControl observado (decimal/hex). */
    @Column(name = "user_account_control", length = 32)
    private String userAccountControl;

    /**
     * Resultado desta linha de auditoria.
     * Sugestão de valores: "SUCESSO", "ERRO", "DESCONHECIDO".
     * (use enum se preferir)
     */
    @Column(name = "resultado", length = 15)
    private String resultado;

    /** Mensagem livre (ex.: descrição da API AD, detalhe do erro, etc.). */
    @Column(name = "mensagem", length = 1000)
    private String mensagem;

    /** Correlation/exec id da execução (gerado por rotina). */
    @Column(name = "exec_id", length = 50)
    private String execId;

    /** Carimbo de tempo da auditoria (UTC). */
    @Column(name = "data_hora", nullable = false)
    private java.time.OffsetDateTime dataHora;
}
