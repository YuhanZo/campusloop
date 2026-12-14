package com.campusloop.inventory.data;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/** SQL lives in mapper/InventoryMapper.xml. */
@Mapper
public interface InventoryMapper {

    List<ItemRow> findAll();

    Optional<ItemRow> findById(@Param("id") String id);

    List<ItemRow> findByName(@Param("pattern") String pattern);
}
