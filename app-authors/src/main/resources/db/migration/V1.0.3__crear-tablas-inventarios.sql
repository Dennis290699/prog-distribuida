CREATE TABLE public.inventory (
    book_isbn varchar(255) PRIMARY KEY,
    sold integer NOT NULL DEFAULT 0,
    supplied integer NOT NULL DEFAULT 0,
    version integer NOT NULL DEFAULT 1,
    CONSTRAINT fk_inventory_book FOREIGN KEY (book_isbn) REFERENCES public.books (isbn) ON DELETE CASCADE
);

INSERT INTO public.inventory (sold, supplied, version, book_isbn)
VALUES (10, 50, 1, '978-0134686097');
