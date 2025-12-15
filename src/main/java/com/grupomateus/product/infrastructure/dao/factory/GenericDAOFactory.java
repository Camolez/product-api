package com.grupomateus.product.infrastructure.dao.factory;

import com.grupomateus.product.infrastructure.dao.GenericDAO;

public interface GenericDAOFactory {
    <T, ID> GenericDAO<T, ID> createDAO(Class<T> entityClass);
}
