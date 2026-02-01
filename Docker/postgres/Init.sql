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
                       email varchar(255) unique not null,
                       password_hash varchar(64) not null,
                       hourly_rate integer,
                       field_of_studies integer not null constraint fk_users_field_of_studies__id references fields_of_studies on delete cascade,
                       role varchar(255) default 'user' not null constraint chk_role_valid check (role IN ('admin', 'user')),
                       has_profile_picture boolean default false not null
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
                        name varchar(128) not null constraint skills_name_unique unique

);
alter sequence skills_id_seq owned by skills.id;

-- 7. Ratings
create table ratings (
                         id integer default nextval('ratings_id_seq'::regclass) not null primary key,
                         description varchar(128) not null,
                         rater_id integer not null constraint fk_ratings_rater_id__id references users on delete cascade,
                         ratee_id integer not null constraint fk_ratings_ratee_id__id references users on delete cascade,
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
                          user_id integer constraint fk_sessions_user_id__id references users on delete set null,
                          provider_id integer not null constraint fk_sessions_provider_id__id references users on delete cascade,
                          date date not null,
                          start_time time not null,
                          end_time time not null,
                          series boolean default false not null
);


alter sequence sessions_id_seq owned by sessions.id;

create table chats
(
    id    serial
        primary key,
    user1 integer not null
        constraint fk_chats_user1__id
            references users
            on update restrict on delete cascade,
    user2 integer not null
        constraint fk_chats_user2__id
            references users
            on update restrict on delete cascade
);

alter table chats
    owner to myuser;

create table if not exists session_requests
(
    id      serial
        primary key,
    session integer    not null
        constraint fk_session_requests_session__id
            references sessions
            on update restrict on delete cascade,
    user_id integer    not null
        constraint fk_session_requests_user_id__id
            references users
            on update restrict on delete cascade,
    status  varchar(8) not null
);

alter table session_requests
    owner to myuser;

create table messages
(
    id        serial
        primary key,
    sender_id integer   not null
        constraint fk_messages_sender_id__id
            references users
            on update restrict on delete cascade,
    chat_id   integer   not null
        constraint fk_messages_chat_id__id
            references chats
            on update restrict on delete cascade,
    content   text      not null,
    timestamp timestamp not null,
    request_id integer default null
        constraint fk_messages_request_id__id
        references session_requests on delete cascade,
    is_read bool not null default false
);

alter table messages
    owner to myuser;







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
                                                                                                    ('Alice Freeman', 1, 'alice.f@stud.thm.de', '$2a$10$vnsnvhoI7frIkKjbdrtWG.FRmSXmZ/hOxWpvr7MWYVK3xyw95O/Xi',15, 1, 'user'),
                                                                                                    ('Bob Builder', 1, 'bob.b@stud.thm.de', '$2a$10$vnsnvhoI7frIkKjbdrtWG.FRmSXmZ/hOxWpvr7MWYVK3xyw95O/Xi', 18, 2, 'user'),
                                                                                                    ('Charlie Root', 2, 'charlie.r@uni-giessen.de', '$2a$10$vnsnvhoI7frIkKjbdrtWG.FRmSXmZ/hOxWpvr7MWYVK3xyw95O/Xi', null, 1, 'admin'),
                                                                                                    ('Diana Prince', 3, 'diana.p@uni-marburg.de', '$2a$10$vnsnvhoI7frIkKjbdrtWG.FRmSXmZ/hOxWpvr7MWYVK3xyw95O/Xi', 22, 5, 'user'),
                                                                                                    ('Edward Norton', 1, 'ed.n@stud.thm.de', '$2a$10$vnsnvhoI7frIkKjbdrtWG.FRmSXmZ/hOxWpvr7MWYVK3xyw95O/Xi', 12, 2, 'user');

INSERT INTO courses (name) VALUES
                               ('Programmieren 1'), ('Datenbanken'), ('Diskrete Mathematik'), ('Algorithmen & Datenstrukturen'), ('Netzwerktechnik');

INSERT INTO skills (name) VALUES
                                           ('Kotlin'), ('SQL'), ('Java'), ('Python'), ('Docker');

INSERT INTO user_skills ("user", skill) VALUES (1, 1), (1, 2), (2, 3), (2, 5), (4, 4), (4, 1), (5, 2), (1, 5);

INSERT INTO user_courses (user_id, course_id) VALUES (1, 1), (1, 2), (2, 4), (4, 3), (4, 4), (5, 1), (2, 5);

INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series) VALUES
                                                                                    (5, 1, '2026-02-01', '10:00:00', '12:00:00', false),
                                                                                    (2, 4, '2026-02-02', '14:00:00', '15:30:00', true),
                                                                                    (1, 4, '2026-02-03', '09:00:00', '11:00:00', false),
                                                                                    (5, 2, '2026-02-04', '16:00:00', '18:00:00', false),
                                                                                    (1, 2, '2026-02-05', '13:00:00', '14:00:00', true);


INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series) VALUES
-- ALICE (Provider 1) - 10 New Free Sessions
(NULL, 1, '2026-02-20', '09:00:00', '10:00:00', false),
(NULL, 1, '2026-02-20', '10:00:00', '11:00:00', false),
(NULL, 1, '2026-02-21', '09:00:00', '10:00:00', false),
(NULL, 1, '2026-02-21', '10:00:00', '11:00:00', false),
(NULL, 1, '2026-02-22', '09:00:00', '10:00:00', false),
(NULL, 1, '2026-02-22', '10:00:00', '11:00:00', false),
(NULL, 1, '2026-02-23', '09:00:00', '10:00:00', false),
(NULL, 1, '2026-02-23', '10:00:00', '11:00:00', false),
(NULL, 1, '2026-02-24', '09:00:00', '10:00:00', false),
(NULL, 1, '2026-02-24', '10:00:00', '11:00:00', false),

-- BOB (Provider 2) - 10 New Free Sessions
(NULL, 2, '2026-02-20', '14:00:00', '15:00:00', false),
(NULL, 2, '2026-02-20', '15:00:00', '16:00:00', false),
(NULL, 2, '2026-02-21', '14:00:00', '15:00:00', false),
(NULL, 2, '2026-02-21', '15:00:00', '16:00:00', false),
(NULL, 2, '2026-02-22', '14:00:00', '15:00:00', false),
(NULL, 2, '2026-02-22', '15:00:00', '16:00:00', false),
(NULL, 2, '2026-02-23', '14:00:00', '15:00:00', false),
(NULL, 2, '2026-02-23', '15:00:00', '16:00:00', false),
(NULL, 2, '2026-02-24', '14:00:00', '15:00:00', false),
(NULL, 2, '2026-02-24', '15:00:00', '16:00:00', false),

-- DIANA (Provider 4) - 10 New Free Sessions
(NULL, 4, '2026-02-25', '08:00:00', '09:00:00', false),
(NULL, 4, '2026-02-25', '09:00:00', '10:00:00', false),
(NULL, 4, '2026-02-26', '08:00:00', '09:00:00', false),
(NULL, 4, '2026-02-26', '09:00:00', '10:00:00', false),
(NULL, 4, '2026-02-27', '08:00:00', '09:00:00', false),
(NULL, 4, '2026-02-27', '09:00:00', '10:00:00', false),
(NULL, 4, '2026-02-28', '08:00:00', '09:00:00', false),
(NULL, 4, '2026-02-28', '09:00:00', '10:00:00', false),
(NULL, 4, '2026-03-01', '08:00:00', '09:00:00', false),
(NULL, 4, '2026-03-01', '09:00:00', '10:00:00', false),

-- EDWARD (Provider 5) - 10 New Free Sessions
(NULL, 5, '2026-02-25', '11:00:00', '12:00:00', false),
(NULL, 5, '2026-02-25', '12:00:00', '13:00:00', false),
(NULL, 5, '2026-02-26', '11:00:00', '12:00:00', false),
(NULL, 5, '2026-02-26', '12:00:00', '13:00:00', false),
(NULL, 5, '2026-02-27', '11:00:00', '12:00:00', false),
(NULL, 5, '2026-02-27', '12:00:00', '13:00:00', false),
(NULL, 5, '2026-02-28', '11:00:00', '12:00:00', false),
(NULL, 5, '2026-02-28', '12:00:00', '13:00:00', false),
(NULL, 5, '2026-03-01', '11:00:00', '12:00:00', false),
(NULL, 5, '2026-03-01', '12:00:00', '13:00:00', false);

-- DATA INSERTION: 2 Free Sessions per day for 10 days per Tutor (Total 80 new sessions)
-- Dates: 2026-03-01 to 2026-03-10

-- ALICE (Provider 1)
INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series)
SELECT NULL, 1, d::date, t.start, t.end, false
FROM generate_series('2026-03-01'::date, '2026-03-10'::date, '1 day'::interval) d
         CROSS JOIN (VALUES ('09:00:00'::time, '10:00:00'::time), ('10:00:00'::time, '11:00:00'::time)) AS t(start, "end");

