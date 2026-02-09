package br.gov.cmb.gtr.entity;

import javax.naming.Name;
import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;

import br.gov.cmb.gtr.enums.StatusContaAd;

@Entry(
    base = "OU=Empregados,OU=Users,OU=CMB,DC=casadamoeda,DC=gov,DC=br",
    objectClasses = {"top","person","organizationalPerson","user"}
)
public class ContaAd {

    @Id
    private Name dn;

    @Attribute(name = "cn")
    private String fullName;

    @Attribute(name = "userAccountControl")
    private Integer userAccountControl;

    @Attribute(name = "physicalDeliveryOfficeName")
    private String physicalDeliveryOfficeName;

    @Attribute(name = "description")
    private String description;

    @Attribute(name = "sAMAccountName")
    private String samAccountName;

    public boolean isDisabled() {
        return userAccountControl != null && (userAccountControl & 0x0002) == 0x0002; // 0x0002 = ACCOUNTDISABLE
    }

    /** Conveniência: converte para o enum do domínio. */
    public StatusContaAd getStatusContaAd() {
        if (userAccountControl == null) return null;
        return isDisabled() ? StatusContaAd.BLOQUEADA : StatusContaAd.DESBLOQUEADA;
    }
}
