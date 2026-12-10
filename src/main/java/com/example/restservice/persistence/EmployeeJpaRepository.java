package com.example.restservice.persistence;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

@Profile("postgres")
public interface EmployeeJpaRepository
        extends JpaRepository<EmployeeEntity, String> {

    @Transactional
    @Modifying
    @Query(value = """
        INSERT INTO public.employees
            (employee_id, first_name, last_name, email, title)
        VALUES
            (:id, :firstName, :lastName, :email, :title)
        ON CONFLICT (employee_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") String id,
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("email") String email,
            @Param("title") String title);

    @Query(value = """
        SELECT e.* FROM public.employees e
        ORDER BY e.insertion_order
        """, nativeQuery = true)
    List<EmployeeEntity> findAllInInsertionOrder();

    @Query(value = """
        SELECT *
        FROM public.employees
        ORDER BY insertion_order
        LIMIT :size OFFSET :offset
        """, nativeQuery = true)
    List<EmployeeEntity> findPageInInsertionOrder(
            @Param("offset") long offset,
            @Param("size") int size);

    @Transactional
    @Modifying
    @Query(value = """
        UPDATE public.employees
        SET first_name = :firstName,
            last_name = :lastName,
            email = :email,
            title = :title
        WHERE employee_id = :id
        """, nativeQuery = true)
    int updateExisting(
            @Param("id") String id,
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("email") String email,
            @Param("title") String title);

    @Transactional
    @Modifying
    @Query(value = """
        DELETE FROM public.employees
        WHERE employee_id = :id
        """, nativeQuery = true)
    int deleteExisting(@Param("id") String id);
    
}