package com.library;

import com.library.model.*;
import com.library.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    @Override
    public void run(String... args) {
        if (bookRepository.count() > 0) return;

        log.info("Seeding library data...");

        // ── Books ─────────────────────────────────────────────────────────────
        List<Book> books = List.of(
            Book.builder().title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").genre("Programming").publishedYear(2008)
                .totalCopies(3).availableCopies(3).build(),

            Book.builder().title("The Pragmatic Programmer").author("David Thomas")
                .isbn("978-0135957059").genre("Programming").publishedYear(2019)
                .totalCopies(2).availableCopies(2).build(),

            Book.builder().title("Design Patterns").author("Gang of Four")
                .isbn("978-0201633610").genre("Software Engineering").publishedYear(1994)
                .totalCopies(2).availableCopies(2).build(),

            Book.builder().title("Introduction to Algorithms").author("Cormen et al.")
                .isbn("978-0262033848").genre("Computer Science").publishedYear(2009)
                .totalCopies(4).availableCopies(4).build(),

            Book.builder().title("The Hitchhiker's Guide to the Galaxy").author("Douglas Adams")
                .isbn("978-0345391803").genre("Fiction").publishedYear(1979)
                .totalCopies(5).availableCopies(5).build(),

            Book.builder().title("Dune").author("Frank Herbert")
                .isbn("978-0441013593").genre("Sci-Fi").publishedYear(1965)
                .totalCopies(3).availableCopies(3).build()
        );

        bookRepository.saveAll(books);

        // ── Members ───────────────────────────────────────────────────────────
        List<Member> members = List.of(
            Member.builder().name("Alice Santos")
                .email("alice@example.com").phone("555-0101")
                .memberNumber("LIB-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .joinedAt(LocalDate.now()).status(MemberStatus.ACTIVE).build(),

            Member.builder().name("Bruno Reyes")
                .email("bruno@example.com").phone("555-0102")
                .memberNumber("LIB-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .joinedAt(LocalDate.now()).status(MemberStatus.ACTIVE).build(),

            Member.builder().name("Clara Diaz")
                .email("clara@example.com").phone("555-0103")
                .memberNumber("LIB-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .joinedAt(LocalDate.now()).status(MemberStatus.ACTIVE).build()
        );

        memberRepository.saveAll(members);

        log.info("Seeded {} books and {} members.", books.size(), members.size());
    }
}
