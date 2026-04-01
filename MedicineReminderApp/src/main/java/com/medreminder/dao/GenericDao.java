package com.medreminder.dao;

import java.io.Serializable;
import java.util.List;

public interface GenericDao<T, Id extends Serializable> {
    void save(T entity);
    void update(T entity);
    void delete(T entity);
    T findById(Id id);
    List<T> findAll();
}
