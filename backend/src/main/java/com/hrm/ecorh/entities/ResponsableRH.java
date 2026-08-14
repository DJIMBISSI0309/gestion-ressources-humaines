package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "responsables_rh")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("RESPONSABLE_RH")
@Audited
@Data
@NoArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)

public class ResponsableRH extends User {

    // private String codeRH;
}
