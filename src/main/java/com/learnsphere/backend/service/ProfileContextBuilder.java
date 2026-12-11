package com.learnsphere.backend.service;

import com.learnsphere.backend.entity.StudentProfile;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProfileContextBuilder {

    private final EntityManager em;

    @Transactional(readOnly = true)
    public String build(Long userId) {
        List<StudentProfile> found = em
                .createQuery("select p from StudentProfile p where p.user.id = :id", StudentProfile.class)
                .setParameter("id", userId)
                .setMaxResults(1)
                .getResultList();
        if (found.isEmpty()) return "Student profile abhi fill nahi hua hai.";

        StudentProfile p = found.get(0);
        StringBuilder sb = new StringBuilder();
        for (Field f : StudentProfile.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) || f.getName().equals("id")) continue;
            Class<?> t = f.getType();
            boolean simple = t.isPrimitive() || t.isEnum() || CharSequence.class.isAssignableFrom(t)
                    || Number.class.isAssignableFrom(t) || t == Boolean.class
                    || Collection.class.isAssignableFrom(t);
            if (!simple) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(p);
                if (v == null || v.toString().isBlank()) continue;
                sb.append("- ").append(f.getName()).append(": ").append(v).append('\n');
            } catch (IllegalAccessException ignored) { }
        }
        return sb.length() == 0 ? "Student profile khaali hai." : sb.toString();
    }
}