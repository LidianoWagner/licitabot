package com.lidiano.licitabot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LicitacaoDTO {

    private String numeroControlePNCP;
    private String objetoCompra;
    private String modalidadeNome;
    private String modoDisputaNome;

    private BigDecimal valorTotalEstimado;

    private LocalDateTime dataPublicacaoPncp;
    private LocalDateTime dataAberturaProposta;
    private LocalDateTime dataEncerramentoProposta;

    private OrgaoEntidadeDTO orgaoEntidade;
    private UnidadeOrgaoDTO unidadeOrgao;

    // getters e setters
    public String getNumeroControlePNCP() {
        return numeroControlePNCP;
    }

    public void setNumeroControlePNCP(String numeroControlePNCP) {
        this.numeroControlePNCP = numeroControlePNCP;
    }

    public String getObjetoCompra() {
        return objetoCompra;
    }

    public void setObjetoCompra(String objetoCompra) {
        this.objetoCompra = objetoCompra;
    }

    public String getModalidadeNome() {
        return modalidadeNome;
    }

    public void setModalidadeNome(String modalidadeNome) {
        this.modalidadeNome = modalidadeNome;
    }

    public String getModoDisputaNome() {
        return modoDisputaNome;
    }

    public void setModoDisputaNome(String modoDisputaNome) {
        this.modoDisputaNome = modoDisputaNome;
    }

    public BigDecimal getValorTotalEstimado() {
        return valorTotalEstimado;
    }

    public void setValorTotalEstimado(BigDecimal valorTotalEstimado) {
        this.valorTotalEstimado = valorTotalEstimado;
    }

    public LocalDateTime getDataPublicacaoPncp() {
        return dataPublicacaoPncp;
    }

    public void setDataPublicacaoPncp(LocalDateTime dataPublicacaoPncp) {
        this.dataPublicacaoPncp = dataPublicacaoPncp;
    }

    public LocalDateTime getDataAberturaProposta() {
        return dataAberturaProposta;
    }

    public void setDataAberturaProposta(LocalDateTime dataAberturaProposta) {
        this.dataAberturaProposta = dataAberturaProposta;
    }

    public LocalDateTime getDataEncerramentoProposta() {
        return dataEncerramentoProposta;
    }

    public void setDataEncerramentoProposta(LocalDateTime dataEncerramentoProposta) {
        this.dataEncerramentoProposta = dataEncerramentoProposta;
    }

    public OrgaoEntidadeDTO getOrgaoEntidade() {
        return orgaoEntidade;
    }

    public void setOrgaoEntidade(OrgaoEntidadeDTO orgaoEntidade) {
        this.orgaoEntidade = orgaoEntidade;
    }

    public UnidadeOrgaoDTO getUnidadeOrgao() {
        return unidadeOrgao;
    }

    public void setUnidadeOrgao(UnidadeOrgaoDTO unidadeOrgao) {
        this.unidadeOrgao = unidadeOrgao;
    }
}
