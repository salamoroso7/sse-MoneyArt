package it.unisa.c02.moneyart.model.dto;

public class ArtistSummaryDto {

  public ArtistSummaryDto() {
  }

  public ArtistSummaryDto(Integer id, String username, int numFollowers) {
    this.id = id;
    this.username = username;
    this.numFollowers = numFollowers;
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public int getNumFollowers() {
    return numFollowers;
  }

  public void setNumFollowers(int numFollowers) {
    this.numFollowers = numFollowers;
  }

  private Integer id;
  private String username;
  private int numFollowers;
}
