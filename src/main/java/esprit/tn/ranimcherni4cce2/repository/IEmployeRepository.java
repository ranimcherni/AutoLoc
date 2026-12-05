package esprit.tn.ranimcherni4cce2.repository;

import esprit.tn.ranimcherni4cce2.domain.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEmployeRepository extends JpaRepository<Employe, Long> {
}

