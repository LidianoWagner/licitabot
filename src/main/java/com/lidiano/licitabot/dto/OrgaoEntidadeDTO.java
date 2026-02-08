package com.lidiano.licitabot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrgaoEntidadeDTO {

    private String cnpj;
    private String razaoSocial;
    private String esferaId;

    // getters e setters
    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getEsferaId() {
        return esferaId;
    }

    public void setEsferaId(String esferaId) {
        this.esferaId = esferaId;
    }
}