CREATE TABLE chats
(
    id BIGINT PRIMARY KEY
);

CREATE TABLE links
(
    id           SERIAL PRIMARY KEY,
    url          VARCHAR(255) NOT NULL UNIQUE,
    last_updated TIMESTAMP
);

CREATE TABLE chat_links
(
    chat_id BIGINT REFERENCES chats (id),
    link_id BIGINT REFERENCES links (id),
    PRIMARY KEY (chat_id, link_id)
);

CREATE TABLE tags
(
    id   SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE filters
(
    id   SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE chat_link_tags
(
    chat_id BIGINT NOT NULL,
    link_id BIGINT NOT NULL,
    tag_id  BIGINT NOT NULL,
    PRIMARY KEY (chat_id, link_id, tag_id),
    FOREIGN KEY (chat_id, link_id) REFERENCES chat_links (chat_id, link_id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
);

CREATE TABLE chat_link_filters
(
    chat_id   BIGINT NOT NULL,
    link_id   BIGINT NOT NULL,
    filter_id BIGINT NOT NULL,
    PRIMARY KEY (chat_id, link_id, filter_id),
    FOREIGN KEY (chat_id, link_id) REFERENCES chat_links (chat_id, link_id) ON DELETE CASCADE,
    FOREIGN KEY (filter_id) REFERENCES filters (id) ON DELETE CASCADE
);

CREATE INDEX idx_links_last_updated ON links (last_updated);
CREATE INDEX idx_chat_links_chat_id ON chat_links (chat_id);
