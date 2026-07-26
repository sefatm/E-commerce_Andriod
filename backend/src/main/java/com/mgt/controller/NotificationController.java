package com.mgt.controller;

import com.mgt.model.ApiResponse;
import com.mgt.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@CrossOrigin(originPatterns = {"http://localhost:*", "http://127.0.0.1:*", "http://192.168.*:*"})
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse> list(
            @RequestParam(required = false, defaultValue = "ADMIN") String role,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) String email,
            @RequestParam(required = false, defaultValue = "false") boolean unreadOnly,
            @RequestParam(required = false, defaultValue = "20") int limit) {
        return ResponseEntity.ok(ApiResponse.ok("Notifications fetched",
                notificationService.list(role, userId, sellerId, email, unreadOnly, limit)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse> markRead(@PathVariable long id) {
        boolean done = notificationService.markRead(id);
        return done
                ? ResponseEntity.ok(ApiResponse.ok("Notification marked as read"))
                : ResponseEntity.notFound().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse> markAllRead(
            @RequestParam(required = false, defaultValue = "ADMIN") String role,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) String email) {
        int count = notificationService.markAllRead(role, userId, sellerId, email);
        return ResponseEntity.ok(ApiResponse.ok(count + " notifications marked as read"));
    }
}
