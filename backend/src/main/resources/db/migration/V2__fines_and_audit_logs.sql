CREATE TABLE IF NOT EXISTS fines (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 loan_id BIGINT NOT NULL UNIQUE, member_id BIGINT NOT NULL,
 amount DECIMAL(10,2) NOT NULL, amount_paid DECIMAL(10,2) NOT NULL,
 outstanding_amount DECIMAL(10,2) NOT NULL, status VARCHAR(20) NOT NULL,
 assessed_through DATE NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 CONSTRAINT fk_fines_loan FOREIGN KEY (loan_id) REFERENCES transactions(id),
 CONSTRAINT fk_fines_member FOREIGN KEY (member_id) REFERENCES users(id)
);
CREATE INDEX idx_fines_member ON fines(member_id);
CREATE TABLE IF NOT EXISTS audit_logs (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, actor_id BIGINT,
 actor VARCHAR(80) NOT NULL, action VARCHAR(80) NOT NULL,
 entity_type VARCHAR(80) NOT NULL, entity_id VARCHAR(80),
 description VARCHAR(1000), ip_address VARCHAR(45), created_at TIMESTAMP NOT NULL
);
CREATE INDEX idx_audit_created_at ON audit_logs(created_at);
CREATE INDEX idx_audit_actor_id ON audit_logs(actor_id);