-- BOB (Provider 2)
INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series)
SELECT NULL, 2, d::date, t.start, t.end, false
FROM generate_series('2026-03-01'::date, '2026-03-10'::date, '1 day'::interval) d
         CROSS JOIN (VALUES ('13:00:00'::time, '14:00:00'::time), ('14:00:00'::time, '15:00:00'::time)) AS t(start, "end");

-- DIANA (Provider 4)
INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series)
SELECT NULL, 4, d::date, t.start, t.end, false
FROM generate_series('2026-03-01'::date, '2026-03-10'::date, '1 day'::interval) d
         CROSS JOIN (VALUES ('15:00:00'::time, '16:00:00'::time), ('16:00:00'::time, '17:00:00'::time)) AS t(start, "end");

-- EDWARD (Provider 5)
INSERT INTO sessions (user_id, provider_id, date, start_time, end_time, series)
SELECT NULL, 5, d::date, t.start, t.end, false
FROM generate_series('2026-03-01'::date, '2026-03-10'::date, '1 day'::interval) d
         CROSS JOIN (VALUES ('11:00:00'::time, '12:00:00'::time), ('12:00:00'::time, '13:00:00'::time)) AS t(start, "end");

-- SYNC SEQUENCES
SELECT setval('sessions_id_seq', (SELECT MAX(id) FROM sessions));

-- SYNC SEQUENCES (Always do this after manual INSERTS)
SELECT setval('sessions_id_seq', (SELECT MAX(id) FROM sessions));

INSERT INTO ratings (description, rater_id, ratee_id, rating) VALUES
                                                                  ('Great explanation!', 5, 1, 5), ('Very patient', 2, 4, 4), ('Expert level', 1, 4, 5), ('Helpful', 5, 2, 4), ('Exam prep', 1, 2, 5);

INSERT INTO chats (user1, user2) VALUES
                                     (1, 2), -- Alice ↔ Bob
                                     (1, 4), -- Alice ↔ Diana
                                     (2, 5), -- Bob ↔ Edward
                                     (4, 5); -- Diana ↔ Edward


INSERT INTO messages (sender_id, chat_id, content, timestamp) VALUES
                                                                  (1, 1, 'Hey Bob, are you ready for the database exam?', '2026-01-20 09:10:00'),
                                                                  (2, 1, 'Not really 😅 Still struggling with joins.', '2026-01-20 09:12:00'),
                                                                  (1, 1, 'I can help you later today if you want.', '2026-01-20 09:15:00'),
                                                                  (2, 1, 'That would be awesome, thanks!', '2026-01-20 09:17:00');

INSERT INTO messages (sender_id, chat_id, content, timestamp) VALUES
                                                                  (4, 2, 'Hi Alice, are you available for math tutoring this week?', '2026-01-21 14:00:00'),
                                                                  (1, 2, 'Hi Diana! Yes, I have time on Thursday.', '2026-01-21 14:05:00'),
                                                                  (4, 2, 'Perfect. Let’s do Thursday afternoon then.', '2026-01-21 14:07:00');

INSERT INTO messages (sender_id, chat_id, content, timestamp) VALUES
                                                                  (5, 3, 'Hey Bob, are you still offering help with networking?', '2026-01-22 18:30:00'),
                                                                  (2, 3, 'Yes, sure! What topic do you need help with?', '2026-01-22 18:34:00'),
                                                                  (5, 3, 'Mainly subnetting and routing basics.', '2026-01-22 18:36:00'),
                                                                  (2, 3, 'No problem, we can cover that in one session.', '2026-01-22 18:40:00');
INSERT INTO messages (sender_id, chat_id, content, timestamp) VALUES
                                                                  (4, 4, 'Hi Edward, how did the last session go?', '2026-01-23 11:00:00'),
                                                                  (5, 4, 'Really well! Thanks again for your help.', '2026-01-23 11:05:00'),
                                                                  (4, 4, 'Glad to hear that 😊 Let me know if you need anything else.', '2026-01-23 11:07:00');


-- SYNC SEQUENCES (Crucial for Exposed)
SELECT setval('universities_id_seq', (SELECT MAX(id) FROM universities));
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('fields_of_studies_id_seq', (SELECT MAX(id) FROM fields_of_studies));
SELECT setval('courses_id_seq', (SELECT MAX(id) FROM courses));
SELECT setval('skills_id_seq', (SELECT MAX(id) FROM skills));
SELECT setval('ratings_id_seq', (SELECT MAX(id) FROM ratings));
SELECT setval('sessions_id_seq', (SELECT MAX(id) FROM sessions));