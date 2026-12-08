package com.example.medicare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.medicare.MedicationD.Medication;

import java.util.List;

@Dao
public interface MedicationDao {

    
    @Insert
    void insert(Medication medication);

    
    @Query("SELECT * FROM medications ORDER BY time ASC")
    List<Medication> getAllMedications();

    
    @Update
    void update(Medication medication);

    
    @Delete
    void delete(Medication medication);
}
