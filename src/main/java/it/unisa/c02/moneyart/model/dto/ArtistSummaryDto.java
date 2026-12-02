package it.unisa.c02.moneyart.model.dto;

public class ArtistSummaryDto {
  private final Integer id;
  private final String username;
  private final int nFollowers;

  public ArtistSummaryDto(Integer id, String username, int nFollowers) {
    this.id = id;
    this.username = username;
    this.nFollowers = nFollowers;
  }

  public Integer getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public int getnFollowers() {
    return nFollowers;
  }
}
