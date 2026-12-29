-- Reference schema (Hibernate creates/updates these tables automatically with ddl-auto=update).
CREATE DATABASE IF NOT EXISTS campus_complaints;
USE campus_complaints;

CREATE TABLE IF NOT EXISTS students (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  roll_number   VARCHAR(30)  NOT NULL UNIQUE,
  email         VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at    DATETIME(6)  NOT NULL
);

CREATE TABLE IF NOT EXISTS admins (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS complaints (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  title         VARCHAR(120)  NOT NULL,
  description   VARCHAR(2000) NOT NULL,
  category      VARCHAR(40)   NOT NULL,
  location      VARCHAR(150)  NOT NULL,
  status        VARCHAR(20)   NOT NULL DEFAULT 'SUBMITTED',
  priority      VARCHAR(10)   NOT NULL DEFAULT 'MEDIUM',
  admin_remarks VARCHAR(1000),
  student_id    BIGINT NOT NULL,
  created_at    DATETIME(6) NOT NULL,
  updated_at    DATETIME(6) NOT NULL,
  resolved_at   DATETIME(6),
  CONSTRAINT fk_complaint_student FOREIGN KEY (student_id) REFERENCES students(id)
);
CREATE INDEX idx_complaints_status_category ON complaints(status, category);

CREATE TABLE IF NOT EXISTS status_history (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  complaint_id  BIGINT NOT NULL,
  status        VARCHAR(20) NOT NULL,
  remarks       VARCHAR(1000),
  changed_at    DATETIME(6) NOT NULL,
  CONSTRAINT fk_history_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE
);
