package com.mgt.service;

import com.mgt.dao.NotificationDAO;
import com.mgt.model.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    @Autowired
    private NotificationDAO notificationDAO;

    public Notification create(String title, String detail, String type, String level,
                               String route, String audienceRole, Long userId,
                               Long sellerId, String email, String referenceType,
                               Long referenceId) {
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setDetail(detail);
        notification.setType(type);
        notification.setLevel(isBlank(level) ? "info" : level.trim().toLowerCase());
        notification.setRoute(route);
        notification.setAudienceRole(isBlank(audienceRole) ? "ADMIN" : audienceRole.trim().toUpperCase());
        notification.setRecipientUserId(userId);
        notification.setRecipientSellerId(sellerId);
        notification.setRecipientEmail(isBlank(email) ? null : email.trim().toLowerCase());
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationDAO.save(notification);
        return notification;
    }

    public Map<String, Object> list(String role, Long userId, Long sellerId,
                                    String email, boolean unreadOnly, int limit) {
        List<Notification> rows = notificationDAO.find(role, userId, sellerId, email, unreadOnly, limit);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", rows);
        result.put("unreadCount", notificationDAO.countUnread(role, userId, sellerId, email));
        return result;
    }

    public boolean markRead(long id) {
        return notificationDAO.markRead(id);
    }

    public int markAllRead(String role, Long userId, Long sellerId, String email) {
        return notificationDAO.markAllRead(role, userId, sellerId, email);
    }

    public void admin(String title, String detail, String type, String level, String route,
                      String referenceType, Long referenceId) {
        create(title, detail, type, level, route, "ADMIN", null, null, null, referenceType, referenceId);
    }

    public void seller(Long sellerId, Long userId, String email, String title, String detail,
                       String type, String level, String route, String referenceType, Long referenceId) {
        create(title, detail, type, level, route, "SELLER", userId, sellerId, email, referenceType, referenceId);
    }

    public void customer(Long userId, String email, String title, String detail,
                         String type, String level, String route, String referenceType, Long referenceId) {
        create(title, detail, type, level, route, "CUSTOMER", userId, null, email, referenceType, referenceId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
