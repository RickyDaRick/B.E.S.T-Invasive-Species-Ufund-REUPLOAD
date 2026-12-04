package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/**
 * The {@code Need} class is the need object.
 * <p>
 * This class provides data and property methods for need objects.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 1.1
 * @since 1.0
 */
@Entity
@Table(name = "needs")
public class Need {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @JsonProperty("id")
  private Long id;

  @JsonProperty("name")
  private String name;

  @JsonProperty("description")
  private String description;

  @Column(name = "current_amount", nullable = false)
  @JsonProperty("progress")
  private float progress;

  @JsonProperty("goal")
  private float goal;

  @JsonProperty("location")
  private String location;

  @JsonProperty("startDate")
  private LocalDate startDate;

  @JsonProperty("endDate")
  private LocalDate endDate;

  @JsonProperty("type")
  private int type;

  @JsonProperty("hidden")
  private boolean hidden;

  @Column(name = "proposed", nullable = false)
  @JsonProperty("proposal")
  private boolean proposal;

  @Column(nullable = false)
  @JsonProperty("votes")
  private int votes;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "need_voters", joinColumns = @JoinColumn(name = "need_id"))
  @Column(name = "voter", nullable = false)
  @JsonProperty("voters")
  private List<String> voters = new ArrayList<>();

  protected Need() {}

  /**
   * Constructor of a {@code Need} object.
   * Instatitates and assigns values to a new {@code Need} object.
   *
   * @param id The id of the {@code Need}
   * @param name The name of the {@code Need} (must not be empty or only whitespace)
   * @param description The description that list the details of the {@code Need} (must not be empty or only whitespace, must be less than 500 words)
   * @param progress The progress of the {@code Need} towards the goal (must be greater then or equal to 0 and less then or equal to the goal)
   * @param goal The goal of the {@code Need} (must be more than 0)
   * @param location The name of the location for this {@code Need}
   * @param startDate The date that the {@code Need} goal opened.
   * @param endDate The date when the {@code Need} will close.
   * @param type The type of the {@code Need} that users will fund.
   * @param hidden The hidden value of the {@code Need}.
   */
  public Need(
    Long id,
    String name,
    String description,
    float goal,
    String location,
    LocalDate startDate,
    LocalDate endDate,
    int type,
    boolean hidden,
    boolean proposal,
    int votes
  ) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.goal = goal;
    this.location = location;
    this.startDate = startDate;
    this.endDate = endDate;
    this.type = type;
    this.hidden = hidden;
    this.proposal = proposal;
    this.votes = votes;
  }

  /**
   * Gets the id of the {@code Need}.
   * @return Returns the id of the {@code Need}.
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the id of the {@code Need}.
   * @param id The id to assign the {@code Need}.
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Gets the name of the {@code Need}.
   * @return Returns the name of the {@code Need}.
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the name of the {@code Need}.
   * @param name The name to assign the {@code Need}.
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Sets the type of the {@code Need}.
   * @param type The type to assign the {@code Need}.
   */
  public void setType(int type) {
    this.type = type;
  }

  /**
   * Gets the type of the {@code Need}.
   * @return Returns the type of the {@code Need}.
   */
  public int getType() {
    return type;
  }

  /**
   * Sets the hidden value of the {@code Need}.
   * @param hidden The hidden value to assign the {@code Need}.
   */
  public void setHidden(boolean hidden) {
    this.hidden = hidden;
  }
  /**
   * Sets the proposal value of the {@code Need}.
   * @param proposal The proposal value to assign the {@code Need}.
   */
  public void setProposal(boolean proposal) {
    this.proposal = proposal;
  }

  /**
   * Sets the votes value of the {@code Need}.
   * @param votes The votes value to assign the {@code Need}.
   */
  public void setVotes(int votes) {
    this.votes = votes;
  }

  /**
   * Gets the hidden value of the {@code Need}.
   * @return Returns the hidden value of the {@code Need}.
   */
  public boolean getHidden() {
    return hidden;
  }

  /**
   * Gets the proposal value of the {@code Need}.
   * @return Returns the proposal value of the {@code Need}.
   */
  public boolean getProposal() {
    return proposal;
  }

  /**
   * Gets the votes value of the {@code Need}.
   * @return Returns the votes value of the {@code Need}.
   */
  public int getVotes() {
    return votes;
  }

  public List<String> getVoters() {
    return voters;
  }

  public void setVoters(List<String> voters) {
    this.voters = voters == null ? new ArrayList<>() : new ArrayList<>(voters);
  }
  public static final String STATUS_PENDING = "PENDING";
  public static final String STATUS_APPROVED = "APPROVED";
  public static final String STATUS_REJECTED = "REJECTED";

  @Column(name = "proposed_by", length = 50)
  @JsonProperty("proposedBy")
  private String proposedBy;

  @Column(name = "proposal_status", length = 20)
  @JsonProperty("proposalStatus")
  private String proposalStatus;

  public String getProposedBy() {
    return proposedBy;
  }

  public void setProposedBy(String proposedBy) {
    this.proposedBy = proposedBy;
  }

  public String getProposalStatus() {
    return proposalStatus;
  }

  public void setProposalStatus(String proposalStatus) {
    this.proposalStatus = proposalStatus;
  }

  /**
   * Gets the description of the {@code Need}.
   * @return Returns the description of the {@code Need}.
   */
  public String getDescription() {
    return description;
  }

  /**
   * Sets the description of the {@code Need}.
   * @param id The description to assign the {@code Need}.
   */
  public void setDescription(String description) {
    this.description = description;
  }

  /**
   * Gets the goal of the {@code Need}.
   * @return Returns the goal of the {@code Need}.
   */
  public float getGoal() {
    return goal;
  }

  /**
   * Sets the goal of the {@code Need}.
   * @param goal The goal to assign the {@code Need}.
   */
  public void setGoal(float goal) {
    this.goal = goal;
  }

  /**
   * Gets the location of the {@code Need}.
   * @return Returns the location of the {@code Need}.
   */
  public String getLocation() {
    return location;
  }

  /**
   * Sets the location of the {@code Need}.
   * @param location The location to assign the {@code Need}.
   */
  public void setLocation(String location) {
    this.location = location;
  }

  /**
   * Gets the startDate of the {@code Need}.
   * @return Returns the start date of the {@code Need}.
   */
  public LocalDate getStartDate() {
    return startDate;
  }

  /**
   * Sets the start date of the {@code Need}.
   * @param startDate The start date to assign the {@code Need}.
   */
  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }

  /**
   * Gets the endDate of the {@code Need}.
   * @return Returns the end date of the {@code Need}.
   */
  public LocalDate getEndDate() {
    return endDate;
  }

  /**
   * Sets the end date of the {@code Need}.
   * @param endDate The end date to assign the {@code Need}.
   */
  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }

  /**
   * Checks if {@code Need} object is invalid.
   * Returns a boolean whether or not the object is an invalid {@code Need}.
   * @return If the {@code Need} is invalid or not.
   */
  private boolean getDatesInvalid() {
    boolean datesInvalid;
    if (type == 1) {
      datesInvalid =
        startDate == null ||
        endDate == null ||
        endDate.isBefore(startDate) ||
        startDate.isBefore(LocalDate.now()) ||
        endDate.isBefore(LocalDate.now());
    } else {
      datesInvalid =
        startDate != null && endDate != null && endDate.isBefore(startDate);
    }
    return datesInvalid;
  }

  public boolean isInvalid() {
    return (
      name.isBlank() ||
      description.isBlank() ||
      goal <= 0 ||
      description.length() > 500 ||
      location.isBlank() ||
      getDatesInvalid() ||
      type < 0 ||
      type > 3
    );
  }

  public String getError() {
    if (name.isBlank()) {
      return "Need name cannot be empty.";
    } else if (description.isBlank()) {
      return "Need description cannot be empty.";
    } else if (description.length() > 500) {
      return "Need description must be 500 characters or less.";
    } else if (goal <= 0) {
      return "Need goal must be greater than 0.";
    } else if (location.isBlank()) {
      return "Need location cannot be empty.";
    } else if (getDatesInvalid()) {
      return "Need dates are invalid.";
    } else if (type < 0 || type > 3) {
      return "Need type is invalid.";
    } else {
      return "";
    }
  }

  public float getProgress() {
    return progress;
  }

  public void setProgress(float progress) {
    this.progress = progress;
  }
}
