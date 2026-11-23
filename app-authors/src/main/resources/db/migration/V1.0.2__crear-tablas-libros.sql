CREATE TABLE public.books (
    isbn varchar(255) PRIMARY KEY,
    title varchar(255),
    price numeric(8,2) NOT NULL,
    version integer NOT NULL DEFAULT 1
);

CREATE TABLE public.books_authors (
    authors_id bigint NOT NULL,
    books_isbn varchar(255) NOT NULL,
    CONSTRAINT pk_books_authors PRIMARY KEY (authors_id, books_isbn),
    CONSTRAINT fk_books_authors_author FOREIGN KEY (authors_id) REFERENCES public.authors (id) ON DELETE CASCADE,
    CONSTRAINT fk_books_authors_book FOREIGN KEY (books_isbn) REFERENCES public.books (isbn) ON DELETE CASCADE
);

INSERT INTO public.books (price, version, isbn, title) VALUES
(40.00, 1, '978-0596009205', 'Head First Java'),
(55.00, 1, '978-0321349606', 'Java Concurrency in Practice'),
(50.00, 1, '978-0136083238', 'Clean Code: A Handbook of Agile Software Craftsmanship'),
(45.00, 1, '978-0134686097', 'Effective Java'),
(50.00, 1, '978-1260440232', 'Java: The Complete Reference');

INSERT INTO public.books_authors (authors_id, books_isbn) VALUES
(1, '978-0134686097'),
(2, '978-1260440232'),
(3, '978-0596009205'),
(4, '978-0321349606'),
(5, '978-0136083238'),
(5, '978-0134686097'),
(1, '978-1260440232'),
(2, '978-0596009205'),
(3, '978-0321349606'),
(4, '978-0136083238'),
(1, '978-0136083238'),
(2, '978-0136083238');
