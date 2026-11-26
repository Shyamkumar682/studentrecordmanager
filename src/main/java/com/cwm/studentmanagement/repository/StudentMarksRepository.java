package com.cwm.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.studentmanagement.model.StudentMarks;

public interface StudentMarksRepository extends JpaRepository<StudentMarks, Long> {

	@EntityGraph(attributePaths = { "student" })
	Page<StudentMarks> findAllByOrderByIdDesc(Pageable pageable);

	@EntityGraph(attributePaths = { "student" })
	@Query("""
			select m from StudentMarks m
			join m.student s
			where cast(s.id as string) = :keyword
				or lower(s.firstName) like lower(concat('%', :keyword, '%'))
				or lower(coalesce(s.lastName, '')) like lower(concat('%', :keyword, '%'))
				or lower(concat(s.firstName, ' ', coalesce(s.lastName, ''))) like lower(concat('%', :keyword, '%'))
				or lower(s.email) like lower(concat('%', :keyword, '%'))
			order by m.id desc
			""")
	Page<StudentMarks> searchMarks(@Param("keyword") String keyword, Pageable pageable);

	@EntityGraph(attributePaths = { "student" })
	Optional<StudentMarks> findWithStudentById(Long id);

	@EntityGraph(attributePaths = { "student" })
	Optional<StudentMarks> findByStudentId(Long studentId);

	@Query("select m.student.id, m.id from StudentMarks m where m.student.id in :studentIds")
	List<Object[]> findMarksIdsByStudentIds(@Param("studentIds") List<Long> studentIds);

	void deleteByStudentId(Long studentId);
}
