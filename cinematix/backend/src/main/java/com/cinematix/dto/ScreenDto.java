package com.cinematix.dto;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ScreenDto {
    private Long id;
    private String name;
    private Long theatreId;
    private String theatreName;
    private Integer totalRows;
    private Integer totalColumns;
    private Integer totalSeats;
    private String screenType;
}
