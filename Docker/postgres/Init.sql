-- 1. Sequences
create sequence fields_of_studies_id_seq as integer;
create sequence courses_id_seq as integer;
create sequence skills_id_seq as integer;
create sequence ratings_id_seq as integer;
create sequence sessions_id_seq as integer;

-- 2. Universities
create table universities (
                              id serial primary key,
                              name varchar(128) not null constraint universities_name_unique unique
);

-- 3. Fields of Study
create table fields_of_studies (
                                   id integer default nextval('fields_of_studies_id_seq'::regclass) not null primary key,
                                   name varchar(128) not null constraint fields_of_studies_name_unique unique
);
alter sequence fields_of_studies_id_seq owned by fields_of_studies.id;

-- 4. Users
create table users (
                       id serial primary key,
                       name varchar(128) not null,
                       university integer not null constraint fk_users_university__id references universities on delete restrict,
                       email varchar(255) not null,
                       password_hash varchar(64) not null,
                       hourly_rate numeric(10, 2) default 0 not null,
                       field_of_studies integer not null constraint fk_users_field_of_studies__id references fields_of_studies on delete cascade,
                       role varchar(255) default 'user' not null constraint chk_role_valid check (role IN ('admin', 'user'))
);

-- 5. Courses
create table courses (
                         id integer default nextval('courses_id_seq'::regclass) not null primary key,
                         name varchar(128) not null constraint courses_name_unique unique
);
alter sequence courses_id_seq owned by courses.id;

-- 6. Skills
create table skills (
                        id integer default nextval('skills_id_seq'::regclass) not null primary key,
                        name varchar(128) not null constraint skills_name_unique unique,
                        description varchar(128) not null
);
alter sequence skills_id_seq owned by skills.id;

-- 7. Ratings
create table ratings (
                         id integer default nextval('ratings_id_seq'::regclass) not null primary key,
                         description varchar(128) not null,
                         rater_id integer not null constraint fk_ratings_rater_id__id references users on delete restrict,
                         ratee_id integer not null constraint fk_ratings_ratee_id__id references users on delete restrict,
                         rating integer not null constraint check_ratings_0 check (rating >= 1 AND rating <= 5)
);
alter sequence ratings_id_seq owned by ratings.id;

-- 8. Junction: User Skills
create table user_skills (
                             "user" integer constraint fk_user_skills_user__id references users on delete cascade,
                             skill integer not null constraint fk_user_skills_skill__id references skills on delete cascade,
                             constraint pk_user_skills primary key ("user", skill)
);

-- 9. Junction: User Courses
create table user_courses (
                              user_id integer not null constraint fk_user_courses_user_id__id references users on delete cascade,
                              course_id integer not null constraint fk_user_courses_course_id__id references courses on delete cascade,
                              constraint pk_user_courses primary key (user_id, course_id)
);

-- 10. Sessions
create table sessions (
                          id integer default nextval('sessions_id_seq'::regclass) not null primary key,
                          user_id integer constraint fk_sessions_user_id__id references users on delete restrict,
                          provider_id integer not null constraint fk_sessions_provider_id__id references users on delete restrict,
                          date date not null,
                          start_time time not null,
                          end_time time not null,
                          series boolean default false not null
);
alter sequence sessions_id_seq owned by sessions.id;

-- DATA INSERTION
INSERT INTO universities (name) VALUES
                                    ('THM - Technische Hochschule Mittelhessen'),
                                    ('Justus-Liebig-Universität Gießen'),
                                    ('Philipps-Universität Marburg'),
                                    ('TU Darmstadt'),
                                    ('Goethe-Universität Frankfurt');

INSERT INTO fields_of_studies (name) VALUES
                                         ('Informatik'),
                                         ('Wirtschaftsinformatik'),
                                         ('Elektrotechnik'),
                                         ('Maschinenbau'),
                                         ('Mathematik');

-- Added field_of_studies ID (the 6th value) to match the table schema
INSERT INTO users (name, university, email, password_hash, hourly_rate, field_of_studies, role) VALUES
                                                                                                    ('Alice Freeman', 1, 'alice.f@stud.thm.de', 'hash_a1', 15.00, 1, 'user'),
                                                                                                    ('Bob Builder', 1, 'bob.b@stud.thm.de', 'hash_b2', 18.50, 2, 'user'),
                                                                                                    ('Charlie Root', 2, 'charlie.r@uni-giessen.de', 'hash_c3', 0.00, 1, 'admin'),
                                                                                                    ('Diana Prince', 3, 'diana.p@uni-marburg.de', 'hash_d4', 22.00, 5, 'user'),
                                                                                                    ('Edward Norton', 1, 'ed.n@stud.thm.de', 'hash_e5', 12.00, 2, 'user');

INSERT INTO courses (name) VALUES
                               ('Programmieren 1'), ('Datenbanken'), ('Diskrete Mathematik'), ('Algorithmen & Datenstrukturen'), ('Netzwerktechnik');

INSERT INTO skills (name, description) VALUES
                                           ('Kotlin', 'Backend development with Ktor'), ('SQL', 'PostgreSQL optimization'), ('Java', 'OOP principles'), ('Python', 'Scripting'), ('Docker', 'Containerization');

INSERT INTO user_skills ("user", skill) VALUES (1, 1), (1, 2), (2, 3), (2, 5), (4, 4), (4, 1), (5, 2), (1, 5);

INSERT INTO user_courses (user_id, course_id) VALUES (1, 1), (1, 2), (2, 4), (4, 3), (4, 4), (5, 1), (2, 5);

INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series) VALUES
                                                                                    (5, 1, '2026-02-01', '10:00:00', '12:00:00', false),
                                                                                    (2, 4, '2026-02-02', '14:00:00', '15:30:00', true),
                                                                                    (1, 4, '2026-02-03', '09:00:00', '11:00:00', false),
                                                                                    (5, 2, '2026-02-04', '16:00:00', '18:00:00', false),
                                                                                    (1, 2, '2026-02-05', '13:00:00', '14:00:00', true);

INSERT INTO ratings (description, rater_id, ratee_id, rating) VALUES
                                                                  ('Great explanation!', 5, 1, 5), ('Very patient', 2, 4, 4), ('Expert level', 1, 4, 5), ('Helpful', 5, 2, 4), ('Exam prep', 1, 2, 5);

-- SYNC SEQUENCES (Crucial for Exposed)
SELECT setval('universities_id_seq', (SELECT MAX(id) FROM universities));
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('fields_of_studies_id_seq', (SELECT MAX(id) FROM fields_of_studies));
SELECT setval('courses_id_seq', (SELECT MAX(id) FROM courses));
SELECT setval('skills_id_seq', (SELECT MAX(id) FROM skills));
SELECT setval('ratings_id_seq', (SELECT MAX(id) FROM ratings));
SELECT setval('sessions_id_seq', (SELECT MAX(id) FROM sessions));