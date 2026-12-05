package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.Employe;

import java.util.List;

public interface IEmployeServices {
    Employe addEmploye(Employe employe);
    Employe getEmploye(Long id);
    List<Employe> getAll();
    void deleteEmploye(Long id);
}

