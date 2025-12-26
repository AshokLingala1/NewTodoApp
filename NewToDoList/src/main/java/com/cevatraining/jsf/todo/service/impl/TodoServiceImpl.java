package com.cevatraining.jsf.todo.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.HashMap;

import com.cevatraining.jsf.todo.model.Todo;
import com.cevatraining.jsf.todo.service.TodoService;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Stateless
public class TodoServiceImpl implements TodoService {

    @PersistenceContext(unitName = "applicationTodoPU")
    private EntityManager em;
    
    @Override
    public Todo createTodo(Todo todo) {
        if (todo != null) {
            em.persist(todo);
        }
        return todo;
    }

    @Override
    public List<Todo> findAllTodos() {
        return new ArrayList<>(em.createQuery("SELECT t FROM Todo t ORDER BY t.id", Todo.class)
                .getResultList());
    }

    @Override
    public Todo editTodo(Todo todo) {
        if (todo != null) {
            return em.merge(todo);
        }
        return null;
    }

    @Override
    public Todo deleteTodo(Todo todo) {
        if (todo != null) {
            em.remove(em.contains(todo) ? todo : em.merge(todo));
            return todo;
        }
        return null;
    }

    
    @Override
    public List<Todo> findPaginated(int first, int pageSize, String sortField, boolean ascending, Map<String, Object> filters) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM Todo t");
        Map<String, Object> params = new HashMap<>();

        // build WHERE clauses from filters (simple handling)
        if (filters != null && !filters.isEmpty()) {
            StringJoiner where = new StringJoiner(" AND ", " WHERE ", "");
            for (Map.Entry<String, Object> e : filters.entrySet()) {
                String key = e.getKey();
                Object val = e.getValue();
                if (val == null) continue;
                // For strings, use LIKE, for numbers use equality
                if ("title".equalsIgnoreCase(key) || "description".equalsIgnoreCase(key)) {
                    where.add(" LOWER(t." + key + ") LIKE :" + key);
                    params.put(key, "%" + val.toString().toLowerCase() + "%");
                } else {
                    // priority or other numeric fields
                    where.add(" t." + key + " = :" + key);
                    params.put(key, val);
                }
            }
            if (where.length() > 0) {
                jpql.append(where.toString());
            }
        }

        // ORDER BY
        if (sortField != null && !sortField.trim().isEmpty()) {
            jpql.append(" ORDER BY t.").append(sortField);
            jpql.append(ascending ? " ASC" : " DESC");
        } else {
            jpql.append(" ORDER BY t.id");
        }

        TypedQuery<Todo> q = em.createQuery(jpql.toString(), Todo.class);

        // set params
        for (Map.Entry<String, Object> p : params.entrySet()) {
            q.setParameter(p.getKey(), p.getValue());
        }

        q.setFirstResult(first);
        q.setMaxResults(pageSize);

        return q.getResultList();
    }

    @Override
    public int countTodos(Map<String, Object> filters) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(t) FROM Todo t");
        Map<String, Object> params = new HashMap<>();

        if (filters != null && !filters.isEmpty()) {
            StringJoiner where = new StringJoiner(" AND ", " WHERE ", "");
            for (Map.Entry<String, Object> e : filters.entrySet()) {
                String key = e.getKey();
                Object val = e.getValue();
                if (val == null) continue;
                if ("title".equalsIgnoreCase(key) || "description".equalsIgnoreCase(key)) {
                    where.add(" LOWER(t." + key + ") LIKE :" + key);
                    params.put(key, "%" + val.toString().toLowerCase() + "%");
                } else {
                    where.add(" t." + key + " = :" + key);
                    params.put(key, val);
                }
            }
            if (where.length() > 0) {
                jpql.append(where.toString());
            }
        }

        TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
        for (Map.Entry<String, Object> p : params.entrySet()) {
            q.setParameter(p.getKey(), p.getValue());
        }

        Long count = q.getSingleResult();
        return count != null ? count.intValue() : 0;
    }

}