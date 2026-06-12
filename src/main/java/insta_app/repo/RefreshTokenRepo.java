package insta_app.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import insta_app.entity.RefreshToken;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Integer> {

	boolean existsByTokenAndIsBlocked(String rt, boolean b);

	Optional<RefreshToken> findByToken(String refreshToken);

}
