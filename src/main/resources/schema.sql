DROP SCHEMA IF EXISTS blog CASCADE;
CREATE SCHEMA IF NOT EXISTS blog;

CREATE TABLE blog.post (
    post_id SERIAL PRIMARY KEY,
    title VARCHAR(128) NOT NULL,
    img_path VARCHAR,
    text VARCHAR NOT NULL,
    likes INTEGER DEFAULT 0
);

CREATE TABLE blog.tag (
    tag_id SERIAL PRIMARY KEY,
    tag VARCHAR(64) UNIQUE
);

CREATE TABLE blog.comment (
    comment_id SERIAL PRIMARY KEY,
    post_id INTEGER NOT NULL,
    text VARCHAR NOT NULL,
    FOREIGN KEY (post_id) REFERENCES blog.post(post_id) ON DELETE CASCADE
);

CREATE TABLE blog.post_tags (
    post_id INTEGER NOT NULL,
    tag_id INTEGER NOT NULL,
    PRIMARY KEY (post_id, tag_id),
    FOREIGN KEY (post_id) REFERENCES blog.post(post_id) ON DELETE CASCADE ,
    FOREIGN KEY (tag_id) REFERENCES blog.tag(tag_id) ON DELETE RESTRICT
);

CREATE INDEX tag_prefix_idx ON blog.tag(LOWER(tag) varchar_pattern_ops);