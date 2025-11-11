package com.example.hnjava.article.repository;

import com.example.hnjava.article.model.DeletedItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeletedItemRepository extends JpaRepository<DeletedItem, String> {
    boolean existsByHnObjectId(String hnObjectId);
}
