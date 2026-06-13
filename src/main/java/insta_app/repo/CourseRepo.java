package insta_app.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import insta_app.entity.Course;

public interface CourseRepo extends JpaRepository<Course, Integer>{

	Optional<Course> findByCourseName(String courseName);

}
