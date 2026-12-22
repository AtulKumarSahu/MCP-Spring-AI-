package com.example.mcpclient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatController {
    

    ChatServices chatServices;

    public ChatController(ChatServices chatServices){
        this.chatServices = chatServices;
    }
     
    @PostMapping
    public String chat(@RequestParam String message){
        return chatServices.chat(message);
    }

    @GetMapping
    public String health(){
        return "server is running";
    }
    
}
