package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "administrateurs")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("ADMINISTRATEUR")
@Audited
@Data
@NoArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Administrateur extends User {

    // private String adminCode;
}
