package com.example.gymtracker.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DebugController {

    @GetMapping("/debug/session")
    public String session(HttpSession session) {
        return "uid=" + session.getAttribute("uid")
                + ", selectedUserId=" + session.getAttribute("selectedUserId");
    }
}
