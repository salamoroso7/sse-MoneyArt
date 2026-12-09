package it.unisa.c02.moneyart.model.dto;

import it.unisa.c02.moneyart.model.beans.Asta;
import java.util.Date;

public class AuctionListItemDto {

  public AuctionListItemDto() {
  }

  public AuctionListItemDto(Integer id, Date dataFine, Asta.Stato stato, ArtworkSummaryDto opera,
                            Double prezzoCorrente) {
    this.id = id;
    this.dataFine = dataFine;
    this.stato = stato;
    this.opera = opera;
    this.prezzoCorrente = prezzoCorrente;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public Date getDataFine() {
    return dataFine;
  }

  public void setDataFine(Date dataFine) {
    this.dataFine = dataFine;
  }

  public Asta.Stato getStato() {
    return stato;
  }

  public void setStato(Asta.Stato stato) {
    this.stato = stato;
  }

  public ArtworkSummaryDto getOpera() {
    return opera;
  }

  public void setOpera(ArtworkSummaryDto opera) {
    this.opera = opera;
  }

  public Double getPrezzoCorrente() {
    return prezzoCorrente;
  }

  public void setPrezzoCorrente(Double prezzoCorrente) {
    this.prezzoCorrente = prezzoCorrente;
  }

  private Integer id;
  private Date dataFine;
  private Asta.Stato stato;
  private ArtworkSummaryDto opera;
  private Double prezzoCorrente;
}
