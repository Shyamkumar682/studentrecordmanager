package com.cwm.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.studentmanagement.model.Students;

public interface StudentRepository extends JpaRepository<Students, Long> {
	
	boolean existsByEmailIgnoreCase(String email);
	
	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

	Optional<Students> findByEmailIgnoreCase(String email);
	
	Page<Students> findByActiveTrue(Pageable pageable);

	@Query("""
			select s from Students s
			where s.active = true and (
				cast(s.id as string) = :keyword
				or lower(s.firstName) like lower(concat('%', :keyword, '%'))
				or lower(coalesce(s.lastName, '')) like lower(concat('%', :keyword, '%'))
				or lower(concat(s.firstName, ' ', coalesce(s.lastName, ''))) like lower(concat('%', :keyword, '%'))
				or lower(s.email) like lower(concat('%', :keyword, '%'))
				or lower(coalesce(s.phoneNumber, '')) like lower(concat('%', :keyword, '%'))
			)
			""")
	Page<Students> searchActiveStudents(@Param("keyword") String keyword, Pageable pageable);
	
	List<Students> findByActiveTrue();

	long countByActiveTrue();
	
	
	@EntityGraph(attributePaths = {"enrollments", "enrollments.course"})
	@Query(value = """                      
			select distinct s
			from Students s 
			join s.enrollments e
		""",
		countQuery = """
					select count(distinct s)
					from Students s 
					join s.enrollments e
				""")
	Page<Students> findEnrolledStudents(Pageable pageable);

	@EntityGraph(attributePaths = {"enrollments", "enrollments.course"})
	@Query(value = """
			select distinct s
			from Students s
			join s.enrollments e
			where cast(s.id as string) = :keyword
				or lower(s.firstName) like lower(concat('%', :keyword, '%'))
				or lower(coalesce(s.lastName, '')) like lower(concat('%', :keyword, '%'))
				or lower(concat(s.firstName, ' ', coalesce(s.lastName, ''))) like lower(concat('%', :keyword, '%'))
				or lower(s.email) like lower(concat('%', :keyword, '%'))
		""",
		countQuery = """
			select count(distinct s)
			from Students s
			join s.enrollments e
			where cast(s.id as string) = :keyword
				or lower(s.firstName) like lower(concat('%', :keyword, '%'))
				or lower(coalesce(s.lastName, '')) like lower(concat('%', :keyword, '%'))
				or lower(concat(s.firstName, ' ', coalesce(s.lastName, ''))) like lower(concat('%', :keyword, '%'))
				or lower(s.email) like lower(concat('%', :keyword, '%'))
		""")
	Page<Students> searchEnrolledStudents(@Param("keyword") String keyword, Pageable pageable);
	
	
	
	@Query("""
			select s
			from Students s
			join fetch s.enrollments e
			join fetch e.course c
			where s.id = :id
			""")
	Optional<Students> findEnrolledStudentCourseDetails(@Param("id") Long id);
	
	
	
	
	
	
	

}
