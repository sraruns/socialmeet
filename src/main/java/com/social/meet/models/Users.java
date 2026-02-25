package com.social.meet.models;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Users {

    private Integer id;
    private String username;
    private String name;
    private int age;
    private String gender;
    private String socialStatus;
    private Boolean isFraud;
    private LocalDateTime createdAt;

}
