package com.example.accessmap.photo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhotoRepository extends JpaRepository<PhotoEntity, Long> {

    List<PhotoEntity> findByObjectTypeAndObjectIdOrderByIdAsc(String objectType, Long objectId);

    long countByObjectTypeAndObjectId(String objectType, Long objectId);
}
