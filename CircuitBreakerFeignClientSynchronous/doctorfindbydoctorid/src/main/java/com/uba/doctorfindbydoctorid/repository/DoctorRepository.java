// repository/DoctorRepository.java
package com.uba.doctorfindbydoctorid.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uba.doctorfindbydoctorid.pojo.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer>{
}
