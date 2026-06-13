package insta_app.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import insta_app.entity.Video;

public interface VideoRepo extends JpaRepository<Video, Integer> {

}
