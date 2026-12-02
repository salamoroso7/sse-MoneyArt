package it.unisa.c02.moneyart.model.dto;

public class ArtworkSummaryDto {
  private final Integer id;
  private final String nome;
  private final ArtistSummaryDto artista;

  public ArtworkSummaryDto(Integer id, String nome, ArtistSummaryDto artista) {
    this.id = id;
    this.nome = nome;
    this.artista = artista;
  }

  public Integer getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public ArtistSummaryDto getArtista() {
    return artista;
  }
}
