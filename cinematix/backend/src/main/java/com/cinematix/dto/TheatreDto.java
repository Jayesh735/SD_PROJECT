package com.cinematix.dto;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TheatreDto {
    private Long id;
    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private Integer totalScreens;
}
