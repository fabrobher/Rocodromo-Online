package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import jakarta.persistence.LockModeType;

public interface AuthoritiesRepository extends  CrudRepository<Authorities, Integer>{
	
	@Query("SELECT DISTINCT auth FROM Authorities auth WHERE auth.authority LIKE :authority%")
	Optional<Authorities> findByName(String authority);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT auth FROM Authorities auth WHERE auth.authority = :authority")
	Optional<Authorities> findByNameForUpdate(String authority);
	
}
