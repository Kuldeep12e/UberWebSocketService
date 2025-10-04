package com.example.uber_websocket.controller;

import com.example.uber_websocket.dto.RideRequestDto;
import com.example.uber_websocket.dto.RideResponseDto;
import com.example.uber_websocket.dto.UpdateBookingRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@RestController
@RequestMapping("/api/socket")
public class DriverRequestController {

    private final SimpMessagingTemplate messagingTemplate;
    private final RestTemplate restTemplate;

    // Constructor injection
    public DriverRequestController(SimpMessagingTemplate messagingTemplate, RestTemplate restTemplate) {
        this.messagingTemplate = messagingTemplate;
        this.restTemplate = restTemplate;
    }

    @PostMapping("/newRide")
    public ResponseEntity<Boolean> raiseRideRequest(@RequestBody RideRequestDto rideRequestDto) {
        sendDriverNewRideRequest(rideRequestDto);
        return ResponseEntity.ok(true);
    }

    // Send ride request to subscribed drivers
    public void sendDriverNewRideRequest(RideRequestDto rideRequestDto) {
        System.out.println("Sending ride request: " + rideRequestDto);
        messagingTemplate.convertAndSend("/topic/rideRequest", rideRequestDto);
    }

    // Handle driver ride response over WebSocket
    @MessageMapping("/rideResponse/{userId}")
    public void rideResponseHandler(@DestinationVariable String userId, RideResponseDto rideResponseDto) {
        System.out.println("Received ride response from driver: " + rideResponseDto + " for user: " + userId);
        UpdateBookingRequestDto updateBookingRequestDto = new UpdateBookingRequestDto().builder()
                .driverId(Optional.of(Long.parseLong(userId)))
                .bookingStatus("SCHEDULED")
                .build();
        // ✅ Correct PATCH URL

        // this socket servier is taking request synchronouslyu then we can implement a queue like Kafka queue
        String url = "http://localhost:8001/api/v1/booking/{ rideResponseDto.bookingId}";
        restTemplate.patchForObject(url, updateBookingRequestDto, String.class);


    }
}
