package com.cevatraining.jsf.todo.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.primefaces.event.RowEditEvent;
import org.primefaces.model.LazyDataModel;

import com.cevatraining.jsf.todo.dto.TodoDTO;
import com.cevatraining.jsf.todo.lazy.TodoLazyDataModel;
import com.cevatraining.jsf.todo.mapper.TodoMapper;
import com.cevatraining.jsf.todo.model.Todo;
import com.cevatraining.jsf.todo.service.TodoService;

@Named("todoPrime")
@SessionScoped
public class TodoPrime implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private TodoService todoService;

    @Inject
    private TodoLazyDataModel lazyModel;

    private boolean formVisible = false;

    private TodoDTO todoNew = new TodoDTO();

    private List<TodoDTO> filteredTodos;

    private List<SelectItem> priorities;

    @PostConstruct
    public void init() {
        initPriorities();
        todoNew.setPriority(3);
    }

    private void initPriorities() {
        priorities = new ArrayList<>();
        priorities.add(new SelectItem(3, "Low"));
        priorities.add(new SelectItem(2, "Medium"));
        priorities.add(new SelectItem(1, "High"));
    }

    // ---------- VALIDATION ----------
    private boolean validateTodo(TodoDTO dto, boolean isEdit) {
        FacesContext context = FacesContext.getCurrentInstance();
        boolean valid = true;

        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                            (isEdit ? "Edit Error" : "Validation Error"),
                            "Title cannot be empty"));
            valid = false;
        }

        if (dto.getDescription() == null || dto.getDescription().trim().isEmpty()) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                            (isEdit ? "Edit Error" : "Validation Error"),
                            "Description cannot be empty"));
            valid = false;
        }

        if (dto.getPriority() == 0 || dto.getPriority() <= 0) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                            (isEdit ? "Edit Error" : "Validation Error"),
                            "Priority must be selected"));
            valid = false;
        }

        return valid;
    }

    // ---------- GETTERS & SETTERS ----------
    public boolean isFormVisible() { return formVisible; }
    public void setFormVisible(boolean formVisible) { this.formVisible = formVisible; }

    public TodoDTO getTodoNew() { return todoNew; }
    public void setTodoNew(TodoDTO todoNew) { this.todoNew = todoNew; }

    public LazyDataModel<TodoDTO> getLazyModel() { return lazyModel; }

    public List<TodoDTO> getFilteredTodos() { return filteredTodos; }
    public void setFilteredTodos(List<TodoDTO> filteredTodos) { this.filteredTodos = filteredTodos; }

    public List<SelectItem> getPriorities() { return priorities; }

    public void showAddForm() {
        this.formVisible = true;
        this.todoNew = new TodoDTO();
        this.todoNew.setPriority(3);
    }

    public void save() {

        // ★ VALIDATION ★
        if (!validateTodo(todoNew, false)) {
            return; // stop saving
        }

        Todo entity = TodoMapper.toEntity(todoNew);
        todoService.createTodo(entity);

        // Reset form
        formVisible = false;

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Todo Added Successfully"));
    }

    public void cancel() {
        this.formVisible = false;
        this.todoNew = new TodoDTO();
    }

    public void delete(TodoDTO todoDto) {
        todoService.deleteTodo(TodoMapper.toEntity(todoDto));
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Deleted", "Todo Deleted Successfully"));
    }

    public void onRowEdit(RowEditEvent<TodoDTO> event) {
        TodoDTO dto = event.getObject();

        // ★ VALIDATION ★
        if (!validateTodo(dto, true)) {
            // Stop update and revert UI changes automatically
            FacesContext.getCurrentInstance().validationFailed();
            return;
        }

        todoService.editTodo(TodoMapper.toEntity(dto));

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Updated", "Todo Updated Successfully"));
    }

    public void onRowCancel(RowEditEvent<TodoDTO> event) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Cancelled", "Edit Cancelled"));
    }
}
