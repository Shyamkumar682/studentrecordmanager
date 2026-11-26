package com.cwm.studentmanagement.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.studentmanagement.model.Courses;

public interface CourseRepository extends JpaRepository<Courses, Long> {

	boolean existsByCourseCodeIgnoreCase(String code);
	
	boolean existsByCourseCodeIgnoreCaseAndIdNot(String code, Long id);
	
	Page<Courses> findByActiveTrue(Pageable pageable);

	@Query("""
			select c from Courses c
			where c.active = true and (
				lower(c.courseName) like lower(concat('%', :keyword, '%'))
				or lower(c.courseCode) like lower(concat('%', :keyword, '%'))
				or lower(coalesce(c.duration, '')) like lower(concat('%', :keyword, '%'))
			)
			""")
	Page<Courses> searchActiveCourses(@Param("keyword") String keyword, Pageable pageable);
	
	List<Courses> findByActiveTrue(Sort sort);

	long countByActiveTrue();
}
