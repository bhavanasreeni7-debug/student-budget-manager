
package com.studentbudget.repository;

import com.studentbudget.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser_UserId(Long userId);

    Optional<Transaction> findByIdAndUser_UserId(
            Long id, Long userId);
}
