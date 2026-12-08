package com.example.seminar4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ComputerDAO {
    @Insert
    long insert(Computer computer);

    @Query("SELECT * FROM computere ORDER BY id")
    List<Computer> getAll();

    @Query("SELECT * FROM computere WHERE marca LIKE '%' || :marca || '%'")
    List<Computer> getByMarca(String marca);

    @Query("SELECT * FROM computere WHERE id = :id")
    Computer getByID(int id);

    @Query("SELECT * FROM computere WHERE areSsd == 1")
    List<Computer> getCuSsd();

    @Update
    int update(Computer computer);

    @Delete
    int delete(Computer computer);

    @Query("DELETE FROM computere")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM computere")
    int count();

}