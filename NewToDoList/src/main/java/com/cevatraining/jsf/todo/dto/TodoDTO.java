package com.cevatraining.jsf.todo.dto;

import java.io.Serializable;
import java.util.Calendar;

public class TodoDTO implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private int id;
    private String title;
    private String description;
    private int priority;
    private Calendar dueDate;
    private boolean edit;

    public TodoDTO() {}

    public TodoDTO(int id, String title, String description, int priority, Calendar dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public Calendar getDueDate() { return dueDate; }
    public void setDueDate(Calendar dueDate) { this.dueDate = dueDate; }

    public boolean isEdit() { return edit; }
    public void setEdit(boolean edit) { this.edit = edit; }
}
