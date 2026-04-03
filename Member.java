package com.library.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "members")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String memberNumber;

    private String phone;

    @Column(nullable = false)
    private LocalDate joinedAt;

    @Enumerated(EnumType.STRING)
    private MemberStatus status;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Loan> loans = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Waitlist> waitlistEntries = new ArrayList<>();

    public long activeLoansCount() {
        return loans.stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
    }

    public double totalUnpaidFines() {
        return loans.stream()
                .filter(l -> l.getFine() != null && !l.isFinePaid())
                .mapToDouble(Loan::getFine)
                .sum();
    }
}
