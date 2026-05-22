package com.quocanh.test_phong_van.repository;

import com.quocanh.test_phong_van.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("SELECT s FROM Student s WHERE " +
            "(:search IS NULL OR " +
            "LOWER(s.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(s.email)    LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Student> findBySearch(@Param("search") String search, Pageable pageable);
}
