package com.bioskop.bioskop_app.service;

import java.util.List;

public interface CrudService<T> {
    void create(T data);
    List<T> readAll();
    void update(T data);
    void delete(int id);
}
