package it.unisa.c02.moneyart.model.dto;

public class ArtworkSummaryDto {

  public ArtworkSummaryDto() {
  }

  public ArtworkSummaryDto(Integer id, String nome, ArtistSummaryDto artista) {
    this.id = id;
    this.nome = nome;
    this.artista = artista;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public ArtistSummaryDto getArtista() {
    return artista;
  }

  public void setArtista(ArtistSummaryDto artista) {
    this.artista = artista;
  }

  private Integer id;
  private String nome;
  private ArtistSummaryDto artista;
}
