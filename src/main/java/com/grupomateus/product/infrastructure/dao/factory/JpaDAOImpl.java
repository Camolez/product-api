package com.grupomateus.product.infrastructure.dao.factory;

import com.grupomateus.product.infrastructure.dao.GenericDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaDAOImpl<T, ID> implements GenericDAO<T, ID> {

    protected final EntityManager entityManager;
    protected final Class<T> entityClass;

    public JpaDAOImpl(Class<T> entityClass, EntityManager entityManager) {
        this.entityClass = entityClass;
        this.entityManager = entityManager;
    }

    @Override
    public T save(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        T entity = entityManager.find(entityClass, id);
        return Optional.ofNullable(entity);
    }

    @Override
    public List<T> findAll() {
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
        TypedQuery<T> query = entityManager.createQuery(jpql, entityClass);
        return query.getResultList();
    }

    @Override
    public void deleteById(ID id) {
        T entity = entityManager.find(entityClass, id);
        if (Objects.nonNull(entity)) {
            entityManager.remove(entity);
        }
    }

    @Override
    public T update(T entity) {
        return entityManager.merge(entity);
    }
}