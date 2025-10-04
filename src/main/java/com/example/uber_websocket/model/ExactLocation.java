package com.example.uber_websocket.model;


import lombok.*;


@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExactLocation  {
    private double latitude;
    private double longitude;
}
