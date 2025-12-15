package com.grupomateus.product.infrastructure.dao.factory;

import com.grupomateus.product.infrastructure.dao.GenericDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;


@Component
public class JpaDAOFactory implements GenericDAOFactory {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public <T, ID> GenericDAO<T, ID> createDAO(Class<T> entityClass) {
        return new JpaDAOImpl<>(entityClass, entityManager);
    }
}