CREATE TABLE "users" (
                         "id" SERIAL PRIMARY KEY,
                         "field_of_study" int NOT NULL,
                         "university" int NOT NULL,
                         "email" varchar UNIQUE NOT NULL,
                         "password_hash" varchar NOT NULL,
                         "pricing_rate" money DEFAULT 0,
                         "created_at" timestamp DEFAULT (now()),
                         "updated_at" timestamp DEFAULT (now()),
                         "profile_picture" varchar,
                         "name" varchar
);

CREATE TABLE "ratings" (
                           "id" SERIAL PRIMARY KEY,
                           "rater_id" int NOT NULL,
                           "ratee_id" int NOT NULL,
                           "score" int NOT NULL DEFAULT 0
);

CREATE TABLE "universities" (
                                "id" SERIAL PRIMARY KEY,
                                "name" varchar NOT NULL
);

CREATE TABLE "courses" (
                           "id" SERIAL PRIMARY KEY,
                           "name" varchar NOT NULL,
                           "field_of_study" int NOT NULL
);

CREATE TABLE "fields_of_study" (
                                   "id" SERIAL PRIMARY KEY,
                                   "name" varchar UNIQUE NOT NULL
);

CREATE TABLE "skills" (
                          "id" SERIAL PRIMARY KEY,
                          "name" varchar UNIQUE NOT NULL,
                          "description" text
);

CREATE TABLE "user_skills" (
                               "user_id" int NOT NULL,
                               "skill_id" int NOT NULL,
                               PRIMARY KEY ("user_id", "skill_id")
);

CREATE TABLE "user_courses" (
                                "user_id" int NOT NULL,
                                "course_id" int NOT NULL,
                                PRIMARY KEY ("user_id", "course_id")
);

CREATE TABLE "chat" (
                        "id" SERIAL PRIMARY KEY,
                        "user_id" int NOT NULL,
                        "message" text NOT NULL,
                        "timestamp" timestamp DEFAULT (now())
);

CREATE TABLE "chat_users" (
                              "user_id" int NOT NULL,
                              "chat_id" int NOT NULL,
                              PRIMARY KEY ("user_id", "chat_id")
);

CREATE TABLE "chat_messages" (
                                 "id" SERIAL PRIMARY KEY,
                                 "chat_id" int NOT NULL,
                                 "sender_id" int NOT NULL,
                                 "message" text NOT NULL,
                                 "timestamp" timestamp DEFAULT (now())
);

CREATE TABLE "attachments" (
                               "id" SERIAL PRIMARY KEY,
                               "chat_message_id" int NOT NULL,
                               "file_path" varchar NOT NULL,
                               "uploaded_at" timestamp DEFAULT (now())
);

CREATE TABLE "sessions" (
                            "id" SERIAL PRIMARY KEY,
                            "user_id" int NOT NULL,
                            "provider_id" int NOT NULL,
                            "appointment_time" timestamp NOT NULL,
                            "appointment_end_time" timestamp NOT NULL,
                            "free" bool DEFAULT true,
                            "series" bool DEFAULT false
);

CREATE TABLE "session_members" (
                                   "session_id" int NOT NULL,
                                   "user_id" int NOT NULL,
                                   PRIMARY KEY ("session_id", "user_id")
);

CREATE TABLE "session_series" (
                                  "id" SERIAL PRIMARY KEY,
                                  "session_id" int NOT NULL,
                                  "recurrence_pattern" varchar NOT NULL,
                                  "end_date" timestamp
);

ALTER TABLE "users" ADD FOREIGN KEY ("field_of_study") REFERENCES "fields_of_study" ("id");

ALTER TABLE "users" ADD FOREIGN KEY ("university") REFERENCES "universities" ("id");

ALTER TABLE "ratings" ADD FOREIGN KEY ("rater_id") REFERENCES "users" ("id");

ALTER TABLE "ratings" ADD FOREIGN KEY ("ratee_id") REFERENCES "users" ("id");

ALTER TABLE "courses" ADD FOREIGN KEY ("field_of_study") REFERENCES "fields_of_study" ("id");

ALTER TABLE "user_skills" ADD FOREIGN KEY ("user_id") REFERENCES "users" ("id");

ALTER TABLE "user_skills" ADD FOREIGN KEY ("skill_id") REFERENCES "skills" ("id");

ALTER TABLE "user_courses" ADD FOREIGN KEY ("user_id") REFERENCES "users" ("id");

ALTER TABLE "user_courses" ADD FOREIGN KEY ("course_id") REFERENCES "courses" ("id");

ALTER TABLE "chat" ADD FOREIGN KEY ("user_id") REFERENCES "users" ("id");

ALTER TABLE "chat_users" ADD FOREIGN KEY ("user_id") REFERENCES "users" ("id");

ALTER TABLE "chat_users" ADD FOREIGN KEY ("chat_id") REFERENCES "chat" ("id");

ALTER TABLE "chat_messages" ADD FOREIGN KEY ("chat_id") REFERENCES "chat" ("id");

ALTER TABLE "chat_messages" ADD FOREIGN KEY ("sender_id") REFERENCES "users" ("id");

ALTER TABLE "attachments" ADD FOREIGN KEY ("chat_message_id") REFERENCES "chat_messages" ("id");

ALTER TABLE "sessions" ADD FOREIGN KEY ("user_id") REFERENCES "users" ("id");

ALTER TABLE "sessions" ADD FOREIGN KEY ("provider_id") REFERENCES "users" ("id");

ALTER TABLE "session_members" ADD FOREIGN KEY ("session_id") REFERENCES "sessions" ("id");

ALTER TABLE "session_members" ADD FOREIGN KEY ("user_id") REFERENCES "users" ("id");

ALTER TABLE "session_series" ADD FOREIGN KEY ("session_id") REFERENCES "sessions" ("id");

