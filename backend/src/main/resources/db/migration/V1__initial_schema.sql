-- Fresh-install schema. Existing installations are baselined at version 1,
-- so this migration is skipped there and their existing rows are left alone.
CREATE TABLE IF NOT EXISTS users (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(120) NOT NULL, email VARCHAR(190) NOT NULL UNIQUE,
 membership_id VARCHAR(40) UNIQUE, password_hash VARCHAR(255) NOT NULL,
 phone VARCHAR(255), role VARCHAR(30) NOT NULL, account_status VARCHAR(30) NOT NULL,
 profile_image VARCHAR(255), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL
);
CREATE TABLE IF NOT EXISTS books (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, title VARCHAR(255) NOT NULL,
 author VARCHAR(255) NOT NULL, isbn VARCHAR(40) NOT NULL UNIQUE, genre VARCHAR(255),
 publisher VARCHAR(255), publication_year INT, quantity INT NOT NULL,
 available_copies INT NOT NULL, cover_image VARCHAR(1000), description TEXT,
 created_at TIMESTAMP, updated_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS transactions (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 book_id BIGINT NOT NULL, member_id BIGINT NOT NULL, borrow_date DATE NOT NULL,
 due_date DATE NOT NULL, return_date DATE, status VARCHAR(30) NOT NULL,
 created_at TIMESTAMP,
 CONSTRAINT fk_transactions_book FOREIGN KEY (book_id) REFERENCES books(id),
 CONSTRAINT fk_transactions_member FOREIGN KEY (member_id) REFERENCES users(id)
);
CREATE INDEX idx_transactions_member ON transactions(member_id);
CREATE INDEX idx_transactions_book ON transactions(book_id);
CREATE INDEX idx_transactions_due ON transactions(due_date);
CREATE TABLE IF NOT EXISTS notifications (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, recipient_id BIGINT NOT NULL,
 title VARCHAR(255) NOT NULL, message VARCHAR(1500) NOT NULL, type VARCHAR(255) NOT NULL,
 is_read BOOLEAN NOT NULL, created_at TIMESTAMP,
 CONSTRAINT fk_notifications_recipient FOREIGN KEY (recipient_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS notification_preferences (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, member_id BIGINT NOT NULL UNIQUE,
 due_date_alerts BOOLEAN NOT NULL, overdue_alerts BOOLEAN NOT NULL,
 new_book_alerts BOOLEAN NOT NULL, announcement_alerts BOOLEAN NOT NULL,
 CONSTRAINT fk_preferences_member FOREIGN KEY (member_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS search_history (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, member_id BIGINT NOT NULL,
 search_text VARCHAR(200), genre VARCHAR(120), searched_at TIMESTAMP NOT NULL,
 CONSTRAINT fk_search_history_member FOREIGN KEY (member_id) REFERENCES users(id)
);
CREATE INDEX idx_search_history_member_time ON search_history(member_id,searched_at);

