package com.contractoros.modules.participant.repository;

import com.contractoros.modules.participant.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {

    List<Person> findByOwnerIdOrderByNameAsc(Long ownerId);

    Optional<Person> findByIdAndOwnerId(Long id, Long ownerId);
}
