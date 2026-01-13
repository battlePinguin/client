package globus_lab_bank.client_service.repository;

import globus_lab_bank.client_service.model.entity.Passport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PassportRepository extends JpaRepository<Passport, UUID> {

    Optional<Passport> findBySeriesAndNumber(String series, String number);

    Optional<Passport> findByClientId(UUID clientId);
}