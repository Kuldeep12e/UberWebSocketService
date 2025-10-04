package com.example.uber_websocket.controller;

import com.example.uber_websocket.dto.TestRequest;
import com.example.uber_websocket.dto.TestResponse;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class TestController {

    @MessageMapping("/ping")
    @SendTo("/topic/ping")
    public TestResponse pingCheck(TestRequest testRequest) {
        TestResponse testResponse = TestResponse.builder().data("received").build();
        return testResponse;
    }
}
