package com.mgt.dao;

import com.mgt.model.Notification;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@Transactional
public class NotificationDAO {

    @PersistenceContext
    private EntityManager em;

    public void save(Notification notification) {
        em.persist(notification);
    }

    public Notification getById(long id) {
        return em.find(Notification.class, id);
    }

    public List<Notification> find(String role, Long userId, Long sellerId,
                                   String email, boolean unreadOnly, int limit) {
        StringBuilder jpql = new StringBuilder("from notification n where 1=1");
        if (unreadOnly) jpql.append(" and coalesce(n.read, false) = false");
        if (!isBlank(role)) {
            jpql.append(" and (upper(n.audienceRole) = :role or upper(n.audienceRole) = 'ALL'");
            if ("ADMIN".equalsIgnoreCase(role)) jpql.append(" or n.audienceRole is null");
            jpql.append(")");
        }
        if (userId != null && userId > 0) {
            jpql.append(" and (n.recipientUserId is null or n.recipientUserId = :userId)");
        }
        if (sellerId != null && sellerId > 0) {
            jpql.append(" and (n.recipientSellerId is null or n.recipientSellerId = :sellerId)");
        }
        if (!isBlank(email)) {
            jpql.append(" and (n.recipientEmail is null or lower(n.recipientEmail) = :email)");
        }
        jpql.append(" order by n.createdAt desc, n.id desc");

        javax.persistence.TypedQuery<Notification> query = em.createQuery(jpql.toString(), Notification.class);
        if (!isBlank(role)) query.setParameter("role", role.trim().toUpperCase());
        if (userId != null && userId > 0) query.setParameter("userId", userId);
        if (sellerId != null && sellerId > 0) query.setParameter("sellerId", sellerId);
        if (!isBlank(email)) query.setParameter("email", email.trim().toLowerCase());
        query.setMaxResults(limit > 0 ? Math.min(limit, 100) : 20);
        return query.getResultList();
    }

    public long countUnread(String role, Long userId, Long sellerId, String email) {
        StringBuilder jpql = new StringBuilder("select count(n) from notification n where coalesce(n.read, false) = false");
        if (!isBlank(role)) {
            jpql.append(" and (upper(n.audienceRole) = :role or upper(n.audienceRole) = 'ALL'");
            if ("ADMIN".equalsIgnoreCase(role)) jpql.append(" or n.audienceRole is null");
            jpql.append(")");
        }
        if (userId != null && userId > 0) jpql.append(" and (n.recipientUserId is null or n.recipientUserId = :userId)");
        if (sellerId != null && sellerId > 0) jpql.append(" and (n.recipientSellerId is null or n.recipientSellerId = :sellerId)");
        if (!isBlank(email)) jpql.append(" and (n.recipientEmail is null or lower(n.recipientEmail) = :email)");

        javax.persistence.Query query = em.createQuery(jpql.toString());
        if (!isBlank(role)) query.setParameter("role", role.trim().toUpperCase());
        if (userId != null && userId > 0) query.setParameter("userId", userId);
        if (sellerId != null && sellerId > 0) query.setParameter("sellerId", sellerId);
        if (!isBlank(email)) query.setParameter("email", email.trim().toLowerCase());
        return (Long) query.getSingleResult();
    }

    public boolean markRead(long id) {
        Notification notification = getById(id);
        if (notification == null) return false;
        notification.setRead(true);
        notification.setReadAt(LocalDateTime.now());
        em.merge(notification);
        return true;
    }

    public int markAllRead(String role, Long userId, Long sellerId, String email) {
        List<Notification> rows = find(role, userId, sellerId, email, true, 100);
        for (Notification row : rows) {
            row.setRead(true);
            row.setReadAt(LocalDateTime.now());
            em.merge(row);
        }
        return rows.size();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
