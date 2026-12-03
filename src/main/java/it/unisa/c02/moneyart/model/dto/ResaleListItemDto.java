package it.unisa.c02.moneyart.model.dto;

import it.unisa.c02.moneyart.model.beans.Rivendita;

public class ResaleListItemDto {
  private final Integer id;
  private final Rivendita.Stato stato;
  private final ArtworkSummaryDto opera;
  private final double prezzo;

  public ResaleListItemDto(Integer id, Rivendita.Stato stato, ArtworkSummaryDto opera,
                           double prezzo) {
    this.id = id;
    this.stato = stato;
    this.opera = opera;
    this.prezzo = prezzo;
  }

  public Integer getId() {
    return id;
  }

  public Rivendita.Stato getStato() {
    return stato;
  }

  public ArtworkSummaryDto getOpera() {
    return opera;
  }

  public double getPrezzo() {
    return prezzo;
  }
}
