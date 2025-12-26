package com.cevatraining.jsf.todo.lazy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.FilterMeta;

import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.cevatraining.jsf.todo.dto.TodoDTO;
import com.cevatraining.jsf.todo.mapper.TodoMapper;
import com.cevatraining.jsf.todo.model.Todo;
import com.cevatraining.jsf.todo.service.TodoService;

@Named
public class TodoLazyDataModel extends LazyDataModel<TodoDTO> {

    private static final long serialVersionUID = 1L;

    @Inject
    private TodoService todoService;

    @Override
    public List<TodoDTO> load(int first, 
                              int pageSize,
                              Map<String, SortMeta> sortBy,
                              Map<String, FilterMeta> filterBy) {


        String sortField = null;
        boolean ascending = true;
        if (sortBy != null && !sortBy.isEmpty()) {

            Map.Entry<String, SortMeta> entry = sortBy.entrySet().iterator().next();
            SortMeta meta = entry.getValue();
            if (meta != null) {
                sortField = meta.getField();
                ascending = meta.getOrder() == org.primefaces.model.SortOrder.ASCENDING;
            } else {

                sortField = entry.getKey();
            }
        }


        Map<String, Object> filters = new LinkedHashMap<>();
        if (filterBy != null && !filterBy.isEmpty()) {
            for (Map.Entry<String, FilterMeta> e : filterBy.entrySet()) {
                FilterMeta fm = e.getValue();
                if (fm != null && fm.getFilterValue() != null) {
                    filters.put(e.getKey(), fm.getFilterValue());
                }
            }
        }


        List<Todo> entities = todoService.findPaginated(first, pageSize, sortField, ascending, filters);

        // Convert to DTOs
        List<TodoDTO> dtos = new ArrayList<>(TodoMapper.toDTOList(entities));


        int totalRows = todoService.countTodos(filters);
        this.setRowCount(totalRows);

        return dtos;
    }

    
 
    
    
    
	@Override
	public int count(Map<String, FilterMeta> filterBy) {return 0;}
}
