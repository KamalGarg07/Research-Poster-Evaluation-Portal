CREATE DATABASE IF NOT EXISTS research_poster_portal;
USE research_poster_portal;

CREATE TABLE IF NOT EXISTS submissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    submission_code VARCHAR(20) NOT NULL UNIQUE,
    project_title VARCHAR(200) NOT NULL,
    category VARCHAR(100) NOT NULL,
    author_name VARCHAR(120) NOT NULL,
    author_email VARCHAR(150) NOT NULL,
    department VARCHAR(120) NOT NULL,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS evaluators (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    expertise VARCHAR(150) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS criteria (
    id INT AUTO_INCREMENT PRIMARY KEY,
    criterion_name VARCHAR(100) NOT NULL UNIQUE,
    max_marks DECIMAL(6,2) NOT NULL,
    weight_percent DECIMAL(6,2) NOT NULL,
    CHECK (max_marks > 0),
    CHECK (weight_percent >= 0 AND weight_percent <= 100)
);

CREATE TABLE IF NOT EXISTS assignments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    submission_id INT NOT NULL,
    evaluator_id INT NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignment_submission FOREIGN KEY (submission_id)
        REFERENCES submissions(id) ON DELETE CASCADE,
    CONSTRAINT fk_assignment_evaluator FOREIGN KEY (evaluator_id)
        REFERENCES evaluators(id) ON DELETE CASCADE,
    CONSTRAINT uq_submission_evaluator UNIQUE (submission_id, evaluator_id)
);

CREATE TABLE IF NOT EXISTS evaluations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    assignment_id INT NOT NULL UNIQUE,
    final_score DECIMAL(7,2) NOT NULL,
    evaluated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_evaluation_assignment FOREIGN KEY (assignment_id)
        REFERENCES assignments(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS evaluation_scores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    assignment_id INT NOT NULL,
    criterion_id INT NOT NULL,
    marks_awarded DECIMAL(6,2) NOT NULL,
    CONSTRAINT fk_score_assignment FOREIGN KEY (assignment_id)
        REFERENCES assignments(id) ON DELETE CASCADE,
    CONSTRAINT fk_score_criterion FOREIGN KEY (criterion_id)
        REFERENCES criteria(id),
    CONSTRAINT uq_assignment_criterion UNIQUE (assignment_id, criterion_id)
);

                                                                                    
INSERT IGNORE INTO criteria (criterion_name, max_marks, weight_percent) VALUES
('Research Quality', 10, 25),
('Originality and Innovation', 10, 25),
('Content and Clarity', 10, 20),
('Poster Design and Layout', 10, 15),
('Presentation and Communication', 10, 15);
