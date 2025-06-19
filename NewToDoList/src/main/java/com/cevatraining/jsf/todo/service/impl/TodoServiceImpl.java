package com.cevatraining.jsf.todo.service.impl;

import java.util.List;
import com.cevatraining.jsf.todo.model.Todo;

import jakarta.ejb.Stateful;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceContextType;
import jakarta.persistence.TypedQuery;

@Stateful
public class TodoServiceImpl {

	@PersistenceContext(unitName = "applicationTodoPU", type = PersistenceContextType.EXTENDED)
	private EntityManager em;

	private EntityManager emLocal;

	private EntityManager getEntityManager() {

		try {
			EntityManagerFactory factory = Persistence.createEntityManagerFactory("applicationTodoLocalPU");
			EntityManager emLocal = factory.createEntityManager();
			return emLocal;
		} catch (Exception e) {
			System.out.println("Exception in getEntityManager() " + e);
			return null;
		}
	}

	public Todo createTodo(Todo todo) {
		if (todo != null) {
			em.persist(todo);
		}
		return todo;
	}

	public List<Todo> findAllTodos() {
		try {
			TypedQuery<Todo> typedQuery = em.createNamedQuery(Todo.FIND_ALL, Todo.class);
			return typedQuery.getResultList();
		} catch (Exception e) {
			System.out.println("Exception in findAllTodos()" + e);
			return null;
		}

	}

	public Todo editTodo(Todo todo) {
		try {
			if (todo != null) {
				em.merge(todo);
				em.flush();
				return todo;
			} else {
				return null;
			}
		} catch (Exception e) {
			System.out.println("Exception in editTodo()" + e);
			return null;
		}
	}

	public Todo deleteTodo(Todo todo) {
		try {
			if (todo != null) {
				em.remove(em.merge(todo));
				em.flush();
				return todo;
			} else {
				return null;
			}
		} catch (Exception e) {
			System.out.println("Exception in deleteTodo()" + e);
			return null;
		}
	}
}