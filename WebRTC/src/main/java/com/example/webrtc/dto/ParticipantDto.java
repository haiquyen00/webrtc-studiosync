package com.example.webrtc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantDto {
    private Long id;
    private String username;
    private String role;
    private Boolean audioEnabled;
    private Boolean videoEnabled;
    private Integer uid;
}
