package com.example.webrtc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrackDto {
    private Long id;
    private String title;
    private String artist;
    private String fileUrl;
    private Integer durationSeconds;
    private Long fileSize;
}
