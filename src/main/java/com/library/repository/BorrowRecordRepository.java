package com.library.repository;

import com.library.model.BorrowRecord;
import com.library.model.BorrowStatus;
import com.library.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByStatus(BorrowStatus status);
    List<BorrowRecord> findByMember(Member member);
    List<BorrowRecord> findAllByOrderByBorrowDateDesc();
}
