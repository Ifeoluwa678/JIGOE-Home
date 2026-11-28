package com.JIGOE.Homes.dao;

import com.JIGOE.Homes.model.Property;
import com.JIGOE.Homes.model.PropertyStatus;
import com.JIGOE.Homes.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyDao extends JpaRepository<Property, Long> {

    List<Property> findByStatus(PropertyStatus status);


    List<Property> findByLister(User lister);
}
