package com.library.controller;

import com.library.model.Book;
import com.library.model.Member;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/borrow")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private BookService bookService;

    @Autowired
    private MemberService memberService;

    @GetMapping
    public String list(Model model) {
        borrowService.refreshOverdueStatuses();
        model.addAttribute("records", borrowService.findAll());
        return "borrow/list";
    }

    @GetMapping("/new")
    public String issueForm(Model model) {
        model.addAttribute("books", bookService.findAll());
        model.addAttribute("members", memberService.findAll());
        return "borrow/form";
    }

    @PostMapping("/issue")
    public String issue(@RequestParam Long bookId, @RequestParam Long memberId, Model model) {
        Book book = bookService.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        Member member = memberService.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        try {
            borrowService.borrowBook(book, member);
        } catch (IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("books", bookService.findAll());
            model.addAttribute("members", memberService.findAll());
            return "borrow/form";
        }
        return "redirect:/borrow";
    }

    @GetMapping("/return/{id}")
    public String returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return "redirect:/borrow";
    }
}
