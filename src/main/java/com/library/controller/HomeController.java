package com.library.controller;

import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.MemberRepository;
import com.library.model.BorrowStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalBooks", bookRepository.count());
        model.addAttribute("totalMembers", memberRepository.count());
        model.addAttribute("totalBorrowed", borrowRecordRepository.findByStatus(BorrowStatus.BORROWED).size());
        model.addAttribute("totalOverdue", borrowRecordRepository.findByStatus(BorrowStatus.OVERDUE).size());
        return "dashboard";
    }
}
