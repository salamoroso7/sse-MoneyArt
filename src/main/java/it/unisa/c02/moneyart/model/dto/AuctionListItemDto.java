package it.unisa.c02.moneyart.model.dto;

import it.unisa.c02.moneyart.model.beans.Asta;
import java.util.Date;

public class AuctionListItemDto {
  private final Integer id;
  private final Date dataFine;
  private final Asta.Stato stato;
  private final ArtworkSummaryDto opera;
  private final Double prezzoCorrente;

  public AuctionListItemDto(Integer id, Date dataFine, Asta.Stato stato,
                            ArtworkSummaryDto opera, Double prezzoCorrente) {
    this.id = id;
    this.dataFine = dataFine;
    this.stato = stato;
    this.opera = opera;
    this.prezzoCorrente = prezzoCorrente;
  }

  public Integer getId() {
    return id;
  }

  public Date getDataFine() {
    return dataFine;
  }

  public Asta.Stato getStato() {
    return stato;
  }

  public ArtworkSummaryDto getOpera() {
    return opera;
  }

  public Double getPrezzoCorrente() {
    return prezzoCorrente;
  }
}
