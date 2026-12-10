Use school_Library_db;

CREATE TABLE books (
    book_id INT PRIMARY KEY AUTO_INCREMENT, PRIMARY KEY,
    isbn VARCGAR(30) UNIQUE,
    book_title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(80),
    publisher VARCHAR(100),
    publication_year YEAR,
)