package com.cevatraining.jsf.todo.controller;

import java.io.Serializable;
import java.util.ArrayList;

import java.util.List;

import com.cevatraining.jsf.todo.dto.TodoDTO;
import com.cevatraining.jsf.todo.mapper.TodoMapper;
import com.cevatraining.jsf.todo.model.Todo;
import com.cevatraining.jsf.todo.service.TodoService;
import com.cevatraining.jsf.todo.service.impl.TodoServiceImpl;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UICommand;
import jakarta.faces.component.UIForm;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@RequestScoped
public class TodoController implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<TodoDTO> todos;
    private TodoDTO todo;
    private TodoDTO todoNew;
    private TodoDTO todoEdit;

    private boolean editDisabled = false;

    private UIForm form;
    private UIForm tableForm;
    private UICommand addCommand;

    @Inject
    private TodoService todoService;

    @PostConstruct
    public void init() {
        todos = TodoMapper.toDTOList(todoService.findAllTodos());
    }

    public String addNew() {
        todoNew = new TodoDTO();
        todoNew.setPriority(3);
        form.setRendered(true);
        addCommand.setRendered(false);
        return null;
    }

    public String save() {
        todoService.createTodo(TodoMapper.toEntity(todoNew));
        todos = TodoMapper.toDTOList(todoService.findAllTodos());
        form.setRendered(false);
        addCommand.setRendered(true);
        return null;
    }

    public String delete() {
        todoService.deleteTodo(TodoMapper.toEntity(todo));
        todos = TodoMapper.toDTOList(todoService.findAllTodos());
        return null;
    }

    public String edit() {
        editDisabled = true;
        todo.setEdit(true);

        todoEdit = new TodoDTO();
        todoEdit.setId(todo.getId());
        todoEdit.setTitle(todo.getTitle());
        todoEdit.setDescription(todo.getDescription());
        todoEdit.setPriority(todo.getPriority());

        return null;
    }

    public String editSave() {
        editDisabled = false;
        todo.setEdit(false);

        todoService.editTodo(TodoMapper.toEntity(todo));
        todos = TodoMapper.toDTOList(todoService.findAllTodos());
        return null;
    }

    public String editReset() {
        editDisabled = false;
        todo.setEdit(false);

        todo.setTitle(todoEdit.getTitle());
        todo.setDescription(todoEdit.getDescription());
        todo.setPriority(todoEdit.getPriority());
        return null;
    }
    public UIForm getForm() {
        return form;
    }

    public UIForm getTableForm() {
        return tableForm;
    }

    public UICommand getAddCommand() {
        return addCommand;
    }

    // ✅ Getters & Setters (DTO Only)
    public List<TodoDTO> getTodos() { return todos; }
    public TodoDTO getTodo() { return todo; }
    public void setTodo(TodoDTO todo) { this.todo = todo; }
    public TodoDTO getTodoNew() { return todoNew; }
    public void setTodoNew(TodoDTO todoNew) { this.todoNew = todoNew; }

    public boolean isEditDisabled() { return editDisabled; }

    public void setForm(UIForm form) { this.form = form; }
    public void setTableForm(UIForm tableForm) { this.tableForm = tableForm; }
    public void setAddCommand(UICommand addCommand) { this.addCommand = addCommand; }
}
