package com.lms.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("Faculty")
public class Faculty extends User {

    public Faculty() {
    }

    public Faculty(Long id, String name, String password) {
        super(id, name, password);
    }
}
