package com.skytex.repository;

import com.skytex.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    @Query("select a from BankAccount a order by a.defaultAccount desc, a.id asc")
    List<BankAccount> findAllOrdered();

    Optional<BankAccount> findFirstByDefaultAccountTrue();
}
