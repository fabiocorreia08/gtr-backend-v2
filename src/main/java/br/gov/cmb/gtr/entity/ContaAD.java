package br.gov.cmb.gtr.entity;

import javax.naming.Name;

import org.springframework.ldap.odm.annotations.Attribute;
import org.springframework.ldap.odm.annotations.Entry;
import org.springframework.ldap.odm.annotations.Id;

@Entry(base = "OU=Empregados,OU=Users,OU=CMB,DC=casadamoeda,DC=gov,DC=br", objectClasses = { "top", "person",
		"organizationalPerson", "user" })
public class ContaAD {
	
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
		return userAccountControl != null && (userAccountControl & 0x0002) == 0x0002;
	}
}
