package dk.dodgame.domain.profession;

import dk.dodgame.domain.skill.model.Skill;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.Set;
import lombok.Getter;

@Entity
@Getter
public class Profession {
  @Id
  private String name;

  @ManyToMany
  @JoinTable(name = "profession_skill",
      joinColumns = @JoinColumn(name = "profession_name"),
      inverseJoinColumns = @JoinColumn(name = "skill_id"))
  private Set<Skill> skills;
}
