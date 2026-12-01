package com.bookstore.book;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Book> list(
            @RequestParam(required = false) String search) {

        if (search != null && !search.isBlank()) {
            return repository.findByTitleContainingIgnoreCase(search);
        }

        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> get(@PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody Book request) {

        Book book = new Book();

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setCategory(request.getCategory());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());

        return repository.save(book);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Book> update(
            @PathVariable Long id,
            @Valid @RequestBody Book updated) {

        return repository.findByIdForUpdate(id).map(book -> {

            book.setTitle(updated.getTitle());
            book.setAuthor(updated.getAuthor());
            book.setIsbn(updated.getIsbn());
            book.setCategory(updated.getCategory());
            book.setPrice(updated.getPrice());
            book.setStock(updated.getStock());

            return ResponseEntity.ok(repository.save(book));

        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reserve")
    @Transactional
    public ResponseEntity<Book> reserve(
            @PathVariable Long id,
            @RequestParam int quantity) {

        if (quantity <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Book book = repository.findByIdForUpdate(id)
                .orElse(null);

        if (book == null) {
            return ResponseEntity.notFound().build();
        }

        if (book.getStock() < quantity) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        book.setStock(book.getStock() - quantity);

        return ResponseEntity.ok(repository.save(book));
    }
}