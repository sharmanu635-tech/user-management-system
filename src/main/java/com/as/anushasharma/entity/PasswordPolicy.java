package com.as.anushasharma.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "password_policy")
@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PasswordPolicy implements Serializable {

    @Id
    private Integer id;

    @Column(nullable = false)
    private Integer minLength;

    @Column(nullable = false)
    private Integer maxLength;

    private boolean requireUppercase;
    private boolean requireLowercase;
    private boolean requireDigit;
    private boolean requireSpecialCharacter;
    private boolean allowWhitespace;
    private boolean blockEmailName;

    @Column(nullable = false)
    private Integer minEmailNameLength;
}