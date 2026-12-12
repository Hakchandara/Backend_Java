package kh.edu.istad.restapi.repository;

import kh.edu.istad.restapi.model.Business;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BusinessRepository extends JpaRepository<Business, UUID> {
}
