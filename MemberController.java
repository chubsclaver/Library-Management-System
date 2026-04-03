package com.library.controller;

import com.library.dto.MemberRequest;
import com.library.model.*;
import com.library.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final LoanService loanService;

    @GetMapping
    public ResponseEntity<List<Member>> getAll() {
        return ResponseEntity.ok(memberService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Member> getById(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Member>> search(@RequestParam String name) {
        return ResponseEntity.ok(memberService.searchByName(name));
    }

    @GetMapping("/{id}/loans")
    public ResponseEntity<List<Loan>> getMemberLoans(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoansByMember(id));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<Map<String, Object>> getMemberSummary(@PathVariable Long id) {
        Member member = memberService.getById(id);
        List<Loan> loans = loanService.getLoansByMember(id);
        long active   = loans.stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
        long overdue  = loans.stream().filter(Loan::isOverdue).count();
        double fines  = member.totalUnpaidFines();

        return ResponseEntity.ok(Map.of(
            "memberId",       member.getId(),
            "name",           member.getName(),
            "memberNumber",   member.getMemberNumber(),
            "status",         member.getStatus(),
            "activeLoans",    active,
            "overdueLoans",   overdue,
            "unpaidFines",    String.format("$%.2f", fines),
            "totalLoans",     loans.size()
        ));
    }

    @PostMapping
    public ResponseEntity<Member> create(@Valid @RequestBody MemberRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Member> update(@PathVariable Long id, @Valid @RequestBody MemberRequest req) {
        return ResponseEntity.ok(memberService.update(id, req));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<Member> suspend(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.setStatus(id, MemberStatus.SUSPENDED));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Member> activate(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.setStatus(id, MemberStatus.ACTIVE));
    }
}
